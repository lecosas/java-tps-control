package io.backendscience.controller;

import io.backendscience.application.service.CommentService;
import io.backendscience.domain.model.Comment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private static final Logger logger = LoggerFactory.getLogger(CommentController.class);
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/post/{postId}")
    public List<Comment> getCommentsByPostId(@PathVariable int postId) {
        logger.info("Controller received GET request: /api/comments/post/{} - Requested post ID: {}", postId, postId);
        return commentService.getCommentsByPostId(postId);
    }

    @GetMapping("/{id}")
    public Comment getCommentById(@PathVariable int id) {
        logger.info("Controller received GET request: /api/comments/{} - Requested comment ID: {}", id, id);
        return commentService.getCommentById(id);
    }
}
