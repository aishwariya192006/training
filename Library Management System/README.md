# AthenaLMS — Library Management System

A full-stack, medium-complexity **Library Management System** built with **React (Vite + Tailwind CSS + Recharts)**, **Spring Boot 3 (Java 17 + Spring Security + JWT + Flyway)**, and **MySQL 8**.

---

## Key Capabilities

- **Catalog & Physical Copy Tracking**:
  - Separate `books` (bibliographic titles, ISBN-13, author, publisher, shelf location) and `book_copies` (physical barcodes like `LIB-1001`, condition `NEW`/`GOOD`/`FAIR`/`DAMAGED`, rack codes, and live status `AVAILABLE`/`BORROWED`/`RESERVED`/`MAINTENANCE`/`LOST`).
  - Search by title, author, or ISBN, filter by subject category or availability, and inspect physical copy barcodes directly from the catalog.
- **Membership Tiers & Borrowing Rules**:
  - `STANDARD` (max 3 books, 14-day loan), `PREMIUM` (max 5 books, 21-day loan), and `FACULTY` (max 8 books, 30-day loan).
  - Enforces active account status, unpaid fine blocks, and max borrow limits before issuing any copy.
- **Circulation, Renewals, Hold Queue & Overdue Fines**:
  - Member self-borrow or Librarian desk issue (`LN-YYYY-NNNNN`).
  - Loan renewals (+7 days, max 2 renewals), automatically blocked when overdue or when another member holds a `PENDING` reservation in the queue.
  - Book return processing with return-condition check (`DAMAGED` automatically moves the copy to `MAINTENANCE`), automatic hold-queue promotion (`PENDING → READY_FOR_PICKUP`, marking the returned copy `RESERVED`), and automatic daily overdue fine calculation (`₹10.00/day`).
  - Fine payment (`PAID`) and staff waiver (`WAIVED`) ledger + overdue loan sweep (`POST /api/loans/sync-overdue`).
- **Role-Based Access Control (RBAC & JWT)**:
  - Stateless JWT authentication with `ADMIN`, `LIBRARIAN`, and `MEMBER` roles.
- **Analytics & Audit Trail**:
  - Recharts visualizations for physical copies per subject category and copy status distribution, alongside KPI cards and `audit_logs`.

---

## Project Structure

```text
Library Management System/
├── README.md
├── .gitignore
├── database/
│   └── schema.sql
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/library/lms/
│       │   ├── config/          # SecurityConfig, OpenApiConfig
│       │   ├── controller/      # Auth, Catalog, Circulation, Reservation, Analytics
│       │   ├── dto/             # Java record DTOs
│       │   ├── entity/          # JPA entities matching MySQL schema
│       │   ├── enums/           # Role, MembershipTier, CopyStatus, LoanStatus, FineStatus, ReservationStatus
│       │   ├── exception/       # GlobalExceptionHandler & business exceptions
│       │   ├── repository/      # Spring Data JPA repositories
│       │   ├── security/        # JwtService, JwtAuthenticationFilter, UserPrincipal
│       │   └── service/         # Auth, Catalog, Circulation, Reservation, FineCalculation, Analytics, Audit
│       ├── main/resources/
│       │   ├── application.yml
│       │   ├── application-test.yml
│       │   └── db/migration/    # Flyway V1__initial_schema.sql & V2__seed_data.sql
│       └── test/                # JUnit 5 + MockMvc integration & fine unit tests
└── frontend/
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── components/          # Navbar & toast notifications
        ├── context/             # LibraryContext (auth & RBAC)
        ├── pages/               # Catalog, MyLoans, LibrarianDesk, ManageAnalytics, Login
        ├── services/            # Axios client & API wrappers
        ├── utils/               # Date, currency & status badge helpers
        └── test/                # Vitest + React Testing Library tests
```

---

## Database Schema (MySQL 8 + Flyway)

Core tables managed by `V1__initial_schema.sql`:
- `users` — members and library staff with `membership_code`, `membership_tier`, `max_borrow_limit`, and `loan_days_allowed`
- `categories` & `books` — bibliographic catalog and shelf metadata
- `book_copies` — individual barcoded physical volumes and condition/circulation state
- `borrow_records` — loan lifecycle (`BORROWED`, `OVERDUE`, `RETURNED`), due dates, and renewal counts
- `fines` — overdue fine records (`UNPAID`, `PAID`, `WAIVED`)
- `reservations` — FIFO hold queue per title (`PENDING`, `READY_FOR_PICKUP`, `FULFILLED`, `CANCELLED`)
- `audit_logs` — operational audit trail

---

## Setup & Running Locally

### Prerequisites
- **Java 17+** and **Maven 3.9+**
- **Node.js 18+** and **npm**
- **MySQL 8.0**

### 1. Run Backend
`backend/src/main/resources/application.yml` connects to `jdbc:mysql://localhost:3306/library_management_db?createDatabaseIfNotExist=true` using `DB_USERNAME` (`root`) and `DB_PASSWORD` (empty unless overridden).

```bash
cd backend
# PowerShell if MySQL root has a password:
# $env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```
Flyway creates the schema (`V1`) and seeds 5 categories, 8 books, 16 physical copies, 5 accounts, sample active/overdue loans, a fine, and a hold reservation (`V2`).

- Backend API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### 2. Run Frontend
```bash
cd frontend
npm install
npm run dev
```
- Frontend App: `http://localhost:5173` (proxies `/api` requests to `http://localhost:8080`)

---

## Demo Accounts
All seeded accounts use password **`Password@123`**:

| Role | Email | Card Code | Tier |
|---|---|---|---|
| `ADMIN` | `admin@athenalms.local` | `MEM-2026-0001` | `FACULTY` |
| `LIBRARIAN` | `librarian@athenalms.local` | `MEM-2026-0002` | `FACULTY` |
| `MEMBER` | `member@athenalms.local` | `MEM-2026-0003` | `PREMIUM` |
| `MEMBER` | `vishal@athenalms.local` | `MEM-2026-0004` | `STANDARD` |
| `MEMBER` | `priya@athenalms.local` | `MEM-2026-0005` | `FACULTY` |

---

## Key REST API Endpoints

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| `POST` | `/api/auth/register` & `/api/auth/login` | Public | Register member card / issue JWT |
| `GET` | `/api/books` & `/api/categories` | Public | Search catalog & inspect copy availability |
| `POST`/`PUT` | `/api/books` & `/api/copies` | Staff | Add titles, auto-generate or manage barcodes |
| `POST` | `/api/loans/self-borrow/{bookId}` | Authenticated | Self-checkout available physical copy |
| `POST` | `/api/loans/issue` & `/api/loans/{id}/return` | Staff | Librarian issue & return with fine assessment |
| `POST` | `/api/loans/{id}/renew` | Owner / Staff | Extend due date (+7 days) if eligible |
| `POST` | `/api/loans/sync-overdue` | Staff | Flag past-due active loans as `OVERDUE` |
| `POST` | `/api/reservations` | Authenticated | Join FIFO hold queue when all copies are out |
| `POST` | `/api/fines/{id}/pay` & `/waive` | Owner / Staff | Settle or waive overdue fines |
| `GET` | `/api/analytics/dashboard` | Staff | Circulation KPIs, category & copy-status analytics |

---

## Running Automated Tests

**Backend (JUnit 5 + MockMvc + H2 MySQL Mode):**
```bash
cd backend
mvn test
```

**Frontend (Vitest + React Testing Library + Vite Build):**
```bash
cd frontend
npm test
npm run build
```
