package io.backendscience.application.port;

import io.backendscience.domain.model.Comment;
import java.util.List;

public interface CommentPort {
    List<Comment> getCommentsByPostId(int postId);
    Comment getCommentById(int id);
}
