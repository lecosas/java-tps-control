package io.backendscience.application.service;

import io.backendscience.application.port.CommentPort;
import io.backendscience.domain.model.Comment;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CommentService {

    private final CommentPort commentPort;

    public CommentService(CommentPort commentPort) {
        this.commentPort = commentPort;
    }

    public List<Comment> getCommentsByPostId(int postId) {
        return commentPort.getCommentsByPostId(postId);
    }

    public Comment getCommentById(int id) {
        return commentPort.getCommentById(id);
    }
}
