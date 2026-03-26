package io.backendscience;

import io.backendscience.application.service.PostService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class ManualRateLimitDemoTest {

    private static final Logger logger = LoggerFactory.getLogger(ManualRateLimitDemoTest.class);

    @Autowired
    private PostService postService;

    @Test
    public void demonstrateRateLimitingBehavior() {
        logger.info("========== Manual Rate Limiting Demonstration ==========");
        logger.info("Calling API endpoints sequentially to show rate limiting in action");
        logger.info("Each request should be visible in the logs showing:");
        logger.info("  1. Service attempting to fetch data");
        logger.info("  2. Waiting for rate limit bucket approval");
        logger.info("  3. Rate limit approved - sending request");
        logger.info("  4. Successfully received response");
        logger.info("");

        for (int i = 1; i <= 5; i++) {
            logger.info("--- Request {} ---", i);
            long startTime = System.currentTimeMillis();
            postService.getPostById(i);
            long duration = System.currentTimeMillis() - startTime;
            logger.info("Request {} completed in {} ms", i, duration);
            logger.info("");
        }

        logger.info("========== Demonstration Complete ==========");
        logger.info("Notice how the rate limiter throttles requests to maintain ~3 RPS");
    }
}

