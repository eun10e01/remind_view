package remindview.remindview_client.view;

import java.util.List;
import java.util.function.LongConsumer;

import remindview.remindview_common.domain.ContentRecord;
import remindview.remindview_common.domain.User;

public interface UserProfileView {
    void setFollowAction(Runnable action);
    void setBackAction(Runnable action);
    void setRecordSelectedAction(LongConsumer action);
    void showProfile(User user, boolean ownProfile);
    void showFollowState(boolean following);
    void showRecords(List<ContentRecord> records);
    void setBusy(boolean busy);
    void showError(String message);
}