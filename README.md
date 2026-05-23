# Fitness Tracker API

A REST API built with Spring Boot for logging and tracking individual workout sessions. Users can create workout sessions containing multiple exercises, filter by session type or date range, and track total calories burned.

## Tech Stack

- Java 17
- Spring Boot 3.2.5
- Spring Data JPA / Hibernate
- H2 In-Memory Database
- Lombok
- Bean Validation (Jakarta)
- Spring Boot Actuator

## Project Structure

```
src/main/java/com/fitness/tracker/
├── controller/       # HTTP request handling and response mapping
├── dto/              # Request/response data transfer objects
├── model/            # JPA entities
├── repository/       # Database access layer
├── service/          # Business logic and DTO mapping
└── FitnessTrackerApplication.java
```

## Data Model

### WorkoutSession
| Field | Type | Description |
|-------|------|-------------|
| id | Long | Auto-generated primary key |
| userId | Long | ID of the user who owns the session |
| sessionType | String | Type of session (e.g. Cardio, Strength) |
| date | LocalDate | Date the workout took place |
| workoutItems | List\<WorkoutItem\> | Exercises performed in the session |
| totalCaloriesBurned | Double | Computed sum of calories across all exercises |

### WorkoutItem
| Field | Type | Description |
|-------|------|-------------|
| id | Long | Auto-generated primary key |
| exerciseType | String | Name of the exercise (e.g. Running, Elliptical) |
| durationMinutes | Double | Duration of the exercise in minutes |
| caloriesBurned | Double | Calories burned during the exercise |

## API Endpoints

| Method | Endpoint | Description | Response |
|--------|----------|-------------|----------|
| POST | `/{userId}/workouts` | Create a new workout session | `201 Created` |
| GET | `/{userId}/workouts` | Get all sessions for a user | `200 OK` |
| GET | `/{userId}/workouts?sessionType={type}` | Filter by session type (case-insensitive) | `200 OK` |
| GET | `/{userId}/workouts?startDate={date}&endDate={date}` | Filter by date range | `200 OK` |
| GET | `/{userId}/workouts/{id}` | Get a specific session by ID | `200 OK` / `404 Not Found` |
| PUT | `/{userId}/workouts/{id}` | Full update of a session and its exercises | `200 OK` / `404 Not Found` |
| PATCH | `/{userId}/workouts/{id}` | Partial update of session or specific exercises | `200 OK` / `404 Not Found` |
| DELETE | `/{userId}/workouts/{id}` | Delete a session and all its exercises | `200 OK` / `404 Not Found` |

## Example Request

```json
POST /505/workouts
{
  "sessionType": "Cardio",
  "date": "2026-01-28",
  "workoutItems": [
    {
      "exerciseType": "Running",
      "durationMinutes": 45,
      "caloriesBurned": 400
    },
    {
      "exerciseType": "Elliptical",
      "durationMinutes": 45,
      "caloriesBurned": 300
    }
  ]
}
```

## Example Response

```json
{
  "id": 1,
  "userId": 505,
  "sessionType": "Cardio",
  "date": "2026-01-28",
  "totalCaloriesBurned": 700.0,
  "workoutItems": [
    {
      "id": 1,
      "exerciseType": "Running",
      "durationMinutes": 45.0,
      "caloriesBurned": 400.0
    },
    {
      "id": 2,
      "exerciseType": "Elliptical",
      "durationMinutes": 45.0,
      "caloriesBurned": 300.0
    }
  ]
}
```

## Running Locally

1. Clone the repository
2. Open the project in VS Code
3. Run `FitnessTrackerApplication.java`
4. API available at `http://localhost:8080`
5. H2 Console available at `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:mem:fitnessdb`
   - Username: `SA`
   - Password: *(leave blank)*
6. Health check available at `http://localhost:8080/actuator/health`

## Validation

Incoming requests are validated before processing. The API returns `400 Bad Request` if:
- `sessionType` is blank or missing
- `date` is null
- `exerciseType` is blank or missing
- `durationMinutes` or `caloriesBurned` are null

## Notable Features

- **Total calories burned** — each session response includes the sum of calories across all exercises
- **User-scoped endpoints** — all routes are scoped to a `userId`, sessions belonging to other users return `404`
- **Date range filtering** — sessions can be filtered by `startDate` and `endDate` query params
- **Partial exercise updates** — PATCH allows updating individual exercise fields by exercise ID without affecting others
- **Cascade delete** — deleting a session automatically deletes all its associated exercises
