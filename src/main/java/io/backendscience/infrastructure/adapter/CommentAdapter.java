package io.backendscience.infrastructure.adapter;

import io.backendscience.application.port.CommentPort;
import io.backendscience.domain.model.Comment;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.List;

@Component
public class CommentAdapter implements CommentPort {

    private final RestTemplate restTemplate;
    private final Bucket rateLimitBucket;

    public CommentAdapter(RestTemplate restTemplate, Bucket rateLimitBucket) {
        this.restTemplate = restTemplate;
        this.rateLimitBucket = rateLimitBucket;
    }

    @Override
    public List<Comment> getCommentsByPostId(int postId) {
        try {
            rateLimitBucket.asBlocking().consume(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Rate limit interrupted", e);
        }
        Comment[] comments = restTemplate.getForObject("https://jsonplaceholder.typicode.com/posts/" + postId + "/comments", Comment[].class);
        return Arrays.asList(comments);
    }

    @Override
    public Comment getCommentById(int id) {
        try {
            rateLimitBucket.asBlocking().consume(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Rate limit interrupted", e);
        }
        return restTemplate.getForObject("https://jsonplaceholder.typicode.com/comments/" + id, Comment.class);
    }
}
