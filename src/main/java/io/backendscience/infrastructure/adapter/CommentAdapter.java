package io.backendscience.infrastructure.adapter;

import io.backendscience.application.port.CommentPort;
import io.backendscience.domain.model.Comment;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.List;

@Component
public class CommentAdapter implements CommentPort {

    private final RestTemplate restTemplate;

    public CommentAdapter(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public List<Comment> getCommentsByPostId(int postId) {
        Comment[] comments = restTemplate.getForObject("https://jsonplaceholder.typicode.com/posts/" + postId + "/comments", Comment[].class);
        return Arrays.asList(comments);
    }

    @Override
    public Comment getCommentById(int id) {
        return restTemplate.getForObject("https://jsonplaceholder.typicode.com/comments/" + id, Comment.class);
    }
}
