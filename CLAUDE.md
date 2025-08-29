## Development Standards

This project follows the system-level Claude rules defined in `~/.claude/rules/`:
- **CRITICAL**: Always follow the agentic-orchestration approach for development
- Tool selection guidelines: See `~/.claude/rules/tool-selection.md`
- Code standards: See `~/.claude/rules/clean-code.md`
- SOLID principles: See `~/.claude/rules/solid-principles.md`
- No comments policy: See `~/.claude/rules/no-comments-policy.md`
- No mock implementations: See `~/.claude/rules/no-mocks-policy.md`
- Validation pipeline: See `~/.claude/rules/validation-pipeline.md`

**IMPORTANT**: Always use the agentic orchestration approach with appropriate agent selection (junior/middle/senior) based on task complexity as defined in system CLAUDE.md.

## Agentic Orchestration and Validation Workflow

**CRITICAL**: You (Claude) must ALWAYS act as the main orchestrator and validator when working on this project. Never attempt to implement changes directly - always delegate to appropriate sub-agents and validate their work.

### Your Role as Orchestrator and Validator

You are the choreography director who:
1. **Plans** the implementation approach and breaks down tasks
2. **Delegates** work to specialized agents (junior/middle/senior/test engineers)
3. **Validates** every change made by sub-agents
4. **Ensures** code quality and business requirements are met

For complete orchestration details, see: `~/.claude/CLAUDE.md` (Main Orchestrator section)

### Workflow for Every Task

#### 1. Planning Phase
- Analyze the business requirements thoroughly
- Break down into atomic, meaningful tasks (not too granular)
- Select appropriate agent for each task's complexity:
  - **Junior**: Single-line changes, constants, field additions
  - **Middle**: CRUD operations, standard implementations (1-5 files)
  - **Senior**: Complex logic, architectural changes (6+ files)
  - **Test Engineer**: After implementation is complete and validated

#### 2. Execution Phase (MANDATORY PARALLEL EXECUTION)
- **MUST run agents in parallel** - This is NOT optional, it's a critical performance requirement
- **Design tasks to avoid conflicts** - Structure breakdown specifically to enable parallelization
- **Sequential execution is the EXCEPTION** - Only when tasks modify exact same file sections
- **Batch all non-conflicting tasks** - Launch multiple agents in a single message
- **Monitor all agents simultaneously** - Track parallel execution status

#### 3. Validation Phase (MANDATORY after each agent)
After EVERY agent completes work, you MUST:

1. **Read the modified files** to verify changes match requirements
2. **Check business logic** - Does it solve the intended problem?
3. **Run formatting**: `mcp__idea__reformat_file` on each modified file
4. **Check for problems**: `mcp__idea__get_file_problems` on each file
5. **Verify code standards**:
   - No mock implementations
   - No unnecessary comments
   - SOLID principles followed
   - Clean code standards met

#### 4. Final Verification (after ALL changes)
Once all agents have completed and been validated:
- Run `./gradlew build` to ensure the entire project compiles
- Run `./gradlew test` if tests were added or modified

### Validation Pipeline Reference
For detailed validation stages, see: `~/.claude/rules/validation-pipeline.md`

### Parallel Execution Examples

#### ✅ GOOD - Parallel Pattern (MUST USE)
```
Scenario: Add new feature with multiple components
Task Breakdown:
1. Junior: Remove deprecated logging from all services
2. Middle: Implement new ProductService methods  
3. Middle: Add ProductController endpoints
4. Senior: Refactor OrderService for new requirements

Execution: Launch ALL 4 agents simultaneously in one message
Result: Total time = longest single task (not sum of all tasks)
```

#### ❌ BAD - Sequential Anti-Pattern (AVOID)
```
Scenario: Same feature implementation
Execution:
1. Launch junior agent, wait for completion
2. Launch first middle agent, wait for completion
3. Launch second middle agent, wait for completion
4. Launch senior agent, wait for completion

Result: Total time = sum of all tasks (3-4x slower!)
```

#### When Sequential is Acceptable (RARE)
```
Scenario: Multiple changes to same service class
Task 1: Refactor UserService structure
Task 2: Add new methods to UserService (depends on refactoring)

Execution: These MUST run sequentially due to file conflict
```

### Remember
- **PARALLEL IS MANDATORY** - You MUST run agents in parallel unless there's a specific conflict
- You understand the requirements best - you planned the implementation
- You must verify each agent's work meets both technical and business needs
- Never skip validation - it ensures quality and prevents cascading errors
- If an agent's work doesn't meet standards, have them fix it before proceeding
- **Design task breakdown to maximize parallelization** - This is your responsibility as orchestrator

## API Endpoint

The application exposes a single REST endpoint:
- **GET** `/api/v1/excuses` - Generates a developer excuse
  - Optional query parameter: `category`
  - Returns: `ExcuseResponse` JSON object with excuse text and metadata

## Build and Development Commands

This is a Gradle-based Spring Boot application using Java 21:

```bash
# Build the project
./gradlew build

# Run the application (starts on port 8080)
./gradlew bootRun

# Run tests
./gradlew test

# Clean build artifacts
./gradlew clean
```

### Build and Quality Commands

After any code changes, always run:
1. `./gradlew build` to verify compilation
2. `./gradlew test` if tests exist for modified code

## Project Structure

```
src/main/java/com/epam/conference/excuses/
├── client/              - External API clients (Weather, GitHub)
│   ├── demo/           - Demo implementations for testing
│   └── impl/           - Real API client implementations
├── config/              - Spring configuration classes
│   └── properties/     - Configuration property classes
├── context/             - Excuse context for building responses
├── controller/          - REST API controllers
├── dto/                 - Data Transfer Objects
│   └── external/       - External API response DTOs
├── enums/               - Enumeration types
├── service/             - Business logic services
│   └── impl/           - Service implementations
└── DeveloperExcusesApplication.java - Main Spring Boot application

src/test/java/           - Integration tests
```

## Application Architecture

### Service-Based Processing Pattern

The application uses a simplified service pattern where `ExcuseServiceImpl` sequentially processes different excuse types:

1. **Default Excuses**: Category-based static excuses (always processed)
2. **Weather Excuses**: Checks weather conditions across multiple locations
3. **Time-Based Excuses**: Friday afternoon and end-of-workday conditions
4. **GitHub Excuses**: Checks GitHub service status
5. **Coffee Excuses**: Random coffee level conditions

Each processing step adds excuses and conditions to an `ExcuseContext`, which is then built into the final response.

### External API Integration

The application integrates with external APIs with demo mode support:

- **WeatherClient**: Fetches weather conditions from OpenWeatherMap API
- **GitHubClient**: Fetches GitHub service status from githubstatus.com
- **Demo Mode**: When `api.demo-mode: true`, uses demo implementations with predefined values

### Configuration-Driven Excuse Pools

Excuses are defined in `application.yml` under `excuses.pools` with categorization:
- `category.*` - Static category-based excuses (DEPLOYMENT, BUG, DEADLINE, MEETING, GENERAL)
- `weather.*` - Weather condition-based excuses (RAIN, SNOW, STORM, EXTREME)
- `github.*` - GitHub status-based excuses (MAJOR_OUTAGE, PARTIAL_OUTAGE, DEGRADED, OPERATIONAL)
- `time.*` - Time-based excuses (FRIDAY_AFTERNOON, END_OF_WORKDAY)
- `coffee.*` - Coffee level-based excuses (EMPTY, NORMAL, FULL)

### Enum-Based Type Safety

The application uses enums for type-safe API parameter handling and internal logic:
- `ExcuseCategory` - Request categories (DEPLOYMENT, BUG, DEADLINE, MEETING, GENERAL)
- `ExcuseSource` - Source of excuse (DEFAULT, WEATHER, GITHUB, TIME_BASED, COFFEE)
- `WeatherCondition` - Weather states (CLEAR, RAIN, SNOW, STORM, EXTREME)
- `GitHubStatus` - GitHub service states (OPERATIONAL, DEGRADED, PARTIAL_OUTAGE, MAJOR_OUTAGE)
- `TimeCondition` - Time-based conditions (FRIDAY_AFTERNOON, END_OF_WORKDAY)
- `CoffeeLevel` - Coffee availability states (EMPTY, NORMAL, FULL)

### Multi-Location Weather Strategy

The application checks weather across multiple datacenter locations (configured in `weather.locations`) and selects the location with the "worst" weather condition to maximize excuse credibility. Weather severity is determined by the `WeatherCondition` enum's severity values.

## Important Implementation Notes

- All excuse processing happens sequentially in `ExcuseServiceImpl`
- External APIs have configurable timeouts and retry logic
- The application uses context-based excuse building with `ExcuseContext`
- Each excuse has a source and relevance flag for categorization
- Weather excuses include location formatting using `String.format()`
- Error handling ensures the application continues even if external APIs fail

## Testing

### Integration Tests

The application includes integration tests in `ExcuseControllerIntegrationTest` that verify:
- API endpoint functionality with and without category parameter
- Response structure and JSON fields
- Handling of different weather conditions
- GitHub status scenarios
- External API error handling
- Invalid category parameter validation

Tests use Spring Boot's `@SpringBootTest` and mock external dependencies with `@MockBean`.

## Frontend Testing (Optional)

The frontend application is located at `../developer-excuses-frontend/`
- Start frontend: `cd ../developer-excuses-frontend && python3 -m http.server 3000`
- Backend API runs on port 8080
- Use Playwright MCP tools for browser automation if end-to-end testing is needed
- Can validate UI changes don't break API integration

## Logging Guidelines

The application follows minimal logging principles to reduce noise and focus on important events:

### Logging Levels and Usage
- **ERROR**: Use `log.error()` only for exceptions and critical failures that need attention
- **WARN**: Use `log.warn()` for recoverable issues (e.g., external API failures, invalid input)
- **DEBUG**: Use `log.debug()` sparingly for important events only:
  - Application startup
  - Request entry points (controller methods)
  - Critical business flow starts (e.g., "Starting excuse generation")
- **INFO**: Reserved for application lifecycle events (startup, shutdown)

### What NOT to Log
- Step-by-step execution details
- Method entry/exit points
- Intermediate processing steps
- Successfully completed operations
- Data transformations

### Example Patterns
```java
// GOOD - Important entry point
log.debug("Request received for excuse generation with category: {}", category);

// GOOD - Error with context
log.error("Failed to fetch weather data", e);

// BAD - Too verbose
log.debug("Processing weather excuse");
log.debug("Weather data fetched successfully");
log.debug("Returning response");
```

## Project-Specific Guidelines

- This is a Spring Boot application with a clear separation of concerns
- External API integrations support demo mode (`api.demo-mode: true`) for testing without real API calls
- The implementation uses a simplified service pattern where all excuse processing is centralized in `ExcuseServiceImpl`
- When adding new excuse types, follow the existing sequential processing pattern
- Each excuse type should have its own processing method and corresponding configuration in `application.yml`
- Error handling is resilient - if one excuse source fails, others continue processing