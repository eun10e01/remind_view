package remindview.remindview_client.api;

import java.io.IOException;

import remindview.remindview_common.protocol.Response;

public interface FollowApi {
    Response getFollowing(long userId) throws IOException;
    Response unfollow(long followerId, long followingId) throws IOException;
    Response follow(long followerId, long followingId) throws IOException;
}