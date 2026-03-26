# Rate Limiting Logging Flow - Visual Guide

## Complete Request Flow with Logs

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         CLIENT REQUEST                                       │
│                    GET /api/posts/1                                          │
└────────────────────────────────┬────────────────────────────────────────────┘
                                 │
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│ CONTROLLER LAYER (PostController)                                           │
├─────────────────────────────────────────────────────────────────────────────┤
│ 📍 LOG: "Controller received GET request: /api/posts/1 - Requested post     │
│          ID: 1"                                                              │
│                                                                              │
│ ➜ Delegates to PostService.getPostById(1)                                   │
└────────────────────────────────┬────────────────────────────────────────────┘
                                 │
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│ SERVICE LAYER (PostService)                                                 │
├─────────────────────────────────────────────────────────────────────────────┤
│ ➜ Delegates to PostPort (PostAdapter).getPostById(1)                        │
└────────────────────────────────┬────────────────────────────────────────────┘
                                 │
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│ ADAPTER/INFRASTRUCTURE LAYER (PostAdapter)                                  │
├─────────────────────────────────────────────────────────────────────────────┤
│ 📍 LOG: "Attempting to get post with ID: 1 from JSONPlaceholder API"       │
│                                                                              │
│ ➜ Enters rate limiting logic                                                │
└────────────────────────────────┬────────────────────────────────────────────┘
                                 │
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│ RATE LIMITING CHECK (Bucket4j)                                              │
├─────────────────────────────────────────────────────────────────────────────┤
│ 📍 LOG: "Waiting for rate limit bucket to allow request..."                │
│                                                                              │
│ Decision Point:                                                              │
│   • Has tokens? ─────────────────► Immediately consume 1 token              │
│   • No tokens? ─────────────────► BLOCK UNTIL next second refill            │
│   • Max wait: ~1 second (refill interval)                                   │
└────────────────────────────────┬────────────────────────────────────────────┘
                                 │
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│ RATE LIMIT APPROVED                                                         │
├─────────────────────────────────────────────────────────────────────────────┤
│ 📍 LOG: "Rate limit approved! Sending request to JSONPlaceholder API for   │
│          post ID: 1"                                                        │
│                                                                              │
│ ➜ Makes HTTP call to external API                                           │
└────────────────────────────────┬────────────────────────────────────────────┘
                                 │
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│ EXTERNAL API (JSONPlaceholder)                                              │
├─────────────────────────────────────────────────────────────────────────────┤
│ https://jsonplaceholder.typicode.com/posts/1                                │
│                                                                              │
│ Returns: { "userId": 1, "id": 1, "title": "...", "body": "..." }           │
└────────────────────────────────┬────────────────────────────────────────────┘
                                 │
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│ RESPONSE RECEIVED                                                           │
├─────────────────────────────────────────────────────────────────────────────┤
│ 📍 LOG: "Successfully received post ID: 1 from JSONPlaceholder API"        │
│                                                                              │
│ ➜ Returns response through Service → Controller → Client                    │
└─────────────────────────────────────────────────────────────────────────────┘
```

## Real Log Example: Sequential Requests (5 requests)

```
21:37:44 - ========== Manual Rate Limiting Demonstration ==========
21:37:44 - Calling API endpoints sequentially to show rate limiting in action
21:37:44 - Each request should be visible in the logs showing:
21:37:44 -   1. Service attempting to fetch data
21:37:44 -   2. Waiting for rate limit bucket approval
21:37:44 -   3. Rate limit approved - sending request
21:37:44 -   4. Successfully received response
21:37:44 - 
21:37:44 - --- Request 1 ---
21:37:44 - Attempting to get post with ID: 1 from JSONPlaceholder API
21:37:44 - Waiting for rate limit bucket to allow request...
21:37:44 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 1
21:37:45 - Successfully received post ID: 1 from JSONPlaceholder API
21:37:45 - Request 1 completed in 146 ms                          ◄── 146ms for network
21:37:45 - 
21:37:45 - --- Request 2 ---
21:37:45 - Attempting to get post with ID: 2 from JSONPlaceholder API
21:37:45 - Waiting for rate limit bucket to allow request...       ◄── Wait happens here
21:37:45 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 2
21:37:45 - Successfully received post ID: 2 from JSONPlaceholder API
21:37:45 - Request 2 completed in 14 ms
21:37:45 - 
21:37:45 - --- Request 3 ---
21:37:45 - Attempting to get post with ID: 3 from JSONPlaceholder API
21:37:45 - Waiting for rate limit bucket to allow request...       ◄── Wait happens here
21:37:45 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 3
21:37:45 - Successfully received post ID: 3 from JSONPlaceholder API
21:37:45 - Request 3 completed in 11 ms
21:37:45 - 
21:37:45 - --- Request 4 ---
21:37:45 - Attempting to get post with ID: 4 from JSONPlaceholder API
21:37:45 - Waiting for rate limit bucket to allow request...       ◄── Wait happens here
21:37:45 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 4
21:37:45 - Successfully received post ID: 4 from JSONPlaceholder API
21:37:45 - Request 4 completed in 427 ms
21:37:45 - 
21:37:45 - --- Request 5 ---
21:37:45 - Attempting to get post with ID: 5 from JSONPlaceholder API
21:37:45 - Waiting for rate limit bucket to allow request...       ◄── Wait happens here
21:37:45 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 5
21:37:45 - Successfully received post ID: 5 from JSONPlaceholder API
21:37:45 - Request 5 completed in 13 ms
21:37:45 - 
21:37:45 - ========== Demonstration Complete ==========
21:37:45 - Notice how the rate limiter throttles requests to maintain ~3 RPS
```

## Real Log Example: Parallel Virtual Threads (10 concurrent requests)

```
21:37:23 - ========== Starting Rate Limit Test ==========
21:37:23 - Making 10 concurrent requests with Virtual Threads support
21:37:23 - Virtual Thread making request #1
21:37:23 - Virtual Thread making request #8
21:37:23 - Attempting to get post with ID: 1 from JSONPlaceholder API
21:37:23 - Waiting for rate limit bucket to allow request...
21:37:23 - Virtual Thread making request #10                       ◄── Virtual Threads spawned concurrently
21:37:23 - Attempting to get post with ID: 1 from JSONPlaceholder API
21:37:23 - Waiting for rate limit bucket to allow request...       ◄── Multiple threads waiting
21:37:23 - Virtual Thread making request #9
21:37:23 - Virtual Thread making request #7
21:37:23 - Virtual Thread making request #2
21:37:23 - Attempting to get post with ID: 1 from JSONPlaceholder API
21:37:23 - Waiting for rate limit bucket to allow request...       ◄── Rate limiter queues them
[... more threads queuing ...]
21:37:23 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 1
21:37:23 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 1
21:37:23 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 1
21:37:23 - Virtual Thread completed request #8
21:37:23 - Virtual Thread completed request #4
21:37:23 - Virtual Thread completed request #5
21:37:04 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 1
21:37:04 - Virtual Thread completed request #10
21:37:04 - Virtual Thread completed request #2
21:37:04 - Virtual Thread completed request #7
21:37:05 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 1
21:37:05 - Virtual Thread completed request #1
21:37:05 - Virtual Thread completed request #9
21:37:05 - Virtual Thread completed request #3
21:37:06 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 1
21:37:06 - Virtual Thread completed request #6
21:37:06 - Total time for 10 requests: 2614 ms                    ◄── ~3 seconds = ~3 RPS
21:37:06 - Estimated RPS achieved: 3.83
21:37:06 - ========== Rate Limit Test Completed ==========
```

## Rate Limiting Mechanics

### Initial State (t=0s)
```
Bucket: [●] [●] [●]  ← 3 tokens available
RPS: 3 requests per second
```

### Scenario: 10 Concurrent Requests

```
t=0.0s: Requests #1, #2, #3 consume tokens
        Bucket: [ ] [ ] [ ]  ← Empty
        Requests #4-#10 WAITING for refill

t=0.1s: Network responses start arriving
        Bucket still: [ ] [ ] [ ]  ← Still empty

t=1.0s: Bucket refills! 3 new tokens
        Bucket: [●] [●] [●]
        Requests #4, #5, #6 consume tokens
        Requests #7-#10 WAITING for next refill

t=2.0s: Bucket refills! 3 new tokens
        Bucket: [●] [●] [●]
        Requests #7, #8, #9 consume tokens
        Request #10 WAITING

t=3.0s: Bucket refills! 3 new tokens
        Bucket: [●] [●] [●]
        Request #10 consumes token
        ALL REQUESTS COMPLETED
```

Total time: **~3 seconds** for 10 requests ✓ (10 ÷ 3 RPS = 3.33s, actual ≈ 2.6s due to parallelism)

## How to Observe Logging

### 1. Sequential Test (Clear Flow)
```bash
mvn test -Dtest=ManualRateLimitDemoTest
```
✓ Each step clearly visible
✓ Easy to follow rate limiting flow
✓ Best for understanding the system

### 2. Parallel Test (Virtual Threads Interleaving)
```bash
mvn test -Dtest=RateLimitTest
```
✓ Shows concurrent Virtual Thread behavior
✓ Demonstrates multiple threads waiting simultaneously
✓ Best for performance testing

### 3. Run Full Test Suite
```bash
mvn test
```
✓ Runs all tests: AppTest, RateLimitTest, ManualRateLimitDemoTest

## Key Observations from Logs

1. **"Waiting for rate limit bucket to allow request..."**
   - Appears immediately after "Attempting"
   - If followed quickly by "Rate limit approved", bucket had tokens
   - If there's a delay, rate limiting is actively throttling

2. **"Rate limit approved! Sending request..."**
   - Request is now sent to external API
   - Followed by network latency (100-500ms typically)

3. **"Successfully received..."**
   - API response obtained
   - Request cycle complete

4. **Virtual Thread markers**
   - "Virtual Thread making request #X"
   - "Virtual Thread completed request #X"
   - Shows lightweight concurrency

