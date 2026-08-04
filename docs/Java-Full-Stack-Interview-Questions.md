# Java Full Stack Interview — Eternal Ties Matrimony Project

**Project:** Eternal Ties Matrimony Web Application  
**Document Type:** Interview Preparation — Questions & Answers  
**Audience:** Interview Preparation, Technical Discussions  
**Version:** 1.0  
**Date:** August 2026  

---

## Table of Contents

1. [Project Overview & Architecture](#section-1-project-overview--architecture)
2. [Database Design](#section-2-database-design)
3. [Security & JWT](#section-3-security--jwt)
4. [Registration & Email OTP](#section-4-registration--email-otp)
5. [Login Flow](#section-5-login-flow)
6. [Connection Request System](#section-6-connection-request-system)
7. [Chat & WebSocket](#section-7-chat--websocket)
8. [Profile & Search](#section-8-profile--search)
9. [Admin Module](#section-9-admin-module)
10. [Scenario-Based Questions](#section-10-scenario-based-questions-feature-working)
11. [Technical Deep-Dive Questions](#section-11-technical-deep-dive-questions)
12. [Quick Rapid Fire Reference](#section-12-quick-rapid-fire-reference)
13. [Interview Tips](#interview-tips)

---

## Section 1: Project Overview & Architecture

### Q1. Tell me about your project.

**Answer:** Eternal Ties is a full-stack matrimony web application built with **Spring Boot 4.1** (Java 17) and **MySQL**. Users register with email OTP verification, log in using **JWT-based stateless authentication**, create detailed profiles (personal, education, family, horoscope), search matches, send **connection requests**, and chat after a request is accepted. Real-time updates use **WebSocket (STOMP)**, and emails are sent via **Gmail SMTP** for OTP, connection events, and chat notifications. The frontend is **Thymeleaf + HTML/JavaScript** (not a separate React/Angular app).

---

### Q2. What is the architecture of your application?

**Answer:** It follows a **layered monolithic architecture**:

```
Browser (HTML/JS + localStorage)
    ↓ REST API / WebSocket
Controller  → URL mapping, request validation
    ↓
Service     → Business rules (OTP, limits, chat logic)
    ↓
Repository  → JPA database access
    ↓
Entity      → Hibernate ORM mapping
    ↓
MySQL (matrimony_db)
```

Security lives in `util/` (`JwtUtil`, `JwtAuthFilter`, `SecurityConfig`) and WebSocket auth in `config/`.

---

### Q3. Why monolithic and not microservices?

**Answer:** For a matrimony MVP, a monolith is simpler to develop, deploy, and debug. All features (auth, profile, chat, email) share one database and one deployment unit. Microservices would add complexity (service discovery, distributed transactions) without clear benefit at this scale. The JWT stateless design still allows future API extraction if needed.

---

### Q4. What is the difference between JPA, Hibernate, and Spring Data JPA in your project?

**Answer:**

- **JPA** = Specification/API (`@Entity`, `@Column`, `JpaRepository`)
- **Hibernate** = ORM engine that generates SQL and maps objects to tables
- **Spring Data JPA** = Repository layer — you write interfaces like `UserRepository extends JpaRepository<User, Long>`, and Spring generates query implementations

Entity classes use JPA annotations; Hibernate executes the actual SQL.

---

### Q5. What happens when the application starts?

**Answer:**

1. `MatrimonysiteApplication.main()` runs Spring Boot
2. Auto-config loads DataSource, JPA, Security, Mail, WebSocket beans
3. `application.properties` + optional `application-local.properties` load
4. Hibernate runs `ddl-auto=update` — creates/updates tables from entities
5. CommandLineRunners execute:
   - `AdminDataInitializer` — creates default admin
   - `MailStartupConfig` — logs email config status
   - `SampleProfileDataInitializer` — seeds demo profiles (if enabled)
6. Tomcat starts on port **8081**
7. WebSocket endpoint `/ws` becomes available

---

## Section 2: Database Design

### Q6. Explain your database schema / entity relationships.

**Answer:**

| Table | Purpose |
|---|---|
| `users` | Login, role, email verification OTP fields |
| `profile` | 1:1 biodata with photo/docs as BLOB |
| `education_details`, `family_details`, `horoscope_details` | Profile sections |
| `connection_requests` | PENDING / ACCEPTED / REJECTED |
| `conversations` | Chat thread between two connected users |
| `chat_messages` | Individual messages |
| `conversation_read_states` | Unread tracking per user per conversation |

**Relationships:**

- User → Profile (OneToOne)
- User → ConnectionRequests (sender/receiver)
- Accepted ConnectionRequest → Conversation (auto-created)
- Conversation → ChatMessages (OneToMany)

---

### Q7. Why store photos and PDFs as BLOB in MySQL instead of the file system?

**Answer:** Simplifies deployment — one database backup covers everything, no file path issues across environments. Trade-off: larger DB size and slower backups. For production at scale, object storage (S3) + URL in DB is often preferred.

**Where exactly are they stored?**

| What | Where |
|---|---|
| Database | `matrimony_db` |
| Table | `profile` |
| Photo column | `photo` (type: **LONGBLOB**) |
| Content type column | `photo_content_type` (e.g. `image/jpeg`, `image/png`) |
| Aadhaar PDF | `aadhaar_pdf` (LONGBLOB) |
| PAN PDF | `pan_pdf` (LONGBLOB) |

Photos are **not** saved on the file system (no `uploads/` folder). The image is stored as **raw binary bytes** (`byte[]`) inside the database row for that profile.

**Entity mapping (`Profile.java`):**

```java
@Lob
@Column(name = "photo", columnDefinition = "LONGBLOB")
@JsonIgnore
private byte[] phototype;

private String photoContentType;
```

- `@Lob` = large object (binary data)
- `@JsonIgnore` = photo bytes are **not** sent in JSON API responses (too large)

**Interview one-liner:**

> "Profile photos are stored as LONGBLOB in the MySQL `profile` table. Upload converts `MultipartFile` to bytes via JPA; display uses a separate endpoint `GET /profile/photo/{id}` that reads bytes from DB and returns them with the correct Content-Type."

---

### Q8. What is `ddl-auto=update` and is it safe for production?

**Answer:** Hibernate compares entity definitions to the DB schema and adds new columns/tables automatically. It does **not** drop existing data. It is fine for **development** but **not recommended for production** because schema changes are implicit and risky. Production should use **Flyway** or **Liquibase** migrations.

---

### Q9. How do you prevent duplicate conversations between two users?

**Answer:** When a connection is accepted, users are ordered by ID — lower ID = `userOne`, higher ID = `userTwo`. There is a **unique constraint on `(user_one_id, user_two_id)`**, so only one conversation can exist between any pair regardless of who initiated the request.

---

## Section 3: Security & JWT

### Q10. What is the difference between Authentication and Authorization?

**Answer:**

| | Authentication | Authorization |
|---|---|---|
| **Question** | **Who are you?** | **What are you allowed to do?** |
| **Purpose** | Verify identity | Check permissions |
| **When** | First (login / token check) | After identity is known |
| **Failure** | **401 Unauthorized** | **403 Forbidden** |
| **Example** | Login with email + password | Admin can delete users; normal user cannot |

**Memory trick:**
- **Authentication** = proving **identity**
- **Authorization** = checking **access / permission**

**Real-life analogy (airport):**
- **Authentication** — Security checks your passport and confirms you are *Yogita*
- **Authorization** — Boarding pass decides whether you can enter the *business lounge* or only *economy gate*

You can be authenticated (valid passport) but not authorized (no lounge access).

**In Eternal Ties project:**

**Authentication — “Who are you?”**
- Login: `POST /api/auth/login` → BCrypt checks password → JWT issued
- Every API: `JwtAuthFilter` validates `Authorization: Bearer <token>`
- Files: `JwtAuthFilter.java`, `JwtUtil.java`, `CustomUserDetailsService.java`

**Authorization — “What can you do?”**
- `SecurityConfig.java` defines URL + role rules:

| URL | Rule |
|---|---|
| `/api/auth/**` | Anyone (public) |
| `/api/conversations/**` | Logged-in user only |
| `/api/admin/**` | **ADMIN role only** |

**Scenario examples:**

| User | Action | Result |
|---|---|---|
| Not logged in | Call `/api/conversations` | **401** — authentication failed |
| Logged-in USER | Call `/api/conversations` | **Allowed** |
| Logged-in USER | Call `/api/admin/users` | **403** — authenticated but not authorized |
| Logged-in ADMIN | Call `/api/admin/users` | **Allowed** |

**Flow:**
```
Request → Authentication (JWT valid?) → Authorization (role + URL allowed?) → Controller
```

**Authorization happens at two levels in this project:**
1. **Spring Security** — URL + role (`SecurityConfig`, `hasRole("ADMIN")`)
2. **Service layer** — business rules (e.g. `ChatService` — only conversation participants can read messages)

**Interview one-liner:**

> “Authentication verifies identity — login and JWT validation in `JwtAuthFilter`. Authorization checks permissions — `SecurityConfig` uses roles like USER and ADMIN to control API access. Authentication answers ‘who are you?’; authorization answers ‘what can you do?’”

---

### Q11. Why JWT instead of session cookies?

**Answer:** **Stateless scaling** — no server-side session store. The client stores the JWT in `localStorage` and sends `Authorization: Bearer <token>` on every protected API call. Works well for API-first and future microservice extraction. Session policy is `SessionCreationPolicy.STATELESS`.

---

### Q12. Walk me through the JWT validation flow on every HTTP request.

**Answer:**

1. Browser sends: `Authorization: Bearer eyJhbGciOi...`
2. `JwtAuthFilter` reads the header
3. Strips `"Bearer "` → raw token
4. `JwtUtil.extractEmail(token)` → user email
5. `CustomUserDetailsService.loadUserByUsername(email)` → UserDetails + ROLE
6. `JwtUtil.isTokenValid(token, userDetails)` → checks email match + not expired
7. `SecurityContextHolder.setAuthentication(authToken)`
8. Request proceeds to Controller

Token contains: **subject (email)**, **iat**, **exp (24 hours)**, signed with HMAC-SHA using `jwt.secret`.

---

### Q13. Where else is JWT validated besides HTTP?

**Answer:** In `WebSocketAuthChannelInterceptor` on STOMP **CONNECT**. The frontend passes the token in connect headers:

```javascript
stompClient.connect({ Authorization: "Bearer " + token }, onConnect, onError);
```

Same validation logic as the HTTP filter.

---

### Q14. Why are HTML pages `permitAll` but APIs require authentication?

**Answer:** Pages load the UI shell (HTML/CSS/JS). JavaScript checks `localStorage.token` and calls protected APIs. Direct API access without a token returns **401 JSON**. This is a hybrid SSR + client-side auth pattern.

---

### Q15. Why BCrypt for passwords and OTP?

**Answer:** BCrypt is slow by design (salt + cost factor), which makes brute-force attacks harder. Passwords and OTPs are **never stored in plain text**. Even if the DB is compromised, hashes cannot be reversed easily.

---

### Q16. What security improvements would you make for production?

**Answer:**

1. Change `jwt.secret` to a strong 256-bit+ random key
2. Replace `ddl-auto=update` with Flyway/Liquibase
3. Use **HTTPS** everywhere
4. Consider **httpOnly cookies** instead of localStorage (reduces XSS risk)
5. Rate limit OTP resend and login endpoints
6. Use environment variables for secrets
7. Remove debug logging from `JwtAuthFilter`

---

## Section 4: Registration & Email OTP

### Q17. Explain the registration + OTP verification flow.

**Answer:**

**Registration:**

1. `POST /api/auth/register` with firstName, lastName, email, password, profileFor
2. Email normalized (trim, lowercase)
3. Check email not already registered
4. Create User with BCrypt password, `emailVerified=false`
5. Generate **6-digit OTP**, hash with BCrypt, set expiry (10 min)
6. Send OTP via Gmail SMTP
7. Return `{ needsVerification: true, email }` → redirect to `/verify-email`

**Verification:**

1. `POST /api/auth/verify-email { email, otp }`
2. Validate format, check expiry, `BCrypt.matches(inputOtp, storedHash)`
3. Set `emailVerified=true`, clear OTP fields
4. Issue JWT → store in localStorage → redirect to dashboard

---

### Q18. Why hash the OTP if it expires in 10 minutes?

**Answer:** **Defense in depth** — if the database is compromised, active OTPs are not exposed in plain text. Same principle as password hashing.

---

### Q19. What happens if OTP email fails during registration?

**Answer:** The user row is **deleted (rollback)** — registration does not succeed without email delivery. Registration requires `app.mail.enabled=true`.

---

### Q20. What is the resend OTP cooldown?

**Answer:** **60 seconds** between resend requests (`app.verification.resend-cooldown-seconds=60`). Prevents OTP spam and SMTP abuse.

---

### Q21. Why do we use two properties files (`application.properties` and `application-local.properties`)?

**Answer:** We split **shared app configuration** from **private/local secrets**.

| File | Location | In Git? | Purpose |
|---|---|---|---|
| `application.properties` | `src/main/resources/` | Yes | Default settings for all developers |
| `application-local.properties` | Project root | No (gitignored) | Personal secrets — Gmail SMTP credentials |
| `application-local.properties.example` | Project root | Yes | Template to copy (not used at runtime) |

**Why two files?**

1. **Security** — Gmail username and App Password must never be committed to Git. `application-local.properties` is listed in `.gitignore`.
2. **Per-developer config** — Each developer uses their own Gmail credentials without changing shared files.
3. **App runs without email** — `application.properties` sets `app.mail.enabled=false` by default. The app starts for login, profiles, etc.; registration/OTP works only after you create the local file.

**How they connect:**

```properties
# In application.properties
spring.config.import=optional:file:./application-local.properties
```

- **`optional:`** — App still starts if the local file is missing (no crash).
- **Override rule** — If the same key exists in both files, `application-local.properties` wins.

**What goes where:**

| `application.properties` (shared) | `application-local.properties` (private) |
|---|---|
| Port, DB URL, JWT settings | `app.mail.enabled=true` |
| Feature limits (chat, connections) | `spring.mail.username` |
| OTP expiry, admin defaults | `spring.mail.password` (Gmail App Password) |
| Generic SMTP host/port (no credentials) | `app.base-url` for your machine |

**Interview one-liner:**

> "We use two properties files to separate shared configuration from secrets. `application.properties` is committed with defaults; `application-local.properties` is gitignored and holds SMTP credentials. Spring loads it via `spring.config.import=optional:file:./application-local.properties`, so the app runs without email locally, and each developer can configure their own Gmail without exposing passwords in Git."

**Simple analogy:** `application.properties` = office rules everyone follows; `application-local.properties` = your personal locker key that only you have.

---

## Section 5: Login Flow

### Q22. Explain the login flow step by step.

**Answer:**

1. `POST /api/auth/login { email, password }`
2. `AuthenticationManager.authenticate()` → loads user, `BCrypt.matches()`
3. Bad credentials → **401 Unauthorized**
4. If email not verified → **403 Forbidden** + redirect to verify-email
5. `JwtUtil.generateToken(email)`
6. Return `AuthResponse { token, email, firstName, role, emailVerified }`
7. Frontend stores in localStorage
8. Redirect: **ADMIN** → `/admin`, **USER** → `/dashboard`

---

## Section 6: Connection Request System

### Q23. Why can't users chat directly?

**Answer:** Matrimony apps need a **consent layer** — users must accept a connection before private chat. This reduces spam and unwanted messages.

---

### Q24. What are the business rules for connection requests?

**Answer:**

| Rule | Default |
|---|---|
| Max pending outgoing requests | 2 |
| Cannot send to yourself | — |
| No duplicate PENDING/ACCEPTED to same person | — |
| On ACCEPT → conversation auto-created | — |
| On REJECT → sender can resend later | — |

---

### Q25. What happens when a connection request is accepted?

**Answer:**

1. Status → `ACCEPTED`
2. `createConversationIfMissing()` — orders users by ID, creates conversation
3. Email notification to sender
4. WebSocket event published to both users
5. Both can now chat at `/messages`

---

## Section 7: Chat & WebSocket

### Q26. How does chat work — REST vs WebSocket?

**Answer:** **Dual transport:**

- **REST** — load history, fallback send when WebSocket is down
- **WebSocket STOMP** — real-time delivery

Both paths call the same `ChatService.sendMessage()` — single source of business logic.

---

### Q27. What is the message limit and where is it enforced?

**Answer:** Default **5 messages per conversation** (`app.chat.max-messages=5`). Enforced in `ChatService.sendMessage()`:

```java
long messageCount = chatMessageRepository.countByConversation(conversation);
if (messageCount >= maxMessagesPerChat) {
    throw new IllegalArgumentException("Message limit reached...");
}
```

---

### Q28. Explain WebSocket topics in your project.

**Answer:**

| Topic | Purpose |
|---|---|
| `/topic/conversations/{id}` | New messages in a conversation |
| `/topic/conversations/{id}/meta` | Metadata updates |
| `/topic/user/{userId}/messages` | Personal inbox alerts |
| `/topic/user/{userId}/requests` | Connection request events |
| `/topic/user/{userId}/notifications` | Badge count updates |

Client sends via `/app/chat.send`; server broadcasts to topics.

---

### Q29. How are unread messages calculated?

**Answer:** Table `conversation_read_states` stores `lastReadAt` per user per conversation. **Unread = messages from the other user sent after `lastReadAt`**. Updated when user opens a conversation via `POST /api/conversations/{id}/read`.

---

### Q30. Difference between `ChatController` and `ChatWebSocketController`?

**Answer:**

- **ChatController** — REST HTTP (GET conversations, GET messages, POST send, POST read)
- **ChatWebSocketController** — STOMP handler for `/app/chat.send`

Both delegate to `ChatService` — no duplicated business logic.

---

## Section 8: Profile & Search

### Q31. How does profile search work?

**Answer:**

- Endpoint: `GET /api/profiles/search` (public)
- `ProfileSearchService` + `ProfileSpecifications` for dynamic filters (gender, age, location, caste, etc.)
- Returns paginated `ProfileCardResponse`
- Full profile details: `GET /api/profiles/{id}/full` (requires JWT)

---

### Q32. What validations exist on profile fields?

**Answer:**

| Field | Validation |
|---|---|
| mobile | 10 digits |
| pincode | 6 digits |
| aadhaarNumber | 12 digits |
| panNumber | ABCDE1234F format |
| fname, lname | Required, 2–50 chars |

Uses Spring Validation (`@Valid`, bean validation on DTOs/entities).

---

### Q33. Where are profile photos actually stored? Explain upload and display flow.

**Answer:** User profile photos are stored in the **MySQL database**, not on the file system.

**Physical storage:**

| What | Where |
|---|---|
| Database | `matrimony_db` |
| Table | `profile` |
| Column | `photo` (type: **LONGBLOB**) |
| Content type | `photo_content_type` (e.g. `image/jpeg`, `image/png`) |

---

**Upload flow:**

1. User selects photo on `profile-mgmt.html` → form sends `photoFile`
2. `ProfileController` receives `MultipartFile photo`
3. `ProfileServiceImpl.applyFiles()` converts file to bytes:

```java
if (photo != null && !photo.isEmpty()) {
    profile.setPhoto(photo.getBytes());
    profile.setPhotoContentType(photo.getContentType());
}
```

4. JPA/Hibernate saves bytes into `profile.photo` column

**Key files:** `profile-mgmt.html` → `ProfileController.java` → `ProfileServiceImpl.java` → `Profile.java`

---

**Display flow:**

1. UI requests: `GET /profile/photo/{profileId}`
2. `ProfileController.getPhoto()` loads profile from DB
3. Returns bytes with correct `Content-Type`:

```java
@GetMapping("/photo/{id}")
public ResponseEntity<byte[]> getPhoto(@PathVariable Long id) {
    Profile profile = profileService.getProfileById(id);
    if (profile == null || profile.getPhoto() == null) {
        return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(profile.getPhotoType()))
            .body(profile.getPhoto());
}
```

4. Browser renders it like a normal image:

```html
<img src="/profile/photo/5">
```

Also used in `profiles.html`, `find-matches.html`, and connection request cards via `/profile/photo/{id}`.

---

**End-to-end flow diagram:**

```
User uploads photo (profile-mgmt.html)
        ↓
ProfileController (photoFile)
        ↓
ProfileServiceImpl → photo.getBytes()
        ↓
MySQL → profile.photo (LONGBLOB)
        ↓
Browser requests GET /profile/photo/{id}
        ↓
ProfileController reads bytes from DB → returns image
```

---

**What is NOT user photo storage:**

These are decorative/static images, not user uploads:

- Landing page images (`index.html`, `login.html`) → external CDN URLs
- `src/main/resources/static/images/` → static assets like login background

---

**BLOB vs file system vs cloud storage (interview comparison):**

| Approach | Pros | Cons | When to use |
|---|---|---|---|
| **BLOB in DB** (current) | Simple deployment, one backup, no path issues | Larger DB, slower backups, not ideal at scale | Small apps, MVPs, learning projects |
| **File system** | Faster reads, smaller DB | Path issues across servers, backup complexity | Single-server deployments |
| **Cloud (S3, etc.)** | Scalable, CDN-friendly, cheap storage | Extra service, more setup | Production at scale |

**Production improvement:** Store file in S3 (or similar), save only the **URL** in `profile.photo_url` column.

---

**How to verify in MySQL:**

```sql
USE matrimony_db;
SELECT id, fname, photo_content_type, LENGTH(photo) AS photo_size_bytes
FROM profile
WHERE photo IS NOT NULL;
```

If `photo_size_bytes` > 0, the image is stored in the database.

---

**30-second interview answer:**

> "In my project, profile photos are stored as BLOB data in MySQL, in the `profile` table `photo` column. When a user uploads a file, Spring converts the `MultipartFile` to bytes and saves it with JPA. To display the photo, a separate endpoint `/profile/photo/{id}` reads the bytes from the database and returns them with the correct Content-Type. I chose database storage for simpler deployment — one backup covers everything — though in production I would move to cloud storage like S3 for better scalability."

---

## Section 9: Admin Module

### Q34. How is the admin account created?

**Answer:** `AdminDataInitializer` runs on first startup. If admin email does not exist, creates user with `ROLE_ADMIN`, `emailVerified=true` (skips OTP). Default: `admin@matrimony.com` / `Admin@123` (configurable in `application.properties`).

---

### Q35. How is admin authorization enforced?

**Answer:**

- Backend: `SecurityConfig` → `/api/admin/**` requires `hasRole("ADMIN")`
- Frontend: checks `localStorage.role === "ADMIN"` before showing admin UI

---

## Section 10: Scenario-Based Questions (Feature Working)

These questions test whether you really understand how features behave in real situations.

---

### Scenario 1: User tries to register but SMTP is not configured

**Q:** What happens?

**Answer:** Registration is blocked. `AuthController` checks `app.mail.enabled`. If false, registration fails with an error that mail must be configured. OTP verification is mandatory for normal users; without SMTP, the flow cannot complete.

---

### Scenario 2: User registers, OTP email is sent, but enters wrong OTP 3 times

**Q:** What happens?

**Answer:** Each attempt calls `POST /api/auth/verify-email`. `BCrypt.matches()` fails → error returned. OTP remains valid until **10-minute expiry**. User can use **Resend OTP** after 60-second cooldown. No automatic account lockout in current implementation (a production improvement would be rate limiting / lockout).

---

### Scenario 3: User A sends connection request to User B. User B is offline.

**Q:** How does User B know?

**Answer:**

1. **Email notification** via `EmailNotificationService.notifyConnectionRequest()`
2. When User B logs in, **WebSocket** may push to `/topic/user/{userId}/requests`
3. Dashboard shows incoming requests via `GET /api/connection-requests/incoming`
4. Badge count from `GET /api/notifications/summary`

---

### Scenario 4: User A already has 2 pending outgoing requests. Tries to send a 3rd.

**Q:** What happens?

**Answer:** `ConnectionRequestService.sendRequest()` counts pending outgoing requests. If count >= `maxPendingOutgoing` (2), throws `IllegalArgumentException`: *"You can only have 2 pending requests at a time"*. Frontend shows the error.

---

### Scenario 5: User A sent request to User B. User B rejected it. Can User A send again?

**Q:** Can User A send again?

**Answer:** **Yes.** Only PENDING and ACCEPTED block duplicate requests. REJECTED is not in `activeStatuses`, so User A can send a new request (or use resend endpoint if implemented for rejected state).

---

### Scenario 6: User A and User B are connected. User A sends 5 messages. Tries 6th message.

**Q:** What happens?

**Answer:** `ChatService.sendMessage()` counts existing messages. At 5, throws *"Message limit reached. You can send up to 5 messages in this chat."* Applies to both REST and WebSocket paths.

---

### Scenario 7: User opens chat page but WebSocket connection fails

**Q:** Can they still chat?

**Answer:** **Partially.** They can load history via `GET /api/conversations/{id}/messages`. Sending falls back to `POST /api/conversations/{id}/messages` (REST). Real-time updates and instant delivery won't work until WebSocket reconnects.

---

### Scenario 8: User C tries to read messages from User A–B conversation without being part of it

**Q:** What happens?

**Answer:** `ChatService.getConversationForUser()` verifies the logged-in user is `userOne` or `userTwo` of that conversation. If not, throws an error — **403/401-style access denied**. Cannot read others' private chats.

---

### Scenario 9: JWT expires after 24 hours while user is on `/messages`

**Q:** What happens on next API call?

**Answer:** `JwtUtil.isTokenValid()` fails (expired). `JwtAuthFilter` does not set authentication. Protected API returns **401**. Frontend should redirect to login. WebSocket may disconnect on reconnect if token is invalid.

---

### Scenario 10: Two users accept each other's requests at the same time (race condition)

**Q:** Can duplicate conversations be created?

**Answer:** Unlikely due to **unique constraint on (user_one_id, user_two_id)** and `createConversationIfMissing()` logic. One transaction wins; the other gets a constraint violation or finds existing conversation. Service should handle this gracefully (worth mentioning as a design consideration).

---

### Scenario 11: User searches profiles without logging in

**Q:** Is that allowed?

**Answer:** **Yes.** `GET /api/profiles/search` is public (`permitAll`). Basic profile cards are visible. Full profile (`/api/profiles/{id}/full`) requires JWT — sensitive details protected.

---

### Scenario 12: New user completes registration but closes browser before OTP verification. Returns next day.

**Q:** Can they log in?

**Answer:** **No.** Login checks `emailVerified`. Unverified user gets **403** and redirect to `/verify-email`. They must verify OTP (or request new OTP if expired) before login succeeds.

---

### Scenario 13: Admin creates a user via admin panel

**Q:** Does admin-created user need OTP?

**Answer:** Admin users skip email verification (`emailVerified=true` on creation). Regular self-registration requires OTP. Admin role also skips verification on default admin account.

---

### Scenario 14: User A sends chat message. User B has tab open but on dashboard, not messages page.

**Q:** How does User B get notified?

**Answer:**

1. WebSocket → `/topic/user/{userId}/messages` and `/topic/user/{userId}/notifications`
2. `notifications.js` updates badge counts and document title `(3) Eternal Ties`
3. Browser push notification (if permission granted)
4. Email if recipient is considered offline

---

### Scenario 15: User uploads 50MB photo for profile

**Q:** Will it work?

**Answer:** Yes, within limits: `spring.servlet.multipart.max-file-size=50MB`, `max-request-size=100MB`. Photo stored as **LONGBLOB** in `profile` table. Served via `GET /profile/photo/{id}`.

---

## Section 11: Technical Deep-Dive Questions

### Q36. What is `@Transactional` and where do you use it?

**Answer:** Ensures a group of DB operations succeed or fail together. Used on service classes like `ConnectionRequestService`, `ChatService`, `EmailVerificationService`. If an exception occurs, changes roll back. `readOnly=true` on query methods for optimization.

---

### Q37. What is `@Async` used for?

**Answer:** On `MatrimonysiteApplication` with `@EnableAsync`. Email sending runs asynchronously so SMTP latency does not block HTTP response (e.g., after connection request or chat message).

---

### Q38. Explain DTO vs Entity — why both?

**Answer:**

- **Entity** — maps to DB tables, may contain sensitive fields (password hash, OTP hash)
- **DTO** — API contract; only expose safe fields in responses (`AuthResponse`, `ProfileCardResponse`, `ChatMessageResponse`)

Prevents leaking internal data and decouples API from schema changes.

---

### Q39. What design pattern is used in Repository layer?

**Answer:** **Repository pattern** via Spring Data JPA. Interfaces extend `JpaRepository`; Spring provides CRUD and custom query methods. Specifications pattern used in `ProfileSpecifications` for dynamic search queries.

---

### Q40. How does Spring Security filter chain work in your app?

**Answer:**

1. Request hits `SecurityFilterChain`
2. CSRF disabled (stateless JWT API)
3. CORS configured
4. `JwtAuthFilter` runs before `UsernamePasswordAuthenticationFilter`
5. `authorizeHttpRequests` rules applied
6. If authenticated/authorized → controller; else 401/403

---

## Section 12: Quick Rapid Fire Reference

| Question | One-line Answer |
|---|---|
| Port number? | 8081 |
| DB name? | matrimony_db (MySQL port 3307) |
| JWT expiry? | 24 hours (86400000 ms) |
| OTP expiry? | 10 minutes |
| Max pending requests? | 2 |
| Max chat messages? | 5 |
| WebSocket endpoint? | `/ws` |
| STOMP send destination? | `/app/chat.send` |
| Password encoder? | BCrypt |
| ORM? | Hibernate via Spring Data JPA |
| Frontend? | Thymeleaf + Tailwind CDN + vanilla JS |
| Token storage? | localStorage |
| Admin default email? | admin@matrimony.com |
| Two properties files? | `application.properties` (shared) + `application-local.properties` (secrets, gitignored) |
| Authentication vs Authorization? | AuthN = who you are (login/JWT); AuthZ = what you can do (roles/URL rules) |
| Profile photo storage? | MySQL `profile.photo` column (LONGBLOB); served via `GET /profile/photo/{id}` |
| Photo upload max size? | 50MB (`spring.servlet.multipart.max-file-size`) |

---

## Interview Tips

1. **Start with the user journey** — register → OTP → profile → search → connect → chat.
2. **Mention trade-offs** — BLOB vs file system, JWT in localStorage vs cookies, monolith vs microservices.
3. **Know your key files** — `AuthController`, `JwtAuthFilter`, `ConnectionRequestService`, `ChatService`, `WebSocketConfig`.
4. **For scenario questions** — trace the flow: **Frontend → Controller → Service → Repository → DB**, plus email/WebSocket side effects.
5. **Admit production gaps honestly** — rate limiting, Flyway migrations, httpOnly cookies — and say how you'd fix them.

---

## Related Documentation

| Document | Description |
|---|---|
| `Eternal-Ties-Project-KT-Documentation.md` | Full knowledge transfer document |
| `Chat-Feature-Documentation.md` | Chat & WebSocket deep dive |
| `SMTP-Email-Feature-Documentation.md` | Email OTP & SMTP configuration |
| `LeetCode-Interview-Prep-Questions.md` | Most asked LeetCode problems + 4-day plan |

---

**End of Document**

*Eternal Ties Matrimony Site — Java Full Stack Interview Questions v1.0*
