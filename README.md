# Java TPS Control - Rate Limiting with Logging

A Spring Boot 3.2 application demonstrating **hexagonal architecture** with **RPS (Requests Per Second) rate limiting** and comprehensive logging to the JSONPlaceholder API.

## Features

- **Hexagonal Architecture**: Clean separation of concerns with Domain, Application, and Infrastructure layers
- **Rate Limiting**: Bucket4j-based rate limiter with 3 requests per second (configurable)
- **Virtual Threads**: Spring Boot 3.2 Virtual Threads support for efficient async request handling
- **Comprehensive Logging**: Track request flow through the entire application
- **Test Coverage**: Automated tests demonstrating rate limiting behavior

## Logging Overview

The application provides detailed logging at each stage of the request lifecycle:

### 1. **Controller Layer** - Request Reception
```
2026-03-25 21:37:44 - Controller received GET request: /api/posts/1 - Requested post ID: 1
```
The controller logs when an HTTP request arrives from the client.

### 2. **Service/Adapter Layer** - Attempting API Call
```
2026-03-25 21:37:44 - Attempting to get post with ID: 1 from JSONPlaceholder API
```
The adapter begins processing and informs about the API call intent.

### 3. **Rate Limiting - Waiting for Bucket**
```
2026-03-25 21:37:44 - Waiting for rate limit bucket to allow request...
```
The system waits for the rate limiter bucket to have available tokens. **This is where throttling happens** if requests exceed 3 RPS.

### 4. **Rate Limiting - Approval**
```
2026-03-25 21:37:44 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 1
```
Token acquired from the bucket. The actual API call is now made.

### 5. **Response Received**
```
2026-03-25 21:37:45 - Successfully received post ID: 1 from JSONPlaceholder API
```
The external API response is received and processed.

## Rate Limiting Details

**Configuration**: `src/main/resources/application.yaml`
- **Bucket Capacity**: 3 tokens
- **Refill Rate**: 3 tokens per second
- **Behavior**: Blocking - requests wait if bucket is empty

**Implementation**: `RateLimiterConfig.java`
- Uses Bucket4j with token bucket algorithm
- Integrated into `PostAdapter` and `CommentAdapter`
- Token consumed before each external API call

## Virtual Threads

**Enabled via** `application.yaml`:
```yaml
spring:
  threads:
    virtual:
      enabled: true
```

Benefits:
- Lightweight threads allow thousands of concurrent requests
- Better resource utilization than traditional thread pools
- Seamless integration with Spring Boot 3.2+

## Running the Application

### Start the Server
```bash
mvn spring-boot:run
```

Server runs on `http://localhost:8080`

### Available Endpoints

#### Posts
- `GET /api/posts` - Get all posts (returns ~100 posts)
- `GET /api/posts/{id}` - Get a specific post

#### Comments
- `GET /api/comments/post/{postId}` - Get comments for a post
- `GET /api/comments/{id}` - Get a specific comment

### Test the Rate Limiting

#### 1. Sequential Requests (Clear Logging)
```bash
mvn test -Dtest=ManualRateLimitDemoTest
```
Makes 5 sequential requests. Watch the logs to see each request being throttled by the rate limiter.

**Expected Behavior**:
- Each request goes through: Attempt → Waiting → Approved → Success
- Requests are spread over time due to rate limiting
- Total time ≈ 1.6 seconds for 5 requests (more than 1.6s due to 3 RPS limit + network latency)

#### 2. Parallel Requests with Virtual Threads
```bash
mvn test -Dtest=RateLimitTest
```
Makes 10 concurrent requests using Virtual Threads.

**Expected Behavior**:
- Virtual Threads spawn quickly
- Rate limiter queues requests
- Achieves approximately 3 RPS
- Total time ≈ 3 seconds for 10 requests (10 requests ÷ 3 RPS)

## Logging Configuration

The application uses **Logback** for comprehensive logging configuration.

**Main Configuration Files**:
- `src/main/resources/application.yaml` - Application properties
- `src/main/resources/logback-spring.xml` - Logback configuration

**Features**:
- **Console Appender**: Real-time logs to console with pattern `yyyy-MM-dd HH:mm:ss - message`
- **File Appender**: Rolling file logs in `logs/spring.log` with detailed patterns
- **Async Appenders**: Non-blocking async logging for better performance
- **Spring Profiles**: Different configurations for `dev` and `prod` environments
- **Log Levels**:
  - `io.backendscience`: DEBUG (application package)
  - `org.springframework`: INFO
  - Root: INFO (or DEBUG in dev profile)

**Log Rotation Policy**:
- Maximum file size: 10MB
- History retention: 30 days
- Total size cap: 1GB

## Architecture Layers

```
┌─────────────────────────────────────┐
│      Controller Layer               │
│  (PostController, CommentController)│
│   - Logs: Request reception         │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│      Service Layer                  │
│  (PostService, CommentService)      │
│   - Business logic delegation       │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│      Adapter Layer (Port Impl.)     │
│  (PostAdapter, CommentAdapter)      │
│   - Logs: Attempt, Waiting,         │
│           Approved, Success         │
│   - Rate limiting via Bucket4j      │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│      External API                   │
│  (JSONPlaceholder)                  │
└─────────────────────────────────────┘
```

## Key Classes

- **RateLimiterConfig**: Spring configuration providing the Bucket bean
- **PostAdapter/CommentAdapter**: Infrastructure adapters with rate limiting
- **RateLimitTest**: JUnit test with 10 concurrent virtual thread requests
- **ManualRateLimitDemoTest**: Sequential test for clear logging observation

## Monitoring Rate Limiting

Watch the logs for these patterns:

```
# Immediate approval (bucket has tokens)
Waiting for rate limit bucket to allow request...
Rate limit approved! Sending request...

# Delayed approval (bucket empty, waiting for refill)
Waiting for rate limit bucket to allow request...
[... delay here ...]
Rate limit approved! Sending request...
```

The time between "Waiting..." and "Rate limit approved!" indicates throttling.

## Dependencies

- **Spring Boot 3.2.0**: Web framework with Virtual Threads support
- **Bucket4j 8.7.0**: Rate limiting library
- **JUnit 5**: Testing framework
- **SLF4J with Logback**: Logging framework (included in Spring Boot)

## Example Log Output

```
2026-03-25 21:37:44 - --- Request 1 ---
2026-03-25 21:37:44 - Attempting to get post with ID: 1 from JSONPlaceholder API
2026-03-25 21:37:44 - Waiting for rate limit bucket to allow request...
2026-03-25 21:37:44 - Rate limit approved! Sending request to JSONPlaceholder API for post ID: 1
2026-03-25 21:37:45 - Successfully received post ID: 1 from JSONPlaceholder API
2026-03-25 21:37:45 - Request 1 completed in 146 ms
```

This clearly shows the flow: attempt → waiting → approved → success, with timing information.

## Logback Configuration Details

The `logback-spring.xml` provides advanced logging capabilities:

### Appenders
1. **CONSOLE**: Sends logs to standard output
   - Pattern: `yyyy-MM-dd HH:mm:ss - message`
   
2. **FILE**: Writes logs to `logs/spring.log`
   - Pattern: `yyyy-MM-dd HH:mm:ss [thread] LEVEL logger - message`
   - Rolling policy: Max 10MB per file, 30-day retention

3. **ASYNC_CONSOLE** & **ASYNC_FILE**: Non-blocking async versions
   - Queue size: 512 messages
   - Better performance under high load

### Loggers
```xml
<logger name="io.backendscience" level="DEBUG"/>          <!-- App logs at DEBUG -->
<logger name="org.springframework" level="INFO"/>         <!-- Spring logs at INFO -->
<logger name="org.springframework.boot.actuate" level="WARN"/> <!-- Actuator at WARN -->
```

### Spring Profiles
- **dev**: All logs at DEBUG level (verbose)
- **prod**: Root level at WARN (minimal)

Run with profile:
```bash
mvn spring-boot:run -Dspring.profiles.active=prod
```

### Log Files Location
- Default: `${LOG_PATH:-${LOG_TEMP:-/tmp}/}spring.log`
- Override: Set `LOG_PATH` environment variable
