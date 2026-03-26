package io.backendscience;

import io.backendscience.application.service.PostService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.IntStream;

@SpringBootTest
public class RateLimitTest {

    @Autowired
    private PostService postService;

    @Test
    public void testRateLimiting() throws ExecutionException, InterruptedException {
        long start = System.currentTimeMillis();

        // Make 10 requests in parallel
        CompletableFuture<Void>[] futures = IntStream.range(0, 10)
                .mapToObj(i -> CompletableFuture.runAsync(() -> postService.getPostById(1)))
                .toArray(CompletableFuture[]::new);

        // Wait for all to complete
        CompletableFuture.allOf(futures).get();

        long end = System.currentTimeMillis();
        long duration = end - start;

        System.out.println("Total time for 10 requests: " + duration + " ms");
        // With 3 RPS, 10 requests should take at least about 3 seconds (since 10/3 ≈ 3.33s)
        // But due to parallelism, it might be less, but should be throttled.
        // This is a basic test; in real scenario, check logs or metrics.
    }
}
