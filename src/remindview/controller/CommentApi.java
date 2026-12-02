package remindview.controller;

import java.io.IOException;
import remindview.protocol.Response;

public interface CommentApi {

    Response getComments(long recordId) throws IOException;

    Response addComment(long userId, long recordId, String content)
            throws IOException;

    Response updateComment(long commentId, long userId, String content)
            throws IOException;

    Response deleteComment(long commentId, long userId)
            throws IOException;
}