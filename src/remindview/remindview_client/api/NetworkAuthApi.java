package remindview.remindview_client.api;

import java.io.IOException;

import remindview.remindview_client.network.NetworkClient;
import remindview.remindview_common.protocol.Command;
import remindview.remindview_common.protocol.Request;
import remindview.remindview_common.protocol.Response;

public class NetworkAuthApi implements AuthApi {

    private final NetworkClient client;

    public NetworkAuthApi(NetworkClient client) {
        this.client = client;
    }

    @Override
    public Response login(String loginId, String password) throws IOException {
        Request request = new Request(Command.LOGIN).put("loginId", loginId).put("password", password);

        return client.send(request);
    }

    @Override
    public Response register(String loginId, String password, String nickname) throws IOException {
        Request request = new Request(Command.REGISTER).put("loginId", loginId).put("password", password).put("nickname", nickname);

        return client.send(request);
    }
}