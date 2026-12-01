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
    
    @Override
    public Response createRecord(long userId, String youtubeUrl, String title, String content, boolean isShared) throws IOException {
        return client.send(new Request(Command.CREATE_RECORD)
                .put("userId", userId)
                .put("youtubeUrl", youtubeUrl)
                .put("title", title)
                .put("content", content)
                .put("isShared", isShared));
    }

    @Override
    public Response getRecord(long recordId) throws IOException {
        return client.send(new Request(Command.GET_RECORD).put("recordId", recordId));
    }

    @Override
    public Response updateRecord(long recordId, long userId, String youtubeUrl,String title, String content, boolean isShared) throws IOException {
        return client.send(new Request(Command.UPDATE_RECORD)
                .put("recordId", recordId)
                .put("userId", userId)
                .put("youtubeUrl", youtubeUrl)
                .put("title", title)
                .put("content", content)
                .put("isShared", isShared));
    }
    
    @Override
    public Response deleteRecord(long recordId, long userId)
            throws IOException {
        Request request = new Request(Command.DELETE_RECORD);
        request.put("recordId", recordId);
        request.put("userId", userId);
        return client.send(request);
    }
    
    @Override
    public Response getMyRecords(long userId)
            throws IOException {
        Request request = new Request(Command.GET_MY_RECORDS);
        request.put("userId", userId);
        return client.send(request);
    }
    
    @Override
    public Response getUserSharedRecords(long userId)
            throws IOException {
        Request request = new Request(Command.GET_USER_SHARED_RECORDS);
        request.put("userId", userId);
        return client.send(request);
    }
}