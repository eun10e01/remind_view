package remindview.controller;

import java.io.IOException;

import remindview.client.NetworkClient;
import remindview.protocol.Command;
import remindview.protocol.Request;
import remindview.protocol.Response;

public class NetworkUserApi implements UserApi {

    private final NetworkClient client;

    public NetworkUserApi(NetworkClient client) {
        this.client = client;
    }

    @Override
    public Response getUser(long userId) throws IOException {
        Request request = new Request(Command.GET_USER);
        request.put("userId", userId);
        return client.send(request);
    }
}