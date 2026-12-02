package remindview.controller;

import java.io.IOException;

import remindview.client.NetworkClient;
import remindview.protocol.Command;
import remindview.protocol.Request;
import remindview.protocol.Response;

public class NetworkNotificationApi
        implements NotificationApi {

    private final NetworkClient client;

    public NetworkNotificationApi(NetworkClient client) {
        this.client = client;
    }

    @Override
    public Response getNotifications(long userId)
            throws IOException {

        Request request =
                new Request(Command.GET_NOTIFICATIONS);
        request.put("userId", userId);

        return client.send(request);
    }

    @Override
    public Response readNotification(
            long notificationId, long userId)
            throws IOException {

        Request request =
                new Request(Command.READ_NOTIFICATION);
        request.put("notificationId", notificationId);
        request.put("userId", userId);

        return client.send(request);
    }
}