# Troubleshooting Guide — Iris Learn LMS

1. **Docker services fail to start or MySQL is unhealthy**
   - Ensure port `3306` is free on your host or change `MYSQL_PORT` in `.env`.
   - Wait 20–30s on first run while MySQL initializes schemas from `infrastructure/mysql/init-databases.sql`.

2. **API Gateway returns `503 Service Unavailable`**
   - Open Eureka Dashboard (`http://localhost:8761`) and verify the target microservice is registered as `UP`.
   - Services usually take 15–30 seconds after startup to register with Eureka.

3. **Kafka notifications do not appear immediately**
   - Check `docker logs iris-kafka` and `docker logs iris-notification-service`.
   - Outbox relays run every **3 seconds**; allow a few seconds after enrollment/quiz submission.

4. **CORS errors from the React frontend**
   - Ensure `CORS_ALLOWED_ORIGINS` in `.env` / API Gateway includes `http://localhost:5173`.

5. **File upload fails with 413 / invalid extension**
   - Check `MAX_UPLOAD_FILE_SIZE_MB` (default 200MB for content, 25MB for assignments).
   - Allowed content extensions: `mp4, webm, mov, pdf, doc, docx, ppt, pptx, txt, java, zip`.

6. **JWT Unauthorized (`401`) after restarting AuthService**
   - Ensure all services share the exact same `JWT_SECRET` (at least 64 characters). Clear `localStorage` and log in again.
