package remindview.remindview_client.view;

import java.util.List;
import java.util.function.LongConsumer;

import remindview.remindview_common.domain.ContentRecord;
import remindview.remindview_common.domain.User;

public interface MyPageView {
    void setBackAction(Runnable action);
    void setRecordSelectedAction(LongConsumer action);
    void setUserSelectedAction(LongConsumer action);
    void setUnscrapAction(LongConsumer action);
    void setUnfollowAction(LongConsumer action);

    void showNickname(String nickname);
    void showMyRecords(List<ContentRecord> records);
    void showScraps(List<ContentRecord> records);
    void showFollowing(List<User> users);

    void setBusy(boolean busy);
    void showMessage(String message);
    void showError(String message);
}