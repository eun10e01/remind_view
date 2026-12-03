package remindview.remindview_client.api;

import java.io.IOException;

import remindview.remindview_client.network.NetworkClient;
import remindview.remindview_common.protocol.Command;
import remindview.remindview_common.protocol.Request;
import remindview.remindview_common.protocol.Response;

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