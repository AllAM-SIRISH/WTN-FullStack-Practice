# Day 01 Lab Report — Spring REST API Fundamentals

**Project:** Iris Campus — Student Management REST API

## Objective
Build a Spring Boot application with a Student model and REST endpoints for Create, Read, Update, and Delete operations, then test the API using Postman.

## Student fields
- studentId (Long)
- studentName (String)
- department (String)
- email (String)
- marks (double)

## Endpoints
| Method | Endpoint | Purpose | Expected status |
|---|---|---|---|
| GET | /students | Retrieve all students | 200 OK |
| GET | /students/{id} | Retrieve student by ID | 200 OK / 404 |
| POST | /students | Create a student | 201 Created |
| PUT | /students/{id} | Update student | 200 OK / 404 |
| DELETE | /students/{id} | Delete student | 204 No Content / 404 |

## Implementation
Spring Boot Web starter, Student POJO, REST controller, and an in-memory LinkedHashMap store. Seed records are included to make GET requests easy to test.

## Testing
Import the Postman collection from `postman/Day01_Student_API.postman_collection.json`. Run each request and confirm its status code and JSON response.

## Result
The project demonstrates all five requested REST endpoints and can be run locally using Maven. The images in `screenshots/` are illustrative expected response previews; they are not captured from a live Postman test.
