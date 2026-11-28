# RTI Request Tracking & Management System (Government of India)
## Official RTI Online Portal — Department of Personnel & Training (DoPT)

A dynamic web application designed according to the statutory provisions of the **Right to Information Act, 2005 (Government of India)**, featuring **Java PriorityQueue** request scheduling, **Supabase PostgreSQL** database storage, **Google Gemini AI** for intelligent department and category classification, and **Resend API** for email alerts.

---

## 🏛️ Key Features

### 1. User Roles & Capabilities
* **Applicant (Citizen)**
  * Electronic filing of RTI applications under Section 6(1)
  * Unique government format Request ID generation (`RTI/YYYY/NNNNN`)
  * Real-time statutory deadline countdown and overdue tracking
  * Fee waiver calculation for Below Poverty Line (BPL) ration cardholders under Section 7(5)
  * File First Appeal under Section 19(1) to First Appellate Authority (FAA)
  * Document upload and official certified reply downloads

* **CPIO Officer (Central Public Information Officer)**
  * Active Workbench managing the **Java PriorityQueue**
  * Dynamic priority re-ranking and emergency 48-hour Life/Liberty scheduling under Section 7(1)
  * Status progression: `SUBMITTED` &rarr; `ASSIGNED` &rarr; `UNDER_REVIEW` &rarr; `IN_PROGRESS` &rarr; `REPLY_PREPARED` &rarr; `COMPLETED`
  * Add case remarks, attach certified reply orders, and close requests

* **Nodal Administrator**
  * Oversight over all Ministries, Public Authorities, and CPIO officers
  * Assign and reallocate officers to pending citizen petitions
  * Manage First Appellate Authority (FAA) escalations and hearings
  * Full CRUD control over Ministries and Public Authorities registry
  * Real-time transparency reports & compliance metrics

---

### 2. Java PriorityQueue Algorithm
* Implementation: `gov.rti.queue.PriorityQueueManager` encapsulating `java.util.PriorityQueue<RTIRequest>` with thread-safe `ReentrantReadWriteLock`.
* Sorting criteria via `RTIRequestComparator`:
  1. **Life or Liberty Emergency Clause** (+5000 score bonus, Section 7(1) - 48 Hours)
  2. **Priority Tier Weight** (`HIGH`: 3000, `MEDIUM`: 2000, `LOW`: 1000)
  3. **Deadline Proximity** (Fewest statutory remaining days scheduled first)
  4. **FIFO Tie-breaker** (Submission timestamp)

---

### 3. Google Gemini AI Integration
* Integrated with Google Gemini API key: `AQ.Ab8RN6JnL7_hEukH3BIGFspmlQK2t6WBq2A_poiovsdyRJXDxw`
* Automatically evaluates citizen's RTI subject and description:
  * Recommends the appropriate Ministry / Public Authority
  * Suggests domain Category and Priority level
  * Automatically detects Life & Liberty urgency
  * Provides actionable legal drafting tips for citizen transparency

---

### 4. Database Schema (Supabase PostgreSQL)
The database schema (`database/schema.sql`) contains 7 core tables:
1. `users` (Applicant, CPIO Officer, Nodal Admin with polymorphism and role separation)
2. `departments` (Public Authorities and Ministries)
3. `rti_requests` (Core petition records with deadlines, remaining days, priority, status)
4. `request_history` (Immutable audit trail of all state transitions and case remarks)
5. `documents` (Supporting attachments and official certified reply PDFs)
6. `notifications` (Real-time email and in-app alerts)
7. `escalations` (Statutory First Appeals under Section 19(1) to FAA)

---

## 🚀 Instant Quick Start

### Option 1: Live Interactive Server (Node.js runtime)
Zero setup required! Uses built-in Node 24:
```bash
cd rti-system
node server.js
```
Open **[http://localhost:8080](http://localhost:8080)** in your browser!

### Option 2: Java Spring Boot Backend (Maven)
```bash
cd rti-system
mvn clean spring-boot:run
```

---

## 🔑 Demo Login Credentials

| Role | Email ID | Password | Access Area |
| :--- | :--- | :--- | :--- |
| **Citizen Applicant** | `applicant@citizen.in` | `Applicant@123` | Citizen Dashboard, File RTI, Track Status |
| **CPIO Officer (Railways)** | `cpio.railways@gov.in` | `Officer@123` | CPIO Desk, Java PriorityQueue, Reply Upload |
| **Nodal Administrator** | `admin@gov.in` | `Admin@123` | Admin Portal, Assign Officers, FAA Appeals |

*(Instant 1-Click Demo login buttons are also available on the Login page!)*
