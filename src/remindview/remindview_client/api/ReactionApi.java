package remindview.remindview_client.api;

import java.io.IOException;

import remindview.remindview_common.protocol.Response;

public interface ReactionApi {
    Response isLiked(long userId, long recordId) throws IOException;
    Response getLikeCount(long recordId) throws IOException;
    Response toggleLike(long userId, long recordId) throws IOException;
    Response isScrapped(long userId, long recordId) throws IOException;
    Response toggleScrap(long userId, long recordId) throws IOException;
    Response getScrappedRecords(long userId) throws IOException;
}