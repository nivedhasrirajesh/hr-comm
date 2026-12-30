# HR Communication

An internal portal where employees find holidays, events and announcements, keep private calendar notes, submit a resignation and ask an HR assistant. Managers review requests, and HR manages people and content.

**Stack:** Angular 20, Angular Material, Bootstrap 5 grid, Java 21, Spring Boot 3.5, Spring Security (JWT, BCrypt), MySQL 8, Docker, Nginx.

![Employee dashboard](docs/screenshots/employee-dashboard.png)

## Sample accounts

All people are fictional. Every account uses the password `Password@123`.

| Role | Employee ID | Email |
|---|---|---|
| Employee | EMP001 | employee@hrcomm.example |
| Manager of EMP001 | MGR001 | manager@hrcomm.example |
| HR administrator | HR001 | hr@hrcomm.example |
| Second HR administrator | HR002 | omar.haleem@hrcomm.example |

The backend creates the tables and loads this data when the database is empty.

## Run with Docker

You need Docker with Docker Compose.

1. Copy the settings file:

   ```bash
   cp .env.example .env
   ```

2. Open `.env`. Change `DB_PASSWORD`, and set `JWT_SECRET` to at least 32 random characters.
3. Start everything:

   ```bash
   docker compose up --build
   ```

| Address | What it is |
|---|---|
| http://localhost:8095 | The portal |
| http://localhost:8095/swagger-ui.html | API documentation |
| http://localhost:8025 | Inbox that catches all demonstration emails |

`docker compose down` stops it. `docker compose down -v` also deletes the data, so the next start loads the sample data again.

## Run without Docker

You need Java 21, Maven, Node.js 22 and MySQL 8.

1. Create the database and a user in MySQL (choose your own password):

   ```sql
   CREATE DATABASE hr_communication;
   CREATE USER 'hrapp'@'localhost' IDENTIFIED BY 'your-password';
   GRANT ALL ON hr_communication.* TO 'hrapp'@'localhost';
   ```

2. Start the backend. On Windows PowerShell, set the variable first with `$env:DB_PASSWORD="your-password"`.

   ```bash
   cd backend
   DB_PASSWORD=your-password mvn spring-boot:run
   ```

3. Start the frontend in a second terminal, then open http://localhost:4200:

   ```bash
   cd frontend
   npm install
   npm start
   ```

## Tests

```bash
cd backend && mvn test
```

```bash
cd frontend && npm test
```

The backend tests call the API for each acceptance criterion and use an in-memory database. For Postman, import `docs/HR-Communication.postman_collection.json` and run its Authentication folder first. With Docker, change the collection variable `baseUrl` to `http://localhost:8095`.

## Where to find things

| Path | Content |
|---|---|
| `backend/src/main/resources/db/schema.sql` | Database tables |
| `backend/src/main/resources/db/sample-data.sql` | Sample data |
| `backend/src/main/resources/hr-policies.json` | The HR information that the assistant may use |
| `backend/src/main/java/com/hrcommunication` | Spring Boot code, one package per layer |
| `frontend/src/app/core` | Sign-in, routing guards, API calls, page frame |
| `frontend/src/app/features` | One folder per feature |
| `frontend/src/styles.scss` | Colours and shared styles |
| `docs/TECHNICAL.md` | Architecture, database, permissions, API and security |
| `docs/screenshots` | Screens of every role |
