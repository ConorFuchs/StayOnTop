# StayOnTop
For CAD project, a student assignment management platform

Features:
- User registration and login
- CRUD modules
- CRUD assignments
- Set assignment due dates and priority level
- Track assignment completion
- Dashboard that shows assignment progress

Technology used:
- Frontend: React, Bootstrap
- Backend: Java, SpringBoot
- Database: PostgreSQL
- Cloud Hosting: AWS (S3, Elastic Beanstalk and RDS)
- CI/CD: GitHub Actions

Project Structure:
- frontend/ - React application
- backend/ - Spring Boot REST API
- .github/workflows/ - GitHub Actions workflows

To Run Locally:
You will need:
- Java 21
- Node.js and npm
- PostgeSQL

Setup backend:
- Run these commands in backend folder terminal:
- Configure PostgreSQL database connection details in backend config.
./mvnw spring-boot:run

Setup Frontend:
- Open a new terminal in frontend folder
- Install dependencies:
- npm install
- Configure the frontend API URL to point to your local backend
- Start server:
- npm run dev
- Open the local url in terminal to access StayOnTop

