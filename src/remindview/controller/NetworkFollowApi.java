package remindview.controller;

import java.io.IOException;

import remindview.client.NetworkClient;
import remindview.protocol.Command;
import remindview.protocol.Request;
import remindview.protocol.Response;

public class NetworkFollowApi implements FollowApi {

    private final NetworkClient client;

    public NetworkFollowApi(NetworkClient client) {
        this.client = client;
    }

    @Override
    public Response getFollowing(long userId)
            throws IOException {
        Request request = new Request(Command.GET_FOLLOWING);
        request.put("userId", userId);
        return client.send(request);
    }

    @Override
    public Response unfollow(
            long followerId, long followingId)
            throws IOException {
        Request request = new Request(Command.UNFOLLOW);
        request.put("followerId", followerId);
        request.put("followingId", followingId);
        return client.send(request);
    }
    
    @Override
    public Response follow(
            long followerId, long followingId)
            throws IOException {
        Request request = new Request(Command.FOLLOW);
        request.put("followerId", followerId);
        request.put("followingId", followingId);
        return client.send(request);
    }
}