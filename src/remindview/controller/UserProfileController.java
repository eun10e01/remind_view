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
import remindview.view.UserProfileView;

public class UserProfileController {

    private final UserProfileView view;
    private final UserApi userApi;
    private final RecordApi recordApi;
    private final FollowApi followApi;
    private final Executor networkExecutor;
    private final Executor viewExecutor;
    private final LongSupplier loggedInUserId;
    private final LongConsumer openRecord;
    private final Runnable showProfilePage;
    private final Runnable goBack;

    private long selectedUserId;
    private boolean following;
    private boolean busy;
    private int requestVersion;

    public UserProfileController(
            UserProfileView view,
            UserApi userApi,
            RecordApi recordApi,
            FollowApi followApi,
            Executor networkExecutor,
            Executor viewExecutor,
            LongSupplier loggedInUserId,
            LongConsumer openRecord,
            Runnable showProfilePage,
            Runnable goBack) {

        this.view = view;
        this.userApi = userApi;
        this.recordApi = recordApi;
        this.followApi = followApi;
        this.networkExecutor = networkExecutor;
        this.viewExecutor = viewExecutor;
        this.loggedInUserId = loggedInUserId;
        this.openRecord = openRecord;
        this.showProfilePage = showProfilePage;
        this.goBack = goBack;

        view.setFollowAction(new Runnable() {
            @Override
            public void run() {
                toggleFollow();
            }
        });

        view.setRecordSelectedAction(
                new LongConsumer() {
                    @Override
                    public void accept(long recordId) {
                        UserProfileController.this.openRecord
                                .accept(recordId);
                    }
                });

        view.setBackAction(new Runnable() {
            @Override
            public void run() {
                UserProfileController.this.goBack.run();
            }
        });
    }

    public void open(long userId) {
        if (userId <= 0) {
            view.showError(
                    "조회할 사용자 ID가 올바르지 않습니다.");
            return;
        }

        if (loggedInUserId.getAsLong() <= 0) {
            view.showError(
                    "로그인 정보를 확인할 수 없습니다.");
            return;
        }

        selectedUserId = userId;

        /*
         * 다른 프로필을 조회 중에 새 프로필을 열었을 때
         * 이전 응답이 새 화면을 덮어쓰지 않도록 한다.
         */
        requestVersion++;
        busy = false;

        showProfilePage.run();
        load();
    }

    public void load() {
        if (selectedUserId <= 0 || busy) {
            return;
        }

        final long targetUserId = selectedUserId;
        final long myUserId =
                loggedInUserId.getAsLong();
        final int version = ++requestVersion;

        setBusy(true);

        networkExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final Response userResponse =
                            userApi.getUser(targetUserId);

                    final Response recordsResponse =
                            recordApi.getUserSharedRecords(
                                    targetUserId);

                    final Response followingResponse =
                            followApi.getFollowing(myUserId);

                    viewExecutor.execute(new Runnable() {
                        @Override
                        public void run() {
                            if (version != requestVersion) {
                                return;
                            }

                            setBusy(false);

                            if (!checkResponse(userResponse)
                                    || !checkResponse(
                                            recordsResponse)
                                    || !checkResponse(
                                            followingResponse)) {
                                return;
                            }

                            if (!(userResponse.getData()
                                    instanceof User)
                                    || !(recordsResponse.getData()
                                    instanceof List<?>)
                                    || !(followingResponse.getData()
                                    instanceof List<?>)) {
                                view.showError(
                                        "프로필 응답 형식이 올바르지 않습니다.");
                                return;
                            }

                            List<ContentRecord> records =
                                    new ArrayList<ContentRecord>();

                            for (Object item :
                                    (List<?>) recordsResponse
                                            .getData()) {
                                if (!(item
                                        instanceof ContentRecord)) {
                                    view.showError(
                                            "기록 데이터 형식이 올바르지 않습니다.");
                                    return;
                                }

                                records.add(
                                        (ContentRecord) item);
                            }

                            boolean isFollowing = false;

                            for (Object item :
                                    (List<?>) followingResponse
                                            .getData()) {
                                if (!(item instanceof Follow)) {
                                    view.showError(
                                            "팔로우 데이터 형식이 올바르지 않습니다.");
                                    return;
                                }

                                Follow follow = (Follow) item;

                                if (follow.getFollowingId()
                                        == targetUserId) {
                                    isFollowing = true;
                                }
                            }

                            following = isFollowing;

                            User user =
                                    (User) userResponse
                                            .getData();

                            boolean ownProfile =
                                    targetUserId == myUserId;

                            view.showProfile(
                                    user, ownProfile);
                            view.showFollowState(following);
                            view.showRecords(records);
                        }
                    });

                } catch (IOException e) {
                    showNetworkError(version);
                }
            }
        });
    }

    private void toggleFollow() {
        final long targetUserId = selectedUserId;
        final long myUserId =
                loggedInUserId.getAsLong();

        if (busy || targetUserId <= 0) {
            return;
        }

        if (targetUserId == myUserId) {
            view.showError(
                    "자기 자신은 팔로우할 수 없습니다.");
            return;
        }

        final boolean wasFollowing = following;
        final int version = ++requestVersion;

        setBusy(true);

        networkExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final Response response;

                    if (wasFollowing) {
                        response = followApi.unfollow(
                                myUserId, targetUserId);
                    } else {
                        response = followApi.follow(
                                myUserId, targetUserId);
                    }

                    viewExecutor.execute(new Runnable() {
                        @Override
                        public void run() {
                            if (version != requestVersion) {
                                return;
                            }

                            setBusy(false);

                            if (!checkResponse(response)) {
                                return;
                            }

                            load();
                        }
                    });

                } catch (IOException e) {
                    showNetworkError(version);
                }
            }
        });
    }

    private boolean checkResponse(
            Response response) {
        if (response == null) {
            view.showError("서버 응답이 없습니다.");
            return false;
        }

        if (!response.isSuccess()) {
            view.showError(response.getMessage());
            return false;
        }

        return true;
    }

    private void showNetworkError(
            final int version) {
        viewExecutor.execute(new Runnable() {
            @Override
            public void run() {
                if (version != requestVersion) {
                    return;
                }

                setBusy(false);
                view.showError(
                        "서버와 통신할 수 없습니다.");
            }
        });
    }

    private void setBusy(boolean value) {
        busy = value;
        view.setBusy(value);
    }
}