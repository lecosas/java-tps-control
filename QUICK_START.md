# Quick Start Guide

## 🚀 Get Started in 5 Minutes

### Prerequisites
- Java 17+
- Maven 3.6+

---

## Step 1: Start the Application

```bash
cd /Users/leandro/D/Java/java-tps-control
mvn spring-boot:run
```

**Expected Output:**
```
Started App in 2.5 seconds
```

Server runs on `http://localhost:8080`

---

## Step 2: Test Rate Limiting (Choose One)

### Option A: Sequential Test (Recommended for Understanding)
```bash
mvn test -Dtest=ManualRateLimitDemoTest
```
**Result:** 5 sequential requests, clear logging of rate limit flow (~1.6 seconds)

### Option B: Parallel Virtual Threads Test
```bash
mvn test -Dtest=RateLimitTest
```
**Result:** 10 concurrent virtual thread requests (~2.5 seconds)

### Option C: All Tests
```bash
mvn test
```
**Result:** All 3 tests (AppTest, RateLimitTest, ManualRateLimitDemoTest)

---

## Step 3: Make API Calls (Server Running)

```bash
# Get all posts (may take 30+ seconds due to 3 RPS limit)
curl http://localhost:8080/api/posts | jq '.[0:3]'

# Get specific post (immediate, within 1 second)
curl http://localhost:8080/api/posts/1 | jq

# Get comments for post 1
curl http://localhost:8080/api/comments/post/1 | jq '.[0:2]'

# Get specific comment
curl http://localhost:8080/api/comments/1 | jq
```

---

## 📊 What to Look For in Logs

### In Test Output:

**1. Controller Layer:**
```
Controller received GET request: /api/posts/1
```

**2. Rate Limiter Waiting:**
```
Waiting for rate limit bucket to allow request...
```

**3. Rate Limiter Approved:**
```
Rate limit approved! Sending request to JSONPlaceholder API
```

**4. Response Received:**
```
Successfully received post ID: 1 from JSONPlaceholder API
```

### Key Observation:
The **"Waiting..."** to **"Rate limit approved!"** shows rate limiting in action. If there's a delay, that's the rate limiter throttling.

---

## 📈 Rate Limiting Configuration

**Location:** `src/main/resources/application.yaml`

```yaml
spring:
  threads:
    virtual:
      enabled: true
```

**Current Settings:**
- **RPS Limit:** 3 requests per second
- **Behavior:** Blocking (requests wait)
- **Token Bucket:** 3 tokens refilled every second

---

## 🧵 Virtual Threads

**Enabled by Default!**

Benefits:
- Thousands of concurrent requests possible
- Each request gets its own lightweight virtual thread
- Automatic by Spring Boot 3.2+

See in logs:
```
Virtual Thread making request #1
Virtual Thread making request #2
Virtual Thread completed request #1
```

---

## 📚 Full Documentation

| Document | Purpose |
|----------|---------|
| **README.md** | Main documentation | Everyone |
| **QUICK_START.md** | Get started in 5 min | New users |
| **YAML_LOGBACK_GUIDE.md** | Configuration deep dive | DevOps/Architects |
| **LOGGING_GUIDE.md** | Visual flow diagrams | Developers |
| **IMPLEMENTATION_SUMMARY.md** | Project overview | Project managers |

---

## 🎯 Common Tasks

### See Real-Time Logs
```bash
# Terminal 1: Start server
mvn spring-boot:run

# Terminal 2: Make requests
curl http://localhost:8080/api/posts/1
curl http://localhost:8080/api/posts/2
curl http://localhost:8080/api/posts/3
```

**Watch Terminal 1** for logs showing the rate limiting in action!

### Count Requests Per Second
```bash
# Make 10 requests rapidly and measure time
time (for i in {1..10}; do curl -s http://localhost:8080/api/posts/$i > /dev/null; done)
```

**Expected:** ~3 seconds for 10 requests (10 ÷ 3 RPS)

### Run Tests with Verbose Logging
```bash
mvn test -Dtest=ManualRateLimitDemoTest -X 2>&1 | grep -E "(Attempting|Waiting|Rate limit|Successfully)" | head -20
```

---

## 📈 Architecture Quick View

```
HTTP Request
    ↓
Controller (logs reception)
    ↓
Service (delegates to port)
    ↓
Adapter (with Rate Limiter)
    ├─ 1️⃣ Log: "Attempting to fetch..."
    ├─ 2️⃣ Log: "Waiting for bucket..."
    ├─ 3️⃣ Wait/Approve (rate limiter)
    ├─ 4️⃣ Log: "Rate limit approved!"
    ├─ 5️⃣ Call External API
    ├─ 6️⃣ Log: "Successfully received..."
    ↓
HTTP Response
```

---

## 🐛 Troubleshooting

### Issue: Port 8080 already in use
```bash
# Find process using 8080
lsof -i :8080

# Kill it
kill -9 <PID>
```

### Issue: Tests fail or hang
```bash
# Clean build
mvn clean

# Rebuild
mvn compile

# Run tests
mvn test
```

### Issue: Virtual Threads not showing in logs
Check `application.yaml`:
```yaml
spring:
  threads:
    virtual:
      enabled: true
```

---

## 💡 Key Insights

1. **Rate Limiting Works**: Notice logs show ~3 requests being approved per second
2. **Virtual Threads Scale**: 10 concurrent requests work smoothly
3. **Logging is Visible**: Clear flow from controller → rate limiter → API
4. **Bucket4j Blocks**: When bucket is empty, requests wait (~333ms each)

---

## 📞 Next Steps

After quick start:
1. Read **README.md** for full details
2. Review **LOGGING_GUIDE.md** for architecture flows
3. Explore **src/** for code structure
4. Check **IMPLEMENTATION_SUMMARY.md** for features list

---

**Happy testing!** 🎉

Start with:
```bash
mvn test -Dtest=ManualRateLimitDemoTest
```

And watch the rate limiter in action! 🚀
