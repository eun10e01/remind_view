package remindview.view;

import java.util.List;
import java.util.function.LongConsumer;

import remindview.domain.ContentRecord;
import remindview.domain.User;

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