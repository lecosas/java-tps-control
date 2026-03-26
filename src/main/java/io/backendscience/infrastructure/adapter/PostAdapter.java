package io.backendscience.infrastructure.adapter;

import io.backendscience.application.port.PostPort;
import io.backendscience.domain.model.Post;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.List;

@Component
public class PostAdapter implements PostPort {

    private final RestTemplate restTemplate;

    public PostAdapter(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public List<Post> getAllPosts() {
        Post[] posts = restTemplate.getForObject("https://jsonplaceholder.typicode.com/posts", Post[].class);
        return Arrays.asList(posts);
    }

    @Override
    public Post getPostById(int id) {
        return restTemplate.getForObject("https://jsonplaceholder.typicode.com/posts/" + id, Post.class);
    }
}
