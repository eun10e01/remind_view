package remindview.controller;

import java.io.IOException;

import remindview.protocol.Response;

public interface NotificationApi {

    Response getNotifications(long userId) throws IOException;

    Response readNotification(long notificationId, long userId) throws IOException;
}