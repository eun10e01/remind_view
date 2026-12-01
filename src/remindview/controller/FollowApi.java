package remindview.controller;

import java.io.IOException;
import remindview.protocol.Response;

public interface FollowApi {

    Response getFollowing(long userId) throws IOException;

    Response unfollow(long followerId, long followingId) throws IOException;
    
    Response follow(long followerId, long followingId) throws IOException;
}