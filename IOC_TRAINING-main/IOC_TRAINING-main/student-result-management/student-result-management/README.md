# Student Result Management System

Full-stack college project: **React + Vite + Tailwind** (frontend), **Spring Boot 3 / Java 17** (backend), **MySQL 8** (database).

```
student-result-management/
|-- frontend/   React app (Vite, Tailwind, React Router, Axios, Lucide, Recharts, jsPDF)
|-- backend/    Spring Boot REST API (controller / service / repository / entity / dto / config / security / exception)
|-- database/   schema.sql (optional - tables are also auto-created by the backend)
|-- README.md
```

## 1. Requirements
- JDK 17+
- Maven 3.8+ (or use your IDE: IntelliJ / Eclipse / VS Code)
- MySQL 8 running on `localhost:3306`
- Node.js 18+

## 2. Database
The backend creates the database `student_result_db` and all tables automatically.
Just make sure MySQL is running and open `backend/src/main/resources/application.properties`:

```
spring.datasource.username=root
spring.datasource.password=root     <-- change to YOUR MySQL password
```
(Optional) You can create the tables manually first with `database/schema.sql`.

## 3. Run the backend
```bash
cd backend
mvn spring-boot:run
```
API runs on **http://localhost:8080**. On the first start it inserts departments, semesters 1-8,
grading rules and the sample users/subjects listed below.

## 4. Run the frontend
```bash
cd frontend
npm install
npm run dev
```
Open **http://localhost:5173**. (If your backend is not on port 8080, copy `.env.example` to `.env` and change `VITE_API_URL`.)

## 5. Sample login credentials
| Role    | Username | Password   |
|---------|----------|------------|
| Admin   | admin    | admin123   |
| Faculty | FAC001   | faculty123 | (Data Structures, DBMS, Operating Systems)
| Faculty | FAC002   | faculty123 | (Discrete Maths, OOP with Java)
| Student | CS2101 ... CS2106 | student123 |

New students / faculty created by the admin log in with their **Register Number / Employee ID** as username
and the password given in the form (if left blank, the password is the same as the username).

## 6. How to test the complete flow
1. Login as **FAC001** -> *Marks Entry* -> choose a subject -> enter internal (max 40) and external (max 60) marks -> **Save Marks** -> **Submit Marks**.
   Grade, pass/fail, SGPA and CGPA are calculated automatically. Do the same for all 5 subjects (FAC001 has 3, FAC002 has 2).
2. Login as **admin** -> *Results* -> select the semester -> **Publish Results**.
3. Login as **CS2101** -> *Dashboard* / *My Results* -> see marks, SGPA, CGPA and click **Mark Sheet** to download the PDF.
4. As admin you can also add/edit/delete students, faculty and subjects, assign subjects to faculty and change the grading rules / pass mark (*Grading Rules* page).

## 7. Business rules
- Total = Internal (max 40) + External (max 60).
- Grade table (default, editable by admin): O 90+, A+ 80+, A 70+, B+ 60+, B 50+, C 40+, F below 40. Pass mark default 40.
- SGPA = sum(grade point x credits) / sum(credits) of the semester. CGPA = same formula over all semesters up to that semester.
- Results are generated when faculty **submit** marks. Students see only their own **published** results.
- Only admin can publish. After publishing, marks of that semester are locked.
- Faculty can only enter marks for the subjects assigned to them.
- Register numbers, employee IDs and subject codes are unique.

## 8. REST API (all except login need `Authorization: Bearer <token>`)
| Area | Endpoints |
|------|-----------|
| Auth | `POST /api/auth/login` |
| Students (ADMIN) | `GET/POST /api/students`, `PUT/DELETE /api/students/{id}`, `GET /api/students/me` (STUDENT) |
| Faculty (ADMIN) | `GET/POST /api/faculty`, `PUT/DELETE /api/faculty/{id}`, `POST /api/faculty/assign`, `DELETE /api/faculty/assign/{id}` |
| Subjects | `GET /api/subjects` (ADMIN, FACULTY), `POST /api/subjects`, `PUT/DELETE /api/subjects/{id}` (ADMIN) |
| Marks | `GET /api/marks`, `POST /api/marks`, `PUT /api/marks/{id}`, `POST /api/marks/bulk`, `POST /api/marks/submit/{subjectId}`, `GET /api/marks/subject/{id}/students` |
| Results | `GET /api/results` (ADMIN), `GET /api/results/student/{id}`, `POST /api/results/publish` (ADMIN) |
| Dashboard | `GET /api/dashboard/admin`, `/faculty`, `/student` |
| Reports | `GET /api/reports/subjects`, `/departments`, `/grades` |
| Settings | `GET /api/settings`, `PUT /api/settings` (ADMIN: grading rules + pass mark) |
| Reference | `GET/POST /api/departments`, `GET /api/semesters` |

## 9. Database tables
users, students, faculty, subjects, departments, semesters, faculty_subjects, marks, results, notifications
(+ grade_rules and settings for the configurable grading rules).

## 10. Troubleshooting
- *Access denied for user 'root'* -> fix username/password in `application.properties`.
- *Cannot reach the server* on the login page -> backend is not running or the port is different (`VITE_API_URL`).
- Port 8080 busy -> change `server.port` and `VITE_API_URL`.
