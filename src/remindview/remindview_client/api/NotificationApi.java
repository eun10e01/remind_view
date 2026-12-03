package remindview.remindview_client.api;

import java.io.IOException;

import remindview.remindview_common.protocol.Response;

public interface NotificationApi {
    Response getNotifications(long userId) throws IOException;
    Response readNotification(long notificationId, long userId) throws IOException;
}