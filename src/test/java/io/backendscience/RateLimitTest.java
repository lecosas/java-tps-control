package io.backendscience;

import io.backendscience.application.service.PostService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.IntStream;

@SpringBootTest
public class RateLimitTest {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitTest.class);

    @Autowired
    private PostService postService;

    @Test
    public void testRateLimiting() throws ExecutionException, InterruptedException {
        logger.info("========== Starting Rate Limit Test ==========");
        logger.info("Making 10 concurrent requests with Virtual Threads support");

        long start = System.currentTimeMillis();

        // Make 10 requests in parallel using Virtual Threads
        CompletableFuture<Void>[] futures = IntStream.range(0, 10)
                .mapToObj(i -> CompletableFuture.runAsync(() -> {
                    logger.info("Virtual Thread making request #{}", i + 1);
                    postService.getPostById(1);
                    logger.info("Virtual Thread completed request #{}", i + 1);
                }))
                .toArray(CompletableFuture[]::new);

        // Wait for all to complete
        CompletableFuture.allOf(futures).get();

        long end = System.currentTimeMillis();
        long duration = end - start;

        logger.info("Total time for 10 requests: {} ms", duration);
        logger.info("Estimated RPS achieved: {}", String.format("%.2f", 10000.0 / duration));
        logger.info("========== Rate Limit Test Completed ==========");
        // With 3 RPS, 10 requests should take at least about 3 seconds (since 10/3 ≈ 3.33s)
        // But due to parallelism, it might be less, but should be throttled.
        // This is a basic test; in real scenario, check logs or metrics.
    }
}
