package io.backendscience.application.service;

import io.backendscience.application.port.PostPort;
import io.backendscience.domain.model.Post;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PostService {

    private final PostPort postPort;

    public PostService(PostPort postPort) {
        this.postPort = postPort;
    }

    public List<Post> getAllPosts() {
        return postPort.getAllPosts();
    }

    public Post getPostById(int id) {
        return postPort.getPostById(id);
    }
}
