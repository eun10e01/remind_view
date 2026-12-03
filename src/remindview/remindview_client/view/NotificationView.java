package remindview.remindview_client.view;

import java.util.List;
import java.util.function.LongConsumer;

import remindview.remindview_common.domain.Notification;

public interface NotificationView {
    void setBackAction(Runnable action);
    void setNotificationSelectedAction(LongConsumer action);
    void showNotifications(List<Notification> notifications);
    void setBusy(boolean busy);
    void showError(String message);
}