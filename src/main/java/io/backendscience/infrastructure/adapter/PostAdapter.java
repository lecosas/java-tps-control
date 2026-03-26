package io.backendscience.infrastructure.adapter;

import io.backendscience.application.port.PostPort;
import io.backendscience.domain.model.Post;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.List;

@Component
public class PostAdapter implements PostPort {

    private final RestTemplate restTemplate;
    private final Bucket rateLimitBucket;

    public PostAdapter(RestTemplate restTemplate, Bucket rateLimitBucket) {
        this.restTemplate = restTemplate;
        this.rateLimitBucket = rateLimitBucket;
    }

    @Override
    public List<Post> getAllPosts() {
        try {
            rateLimitBucket.asBlocking().consume(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Rate limit interrupted", e);
        }
        Post[] posts = restTemplate.getForObject("https://jsonplaceholder.typicode.com/posts", Post[].class);
        return Arrays.asList(posts);
    }

    @Override
    public Post getPostById(int id) {
        try {
            rateLimitBucket.asBlocking().consume(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Rate limit interrupted", e);
        }
        return restTemplate.getForObject("https://jsonplaceholder.typicode.com/posts/" + id, Post.class);
    }
}
