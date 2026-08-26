# HealthGraph - Microservices Healthcare Platform

A comprehensive microservices-based healthcare platform that connects a patient's medical records into a unified health timeline, making it easier to manage reports, prescriptions, doctor visits, and health history.

## Architecture

![Architecture](docs/architecture.png)

### Services Overview

| Service | Port | Description |
|---------|------|-------------|
| Config Server | 8888 | Centralized configuration management |
| Discovery Server | 8761 | Service registration and discovery (Eureka) |
| API Gateway | 8080 | Single entry point with JWT auth, rate limiting |
| Auth Service | 8081 | JWT authentication and user management |
| Patient Service | 8082 | Patient profile management (PostgreSQL + Redis) |
| Medical Records Service | 8083 | CRUD for medical records (PostgreSQL + Kafka) |
| Health Timeline Service | 8084 | Graph-based health timeline (Neo4j) |
| AI Service | 8085 | OpenAI-powered health pattern detection |
| Notification Service | 8086 | Push notifications and email (Kafka) |
| OCR Service | 8087 | Medical report text extraction (Tesseract) |

### Infrastructure

| Technology | Purpose |
|------------|---------|
| PostgreSQL | Relational data storage |
| Neo4j | Graph-based relationship mapping |
| Redis | Caching and session management |
| Kafka | Asynchronous event-driven communication |
| Docker Compose | Container orchestration |

## Tech Stack

- **Java 17** with **Spring Boot 3.2**
- **Spring Cloud** (Eureka, Gateway, Config)
- **Spring Data JPA** (PostgreSQL)
- **Spring Data Neo4j** (Graph database)
- **Spring Kafka** (Event streaming)
- **Spring Data Redis** (Caching)
- **JWT Authentication** (jjwt)
- **OpenAI API** (Health insights)
- **Tesseract OCR** (Report extraction)
- **Docker** (Containerization)

## Prerequisites

- Java 17+
- Maven 3.9+
- Docker & Docker Compose
- OpenAI API key (for AI service)

## Quick Start

### 1. Clone and build

```bash
git clone https://github.com/yourusername/HealthGraph.git
cd HealthGraph
mvn clean install -DskipTests
```

### 2. Set environment variables

```bash
export OPENAI_API_KEY=your-openai-api-key
export MAIL_USERNAME=your-email@gmail.com
export MAIL_PASSWORD=your-app-password
```

### 3. Start infrastructure

```bash
docker-compose up -d postgres neo4j redis kafka zookeeper
```

### 4. Start services

```bash
docker-compose up -d
```

Or run services individually:

```bash
# Infrastructure
docker-compose up -d

# Build and run
mvn clean package -DskipTests
java -jar config-server/target/config-server-1.0.0-SNAPSHOT.jar
java -jar discovery-server/target/discovery-server-1.0.0-SNAPSHOT.jar
java -jar api-gateway/target/api-gateway-1.0.0-SNAPSHOT.jar
java -jar auth-service/target/auth-service-1.0.0-SNAPSHOT.jar
java -jar patient-service/target/patient-service-1.0.0-SNAPSHOT.jar
java -jar medical-records-service/target/medical-records-service-1.0.0-SNAPSHOT.jar
java -jar health-timeline-service/target/health-timeline-service-1.0.0-SNAPSHOT.jar
java -jar ai-service/target/ai-service-1.0.0-SNAPSHOT.jar
java -jar notification-service/target/notification-service-1.0.0-SNAPSHOT.jar
java -jar ocr-service/target/ocr-service-1.0.0-SNAPSHOT.jar
```

## API Documentation

### Authentication

#### Register
```http
POST /auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "fullName": "John Doe",
  "role": "ROLE_PATIENT"
}
```

#### Login
```http
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

### Patients

#### Create Patient Profile
```http
POST /api/v1/patients
Authorization: Bearer <token>
X-User-Id: <user-id>
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "dateOfBirth": "1990-01-15",
  "gender": "MALE",
  "bloodGroup": "O+"
}
```

### Medical Records

#### Create Medical Record
```http
POST /api/v1/records
Authorization: Bearer <token>
Content-Type: application/json

{
  "patientId": "1",
  "recordType": "LAB_REPORT",
  "title": "Annual Blood Test",
  "doctorName": "Dr. Smith",
  "hospital": "City Hospital",
  "diagnosis": "Normal",
  "recordDate": "2024-01-15T10:00:00"
}
```

### Health Timeline

#### Get Patient Timeline
```http
GET /api/v1/timeline/{patientId}
Authorization: Bearer <token>
```

### AI Analysis

#### Analyze Health Patterns
```http
POST /api/v1/ai/analyze
Authorization: Bearer <token>
Content-Type: application/json

{
  "patientId": "1",
  "analysisType": "comprehensive",
  "query": "What are the health trends for this patient?"
}
```

#### Chat with AI
```http
POST /api/v1/ai/chat
Authorization: Bearer <token>
Content-Type: application/json

{
  "message": "What do my recent lab results indicate?",
  "patientId": "1"
}
```

### OCR

#### Extract Text from Report
```http
POST /api/v1/ocr/extract
Authorization: Bearer <token>
Content-Type: application/json

{
  "fileBase64": "<base64-encoded-image>",
  "fileName": "blood-test-report.jpg",
  "language": "eng"
}
```

### Notifications

#### Get User Notifications
```http
GET /api/v1/notifications/user/{userId}
Authorization: Bearer <token>
```

## Database Schemas

### PostgreSQL Databases

#### healthgraph_auth
- `users` - User authentication data
- `refresh_tokens` - JWT refresh tokens

#### healthgraph_patient
- `patients` - Patient profile information

#### healthgraph_medical
- `medical_records` - All medical records

#### healthgraph_notification
- `notifications` - User notifications

### Neo4j Graph Schema

```
(Patient)-[:HAS_RECORD]->(MedicalRecord)
(Patient)-[:HAS_TIMELINE_EVENT]->(TimelineEvent)
(Patient)-[:HAS_DIAGNOSIS]->(Diagnosis)
(Patient)-[:TAKES_MEDICATION]->(Medication)
(MedicalRecord)-[:RELATED_TO]->(MedicalRecord)
(MedicalRecord)-[:MENTIONS_MEDICATION]->(Medication)
(MedicalRecord)-[:MENTIONS_DIAGNOSIS]->(Diagnosis)
(Diagnosis)-[:TREATED_BY]->(Medication)
```

## Kafka Topics

| Topic | Producer | Consumer |
|-------|----------|----------|
| `medical-record-created` | Medical Records Service | Timeline, Notification |
| `health-insights` | AI Service | Notification |

## Development

### Running Tests

```bash
mvn test
```

### Building Individual Services

```bash
mvn clean package -pl auth-service -am
```

### Service Discovery

Access Eureka dashboard: http://localhost:8761

### API Gateway Routes

All API requests go through `http://localhost:8080`

## Deployment

### Docker Production Build

```bash
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

### Kubernetes

Kubernetes manifests are available in the `k8s/` directory.

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- Spring Boot Documentation
- Neo4j Developer Guide
- Apache Kafka Documentation
- OpenAI API Documentation
