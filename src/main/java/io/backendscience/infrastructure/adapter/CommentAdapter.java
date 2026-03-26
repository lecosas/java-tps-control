package io.backendscience.infrastructure.adapter;

import io.backendscience.application.port.CommentPort;
import io.backendscience.domain.model.Comment;
import io.github.bucket4j.Bucket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.List;

@Component
public class CommentAdapter implements CommentPort {

    private static final Logger logger = LoggerFactory.getLogger(CommentAdapter.class);
    private final RestTemplate restTemplate;
    private final Bucket rateLimitBucket;

    public CommentAdapter(RestTemplate restTemplate, Bucket rateLimitBucket) {
        this.restTemplate = restTemplate;
        this.rateLimitBucket = rateLimitBucket;
    }

    @Override
    public List<Comment> getCommentsByPostId(int postId) {
        logger.debug("Attempting to get comments for post ID: {} from JSONPlaceholder API", postId);
        logger.debug("Waiting for rate limit bucket to allow request...");

        try {
            rateLimitBucket.asBlocking().consume(1);
            logger.debug("Rate limit approved! Sending request to JSONPlaceholder API for comments of post ID: {}", postId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Rate limit interrupted", e);
        }
        Comment[] comments = restTemplate.getForObject("https://jsonplaceholder.typicode.com/posts/" + postId + "/comments", Comment[].class);
        logger.debug("Successfully received {} comments for post ID: {} from JSONPlaceholder API", comments != null ? comments.length : 0, postId);
        return Arrays.asList(comments);
    }

    @Override
    public Comment getCommentById(int id) {
        logger.debug("Attempting to get comment with ID: {} from JSONPlaceholder API", id);
        logger.debug("Waiting for rate limit bucket to allow request...");
        try {
            rateLimitBucket.asBlocking().consume(1);
            logger.debug("Rate limit approved! Sending request to JSONPlaceholder API for comment ID: {}", id);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Rate limit interrupted", e);
        }
        Comment comment = restTemplate.getForObject("https://jsonplaceholder.typicode.com/comments/" + id, Comment.class);
        logger.debug("Successfully received comment ID: {} from JSONPlaceholder API", id);
        return comment;
    }
}
