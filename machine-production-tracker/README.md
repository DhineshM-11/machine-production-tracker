# Machine Production Tracker

A full-stack web application for monitoring and managing hourly production details of injection molding machines using Angular, Spring Boot, and Amazon DynamoDB.

## 1. Project Overview

The Machine Production Tracker helps manufacturing companies record, monitor, and manage hourly production data from multiple injection molding machines.

### Main Features

- Record hourly production quantities.
- Track rejected production quantities.
- View production records by machine and date.
- Update existing production records.
- Delete production records.
- Prevent duplicate entries for the same machine, date, and hour.
- Validate production data before saving.
- Support three predefined machines:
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
| API Testing | Postman |
| Development Tools | Visual Studio Code |

## 3. System Architecture

The application follows a three-tier architecture.

```text
       Angular Frontend
          Port 4200
              |
              | HTTP REST API
              |
       Spring Boot Backend
          Port 8080
              |
              | AWS SDK for Java 2.x
              |
         DynamoDB Local
          Port 8000
```

### Application Workflow

1. The user interacts with the Angular application.
2. Angular sends an HTTP request to the Spring Boot REST API.
3. The controller receives the request.
4. The service layer performs business logic and validation.
5. The repository layer communicates with DynamoDB using AWS SDK for Java 2.x.
6. DynamoDB stores or retrieves the requested production records.
7. The backend returns a JSON response to Angular.
8. Angular displays the result to the user.

**Architecture clarification:** The current implementation uses a Spring Boot backend instead of AWS Lambda. DynamoDB Local is used for local development and testing. AWS Lambda integration is not currently implemented.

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

The table stores hourly production records for different machines.

### Primary Key Design

| Attribute | Key Type | Data Type |
|---|---|---|
| machineId | Partition Key | String |
| dateHour | Sort Key | String |

**Partition Key: machineId**

The machine ID identifies the machine whose production records are stored.

For example:
- IMM-01
- IMM-02
- IMM-03

Using machineId as the partition key groups production records belonging to the same machine.

**Sort Key: dateHour**

The dateHour attribute combines the production date and hour.

Example:

```text
2026-12-03#10
```

This represents production data for 10 AM on December 3, 2026.

The combination of machineId and dateHour uniquely identifies a production entry.

**Why this key design?**

- It allows efficient retrieval of records for a particular machine.
- It supports date-based filtering.
- It prevents duplicate records for the same machine, date, and hour when conditional writes are used.
- It avoids requiring a table scan for normal machine-and-date queries.

### Global Secondary Index (GSI)

**Index Name:** `GSI1`

| Attribute | Key Type | Data Type |
|---|---|---|
| entryId | Partition Key | String |
| machineId | Sort Key | String |

**Projection Type:** ALL

**Why do we need this index?**

The primary key requires both machineId and dateHour to identify a record.

However, the application also needs to retrieve a record using its unique entryId, particularly for update and delete operations.

The GSI allows the application to query using entryId without scanning the entire table.

The machineId sort key also allows the index to support queries involving a machine when the entryId is known.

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
| GET | `/entries?machineId=IMM-01&date=2026-12-03` | Retrieve entries |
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

## 8. Software Requirements

Install the following software before running the application:

| Software | Purpose |
|---|---|
| Java 17 or later | Runs the Spring Boot backend |
| Apache Maven | Builds and runs the backend |
| Node.js and npm | Runs the Angular frontend |
| Angular CLI compatible with Angular 11 | Angular development |
| DynamoDB Local | Local database |
| Visual Studio Code | Development environment |
| Postman | Optional API testing |

No AWS account is required to run the application locally.

NoSQL Workbench is optional and can be used to inspect DynamoDB tables and records.

## 9. How to Run the Project on Your Laptop

Follow these steps in order.

### Step 1: Download the Project

Download or clone the project from GitHub.

```powershell
git clone YOUR_GITHUB_REPOSITORY_URL
```

Navigate to the project directory:

```powershell
cd machine-production-tracker
```

### Step 2: Start DynamoDB Local

Download DynamoDB Local from the official AWS documentation:

https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/DynamoDBLocal.html

Extract the downloaded ZIP file.

Open PowerShell inside the extracted DynamoDB Local directory.

Run:

```powershell
java '-Djava.library.path=.\DynamoDBLocal_lib' -jar .\DynamoDBLocal.jar -sharedDb
```

DynamoDB Local runs on port `8000`.

Keep this terminal running.

### Step 3: Create the DynamoDB Table

Open another PowerShell terminal in the project root.

Navigate to the database folder:

```powershell
cd dynamodb
```

Use the provided database setup scripts to create the Entries table and GSI.

Alternatively, create the table using NoSQL Workbench with the following configuration:

**Table: Entries**

- Partition Key: `machineId` (String)
- Sort Key: `dateHour` (String)

**GSI: GSI1**

- Partition Key: `entryId` (String)
- Sort Key: `machineId` (String)
- Projection: ALL

Ensure the table and index are active before starting the backend.

### Step 4: Configure the Backend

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

### Step 5: Run the Backend

Open a new PowerShell terminal in the project root.

Navigate to the backend:

```powershell
cd machine-tracker-backend
```

Run the Spring Boot application:

```powershell
mvn spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

Keep this terminal running.

### Step 6: Run the Frontend

Open another PowerShell terminal in the project root.

Navigate to the Angular frontend:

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

The frontend normally runs at:

```text
http://localhost:4200
```

If port 4200 is already occupied, Angular may ask to use another available port. Open the URL displayed in the terminal.

### Step 7: Verify the Application

Before using the application, make sure all three services are running.

| Service | Port |
|---|---|
| DynamoDB Local | 8000 |
| Spring Boot Backend | 8080 |
| Angular Frontend | 4200 or another available port |

Open the Angular application in your browser and test the production entry operations.

## 10. How the Application Works

The application uses a layered backend architecture.

### Frontend

The Angular application provides the user interface.

Users can select a machine, choose a date, enter production quantities, and perform CRUD operations.

Angular communicates with the backend using HTTP requests through its service classes.

### Controller Layer

The controller receives HTTP requests from Angular.

It maps the API endpoints to the appropriate backend methods.

### Service Layer

The service layer contains the main business logic.

It validates production data, checks machine IDs, prevents duplicate entries, and processes the requested operations.

### Repository Layer

The repository layer communicates with DynamoDB using AWS SDK for Java 2.x.

It performs database operations such as saving, querying, updating, and deleting production records.

### DynamoDB

DynamoDB stores the production records in the Entries table.

The backend retrieves the requested information and sends the response back to Angular as JSON.

**Overall flow:**

```text
User
 |
 v
Angular Screen
 |
 v
Angular Service
 |
 v
Spring Boot Controller
 |
 v
Service Layer
 |
 v
Repository Layer
 |
 v
DynamoDB
 |
 v
JSON Response
 |
 v
Angular Screen
```

## 11. How I Used AI

I used ChatGPT during the development of this project as a coding assistant and learning tool.

It helped me understand the project requirements, plan the folder structure, generate code examples, and resolve errors during development.

I mainly used it for the following:

- Understanding how to connect Angular with Spring Boot REST APIs.
- Learning how to integrate Spring Boot with DynamoDB.
- Getting help with CRUD operations, validations, and database queries.
- Debugging errors and understanding why they occurred.

### Examples of Prompts I Used

1. "Help me build a Machine Production Tracker using Angular, Spring Boot, and DynamoDB. Explain the project structure step by step."

2. "How can I implement create, update, delete, and retrieve operations using Spring Boot and DynamoDB?"

3. "Explain how to design a DynamoDB table with a partition key, sort key, and Global Secondary Index for this project."

### One Decision I Made

While developing the project, I didn't directly accept every suggestion from ChatGPT. I reviewed the suggested code and made changes based on my requirements.

For example, I wanted to retrieve production records based on machine ID and date. So I used `machineId` as the partition key and combined the date and hour into the `dateHour` sort key. This helped me understand how DynamoDB key design supports the queries required by my application.

I also tested the generated code and corrected errors during implementation.

**My approach was to use AI to save development time and understand concepts, while making sure I could explain and test the code myself.**

## 12. Testing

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
| Retrieve entries without records | Empty result |

The backend also includes automated tests using JUnit 5 and Mockito.

Run the backend tests:

```powershell
mvn test
```

## 13. Key Features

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

## 14. Not Finished / Future Enhancements

The current implementation has the following limitations and possible improvements:

- AWS Lambda integration is not implemented; the current backend uses Spring Boot.
- AWS cloud deployment is not implemented.
- User authentication and role-based access are not implemented.
- Production analytics and daily reports can be added.
- Machine-wise production dashboards can be improved.
- Rejection percentage calculations can be added.
- Production reports can be exported to Excel or PDF.
- Safe editing of machine, date, and hour can be implemented using DynamoDB transactions.

These enhancements can be considered for future development.

## 15. Author

**Project Name:** Machine Production Tracker

**Description:** A full-stack web application for managing and monitoring hourly production data from injection molding machines using Angular, Spring Boot, and Amazon DynamoDB.

**Technologies:** Java, Spring Boot, Angular, TypeScript, Amazon DynamoDB, AWS SDK for Java 2.x.