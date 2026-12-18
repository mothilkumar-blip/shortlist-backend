# Candidate Shortlisting Management System (FSD-10): Backend

## Project overview
REST API where recruiters add and review candidate applications and HR oversees the shortlisting process.
Status follows one fixed flow, enforced on the server:

    APPLIED -> SHORTLISTED -> REJECTED

Steps cannot be skipped or reversed, and REJECTED is final.

## Tech stack
Java 17+, Spring Boot 3.5, Spring Security, JWT (jjwt), Spring Data MongoDB, Maven, Docker.

## User roles and permissions
| Action | RECRUITER | HR |
|---|---|---|
| Register | Yes | No (created from environment variables) |
| Log in | Yes | Yes |
| View candidates and history | Yes | Yes |
| Add candidate | Yes | No |
| Update status | Yes | No |
| View status summary | No | Yes |

## API endpoints
Every endpoint except register and login needs `Authorization: Bearer <token>`.

| Method | Path | Role | Body |
|---|---|---|---|
| POST | /api/auth/register | public | name, email, password (8 to 64 characters) |
| POST | /api/auth/login | public | email, password |
| GET | /api/auth/me | any | |
| GET | /api/candidates?status=APPLIED | any (status optional) | |
| GET | /api/candidates/{id} | any | |
| POST | /api/candidates | RECRUITER | name, email, phone, position, skills[], experienceYears |
| PATCH | /api/candidates/{id}/status | RECRUITER | status |
| GET | /api/candidates/summary | HR | |

Register and login return `{ "token": "...", "user": { id, name, email, role } }`.
Each candidate includes `allowedNextStatuses`, which the frontend uses to decide which buttons to show.

Errors look like `{ "status": 409, "detail": "..." }`:
400 invalid input, 401 not logged in, 403 wrong role, 404 not found, 409 invalid status change or duplicate email.

## Database collections
**users**: `_id`, `name`, `email` (unique), `passwordHash` (BCrypt), `role`, `createdAt`

**candidates**: `_id`, `name`, `email` (unique), `phone`, `position`, `skills[]`, `experienceYears`,
`status`, `history[] {from, to, changedBy, changedAt}`, `createdAt`, `updatedAt`

## Run locally
1. Install JDK 17 or newer, Maven, and MongoDB (or Docker).
2. Start MongoDB: `docker compose up -d` (or use a MongoDB Atlas URI).
3. Create a file named `.env` in this folder (never commit it) with:

        MONGODB_URI=mongodb://localhost:27017/shortlist   (or your Atlas connection string)
        JWT_SECRET=<random text, at least 32 characters>
        HR_EMAIL=<HR login email>
        HR_PASSWORD=<HR login password>
        FRONTEND_URL=http://localhost:5173              (optional, this is the default)

4. `mvn spring-boot:run`, from this folder. The API runs on http://localhost:8080.
5. Unit test: `mvn test`. End-to-end check: `HR_EMAIL=... HR_PASSWORD=... ./api-test.sh`.

## Deploy (MongoDB Atlas and Render)
1. Create a free Atlas cluster and a database user, allow your host's IP under Network Access,
   and copy the connection string. Add `/shortlist` before the `?`.
2. Push this folder to GitHub.
3. On Render create a Web Service from the repository with the Docker runtime.
4. Set `MONGODB_URI`, `JWT_SECRET`, `HR_EMAIL`, `HR_PASSWORD` and `FRONTEND_URL` (your frontend's URL, no trailing slash).
   Do not set `PORT`: Render provides it.
5. In Atlas, open Network Access and allow `0.0.0.0/0`, so Render can connect to the database.

## Live links
- Backend (Render): https://shortlist-backend-sosu.onrender.com
- Frontend (Vercel): https://shortlist-frontend-pied.vercel.app
- Frontend repository: https://github.com/mothilkumar-blip/shortlist-frontend

The backend runs on a free Render instance, so the first request after a period of inactivity can take about 50 seconds.
Quick check that the API is up: opening `/api/auth/me` without a token returns `401`.
