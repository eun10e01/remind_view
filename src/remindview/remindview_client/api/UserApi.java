package remindview.remindview_client.api;

import java.io.IOException;

import remindview.remindview_common.protocol.Response;

public interface UserApi {
    Response getUser(long userId) throws IOException;
}