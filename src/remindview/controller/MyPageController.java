package remindview.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;

import remindview.domain.ContentRecord;
import remindview.domain.Follow;
import remindview.domain.User;
import remindview.protocol.Response;
import remindview.view.MyPageView;

public class MyPageController {

    private final MyPageView view;
    private final RecordApi recordApi;
    private final ReactionApi reactionApi;
    private final FollowApi followApi;
    private final UserApi userApi;
    private final Executor networkExecutor;
    private final Executor viewExecutor;
    private final LongSupplier loggedInUserId;
    private final LongConsumer openRecord;
    private final LongConsumer openUserProfile;
    private final Runnable showMyPage;
    private final Runnable showMain;

    private boolean busy;
    private int requestVersion;

    public MyPageController(
            MyPageView view,
            RecordApi recordApi,
            ReactionApi reactionApi,
            FollowApi followApi,
            UserApi userApi,
            Executor networkExecutor,
            Executor viewExecutor,
            LongSupplier loggedInUserId,
            LongConsumer openRecord,
            LongConsumer openUserProfile,
            Runnable showMyPage,
            Runnable showMain) {

        this.view = view;
        this.recordApi = recordApi;
        this.reactionApi = reactionApi;
        this.followApi = followApi;
        this.userApi = userApi;
        this.networkExecutor = networkExecutor;
        this.viewExecutor = viewExecutor;
        this.loggedInUserId = loggedInUserId;
        this.openRecord = openRecord;
        this.openUserProfile = openUserProfile;
        this.showMyPage = showMyPage;
        this.showMain = showMain;

        view.setBackAction(new Runnable() {
            @Override
            public void run() {
                MyPageController.this.showMain.run();
            }
        });

        view.setRecordSelectedAction(new LongConsumer() {
            @Override
            public void accept(long recordId) {
                MyPageController.this.openRecord.accept(
                        recordId);
            }
        });

        view.setUserSelectedAction(new LongConsumer() {
            @Override
            public void accept(long userId) {
                MyPageController.this.openUserProfile
                        .accept(userId);
            }
        });

        view.setUnscrapAction(new LongConsumer() {
            @Override
            public void accept(long recordId) {
                unscrap(recordId);
            }
        });

        view.setUnfollowAction(new LongConsumer() {
            @Override
            public void accept(long followingId) {
                unfollow(followingId);
            }
        });
    }

    public void open() {
        if (loggedInUserId.getAsLong() <= 0) {
            view.showError("로그인 정보를 확인할 수 없습니다.");
            return;
        }

        showMyPage.run();
        load();
    }

    public void load() {
        if (busy) {
            return;
        }

        final long userId = loggedInUserId.getAsLong();

        if (userId <= 0) {
            view.showError("로그인 정보를 확인할 수 없습니다.");
            return;
        }

        final int version = ++requestVersion;
        setBusy(true);

        networkExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final Response userResponse =userApi.getUser(userId);

                    final Response recordsResponse =recordApi.getMyRecords(userId);

                    final Response scrapsResponse =reactionApi.getScrappedRecords(userId);

                    final Response followsResponse =followApi.getFollowing(userId);

                    if (!isValid(userResponse)
                            || !isValid(recordsResponse)
                            || !isValid(scrapsResponse)
                            || !isValid(followsResponse)) {
                        showResponseError(version,userResponse,recordsResponse,scrapsResponse,followsResponse);
                        return;
                    }

                    if (!(userResponse.getData()
                            instanceof User)
                            || !(recordsResponse.getData()
                            instanceof List<?>)
                            || !(scrapsResponse.getData()
                            instanceof List<?>)
                            || !(followsResponse.getData()
                            instanceof List<?>)) {
                        showError(version,
                                "서버 응답 형식이 올바르지 않습니다.");
                        return;
                    }

                    final List<ContentRecord> records =readRecords((List<?>) recordsResponse.getData());

                    final List<ContentRecord> scraps =
                            readRecords((List<?>) scrapsResponse.getData());

                    final List<User> following =new ArrayList<User>();

                    for (Object item :
                            (List<?>) followsResponse.getData()) {
                        if (!(item instanceof Follow)) {
                            throw new IllegalStateException(
                                    "팔로우 목록 형식이 올바르지 않습니다.");
                        }

                        Follow follow = (Follow) item;

                        Response followedUserResponse =userApi.getUser(follow.getFollowingId());

                        if (!isValid(followedUserResponse)
                                || !(followedUserResponse.getData()instanceof User)) {
                            throw new IllegalStateException("팔로우 사용자 정보를 조회하지 못했습니다.");
                        }

                        following.add((User) followedUserResponse.getData());
                    }

                    final User profile =(User) userResponse.getData();

                    viewExecutor.execute(new Runnable() {
                        @Override
                        public void run() {
                            if (version != requestVersion) {
                                return;
                            }

                            setBusy(false);
                            view.showNickname(
                                    profile.getNickname());
                            view.showMyRecords(records);
                            view.showScraps(scraps);
                            view.showFollowing(following);
                        }
                    });

                } catch (IOException e) {
                    showError(version,
                            "서버와 통신할 수 없습니다.");
                } catch (IllegalStateException e) {
                    showError(version, e.getMessage());
                }
            }
        });
    }

    private List<ContentRecord> readRecords(List<?> values) {

        List<ContentRecord> records =new ArrayList<ContentRecord>();

        for (Object item : values) {
            if (!(item instanceof ContentRecord)) {
                throw new IllegalStateException(
                        "기록 목록 형식이 올바르지 않습니다.");
            }

            records.add((ContentRecord) item);
        }

        return records;
    }

    private void unscrap(final long recordId) {
        if (busy) {
            return;
        }

        final long userId = loggedInUserId.getAsLong();

        executeChange(new ServerChange() {
            @Override
            public Response send() throws IOException {
                return reactionApi.toggleScrap(userId, recordId);
            }
        }, "스크랩 취소에 실패했습니다.");
    }

    private void unfollow(final long followingId) {
        if (busy) {
            return;
        }

        final long userId = loggedInUserId.getAsLong();

        executeChange(new ServerChange() {
            @Override
            public Response send() throws IOException {
                return followApi.unfollow(userId, followingId);
            }
        }, "언팔로우에 실패했습니다.");
    }

    private interface ServerChange {
        Response send() throws IOException;
    }

    private void executeChange(
            final ServerChange change,
            final String failureMessage) {

        final int version = ++requestVersion;
        setBusy(true);

        networkExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final Response response = change.send();

                    viewExecutor.execute(new Runnable() {
                        @Override
                        public void run() {
                            if (version != requestVersion) {
                                return;
                            }

                            setBusy(false);

                            if (!isValid(response)) {
                                if (response == null) {
                                    view.showError(
                                            failureMessage);
                                } else {
                                    view.showError(
                                            response.getMessage());
                                }
                                return;
                            }

                            view.showMessage(
                                    response.getMessage());
                            load();
                        }
                    });

                } catch (IOException e) {
                    showError(version,
                            "서버와 통신할 수 없습니다.");
                }
            }
        });
    }

    private boolean isValid(Response response) {
        return response != null
                && response.isSuccess();
    }

    private void showResponseError(final int version,final Response... responses) {

        String message = "서버 응답이 없습니다.";

        for (Response response : responses) {
            if (response != null
                    && !response.isSuccess()) {
                message = response.getMessage();
                break;
            }
        }

        showError(version, message);
    }

    private void showError(final int version,final String message) {

        viewExecutor.execute(new Runnable() {
            @Override
            public void run() {
                if (version != requestVersion) {
                    return;
                }

                setBusy(false);
                view.showError(message);
            }
        });
    }

    private void setBusy(boolean value) {
        busy = value;
        view.setBusy(value);
    }
}