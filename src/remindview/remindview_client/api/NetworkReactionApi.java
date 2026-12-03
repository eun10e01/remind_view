package remindview.remindview_client.api;

import java.io.IOException;

import remindview.remindview_client.network.NetworkClient;
import remindview.remindview_common.protocol.Command;
import remindview.remindview_common.protocol.Request;
import remindview.remindview_common.protocol.Response;

public class NetworkReactionApi implements ReactionApi {
    private final NetworkClient client;

    public NetworkReactionApi(NetworkClient client) {
        this.client = client;
    }

    @Override
    public Response isLiked(long userId, long recordId) throws IOException {
        Request request = new Request(Command.IS_LIKED);
        request.put("userId", userId);
        request.put("recordId", recordId);
        
        return client.send(request);
    }

    @Override
    public Response getLikeCount(long recordId) throws IOException {
        Request request = new Request(Command.GET_LIKE_COUNT);
        request.put("recordId", recordId);
        
        return client.send(request);
    }

    @Override
    public Response toggleLike(long userId, long recordId) throws IOException {
        Request request = new Request(Command.TOGGLE_LIKE);
        request.put("userId", userId);
        request.put("recordId", recordId);
        
        return client.send(request);
    }

    @Override
    public Response isScrapped(long userId, long recordId) throws IOException {
        Request request = new Request(Command.IS_SCRAPPED);
        request.put("userId", userId);
        request.put("recordId", recordId);
        
        return client.send(request);
    }

    @Override
    public Response toggleScrap(long userId, long recordId) throws IOException {
        Request request = new Request(Command.TOGGLE_SCRAP);
        request.put("userId", userId);
        request.put("recordId", recordId);
        
        return client.send(request);
    }
    
    @Override
    public Response getScrappedRecords(long userId) throws IOException {
        Request request = new Request(Command.GET_SCRAPPED_RECORDS);
        request.put("userId", userId);
        
        return client.send(request);
    }
}