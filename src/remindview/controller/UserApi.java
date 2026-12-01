package remindview.controller;

import java.io.IOException;
import remindview.protocol.Response;

public interface UserApi {

    Response getUser(long userId) throws IOException;
}