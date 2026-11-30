package remindview.controller;

import java.io.IOException;

import remindview.client.NetworkClient;
import remindview.protocol.Command;
import remindview.protocol.Request;
import remindview.protocol.Response;

public class NetworkRecordApi implements RecordApi {

    private final NetworkClient client;

    public NetworkRecordApi(NetworkClient client) {
        this.client = client;
    }

    @Override
    public Response getSharedRecords() throws IOException {
        return client.send(new Request(Command.GET_SHARED_RECORDS));
    }

    @Override
    public Response searchSharedRecords(String keyword) throws IOException {
        Request request = new Request(Command.SEARCH_SHARED_RECORDS).put("keyword", keyword);
        return client.send(request);
    }
}