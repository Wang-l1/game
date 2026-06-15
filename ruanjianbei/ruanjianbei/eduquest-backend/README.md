#EduQuest Backend

Spring Boot backend for the EduQuest learning game system.

## Requirements
- JDK 17 or 21
- Maven 3.6+
- MySQL 8.0+
- MongoDB 6.0+
- Redis 7.0+

## Setup

1. Configure database connection in `src/main/resources/application.yml`

2. Build the project:
```bash
mvn clean package
```

3. Run the application:
```bash
mvn spring-boot:run
```

Or run the JAR directly:
```bash
java -jar target/eduquest-backend-1.0.0.jar
```

## API Endpoints

### Authentication
- POST /api/auth/register - Register new user
- POST /api/auth/login - Login
- GET /api/auth/user/{id} - Get user info
- PUT /api/auth/user/{id} - Update user

### Worlds
- GET /api/worlds - Get all worlds
- GET /api/worlds/unlocked - Get unlocked worlds
- GET /api/worlds/{id} - Get world by ID

### Tasks
- GET /api/tasks/world/{worldId} - Get tasks by world
- GET /api/tasks/{id} - Get task by ID

### Learning
- GET /api/learning/questions/{taskId} - Get questions
- POST /api/learning/submit - Submit quiz answers

### Skills
- GET /api/skills - Get all skills
- GET /api/skills/branch/{branch} - Get skills by branch
- POST /api/skills/{id}/unlock - Unlock skill

### Inventory
- GET /api/inventory/{userId} - Get user inventory
- POST /api/inventory/{userId} - Add item
- POST /api/inventory/{userId}/{itemId}/equip - Equip item

## Architecture

- Spring Boot 3.2.0
- Spring Data JPA (MySQL)
- Spring Data MongoDB
- Spring Data Redis
- JWT Authentication
- OpenFeign (for FastAPI integration)
