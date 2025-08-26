# Developer Excuse Generator API

A Spring Boot REST API that generates developer excuses based on real-world conditions like weather, GitHub status, and time-based factors.

## Features

- **REST API Endpoint**: `GET /api/v1/excuses?category={category}`
- **External API Integrations**: 
  - OpenWeatherMap for weather conditions
  - GitHub Status API for service availability
- **Smart Excuse Selection**: Prioritizes excuses based on actual conditions
- **Confidence Scoring**: Dynamic confidence calculation based on multiple factors
- **Demo Mode**: Toggle between real API calls and predefined responses

## Quick Start

### Prerequisites
- Java 21+
- Gradle 8.x

### Running the Application

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun
```

The API will be available at `http://localhost:8080`

## API Usage

### Get an Excuse

```bash
# Get a random excuse
curl http://localhost:8080/api/v1/excuses

# Get an excuse for a specific category
curl http://localhost:8080/api/v1/excuses?category=deployment
```

### Categories

- `deployment` - Deployment-related excuses
- `bug` - Bug explanation excuses
- `deadline` - Deadline-related excuses
- `meeting` - Meeting-related excuses
- `general` - General purpose excuses

### Response Format

```json
{
  "excuse": "It works on my machine",
  "category": "bug",
  "confidence_score": 0.85,
  "conditions": {
    "weather": "rain",
    "github_status": "degraded",
    "day_type": "weekday",
    "is_end_of_sprint": false,
    "temperature_celsius": 15.5,
    "team_size": 7,
    "coffee_level": "low"
  },
  "timestamp": "2024-01-15T14:30:00"
}
```

## Configuration

Edit `src/main/resources/application.yml`:

```yaml
api:
  demo-mode: true  # Set to false to use real APIs
  weather:
    api-key: YOUR_OPENWEATHERMAP_API_KEY
  github:
    base-url: https://www.githubstatus.com/api/v2
```

### Demo Mode

When `demo-mode: true`, the API uses predefined values:
- Weather: RAIN
- GitHub Status: DEGRADED

This is useful for testing without requiring API keys.

## Project Structure

```
src/main/java/com/epam/conference/excuses/
├── controller/     # REST controllers
├── service/        # Business logic
├── client/         # External API clients
├── dto/           # Data transfer objects
├── model/         # Domain models and enums
├── config/        # Configuration classes
└── exception/     # Exception handling
```

## Technologies Used

- Spring Boot 3.3.2
- Spring WebFlux (Reactive)
- Java 21
- Gradle
- Lombok
- Jackson for JSON processing