package io.backendscience.controller;

import io.backendscience.application.service.PostService;
import io.backendscience.domain.model.Post;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private static final Logger logger = LoggerFactory.getLogger(PostController.class);
    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public List<Post> getAllPosts() {
        logger.info("Controller received GET request: /api/posts");
        return postService.getAllPosts();
    }

    @GetMapping("/{id}")
    public Post getPostById(@PathVariable int id) {
        logger.info("Controller received GET request: /api/posts/{} - Requested post ID: {}", id, id);
        return postService.getPostById(id);
    }
}
