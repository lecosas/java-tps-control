package io.backendscience.application.port;

import io.backendscience.domain.model.Post;
import java.util.List;

public interface PostPort {
    List<Post> getAllPosts();
    Post getPostById(int id);
}
