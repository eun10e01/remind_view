package remindview.remindview_client.view;

import java.util.List;
import java.util.function.LongConsumer;

import remindview.remindview_common.domain.Comment;
import remindview.remindview_common.domain.ContentRecord;

public interface RecordDetailView {
    void setEditRecordAction(Runnable action);
    void setDeleteRecordAction(Runnable action);
    void setLikeAction(Runnable action);
    void setScrapAction(Runnable action);
    void setAddCommentAction(Runnable action);
    void setEditCommentAction(LongConsumer action);
    void setDeleteCommentAction(LongConsumer action);

    void showRecord(ContentRecord record, boolean myRecord);
    void showComments(List<Comment> comments, long loggedInUserId);
    void showLikeState(boolean liked, int count);
    void showScrapState(boolean scrapped);

    String getNewCommentContent();
    void clearNewCommentContent();

    String askEditedComment(String currentContent);
    boolean confirmDeleteRecord();
    boolean confirmDeleteComment();

    void setBusy(boolean busy);
    void showMessage(String message);
    void showError(String message);
    
    void setAuthorAction(Runnable action);

    void setBackAction(Runnable action);
}