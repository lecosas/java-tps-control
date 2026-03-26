# YAML and Logback Configuration Guide

## Overview

The application has been migrated from `application.properties` to `application.yaml` with a comprehensive `logback-spring.xml` configuration for enhanced logging capabilities.

---

## Application Configuration (application.yaml)

**Location**: `src/main/resources/application.yaml`

```yaml
spring:
  application:
    name: java-tps-control
  threads:
    virtual:
      enabled: true

server:
  port: 8080

logging:
  config: classpath:logback-spring.xml
```

### Configuration Breakdown

| Property | Value | Purpose |
|----------|-------|---------|
| `spring.application.name` | `java-tps-control` | Application name for identification |
| `spring.threads.virtual.enabled` | `true` | Enable Spring Boot 3.2+ Virtual Threads |
| `server.port` | `8080` | REST API port |
| `logging.config` | `classpath:logback-spring.xml` | Reference to Logback config |

### YAML Advantages over Properties

- ✅ Hierarchical structure for better organization
- ✅ Easier to read and maintain
- ✅ Better support for complex configurations
- ✅ Native support for lists and maps
- ✅ Industry standard format

---

## Logback Configuration (logback-spring.xml)

**Location**: `src/main/resources/logback-spring.xml`

### Overview

Logback is the default SLF4J implementation in Spring Boot, providing:
- Console logging
- File logging with rotation
- Async appenders for performance
- Spring profile-specific configurations

### Appenders

#### 1. CONSOLE Appender
```xml
<appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
    <encoder>
        <pattern>${LOG_PATTERN}</pattern>
        <charset>UTF-8</charset>
    </encoder>
</appender>
```
- **Purpose**: Real-time logs to stdout
- **Pattern**: `yyyy-MM-dd HH:mm:ss - message`
- **Use Case**: Development and debugging

#### 2. FILE Appender
```xml
<appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
    <file>${LOG_FILE}</file>
    <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
        <fileNamePattern>${LOG_FILE}.%d{yyyy-MM-dd}.%i.gz</fileNamePattern>
        <maxFileSize>10MB</maxFileSize>
        <maxHistory>30</maxHistory>
        <totalSizeCap>1GB</totalSizeCap>
    </rollingPolicy>
</appender>
```
- **Purpose**: Persistent logging to disk
- **Location**: `logs/spring.log` (default)
- **Rotation**: Daily + size-based (10MB max)
- **Retention**: 30 days history, 1GB total
- **Compression**: Gzipped archive format

#### 3. ASYNC_CONSOLE & ASYNC_FILE Appenders
```xml
<appender name="ASYNC_CONSOLE" class="ch.qos.logback.classic.AsyncAppender">
    <queueSize>512</queueSize>
    <discardingThreshold>0</discardingThreshold>
    <appender-ref ref="CONSOLE"/>
</appender>
```
- **Purpose**: Non-blocking async logging
- **Benefit**: Better performance under high throughput
- **Queue**: 512 messages buffer
- **Discarding**: Never discard messages

### Logger Configuration

```xml
<logger name="io.backendscience" level="DEBUG"/>
<logger name="org.springframework" level="INFO"/>
<logger name="org.springframework.boot.actuate" level="WARN"/>
```

**Log Levels Hierarchy** (from most to least verbose):
- TRACE: Very detailed, including bytecode
- DEBUG: Development information (our app)
- INFO: General informational messages (Spring)
- WARN: Warning messages
- ERROR: Error messages
- FATAL: Critical errors

### Root Logger

```xml
<root level="INFO">
    <appender-ref ref="ASYNC_CONSOLE"/>
    <appender-ref ref="ASYNC_FILE"/>
</root>
```

Default level: INFO (outputs INFO and above)

---

## Spring Profiles

### Development Profile

```xml
<springProfile name="dev">
    <logger name="io.backendscience" level="DEBUG"/>
    <root level="DEBUG">
        <appender-ref ref="ASYNC_CONSOLE"/>
        <appender-ref ref="ASYNC_FILE"/>
    </root>
</springProfile>
```

**Behavior**:
- All logs at DEBUG level
- Verbose output for troubleshooting

**Usage**:
```bash
mvn spring-boot:run -Dspring.profiles.active=dev
```

### Production Profile

```xml
<springProfile name="prod">
    <logger name="io.backendscience" level="INFO"/>
    <root level="WARN">
        <appender-ref ref="ASYNC_CONSOLE"/>
        <appender-ref ref="ASYNC_FILE"/>
    </root>
</springProfile>
```

**Behavior**:
- Application logs at INFO level
- Root logger at WARN level
- Minimal console output
- Only important messages

**Usage**:
```bash
mvn spring-boot:run -Dspring.profiles.active=prod
```

---

## Log File Management

### Default Location

```
${LOG_PATH:-${LOG_TEMP:-${java.io.tmpdir:-/tmp}/}spring.log}
```

Resolution order:
1. `${LOG_PATH}` environment variable (if set)
2. `${LOG_TEMP}` environment variable
3. System temp directory (`/tmp` on Linux/Mac)
4. Default: `spring.log` in temp directory

### Override Location

```bash
# Option 1: Environment variable
export LOG_PATH=/var/log/java-tps-control/
mvn spring-boot:run

# Option 2: System property
mvn spring-boot:run -DLOG_PATH=/var/log/java-tps-control/
```

### Log File Rotation Examples

```
spring.log                    ← Current day's logs
spring.log.2026-03-25.1.gz   ← Rolled file (size exceeded)
spring.log.2026-03-24.1.gz   ← Previous day
spring.log.2026-03-23.1.gz   ← Older files (up to 30 days)
...
```

---

## Log Patterns Explained

### Console Pattern
```
%d{yyyy-MM-dd HH:mm:ss} - %msg%n
```
- `%d{yyyy-MM-dd HH:mm:ss}` - Timestamp
- `-` - Separator
- `%msg` - Log message
- `%n` - Newline

**Output Example**:
```
2026-03-25 21:42:47 - Attempting to get post with ID: 1 from JSONPlaceholder API
```

### File Pattern
```
%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
```
- `%d{yyyy-MM-dd HH:mm:ss}` - Timestamp
- `[%thread]` - Thread name
- `%-5level` - Log level (left-aligned, 5 chars)
- `%logger{36}` - Logger name (max 36 chars)
- `%msg` - Log message
- `%n` - Newline

**Output Example**:
```
2026-03-25 21:42:47 [main] DEBUG i.b.i.a.PostAdapter - Attempting to get post with ID: 1 from JSONPlaceholder API
```

---

## Common Configuration Scenarios

### Scenario 1: More Verbose Logging

Edit `logback-spring.xml`:
```xml
<root level="DEBUG">
    <appender-ref ref="ASYNC_CONSOLE"/>
    <appender-ref ref="ASYNC_FILE"/>
</root>
```

### Scenario 2: Disable File Logging

Edit `logback-spring.xml`:
```xml
<root level="INFO">
    <appender-ref ref="ASYNC_CONSOLE"/>
    <!-- Remove appender-ref ref="ASYNC_FILE"/ -->
</root>
```

### Scenario 3: Log Specific Package

Add to `logback-spring.xml`:
```xml
<logger name="org.springframework.web" level="TRACE"/>
```

### Scenario 4: Different Colors for Console

Add to CONSOLE appender:
```xml
<withJansi>true</withJansi>
```
Then use colored patterns (requires jansi dependency).

---

## Performance Considerations

### Async Appenders Benefits
- Non-blocking writes
- Better throughput (up to 10x)
- Suitable for high-volume logging
- Prevents "log lock" contention

### When to Use
- ✅ Production environments
- ✅ High-traffic applications
- ✅ Performance-critical sections
- ❌ Real-time debugging (use sync)

### Disable Async

Edit `logback-spring.xml`:
```xml
<root level="INFO">
    <appender-ref ref="CONSOLE"/>      <!-- Direct ref -->
    <appender-ref ref="FILE"/>         <!-- Direct ref -->
</root>
```

---

## Troubleshooting

### Issue: Logs not appearing

**Cause**: Logback config not found

**Solution**:
```bash
# Verify config exists
ls -la src/main/resources/logback-spring.xml

# Check Spring is using it
mvn spring-boot:run -Dlogging.config=classpath:logback-spring.xml
```

### Issue: Log files too large

**Solution**: Adjust rolling policy in `logback-spring.xml`:
```xml
<maxFileSize>5MB</maxFileSize>        <!-- Reduce from 10MB -->
<maxHistory>7</maxHistory>             <!-- Reduce from 30 days -->
<totalSizeCap>500MB</totalSizeCap>    <!-- Reduce from 1GB -->
```

### Issue: Too much output

**Solution**: Change root level:
```xml
<root level="WARN">    <!-- Change from INFO -->
```

### Issue: Can't find logs in file

**Check location**:
```bash
# Default temp directory
ls -la /tmp/spring.log*

# Or set explicit path
export LOG_PATH=./logs
mvn spring-boot:run
ls -la ./logs/
```

---

## Migration from Properties to YAML

### Before (application.properties)
```properties
spring.application.name=java-tps-control
spring.threads.virtual.enabled=true
server.port=8080
logging.level.root=INFO
logging.level.io.backendscience=DEBUG
```

### After (application.yaml)
```yaml
spring:
  application:
    name: java-tps-control
  threads:
    virtual:
      enabled: true

server:
  port: 8080

logging:
  config: classpath:logback-spring.xml
```

### Key Changes
1. Hierarchical structure instead of dots
2. Dedicated logback config file instead of inline
3. Better readability and maintainability
4. More scalable for complex configurations

---

## Best Practices

✅ **DO**:
- Use ASYNC appenders in production
- Set appropriate log levels per environment
- Use Spring profiles for environment configs
- Archive old log files regularly
- Monitor log disk usage

❌ **DON'T**:
- Log sensitive information (passwords, tokens)
- Use synchronous appenders in production
- Set root level to TRACE (performance impact)
- Keep old logs forever (use retention policy)
- Log at DEBUG level in production

---

## References

- [Logback Documentation](http://logback.qos.ch/documentation.html)
- [Spring Boot Logging](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.logging)
- [SLF4J Manual](http://www.slf4j.org/manual.html)

