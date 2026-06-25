# 🎓 Online Examination System (Enterprise OS)

A robust, highly scalable, full-stack examination and proctoring platform built for institutional assessments. Features include automated grading, JWT role-based access, and a dedicated anti-cheating tracking engine.

## 🏗️ System Architecture

* **Frontend:** React 18, Vite, TypeScript, Tailwind CSS v4, Lucide Icons, Recharts.
* **Backend:** Spring Boot 3.3.x, Java 17, Spring Security (JWT Auth), Spring Data JPA, JavaMail.
* **Database:** MySQL 8.0+ (Relational Storage).

---

## 👥 Team Directory & Domain Roles

* **Pankaj** — Frontend (Student Dashboard & Exam Taking UI)
* **Jayant** — Frontend (Admin Dashboard, Exam Creation, Results UI)
* **Aditi** — Backend (Security, JWT Authentication, Login/Register APIs)
* **Ayush** — Backend (Core Engine: Exams, Questions, Grading, and Proctoring APIs)
* **Soumya** — QA Testing, Postman API Management, and Deployment

---

## 🚀 Quick Start Guide (For Developers)

### Prerequisites

* **Node.js** (v20+ recommended)
* **JDK 17** (Standard distribution)
* **MySQL Server** (Running locally on Port 3306)

### 1. Database Setup (Crucial Day 1 Step)

Open MySQL Workbench or your CLI. You **must** run the schema and seed scripts so your local machine has the correct tables and dummy logins.

1. Open and execute `docs/database/01_schema.sql`
2. Open and execute `docs/database/02_seed.sql`

*Test Accounts Available:*
* Admin: `admin@cdac.in` | Password: `secure_password123`
* Student: `pankaj@student.cdac.in` | Password: `secure_password123`

### 2. Launch Backend (Spring Boot)

Open the `backend/` folder inside VS Code:

```bash
cd backend
.\mvnw spring-boot:run
```
(Or if you have Maven installed globally on your PC, you can just run `mvn spring-boot:run`).

Server runs on `http://localhost:8080`

### 3. Launch Frontend (React + Vite)

Open a separate terminal instance:

```bash
cd frontend
npm install
npm run dev
```

Client runs on `http://localhost:5173`

---

## 📚 Team Onboarding & Documentation (`docs/`)

All developers must review the documentation in the `docs/` folder before writing code:
* **`01_GIT_WORKFLOW.md`**: Read this to understand how to create branches, make pull requests, and resolve merge conflicts. **Do not push directly to main.**
* **`02_ARCHITECTURE_AND_APIS.md`**: Contains the exact JSON payload structures required for the frontend and backend to communicate successfully.
* **`03_WORKFLOW_VISUAL.html`**: 🌟 **Start Here!** Open this file in your web browser for an interactive, step-by-step visual roadmap of the entire project lifecycle, color-coded by team roles.