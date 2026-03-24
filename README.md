# Learning Logs — Week 5 JSP Security Tutorial

## User Registration with Server-Side Validation and BCrypt Password Hashing

> **Your CRUD app from Week 4 works, but anyone can access it.** This week adds the first security layer: user registration with proper password handling.

---

## Why This Week Matters

In Week 4, you built a complete CRUD application — topics and entries, servlets and JSPs, all wired to a database. But there's a critical gap: **anyone can access everything**. There are no users, no passwords, no protection.

This week connects your working CRUD app to real security:

| What You Know (Week 4) | What's New (Week 5) |
|-------------------------|---------------------|
| Servlets handle GET/POST | **RegisterServlet** — handles user sign-up |
| JSPs render dynamic content | **register.jsp** — form with EL error display |
| DAO pattern for CRUD | **UserDao** — insert and find users in the database |
| Forward vs Redirect | **Forward on error** (preserve form data), **Redirect on success** (PRG) |
| No passwords anywhere | **BCrypt hashing** — one-way hash with automatic salt |
| No input checking | **Server-side validation** — never trust client input |

Storing passwords in plaintext is one of the most dangerous mistakes in web development. If the database is breached, every user's password is exposed. BCrypt hashing ensures that even if an attacker gets the database, they cannot reverse the passwords.

```mermaid
graph TD
    A[Browser: GET /register] --> B[RegisterServlet doGet]
    B --> C[Forward to register.jsp]
    C --> D[User fills form + submits]
    D --> E[RegisterServlet doPost]
    E --> F{Validate inputs}
    F -->|Errors| G[Set error attribute]
    G --> H[Forward back to register.jsp]
    H --> D
    F -->|Valid| I[Hash password with BCrypt]
    I --> J[Insert user via UserDao]
    J --> K{Success?}
    K -->|Duplicate| G
    K -->|Success| L[Redirect to /login]
```

---

## What's Already Done

These files are **provided and complete** — no changes needed:

| Category | Files | Status |
|----------|-------|--------|
| Entities | `Topic.java` (updated with userId), `Entry.java`, `User.java` (new) | Provided |
| DAOs | `TopicDao`/`TopicDaoImpl` (updated), `EntryDao`/`EntryDaoImpl` | Provided |
| Servlets | `TopicServlet` (updated), `EntryServlet`, `LoginServlet` (new, doGet only) | Provided |
| JSPs | `topic-list.jsp`, `topic-add-edit.jsp`, `entry-list.jsp`, `entry-add-edit.jsp`, `login.jsp` (new) | Provided |
| Utils | `DatabaseConnection`, `ValidationUtil` (new) | Provided |
| CSS | `main.css`, `topic-list.css`, `topic-add.css`, `entry-list.css`, `entry-add.css`, `auth.css` (new) | Provided |
| SQL | `learninglog.sql` (updated), `seed.sql` (updated) | Provided |

### What Changed from Week 4

Several provided files were **updated** for Week 5 to support user-topic relationships. Look for `// NEW for Week 5` and `// UPDATED for Week 5` comments in the code.

| File | What Changed | Week 4 → Week 5 |
|------|-------------|-----------------|
| `Topic.java` | Added `userId` field | New field `private int userId`, updated constructor to include userId parameter, added `getUserId()`/`setUserId()` |
| `TopicDaoImpl.java` | INSERT includes `user_id`, constructors updated | `INSERT INTO topics (name)` → `INSERT INTO topics (name, user_id)`. All `new Topic(...)` calls now include `rs.getInt("user_id")` |
| `TopicServlet.java` | doPost "add" sets userId | `topicDao.insertTopic(new Topic(name))` → creates Topic, sets `userId=1`, then inserts. Hardcoded until session in Week 7 |
| `main.css` | Two new CSS variables | Added `--color-primary` and `--color-bg` (used by the new `auth.css`) |
| `learninglog.sql` | New `users` table, `topics` updated | NEW: `users` table with username/email/password(BCrypt). UPDATED: `topics` adds `user_id INT NOT NULL` with foreign key to `users(id)` |
| `seed.sql` | Default user added, topics updated | NEW: inserts `testuser` with BCrypt-hashed password. UPDATED: topic inserts include `user_id=1` |

> **Tip:** Each updated file has inline comments showing exactly what the Week 4 version looked like, so you can compare.

---

## What You'll Build

10 TODOs across 5 files:

| # | File | What You'll Build |
|---|------|-------------------|
| 1 | `UserDao.java` | User DAO interface — 3 method signatures |
| 2 | `UserDaoImpl.java` | JDBC implementation — insertUser, findByUsername, findByEmail |
| 3 | `PasswordUtil.java` | BCrypt wrapper — hash and verify passwords |
| 4-6 | `register.jsp` | Registration page — directives, head, form with EL error display |
| 7-10 | `RegisterServlet.java` | Registration servlet — doGet, validation, hashing, database insert |

---

## Architecture

### Registration Request Flow

```
Browser → GET /register → RegisterServlet.doGet() → register.jsp (empty form)
Browser → POST /register → RegisterServlet.doPost() → ValidationUtil (check inputs)
                                                     → PasswordUtil (hash password)
                                                     → UserDao (insert to database)
                                                     → Redirect to /login (success)
                                                     → Forward to register.jsp (error)
```

---

## Project Structure

```
learning-logs-web-jsp-security-tutorial/
├── pom.xml                                    WAR packaging + Jakarta EE + BCrypt deps
├── sql/
│   ├── learninglog.sql                        Database schema (updated — users table)
│   └── seed.sql                               Sample data (updated — seed users)
├── src/main/
│   ├── java/com/learninglogs/
│   │   ├── controller/
│   │   │   ├── TopicServlet.java              Provided (updated with userId)
│   │   │   ├── EntryServlet.java              Provided
│   │   │   ├── LoginServlet.java              Provided (doGet only)
│   │   │   └── RegisterServlet.java           ★ TODOs 7-10
│   │   ├── entity/
│   │   │   ├── Topic.java                     Provided (updated with userId)
│   │   │   ├── Entry.java                     Provided
│   │   │   └── User.java                      Provided (new)
│   │   ├── dao/
│   │   │   ├── TopicDao.java                  Provided (updated)
│   │   │   ├── TopicDaoImpl.java              Provided (updated)
│   │   │   ├── EntryDao.java                  Provided
│   │   │   ├── EntryDaoImpl.java              Provided
│   │   │   ├── UserDao.java                   ★ TODO 1
│   │   │   └── UserDaoImpl.java               ★ TODO 2
│   │   └── utils/
│   │       ├── DatabaseConnection.java        Provided
│   │       ├── ValidationUtil.java            Provided (new)
│   │       └── PasswordUtil.java              ★ TODO 3
│   └── webapp/
│       ├── static/
│       │   ├── css/
│       │   │   ├── main.css                   Provided
│       │   │   ├── topic-list.css              Provided
│       │   │   ├── topic-add.css               Provided
│       │   │   ├── entry-list.css              Provided
│       │   │   ├── entry-add.css               Provided
│       │   │   └── auth.css                    Provided (new)
│       │   ├── images/book.png                Provided
│       │   └── js/                            Empty (future use)
│       └── WEB-INF/
│           ├── views/
│           │   ├── topic-list.jsp              Provided
│           │   ├── topic-add-edit.jsp           Provided
│           │   ├── entry-list.jsp              Provided
│           │   ├── entry-add-edit.jsp           Provided
│           │   ├── login.jsp                   Provided (new)
│           │   └── register.jsp                ★ TODOs 4-6
│           └── web.xml                        Provided
```

---

## TODO List

### DAO — User DAO Interface (`dao/UserDao.java`)

| # | Title | What You Build |
|---|-------|---------------|
| 1 | User DAO Interface | 3 method signatures: insertUser, findByUsername, findByEmail |

### DAO — User DAO Implementation (`dao/UserDaoImpl.java`)

| # | Title | What You Build |
|---|-------|---------------|
| 2 | User DAO Implementation | JDBC for insertUser (with duplicate check), findByUsername, findByEmail |

### Util — Password Utility (`utils/PasswordUtil.java`)

| # | Title | What You Build |
|---|-------|---------------|
| 3 | BCrypt Password Utility | getHashPassword (salt + hash) and checkPassword (verify) |

### JSP — Registration Page (`WEB-INF/views/register.jsp`)

| # | Title | What You Build |
|---|-------|---------------|
| 4 | JSP Directives | `<%@ page %>` + `<%@ taglib %>` |
| 5 | Head + Auth Header | `<head>` with main.css + auth.css, centered logo header |
| 6 | Registration Form | POST form with 4 inputs, `<c:if>` error display, `${param.xxx}` value retention |

### Java — Registration Servlet (`controller/RegisterServlet.java`)

| # | Title | What You Build |
|---|-------|---------------|
| 7 | Servlet Class + doGet | `@WebServlet("/register")`, HttpServlet, DAO field, forward to register.jsp |
| 8 | doPost — Validate | Extract 4 params, ValidationUtil checks, collect errors, forward on fail |
| 9 | Hash Password + Create User | PasswordUtil.getHashPassword(), new User object with hashed password |
| 10 | Insert User + Handle Result | userDao.insertUser(), forward on duplicate, redirect to /login on success |

---

## Key Concepts

### Authentication vs Authorization

These two terms sound similar but mean very different things:

| | Authentication | Authorization |
|---|---------------|---------------|
| **Question** | **Who are you?** | **What can you do?** |
| **Action** | Verify identity (login/register) | Check permissions (access control) |
| **Example** | Username + password → "You are Sandesh" | "Can Sandesh access this page?" |

**Authentication always comes first** — you must know who the user is before you can decide what they're allowed to do.

**Week 5 focuses on authentication:**
- **This tutorial** — Registration (storing user credentials securely with BCrypt)
- **Workshop** — Login (verifying credentials against the stored hash)

### BCrypt Hashing

BCrypt is a **one-way hash function** — you can hash a password, but you can never reverse it back to the original. It automatically generates a random **salt** (16 bytes) and embeds it in the hash output, so no separate salt storage is needed.

The **cost factor** controls how slow the hashing is. A cost of 10 means 2^10 = 1,024 iterations. Higher cost = slower = more resistant to brute-force attacks, but slower registration/login.

Hash output format:
```
$2a$[cost]$[22-char salt][31-char hash]

Example: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
         ^^^^ ^^
         algo cost  salt (22 chars)         hash (31 chars)
```

**Never store plaintext passwords.** Even if two users have the same password, their BCrypt hashes will be different because of the random salt.

### Server-Side Validation

**Never trust client input.** HTML `required` attributes and `type="email"` can be bypassed by anyone with browser dev tools. Server-side validation is the real security layer.

`ValidationUtil` checks (provided complete):
- **Username** — not empty, alphanumeric starting with a letter, 5+ characters
- **Email** — valid format via regex pattern
- **Password** — 8+ characters, at least one uppercase letter, one number, one symbol
- **Confirm password** — must match the password field

All errors are collected into a `StringBuilder` so the user sees **all** problems at once, not one at a time.

### `${param.xxx}` for Value Retention

When validation fails and the servlet **forwards** back to `register.jsp`, the original form parameters are still in the request. The EL expression `${param.username}` reads the parameter directly, showing what the user typed — so they don't have to retype everything.

```jsp
<!-- Username and email retain their values on error -->
<input type="text" name="username" value="${param.username}" />
<input type="email" name="email" value="${param.email}" />

<!-- Password fields do NOT retain values (security practice) -->
<input type="password" name="password" />
<input type="password" name="cpassword" />
```

### Forward vs Redirect

| | Forward | Redirect |
|---|---------|----------|
| When | Validation **error** | Registration **success** |
| Request | Same request | New request |
| URL | Stays `/register` | Changes to `/login` |
| Data | `${param.xxx}` preserved, error attribute available | Everything lost (fresh page) |
| Pattern | Show errors + typed values | Post-Redirect-Get (prevents double-submit) |

### Why Is `userId` Hardcoded to 1?

You'll notice this in `TopicServlet.java` (doPost "add" action):

```java
Topic newTopic = new Topic(topicName.trim());
newTopic.setUserId(1);  // Hardcoded userId=1 until session management in Week 7
boolean success = topicDao.insertTopic(newTopic);
```

This means **every topic created goes to user 1** (`testuser`), even if you registered a new account. Why? Because the app doesn't know **who is using it** yet — there's no login session.

Registration works correctly — your new user is stored in the `users` table with a properly hashed password. But without a session, the app has no way to know which user is making the request. The hardcoded `1` is a **placeholder** to satisfy the `user_id` foreign key constraint in the `topics` table.

This gets fixed across the next weeks:

| Week | What's Added | What's Still Missing |
|------|-------------|---------------------|
| **5 (tutorial)** | Register users into the database | No login, no session |
| **5 (workshop)** | `LoginServlet` doPost — verify password with BCrypt | No session yet |
| **7** | `HttpSession` — track who's logged in | Everything connected |

In Week 7, the hardcoded line becomes:

```java
int userId = (int) request.getSession().getAttribute("userId");
newTopic.setUserId(userId);
```

> **Takeaway:** Week 5 builds the **user storage** layer (register + hash). The **user identity** layer (login + session) comes later. Until then, `userId = 1` keeps the app functional.

---

## Database Setup

> **Note:** If you already have the `learning_logs` database from Week 4, running the updated SQL below will **drop and recreate** the tables. The schema now includes a `users` table and `topics` has a new `user_id` column.

1. Start **MySQL** in XAMPP
2. Open **phpMyAdmin** (`http://localhost/phpmyadmin`)
3. Click the `learning_logs` database on the left sidebar (or create it if it doesn't exist)
4. Click the **Import** tab at the top
5. Click **Choose File** and select `sql/learninglog.sql` from the project — click **Import**
6. Click the **Import** tab again, choose `sql/seed.sql` — click **Import**

**What changed from Week 4:**
- New `users` table with id, username, email, password (hashed), created_at, updated_at
- `topics` table now has a `user_id` foreign key column
- Seed data includes sample users and updated topic records

---

## Getting Started

### Prerequisites

- **XAMPP** running (MySQL only — for the database)
- **IntelliJ IDEA Ultimate** (has built-in JSP, JSTL, and Servlet support)
- **Java 25** installed

### Step 1: Setup Database

Follow the [Database Setup](#database-setup) instructions above to import the updated schema and seed data.

### Step 2: Open the Project

Open this project in **IntelliJ IDEA** (File → Open → select the project folder).

### Step 3: Study the Provided Files

Before writing code, understand what's new:

- **`User.java`** — New entity with id, username, email, password, timestamps
- **`ValidationUtil.java`** — Provided complete. Study the validation methods you'll call in RegisterServlet
- **`LoginServlet.java`** — Provided with doGet only (shows the login form). doPost is for the workshop
- **`login.jsp`** — Provided complete. Your register.jsp will follow the same structure
- **`auth.css`** — New stylesheet for the centered login/register layout
- **`TopicServlet.java`** and **`TopicDao`** — Updated with userId support

### Step 4: Complete the TODOs

Work through the TODOs in order:

1. **TODO 1** — `UserDao.java`: Define 3 method signatures
2. **TODO 2** — `UserDaoImpl.java`: Implement JDBC for all 3 methods
3. **TODO 3** — `PasswordUtil.java`: BCrypt hash and verify methods
4. **TODOs 4-6** — `register.jsp`: Directives, head, and registration form
5. **TODOs 7-10** — `RegisterServlet.java`: doGet, validation, hashing, database insert

### Step 5: Build and Run

Compile first to check for errors:
```
mvn clean compile
```

Then build and run:
```
mvn clean package cargo:run
```

- First run downloads Tomcat automatically (~30 seconds)
- Wait for: `Tomcat 10.x Embedded is started`
- Visit `http://localhost:9090/learning-logs/register`
- Press `Ctrl+C` to stop the server

> **Port note:** The default port is **9090** (not 8080) to avoid conflicts with other apps. If 9090 is also in use, override it:
> ```
> mvn clean package cargo:run -Dcargo.servlet.port=9191
> ```

> **Note:** Every time you change Java code, stop the server (`Ctrl+C`) and run `mvn clean package cargo:run` again.

---

## Test Cases

| Test | Expected Result |
|------|----------------|
| Visit `/register` | Empty registration form with username, email, password, confirm fields |
| Submit empty form | Validation errors displayed above the form |
| Short username (< 5 chars) | "Username must be alphanumeric, start with a letter, and be at least 5 characters." |
| Invalid email format | "Invalid email format." |
| Weak password (no uppercase/number/symbol) | "Password must be 8+ characters with uppercase, number, and symbol." |
| Mismatched passwords | "Passwords do not match." |
| Valid registration | Redirect to `/login`, password stored as BCrypt hash in database |
| Duplicate username or email | "Username or email already exists." |
| Visit `/topic` | Topic list displays (CRUD still works) |

---

## Progress Tracker

Check off each task as you complete it:

### DAO
- [ ] **TODO 1** — UserDao.java: Define insertUser, findByUsername, findByEmail signatures
- [ ] **TODO 2** — UserDaoImpl.java: Implement all 3 methods with JDBC (including duplicate check)

### Util
- [ ] **TODO 3** — PasswordUtil.java: BCrypt getHashPassword + checkPassword

### JSP
- [ ] **TODO 4** — register.jsp: Page directive + JSTL taglib directive
- [ ] **TODO 5** — register.jsp: Head with main.css + auth.css, auth header with logo
- [ ] **TODO 6** — register.jsp: Registration form with `<c:if>` error display + `${param.xxx}` value retention

### Servlet
- [ ] **TODO 7** — RegisterServlet: `@WebServlet("/register")`, class declaration, DAO field, doGet
- [ ] **TODO 8** — RegisterServlet: doPost — extract params, validate with ValidationUtil, forward on error
- [ ] **TODO 9** — RegisterServlet: Hash password with PasswordUtil, create User object
- [ ] **TODO 10** — RegisterServlet: Insert user via DAO, forward on duplicate, redirect to /login on success

### Final Checks
- [ ] `mvn clean compile` builds without errors
- [ ] `mvn clean package cargo:run` starts Tomcat successfully
- [ ] Registration form displays at `/learning-logs/register`
- [ ] Empty form submission shows validation errors
- [ ] Invalid inputs show specific error messages (username, email, password, confirm)
- [ ] Valid registration redirects to `/login`
- [ ] Password is stored as a 60-character BCrypt hash in the database (not plaintext)
- [ ] Duplicate username/email shows "Username or email already exists."
- [ ] Username and email fields retain typed values after validation error
- [ ] Password fields are cleared after validation error (security)
- [ ] Topic list still works at `/learning-logs/topic`

---

*Informatics College Pokhara — Java Programming By Sandesh Hamal*
