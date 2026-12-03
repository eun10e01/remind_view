package remindview.remindview_client.api;

import java.io.IOException;

import remindview.remindview_client.network.NetworkClient;
import remindview.remindview_common.protocol.Command;
import remindview.remindview_common.protocol.Request;
import remindview.remindview_common.protocol.Response;

public class NetworkCommentApi implements CommentApi {
    private final NetworkClient client;

    public NetworkCommentApi(NetworkClient client) {
        this.client = client;
    }

    @Override
    public Response getComments(long recordId) throws IOException {
        Request request = new Request(Command.GET_COMMENTS);
        request.put("recordId", recordId);
        
        return client.send(request);
    }

    @Override
    public Response addComment(long userId, long recordId, String content) throws IOException {
        Request request = new Request(Command.ADD_COMMENT);
        request.put("userId", userId);
        request.put("recordId", recordId);
        request.put("content", content);
        
        return client.send(request);
    }

    @Override
    public Response updateComment(long commentId, long userId, String content) throws IOException {
        Request request = new Request(Command.UPDATE_COMMENT);
        request.put("commentId", commentId);
        request.put("userId", userId);
        request.put("content", content);
        
        return client.send(request);
    }

    @Override
    public Response deleteComment(long commentId, long userId) throws IOException {
        Request request = new Request(Command.DELETE_COMMENT);
        request.put("commentId", commentId);
        request.put("userId", userId);
        
        return client.send(request);
    }
}