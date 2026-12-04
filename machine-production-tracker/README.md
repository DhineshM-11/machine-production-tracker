# Machine Production Tracker

A full-stack web application for monitoring and managing hourly production details of injection molding machines.

## 1. Project Overview

The **Machine Production Tracker** helps manufacturing companies record and monitor hourly production data from multiple machines.

Users can:

- Record hourly production quantities.
- Track rejected quantities.
- View production records by machine and date.
- Update existing production records.
- Delete production records.
- Prevent duplicate entries for the same machine, date, and hour.
- Validate production data before saving.

The application currently supports three fixed machines:

- IMM-01
- IMM-02
- IMM-03

## 2. Technologies Used

| Category | Technologies |
|---|---|
| Frontend | Angular 11, TypeScript, Angular Material, HTML, CSS |
| Backend | Java 17+, Spring Boot 3, Spring Web |
| Database | Amazon DynamoDB, DynamoDB Local |
| AWS Integration | AWS SDK for Java 2.x |
| Build Tool | Maven |
| Testing | JUnit 5, Mockito |
| Development Tools | Visual Studio Code, Postman |

## 3. System Architecture

The application follows a three-tier architecture.

```text
       Angular Frontend
          (Port 4200)
               |
               | HTTP REST API
               |
       Spring Boot Backend
          (Port 8080)
               |
               | AWS SDK for Java 2.x
               |
          DynamoDB Local
          (Port 8000)
```

### Application Workflow

1. The user interacts with the Angular frontend.
2. Angular sends HTTP requests to the Spring Boot REST API.
3. The controller receives the incoming requests.
4. The service layer handles business logic and validation.
5. The repository layer communicates with DynamoDB.
6. The backend returns a JSON response.
7. Angular displays the response to the user.

## 4. Project Structure

```text
machine-production-tracker/
│
├── dynamodb/
│   ├── create-table.ps1
│   ├── create-table.sh
│   ├── docker-compose.yml
│   └── entries-model.json
│
├── machine-tracker-backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── machine/production/tracker/
│   │   │   │       ├── config/
│   │   │   │       ├── controller/
│   │   │   │       ├── service/
│   │   │   │       ├── repository/
│   │   │   │       ├── dto/
│   │   │   │       ├── model/
│   │   │   │       ├── exception/
│   │   │   │       ├── handler/
│   │   │   │       └── MachineTrackerApplication.java
│   │   │   │
│   │   │   └── resources/
│   │   │       └── application.yml
│   │   │
│   │   └── test/
│   │
│   └── pom.xml
│
├── machine-tracker-ui/
│   ├── src/
│   │   ├── app/
│   │   ├── assets/
│   │   └── environments/
│   ├── angular.json
│   ├── package.json
│   └── tsconfig.json
│
└── README.md
```

## 5. Database Design

The application uses Amazon DynamoDB, a NoSQL database.

### Table Information

**Table Name:** `Entries`

### Primary Key

| Attribute | Key Type | Data Type |
|---|---|---|
| machineId | Partition Key | String |
| dateHour | Sort Key | String |

The `dateHour` attribute combines the production date and hour.

Example:

```text
2026-12-03#10
```

This key design allows the application to retrieve production records for a specific machine and date.

It also prevents multiple entries for the same machine, date, and hour.

### Global Secondary Index (GSI)

**Index Name:** `GSI1`

| Attribute | Key Type | Data Type |
|---|---|---|
| entryId | Partition Key | String |
| machineId | Sort Key | String |

**Projection Type:** ALL

The GSI allows the application to retrieve a production entry using its unique `entryId` without scanning the entire table.

### Sample DynamoDB Item

```json
{
  "machineId": "IMM-01",
  "dateHour": "2026-12-03#10",
  "entryId": "11111111-1111-4111-8111-111111111111",
  "shiftDate": "2026-12-03",
  "hour": 10,
  "producedQty": 500,
  "rejectedQty": 12
}
```

**Note:** A separate Machine table is not required because the application currently supports three predefined machine IDs.

## 6. Backend REST APIs

**Base URL:**

```text
http://localhost:8080
```

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/entries` | Create a production entry |
| GET | `/entries?machineId=IMM-01&date=2026-12-03` | Retrieve entries by machine and date |
| PUT | `/entries/{entryId}` | Update a production entry |
| DELETE | `/entries/{entryId}` | Delete a production entry |

### Create Production Entry

**POST** `/entries`

Request body:

```json
{
  "machineId": "IMM-01",
  "shiftDate": "2026-12-03",
  "hour": 10,
  "producedQty": 500,
  "rejectedQty": 12
}
```

### Retrieve Production Entries

**GET** `/entries?machineId=IMM-01&date=2026-12-03`

Retrieves all production entries for the selected machine and date.

### Update Production Entry

**PUT** `/entries/{entryId}`

Request body:

```json
{
  "producedQty": 600,
  "rejectedQty": 15
}
```

The current implementation updates the produced and rejected quantities.

Machine ID, production date, and hour are not directly editable because they determine the DynamoDB primary key.

### Delete Production Entry

**DELETE** `/entries/{entryId}`

Deletes the selected production entry.

## 7. Business Validations

The backend performs the following validations:

1. Only IMM-01, IMM-02, and IMM-03 are accepted.
2. Hour must be between 0 and 23.
3. Produced quantity cannot be negative.
4. Rejected quantity cannot be negative.
5. Rejected quantity cannot exceed produced quantity.
6. Duplicate entries for the same machine, date, and hour are not allowed.
7. Required fields must be provided.

### HTTP Status Codes

| Status Code | Description |
|---|---|
| 200 | Request successful |
| 201 | Entry created |
| 204 | Entry deleted |
| 400 | Invalid request or validation error |
| 404 | Entry not found |
| 409 | Duplicate production entry |

## 8. Prerequisites

Install the following software before running the project:

- Java 17 or later
- Apache Maven
- Node.js and npm
- Angular CLI compatible with Angular 11
- DynamoDB Local
- Visual Studio Code
- Postman (optional, for API testing)

No AWS account is required to run the application locally.

NoSQL Workbench is optional and can be used to inspect the DynamoDB table.

## 9. DynamoDB Local Setup

1. Download DynamoDB Local from the official AWS documentation:

   https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBLocal.html

2. Extract the downloaded ZIP file.

3. Open PowerShell inside the extracted DynamoDB Local folder.

4. Start DynamoDB Local:

```powershell
java '-Djava.library.path=.\DynamoDBLocal_lib' -jar .\DynamoDBLocal.jar -sharedDb
```

DynamoDB Local runs on port `8000`.

Keep this terminal running.

5. Create the `Entries` table with the following configuration:

   - Table name: `Entries`
   - Partition key: `machineId` (String)
   - Sort key: `dateHour` (String)

6. Create the Global Secondary Index:

   - Index name: `GSI1`
   - Partition key: `entryId` (String)
   - Sort key: `machineId` (String)
   - Projection: ALL

You can use NoSQL Workbench or the database setup scripts included in the `dynamodb` folder.

## 10. Backend Configuration

Open:

```text
machine-tracker-backend/src/main/resources/application.yml
```

Configure the local DynamoDB connection:

```yaml
server:
  port: 8080

aws:
  region: us-east-1
  access-key: test
  secret-key: test
  dynamodb:
    endpoint: http://localhost:8000
    table-name: Entries

logging:
  level:
    machine.production.tracker: INFO
```

The access key and secret key are dummy credentials used by DynamoDB Local. They are not real AWS credentials.

### CORS Configuration

The backend includes `CorsConfig.java` to allow requests from the Angular development server.

The currently configured origins are:

- `http://localhost:4200`
- `http://localhost:56055`

If Angular starts on a different port, update the allowed origins in `CorsConfig.java`.

## 11. Run the Backend

Open PowerShell in the project root and navigate to the backend directory:

```powershell
cd machine-tracker-backend
```

Run the Spring Boot application:

```powershell
mvn spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

Keep the backend terminal running.

## 12. Run the Frontend

Open another PowerShell terminal in the project root:

```powershell
cd machine-tracker-ui
```

Install dependencies:

```powershell
npm install
```

Start the Angular application:

```powershell
$env:NODE_OPTIONS="--openssl-legacy-provider"
npx ng serve --open
```

Angular normally runs at:

```text
http://localhost:4200
```

If port 4200 is already occupied, Angular may ask to use another available port. Open the URL displayed in the terminal.

Keep the frontend terminal running.

### Required Services

Before using the application, ensure all three services are running:

| Service | Port |
|---|---|
| DynamoDB Local | 8000 |
| Spring Boot Backend | 8080 |
| Angular Frontend | 4200 or another available port |

## 13. Testing

The backend APIs can be tested using Postman.

### Recommended Test Cases

| Test Case | Expected Result |
|---|---|
| Create a valid production entry | Entry created successfully |
| Retrieve entries by machine and date | Matching entries returned |
| Update an existing entry | Entry updated successfully |
| Delete an existing entry | Entry deleted successfully |
| Create a duplicate entry | 409 Conflict |
| Use an invalid machine ID | 400 Bad Request |
| Rejected quantity exceeds produced quantity | 400 Bad Request |
| Retrieve entries for a machine/date with no records | Empty result |

The backend also includes automated tests using JUnit 5 and Mockito.

Run the backend tests:

```powershell
mvn test
```

## 14. Key Features

- Hourly production tracking.
- Support for multiple predefined machines.
- Date-based production filtering.
- Create, read, update, and delete operations.
- Duplicate entry prevention.
- Backend data validation.
- Centralized exception handling.
- DynamoDB integration using AWS SDK for Java 2.x.
- Angular Material user interface.
- REST API communication between frontend and backend.
- Local development without requiring AWS cloud deployment.

## 15. Future Enhancements

- Allow safe editing of machine, date, and hour using DynamoDB transactions.
- Add production analytics and daily reports.
- Create machine-wise production dashboards.
- Calculate rejection percentages.
- Export production reports to Excel or PDF.
- Implement user authentication and role-based access.
- Deploy the application to AWS.

## 16. Author

**Project:** Machine Production Tracker

**Description:** A full-stack web application for managing and monitoring hourly machine production data using Angular, Spring Boot, and Amazon DynamoDB.