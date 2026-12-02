package remindview.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;

import remindview.domain.Comment;
import remindview.domain.ContentRecord;
import remindview.protocol.Response;
import remindview.view.RecordDetailView;

public class RecordDetailController {

    private final RecordDetailView view;
    private final RecordApi recordApi;
    private final CommentApi commentApi;
    private final ReactionApi reactionApi;
    private final Executor networkExecutor;
    private final Executor viewExecutor;
    private final LongSupplier loggedInUserId;
    private final LongConsumer onEditRecord;
    private final Runnable showDetail;
    private final Runnable onRecordDeleted;

    private long currentRecordId;
    private ContentRecord currentRecord;
    private List<Comment> currentComments = new ArrayList<Comment>();
    private boolean busy;

    public RecordDetailController(
            RecordDetailView view,
            RecordApi recordApi,
            CommentApi commentApi,
            ReactionApi reactionApi,
            Executor networkExecutor,
            Executor viewExecutor,
            LongSupplier loggedInUserId,
            LongConsumer onEditRecord,
            Runnable showDetail,
            Runnable onRecordDeleted) {

        this.view = view;
        this.recordApi = recordApi;
        this.commentApi = commentApi;
        this.reactionApi = reactionApi;
        this.networkExecutor = networkExecutor;
        this.viewExecutor = viewExecutor;
        this.loggedInUserId = loggedInUserId;
        this.onEditRecord = onEditRecord;
        this.showDetail = showDetail;
        this.onRecordDeleted = onRecordDeleted;

        view.setEditRecordAction(new Runnable() {
            @Override
            public void run() {
                editRecord();
            }
        });

        view.setDeleteRecordAction(new Runnable() {
            @Override
            public void run() {
                deleteRecord();
            }
        });

        view.setLikeAction(new Runnable() {
            @Override
            public void run() {
                toggleLike();
            }
        });

        view.setScrapAction(new Runnable() {
            @Override
            public void run() {
                toggleScrap();
            }
        });

        view.setAddCommentAction(new Runnable() {
            @Override
            public void run() {
                addComment();
            }
        });

        view.setEditCommentAction(new LongConsumer() {
            @Override
            public void accept(long commentId) {
                editComment(commentId);
            }
        });

        view.setDeleteCommentAction(new LongConsumer() {
            @Override
            public void accept(long commentId) {
                deleteComment(commentId);
            }
        });
    }

    public void open(long recordId) {
        if (recordId <= 0) {
            view.showError("기록 ID가 올바르지 않습니다.");
            return;
        }

        currentRecordId = recordId;
        currentRecord = null;
        currentComments = new ArrayList<Comment>();

        showDetail.run();
        loadDetail();
    }

    public void loadDetail() {
        if (currentRecordId <= 0 || busy) {
            return;
        }

        final long requestedRecordId = currentRecordId;
        final long userId = loggedInUserId.getAsLong();

        if (userId <= 0) {
            view.showError("로그인 정보를 확인할 수 없습니다.");
            return;
        }

        setBusy(true);

        networkExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final Response recordResponse =
                            recordApi.getRecord(requestedRecordId);
                    final Response commentsResponse =
                            commentApi.getComments(requestedRecordId);
                    final Response likedResponse =
                            reactionApi.isLiked(userId, requestedRecordId);
                    final Response countResponse =
                            reactionApi.getLikeCount(requestedRecordId);
                    final Response scrapResponse =
                            reactionApi.isScrapped(userId, requestedRecordId);

                    viewExecutor.execute(new Runnable() {
                        @Override
                        public void run() {
                            if (requestedRecordId != currentRecordId) {
                                return;
                            }

                            setBusy(false);

                            if (!checkResponse(recordResponse)
                                    || !checkResponse(commentsResponse)
                                    || !checkResponse(likedResponse)
                                    || !checkResponse(countResponse)
                                    || !checkResponse(scrapResponse)) {
                                return;
                            }

                            if (!(recordResponse.getData()
                                    instanceof ContentRecord)
                                    || !(commentsResponse.getData()
                                    instanceof List<?>)
                                    || !(likedResponse.getData()
                                    instanceof Boolean)
                                    || !(countResponse.getData()
                                    instanceof Number)
                                    || !(scrapResponse.getData()
                                    instanceof Boolean)) {
                                view.showError(
                                        "서버의 상세 조회 응답 형식이 올바르지 않습니다.");
                                return;
                            }

                            List<Comment> comments =
                                    new ArrayList<Comment>();

                            for (Object item :
                                    (List<?>) commentsResponse.getData()) {
                                if (!(item instanceof Comment)) {
                                    view.showError(
                                            "서버의 댓글 데이터 형식이 올바르지 않습니다.");
                                    return;
                                }
                                comments.add((Comment) item);
                            }

                            currentRecord =
                                    (ContentRecord) recordResponse.getData();
                            currentComments = comments;

                            boolean myRecord =
                                    currentRecord.getUserId() == userId;

                            view.showRecord(currentRecord, myRecord);
                            view.showComments(currentComments, userId);
                            view.showLikeState(
                                    ((Boolean) likedResponse.getData())
                                            .booleanValue(),
                                    ((Number) countResponse.getData())
                                            .intValue());
                            view.showScrapState(
                                    ((Boolean) scrapResponse.getData())
                                            .booleanValue());
                        }
                    });
                } catch (IOException e) {
                    showNetworkError(requestedRecordId);
                }
            }
        });
    }

    private void editRecord() {
        if (busy || currentRecord == null) {
            return;
        }

        if (currentRecord.getUserId()
                != loggedInUserId.getAsLong()) {
            view.showError("본인이 작성한 기록만 수정할 수 있습니다.");
            return;
        }

        onEditRecord.accept(currentRecordId);
    }

    private void deleteRecord() {
        if (busy || currentRecord == null) {
            return;
        }

        if (currentRecord.getUserId()
                != loggedInUserId.getAsLong()) {
            view.showError("본인이 작성한 기록만 삭제할 수 있습니다.");
            return;
        }

        if (!view.confirmDeleteRecord()) {
            return;
        }

        final long recordId = currentRecordId;
        final long userId = loggedInUserId.getAsLong();

        executeChange(new ServerChange() {
            @Override
            public Response send() throws IOException {
                return recordApi.deleteRecord(recordId, userId);
            }
        }, new Runnable() {
            @Override
            public void run() {
                currentRecordId = 0;
                currentRecord = null;
                onRecordDeleted.run();
            }
        });
    }

    private void toggleLike() {
        if (busy || currentRecord == null) {
            return;
        }
        
        if (currentRecord.getUserId()
                == loggedInUserId.getAsLong()) {
            view.showError(
                    "내 기록에는 좋아요를 누를 수 없습니다.");
            return;
        }

        final long recordId = currentRecordId;
        final long userId = loggedInUserId.getAsLong();

        executeChange(new ServerChange() {
            @Override
            public Response send() throws IOException {
                return reactionApi.toggleLike(userId, recordId);
            }
        }, new Runnable() {
            @Override
            public void run() {
                loadDetail();
            }
        });
    }

    private void toggleScrap() {
        if (busy || currentRecord == null) {
            return;
        }
        
        if (currentRecord.getUserId()
                == loggedInUserId.getAsLong()) {
            view.showError(
                    "내 기록은 스크랩할 수 없습니다.");
            return;
        }

        final long recordId = currentRecordId;
        final long userId = loggedInUserId.getAsLong();

        executeChange(new ServerChange() {
            @Override
            public Response send() throws IOException {
                return reactionApi.toggleScrap(userId, recordId);
            }
        }, new Runnable() {
            @Override
            public void run() {
                loadDetail();
            }
        });
    }

    private void addComment() {
        if (busy || currentRecord == null) {
            return;
        }

        final String content = view.getNewCommentContent().trim();

        if (content.isEmpty()) {
            view.showError("댓글 내용을 입력해 주세요.");
            return;
        }

        final long recordId = currentRecordId;
        final long userId = loggedInUserId.getAsLong();

        executeChange(new ServerChange() {
            @Override
            public Response send() throws IOException {
                return commentApi.addComment(
                        userId, recordId, content);
            }
        }, new Runnable() {
            @Override
            public void run() {
                view.clearNewCommentContent();
                loadDetail();
            }
        });
    }

    private void editComment(final long commentId) {
        if (busy) {
            return;
        }

        Comment selected = findComment(commentId);

        if (selected == null
                || selected.getUserId()
                        != loggedInUserId.getAsLong()) {
            view.showError("본인이 작성한 댓글만 수정할 수 있습니다.");
            return;
        }

        String input =
                view.askEditedComment(selected.getContent());

        if (input == null) {
            return;
        }

        final String content = input.trim();

        if (content.isEmpty()) {
            view.showError("댓글 내용을 입력해 주세요.");
            return;
        }

        final long userId = loggedInUserId.getAsLong();

        executeChange(new ServerChange() {
            @Override
            public Response send() throws IOException {
                return commentApi.updateComment(
                        commentId, userId, content);
            }
        }, new Runnable() {
            @Override
            public void run() {
                loadDetail();
            }
        });
    }

    private void deleteComment(final long commentId) {
        if (busy) {
            return;
        }

        Comment selected = findComment(commentId);

        if (selected == null
                || selected.getUserId()
                        != loggedInUserId.getAsLong()) {
            view.showError("본인이 작성한 댓글만 삭제할 수 있습니다.");
            return;
        }

        if (!view.confirmDeleteComment()) {
            return;
        }

        final long userId = loggedInUserId.getAsLong();

        executeChange(new ServerChange() {
            @Override
            public Response send() throws IOException {
                return commentApi.deleteComment(
                        commentId, userId);
            }
        }, new Runnable() {
            @Override
            public void run() {
                loadDetail();
            }
        });
    }

    private Comment findComment(long commentId) {
        for (Comment comment : currentComments) {
            if (comment.getCommentId() == commentId) {
                return comment;
            }
        }
        return null;
    }

    private interface ServerChange {
        Response send() throws IOException;
    }

    private void executeChange(
            final ServerChange change,
            final Runnable afterSuccess) {

        if (busy) {
            return;
        }

        final long requestedRecordId = currentRecordId;
        setBusy(true);

        networkExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final Response response = change.send();

                    viewExecutor.execute(new Runnable() {
                        @Override
                        public void run() {
                            if (requestedRecordId
                                    != currentRecordId) {
                                return;
                            }

                            setBusy(false);

                            if (!checkResponse(response)) {
                                return;
                            }

                            afterSuccess.run();
                        }
                    });
                } catch (IOException e) {
                    showNetworkError(requestedRecordId);
                }
            }
        });
    }

    private boolean checkResponse(Response response) {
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

    private void showNetworkError(final long requestedRecordId) {
        viewExecutor.execute(new Runnable() {
            @Override
            public void run() {
                if (requestedRecordId != currentRecordId) {
                    return;
                }

                setBusy(false);
                view.showError("서버와 통신할 수 없습니다.");
            }
        });
    }

    private void setBusy(boolean value) {
        busy = value;
        view.setBusy(value);
    }
    
    public void setNavigationActions(
            final LongConsumer openUserProfile,
            final Runnable goMain) {

        view.setAuthorAction(new Runnable() {
            @Override
            public void run() {
                if (busy || currentRecord == null) {
                    return;
                }

                openUserProfile.accept(
                        currentRecord.getUserId());
            }
        });

        view.setBackAction(new Runnable() {
            @Override
            public void run() {
                if (busy) {
                    return;
                }

                currentRecordId = 0;
                currentRecord = null;
                currentComments = new ArrayList<Comment>();

                goMain.run();
            }
        });
    }
}