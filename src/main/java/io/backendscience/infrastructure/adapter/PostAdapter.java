package io.backendscience.infrastructure.adapter;

import io.backendscience.application.port.PostPort;
import io.backendscience.domain.model.Post;
import io.github.bucket4j.Bucket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.List;

@Component
public class PostAdapter implements PostPort {

    private static final Logger logger = LoggerFactory.getLogger(PostAdapter.class);
    private final RestTemplate restTemplate;
    private final Bucket rateLimitBucket;

    public PostAdapter(RestTemplate restTemplate, Bucket rateLimitBucket) {
        this.restTemplate = restTemplate;
        this.rateLimitBucket = rateLimitBucket;
    }

    @Override
    public List<Post> getAllPosts() {
        logger.debug("Attempting to get all posts from JSONPlaceholder API");
        logger.debug("Waiting for rate limit bucket to allow request...");
        try {
            rateLimitBucket.asBlocking().consume(1);
            logger.debug("Rate limit approved! Sending request to JSONPlaceholder API");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Rate limit interrupted", e);
        }
        Post[] posts = restTemplate.getForObject("https://jsonplaceholder.typicode.com/posts", Post[].class);
        logger.debug("Successfully received {} posts from JSONPlaceholder API", posts != null ? posts.length : 0);
        return Arrays.asList(posts);
    }

    @Override
    public Post getPostById(int id) {
        logger.debug("Attempting to get post with ID: {} from JSONPlaceholder API", id);
        logger.debug("Waiting for rate limit bucket to allow request...");
        try {
            rateLimitBucket.asBlocking().consume(1);
            logger.debug("Rate limit approved! Sending request to JSONPlaceholder API for post ID: {}", id);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Rate limit interrupted", e);
        }
        Post post = restTemplate.getForObject("https://jsonplaceholder.typicode.com/posts/" + id, Post.class);
        logger.debug("Successfully received post ID: {} from JSONPlaceholder API", id);
        return post;
    }
}
