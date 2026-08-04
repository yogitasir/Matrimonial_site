# Eternal Ties — Matrimony Site
## Complete Knowledge Transfer (KT) Session Document

**Project:** Eternal Ties Matrimony Web Application  
**Document Type:** Technical Knowledge Transfer  
**Audience:** Development Team, New Joiners, Interview Preparation  
**Version:** 1.0  
**Date:** August 2026  

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [System Requirements](#2-system-requirements)
3. [Technology Stack & Versions](#3-technology-stack--versions)
4. [Project Folder Structure](#4-project-folder-structure)
5. [Application Architecture](#5-application-architecture)
6. [Application Startup Flow](#6-application-startup-flow)
7. [Database Connectivity](#7-database-connectivity)
8. [Database Design](#8-database-design)
9. [JWT Authentication — Deep Dive](#9-jwt-authentication--deep-dive)
10. [Registration + SMTP Email OTP Flow](#10-registration--smtp-email-otp-flow)
11. [Login Flow](#11-login-flow)
12. [Connection Request System](#12-connection-request-system)
13. [Chat Messaging System](#13-chat-messaging-system)
14. [Real-Time Notifications](#14-real-time-notifications)
15. [Profile Management Module](#15-profile-management-module)
16. [Admin Module](#16-admin-module)
17. [Complete User Journey](#17-complete-user-journey)
18. [API Endpoint Reference](#18-api-endpoint-reference)
19. [How to Run Locally](#19-how-to-run-locally)
20. [Interview Questions & Answers](#20-interview-questions--answers)
21. [File-to-Feature Quick Reference](#21-file-to-feature-quick-reference)
22. [Production Security Notes](#22-production-security-notes)

---

## 1. Project Overview

**Eternal Ties** is a full-stack matrimony web application where users can:

- Register and verify email via **6-digit OTP**
- Log in with **JWT (stateless) authentication**
- Create and manage detailed profiles (personal, education, family, horoscope)
- Search and browse matches
- Send **connection requests** (limited pending requests)
- Chat after connection is **accepted** (limited messages per conversation)
- Receive real-time updates via **WebSocket (STOMP)**
- Get email notifications for OTP, connection requests, and chat messages

**Architecture style:** Monolithic Spring Boot backend + Thymeleaf/HTML frontend (server-rendered pages with JavaScript calling REST APIs).

**Application URL:** `http://localhost:8081`

**Brand name in emails/UI:** Eternal Ties

---

## 2. System Requirements

| Requirement | Version / Detail |
|---|---|
| Java JDK | 17 |
| Spring Boot | 4.1.0 |
| Maven | 3.9.16 (via wrapper) |
| MySQL | 8.x (configured on port 3307) |
| Browser | Modern browser with localStorage + WebSocket support |
| SMTP (optional but required for registration) | Gmail SMTP + App Password |
| RAM | Minimum 4 GB recommended for development |
| IDE | IntelliJ IDEA / VS Code / Cursor |

---

## 3. Technology Stack & Versions

| Technology | Purpose | Version |
|---|---|---|
| Spring Boot | Core framework | 4.1.0 |
| Spring Security | Authentication + authorization | Managed by Boot parent |
| Spring Data JPA | Database ORM abstraction | Managed by Boot parent |
| Hibernate | JPA implementation (ORM engine) | Managed by Boot parent |
| Spring Web MVC | REST + page controllers | Managed by Boot parent |
| Thymeleaf | Server-side HTML templates | Managed by Boot parent |
| Spring WebSocket + STOMP | Real-time chat/notifications | Managed by Boot parent |
| Spring Mail | SMTP email sending | Managed by Boot parent |
| MySQL Connector/J | JDBC driver | Managed by Boot parent |
| JJWT | JWT create/validate | 0.12.6 |
| Lombok | Boilerplate reduction | Managed by Boot parent |
| BCrypt | Password + OTP hashing | Via Spring Security |
| Validation | Bean validation on DTOs/entities | spring-boot-starter-validation |
| Frontend | Tailwind CSS (CDN), SockJS, STOMP.js | CDN libraries |

### Important Distinctions (Interview Points)

- **JPA** = Specification/API (interfaces like `@Entity`, `JpaRepository`)
- **Hibernate** = Actual ORM engine that generates SQL and maps objects to tables
- **Spring Data JPA** = Repository layer on top of Hibernate — you write interfaces, Spring generates queries

---

## 4. Project Folder Structure

```
matrimonysite/
├── pom.xml                              # Maven dependencies & build config
├── application-local.properties         # Local secrets (SMTP) — gitignored
├── application-local.properties.example # Template for local config
│
├── src/main/java/com/matrimony/site/
│   ├── MatrimonysiteApplication.java    # Entry point (@SpringBootApplication)
│   │
│   ├── config/                          # Startup & infrastructure config
│   │   ├── AdminDataInitializer.java    # Creates default admin on first run
│   │   ├── MailStartupConfig.java       # Warns if email not configured
│   │   ├── SampleProfileDataInitializer.java
│   │   ├── SampleProfileDetailsInitializer.java
│   │   ├── EmailVerificationBackfill.java
│   │   ├── WebSocketConfig.java         # STOMP broker + /ws endpoint
│   │   └── WebSocketAuthChannelInterceptor.java  # JWT on WebSocket CONNECT
│   │
│   ├── controller/                      # HTTP layer (REST + page routes)
│   │   ├── AuthController.java          # /api/auth/*
│   │   ├── ChatController.java          # /api/conversations/*
│   │   ├── ChatWebSocketController.java # /app/chat.send
│   │   ├── ConnectionRequestController.java
│   │   ├── ProfileController.java       # /profile/*
│   │   ├── PublicProfileController.java # /api/profiles/search
│   │   ├── UserController.java          # /api/user/me
│   │   ├── NotificationController.java
│   │   ├── AdminUserController.java
│   │   ├── AdminPageController.java
│   │   ├── HomeController.java          # Page routes (/, /login, etc.)
│   │   ├── DashboardController.java
│   │   ├── ProfilePageController.java
│   │   ├── EducationDetailController.java
│   │   ├── FamilyDetailController.java
│   │   ├── HoroscopeDetailController.java
│   │   └── MailStatusController.java
│   │
│   ├── dto/                             # Request/Response objects (API contracts)
│   ├── entity/                          # JPA database tables (@Entity)
│   ├── repository/                      # Spring Data JPA interfaces
│   ├── serviceImpl/                     # Business logic services
│   ├── specification/                   # Dynamic query specs (profile search)
│   └── util/                            # Security + JWT utilities
│       ├── SecurityConfig.java
│       ├── JwtUtil.java
│       ├── JwtAuthFilter.java
│       ├── CustomUserDetailsService.java
│       └── ProfileUtil.java
│
└── src/main/resources/
    ├── application.properties           # DB, JWT, mail, app limits
    ├── templates/                       # HTML pages (Thymeleaf)
    │   ├── index.html                   # Landing page
    │   ├── login.html                   # Login + Register
    │   ├── verify-email.html            # OTP verification
    │   ├── dashboard.html               # User dashboard
    │   ├── profile-mgmt.html            # Profile CRUD
    │   ├── profiles.html                # Profile listing
    │   ├── find-matches.html            # Search profiles
    │   ├── messages.html                # Chat UI
    │   ├── view-profile.html            # View another user's profile
    │   ├── admin.html                   # Admin panel
    │   ├── profile.html
    │   └── success_story.html
    └── static/js/
        └── notifications.js             # Shared WebSocket notification badges
```

### Layer Responsibilities

```
Browser (HTML/JS)
    ↓ HTTP / WebSocket
Controller  → validates request, maps URLs
    ↓
Service     → business rules (OTP, chat limits, connection rules)
    ↓
Repository  → database queries (JPA)
    ↓
Entity      → table mapping (Hibernate)
    ↓
MySQL Database (matrimony_db)
```

---

## 5. Application Architecture

The application follows a **classic Spring Boot layered architecture**:

| Layer | Package | Responsibility |
|---|---|---|
| Presentation | `controller/` + `templates/` | REST APIs, page routing, Thymeleaf HTML |
| Business | `serviceImpl/` | Core logic, validation, transactions |
| Persistence | `repository/` + `entity/` | Database access via JPA/Hibernate |
| Security | `util/` + `config/` | JWT, Spring Security, WebSocket auth |
| DTO | `dto/` | Data transfer between layers |
| Config | `config/` | Startup runners, WebSocket, mail setup |

**Communication patterns:**
- **Synchronous:** REST API (fetch/AJAX from frontend)
- **Asynchronous:** WebSocket STOMP (real-time chat, notifications)
- **Background:** `@Async` email sending

---

## 6. Application Startup Flow

**Step-by-step on `SpringApplication.run()`:**

1. `MatrimonysiteApplication.main()` starts Spring Boot
2. Auto-configuration loads beans (DataSource, JPA, Security, Mail, WebSocket)
3. `application.properties` is loaded
4. Optional `application-local.properties` is imported (SMTP credentials)
5. Hibernate runs with `ddl-auto=update` — creates/updates MySQL tables from entities
6. CommandLineRunners execute:
   - `AdminDataInitializer` — creates admin if not exists
   - `MailStartupConfig` — logs email configuration status
   - `SampleProfileDataInitializer` — seeds demo profiles (if enabled)
7. Tomcat starts on port **8081**
8. WebSocket endpoint `/ws` becomes available

**Entry point file:** `src/main/java/com/matrimony/site/MatrimonysiteApplication.java`

Annotations:
- `@SpringBootApplication` — enables component scan, auto-config
- `@EnableAsync` — enables async email sending

---

## 7. Database Connectivity

### Configuration (application.properties)

```properties
spring.datasource.url=jdbc:mysql://localhost:3307/matrimony_db
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
```

### How Connectivity Works

1. Spring Boot auto-configures a `DataSource` from the above properties
2. Hibernate (JPA provider) reads `@Entity` classes and syncs schema to MySQL
3. Repository interfaces extend `JpaRepository<Entity, Long>` — Spring generates SQL
4. `@Transactional` on services manages commit/rollback

### Connection Flow

```
Application Start
    → DataSource bean created (JDBC URL + credentials)
    → EntityManagerFactory (Hibernate) initialized
    → Repositories wired with EntityManager
    → Ready for CRUD operations
```

**Note:** `ddl-auto=update` is suitable for development only. Production should use Flyway or Liquibase migrations.

---

## 8. Database Design

### Entity Relationship Overview

```
USERS (1) ──────── (0..1) PROFILE
  │
  ├── (1..*) EDUCATION_DETAILS
  ├── (1..*) FAMILY_DETAILS
  ├── (1..*) HOROSCOPE_DETAILS
  │
  ├── (0..*) CONNECTION_REQUESTS (as sender)
  ├── (0..*) CONNECTION_REQUESTS (as receiver)
  │
  ├── (0..*) CHAT_MESSAGES (as sender)
  └── (0..*) CONVERSATION_READ_STATES

CONNECTION_REQUESTS (1) ──── (0..1) CONVERSATIONS
CONVERSATIONS (1) ──── (*) CHAT_MESSAGES
```

### Table Summary

| Table Name | Entity Class | Purpose |
|---|---|---|
| `users` | User | Login account, role, email verification OTP fields |
| `profile` | Profile | Main biodata (1:1 with user), photo & documents as BLOB |
| `education_details` | EducationDetail | Education and career information |
| `family_details` | FamilyDetail | Family background details |
| `horoscope_details` | HoroscopeDetail | Astrology/kundli data and PDF |
| `connection_requests` | ConnectionRequest | Match interest requests (PENDING/ACCEPTED/REJECTED) |
| `conversations` | Conversation | Chat thread between two connected users |
| `chat_messages` | ChatMessage | Individual chat messages |
| `conversation_read_states` | ConversationReadState | Unread message tracking per user per conversation |

### Key User Entity Fields

| Field | Type | Purpose |
|---|---|---|
| id | Long (PK) | Auto-generated primary key |
| email | String (unique) | Login identifier |
| password | String | BCrypt hashed password |
| role | Enum (USER/ADMIN) | Authorization role |
| emailVerified | Boolean | Whether OTP verification completed |
| emailOtpHash | String | BCrypt hash of current OTP |
| emailOtpExpiresAt | DateTime | OTP expiry timestamp |
| emailOtpSentAt | DateTime | Last OTP send time (for cooldown) |
| profileFor | Enum | MYSELF, SON, DAUGHTER, SIBLING, FRIEND |

### Key Profile Entity Fields

- Personal: fname, lname, gender, caste, dob, height, weight, mobile
- Address: addressLine1, city, district, state, country, pincode
- Documents: aadhaarNumber, panNumber, aadhaarPdf (BLOB), panPdf (BLOB)
- Photo: phototype (BLOB), photoContentType

---

## 9. JWT Authentication — Deep Dive

### What JWT Solves

Spring Security is configured as **stateless** — no HTTP session cookies. After login, the client stores a JWT in `localStorage` and sends it on every protected API call:

```
Authorization: Bearer <token>
```

### Key Files

| File | Location | Role |
|---|---|---|
| JwtUtil.java | util/ | Creates and validates JWT tokens |
| JwtAuthFilter.java | util/ | Intercepts every HTTP request, reads Bearer token |
| CustomUserDetailsService.java | util/ | Loads user from DB by email for Spring Security |
| SecurityConfig.java | util/ | Defines URL access rules, filter chain |

### JWT Token Structure

- **Subject (sub):** User email address
- **Issued At (iat):** Token creation time
- **Expiration (exp):** 24 hours (86400000 ms from jwt.expiration)
- **Signature:** HMAC-SHA using jwt.secret key

### JWT Generation (JwtUtil.java)

```java
public String generateToken(String email) {
    return Jwts.builder()
            .subject(email)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expiration))
            .signWith(getSigningKey())
            .compact();
}
```

### JWT Validation Flow (Every Protected Request)

```
1. Browser sends: Authorization: Bearer eyJhbGciOi...
2. JwtAuthFilter reads header
3. Strips "Bearer " prefix → raw token
4. JwtUtil.extractEmail(token) → user@email.com
5. CustomUserDetailsService.loadUserByUsername(email) → UserDetails + ROLE_USER
6. JwtUtil.isTokenValid(token, userDetails) → checks email match + not expired
7. SecurityContextHolder.setAuthentication(authToken)
8. Request proceeds to Controller with authenticated user
```

### JwtAuthFilter Logic Summary

```
IF Authorization header starts with "Bearer "
    → Extract token
    → Extract email from token
    IF email valid AND not already authenticated
        → Load UserDetails from DB
        → Validate token
        → Set SecurityContext authentication
ALWAYS continue filter chain (permit or deny handled by SecurityConfig)
```

### Security Configuration Rules (SecurityConfig.java)

| URL Pattern | Access |
|---|---|
| /api/auth/** | Public (register, login, verify) |
| /api/profiles/** (search) | Public |
| /api/profiles/*/full | Authenticated |
| /api/connection-requests/** | Authenticated |
| /api/conversations/** | Authenticated |
| /api/notifications/** | Authenticated |
| /api/admin/** | ROLE_ADMIN |
| /api/user/** | Authenticated |
| /profile/**, /api/education/**, etc. | Authenticated |
| /, /login, /dashboard, /messages | Public (page shell) |
| /ws/** | Public (JWT validated on STOMP CONNECT) |
| /css/**, /js/**, /images/** | Public static assets |

**Session policy:** `SessionCreationPolicy.STATELESS` — no server-side sessions.

### Frontend Token Storage (login.html)

After successful login or OTP verification:

```javascript
localStorage.setItem("token", data.token);
localStorage.setItem("email", data.email);
localStorage.setItem("firstName", data.firstName);
localStorage.setItem("role", data.role);
```

All protected API calls:

```javascript
headers: { "Authorization": "Bearer " + localStorage.getItem("token") }
```

### WebSocket JWT Authentication

File: `WebSocketAuthChannelInterceptor.java`

On STOMP CONNECT command:
1. Reads token from `Authorization: Bearer ...` or `token` header
2. Validates JWT same as HTTP filter
3. Sets authenticated user on WebSocket session

Frontend connection:

```javascript
stompClient.connect({ Authorization: "Bearer " + token }, onConnect, onError);
```

---

## 10. Registration + SMTP Email OTP Flow

### Business Rules

- Registration **requires** mail configured (`app.mail.enabled=true`)
- OTP is **6 digits**, expires in **10 minutes**
- OTP stored as **BCrypt hash** (never plain text in database)
- Resend cooldown: **60 seconds** between OTP requests
- Admin users skip email verification
- If OTP email fails during registration → user row is **deleted** (rollback)

### Registration Flow (Step by Step)

```
STEP 1: User fills register form on login.html
STEP 2: POST /api/auth/register { firstName, lastName, email, password, profileFor }
STEP 3: AuthController checks mail is configured
STEP 4: Normalize email (trim, lowercase)
STEP 5: Check email not already registered
STEP 6: Create User entity:
        - password = BCrypt.encode(rawPassword)
        - role = USER
        - emailVerified = false
STEP 7: Save user to MySQL
STEP 8: EmailVerificationService.sendVerificationOtp(user):
        - Generate random 6-digit OTP
        - Hash OTP with BCrypt → save to emailOtpHash
        - Set emailOtpExpiresAt = now + 10 minutes
        - Set emailOtpSentAt = now
        - EmailNotificationService sends OTP via Gmail SMTP
STEP 9: Response: { needsVerification: true, email }
STEP 10: Redirect to /verify-email?email=...
```

### OTP Verification Flow

```
STEP 1: User enters 6-digit OTP on verify-email.html
STEP 2: POST /api/auth/verify-email { email, otp }
STEP 3: EmailVerificationService.verifyEmail():
        - Find user by email
        - Validate OTP format (6 digits)
        - Check OTP not expired
        - BCrypt.matches(inputOtp, storedHash)
        - Set emailVerified = true
        - Clear OTP fields
STEP 4: AuthController.buildAuthResponse() → JWT token
STEP 5: Store token in localStorage
STEP 6: Redirect to /dashboard
```

### Resend OTP Flow

```
POST /api/auth/resend-email-otp { email }
→ Check 60-second cooldown
→ Generate new OTP, hash, save
→ Send new email
```

### SMTP Configuration (Local Development)

1. Copy `application-local.properties.example` to `application-local.properties`
2. Configure Gmail App Password (not regular Gmail password)
3. Set properties:

```properties
app.mail.enabled=true
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=YOUR_GMAIL@gmail.com
spring.mail.password=YOUR_GMAIL_APP_PASSWORD
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
app.base-url=http://localhost:8081
```

4. Restart application

### Key Service Files

| File | Purpose |
|---|---|
| EmailVerificationService.java | OTP generate, validate, resend logic |
| EmailNotificationService.java | SMTP email sending (OTP, connection, chat) |
| MailStartupConfig.java | Logs warning if email disabled |
| MailStatusController.java | GET /api/auth/mail-status endpoint |

### Email Types Sent

| Event | Method | Recipient |
|---|---|---|
| Registration OTP | sendVerificationOtp() | New user |
| Connection request | notifyConnectionRequest() | Receiver |
| Request accepted | notifyRequestAccepted() | Sender |
| Request rejected | notifyRequestRejected() | Sender |
| New chat message | notifyNewChatMessage() | Recipient |

---

## 11. Login Flow

### Step-by-Step

```
1. User enters email + password on login.html
2. POST /api/auth/login { email, password }
3. AuthController normalizes email
4. AuthenticationManager.authenticate(email, password)
   → CustomUserDetailsService loads user from DB
   → BCrypt.matches(rawPassword, storedHash)
5. If bad credentials → 401 Unauthorized
6. Check emailVerificationService.isVerificationRequired(user)
   → If not verified → 403 Forbidden + redirect to verify-email
7. JwtUtil.generateToken(email)
8. Return AuthResponse { token, email, firstName, role, emailVerified }
9. Frontend stores in localStorage
10. Redirect: ADMIN → /admin, USER → /dashboard
```

### AuthResponse DTO Fields

| Field | Description |
|---|---|
| token | JWT string |
| email | User email |
| firstName | Display name |
| role | USER or ADMIN |
| emailVerified | Boolean |

---

## 12. Connection Request System

### Purpose

Users cannot chat directly. They must first send a connection request, which the other user accepts or rejects.

### Business Rules

| Rule | Config Key | Default |
|---|---|---|
| Max pending outgoing requests | app.connection.max-pending-outgoing | 2 |
| Max messages per chat | app.chat.max-messages | 5 |

Additional rules:
- Cannot send request to yourself
- Cannot send duplicate PENDING or ACCEPTED request to same person
- On ACCEPT → conversation auto-created
- On REJECT → sender can resend later

### Connection Request Status Enum

- **PENDING** — Waiting for receiver action
- **ACCEPTED** — Connection established, chat enabled
- **REJECTED** — Receiver declined

### Flow Diagram (Text)

```
Find Matches Page
    → User clicks "Send Connection Request"
    → POST /api/connection-requests { profileId, message }
    → ConnectionRequestService.sendRequest()
        → Validate limits and duplicates
        → Save request (PENDING)
        → Send email notification
        → Publish WebSocket event to receiver
    → Receiver sees request on Dashboard
    → POST /api/connection-requests/{id}/accept OR /reject
    → If ACCEPT:
        → Status = ACCEPTED
        → createConversationIfMissing()
        → Email + WebSocket notification to sender
    → Both users can now chat at /messages
```

### Key Files

| File | Purpose |
|---|---|
| ConnectionRequestService.java | Business logic |
| ConnectionRequestController.java | REST endpoints |
| ConnectionRequest.java | Entity |
| ConnectionRequestRepository.java | DB queries |

### Conversation Creation Logic

When request is accepted, users are ordered by ID (lower ID = userOne) to prevent duplicate conversations:

```
userOne = user with smaller ID
userTwo = user with larger ID
Unique constraint on (user_one_id, user_two_id)
```

---

## 13. Chat Messaging System

### Overview

Chat uses **dual transport**:
1. **REST API** — load message history, fallback send when WebSocket down
2. **WebSocket STOMP** — real-time message delivery

### Prerequisites

- Connection request must be **ACCEPTED**
- Conversation must exist (auto-created on accept)
- Message count must be below limit (default: 5)

### Architecture Components

| Component | Role |
|---|---|
| WebSocketConfig.java | Registers /ws endpoint, enables STOMP broker |
| ChatWebSocketController.java | Handles /app/chat.send messages |
| ChatController.java | REST endpoints for conversations/messages |
| ChatService.java | Business logic, limits, unread counts |
| ChatEventPublisher.java | Broadcasts to WebSocket topics + email |
| messages.html | Chat UI frontend |

### WebSocket Topics

| Topic | Purpose |
|---|---|
| /topic/conversations/{id} | New messages in a conversation |
| /topic/conversations/{id}/meta | Conversation metadata updates |
| /topic/user/{userId}/messages | Personal message inbox |
| /topic/user/{userId}/requests | Connection request updates |
| /topic/user/{userId}/notifications | Badge count updates |

### Sending a Message (WebSocket Path)

```
1. User types message in messages.html
2. Frontend: stompClient.send("/app/chat.send", {}, JSON.stringify({ conversationId, content }))
3. ChatWebSocketController.sendChatMessage() receives payload
4. Resolves user from Principal (JWT-authenticated email)
5. ChatService.sendMessage() validates and saves to chat_messages table
6. ChatEventPublisher.publishChatMessage():
   → Broadcast to /topic/conversations/{id}
   → Broadcast to /topic/user/{recipientId}/messages
   → Send email notification if recipient offline
   → Update notification badge counts
7. Both users' UIs update in real time
```

### Sending a Message (REST Fallback)

```
POST /api/conversations/{id}/messages
Headers: Authorization: Bearer <token>
Body: { "content": "Hello!" }
→ Same ChatService logic
→ Returns ChatMessageResponse JSON
```

### Loading Conversations and Messages

```
GET /api/conversations              → List all user's chats
GET /api/conversations/{id}/messages → Message history
POST /api/conversations/{id}/read   → Mark as read
```

### Message Limit Enforcement

In ChatService.sendMessage():

```
messageCount = chatMessageRepository.countByConversation(conversation)
IF messageCount >= maxMessagesPerChat (5)
    → Throw IllegalArgumentException
    → Frontend shows "Message limit reached"
```

### Unread Message Tracking

- Table: `conversation_read_states`
- Fields: user_id, conversation_id, last_read_at
- Unread count = messages sent after last_read_at by other user
- Updated when user opens a conversation

---

## 14. Real-Time Notifications

### Shared Module

File: `src/main/resources/static/js/notifications.js`  
Global object: `window.EternalNotifications`

### Features

- Badge counts on navigation (messages, requests, total)
- Browser push notifications (with permission)
- Document title update: `(3) Eternal Ties`
- WebSocket subscription for live updates

### Notification Summary

```
GET /api/notifications/summary
Response: {
  unreadMessages: 2,
  pendingIncomingRequests: 1,
  totalBadgeCount: 3
}
```

Calculated by NotificationService:
- unreadMessages = ChatService.getTotalUnreadCount()
- pendingIncomingRequests = count of PENDING incoming connection requests

### WebSocket Subscriptions (notifications.js)

```
/topic/user/{userId}/notifications  → Badge updates
/topic/user/{userId}/requests       → Connection request events
/topic/user/{userId}/messages       → New message alerts
```

---

## 15. Profile Management Module

### Profile Sections

| Section | Entity | API Base | Page |
|---|---|---|---|
| Personal biodata + photo + docs | Profile | /profile/* | profile-mgmt.html |
| Education & career | EducationDetail | /api/education/* | profile-mgmt.html |
| Family background | FamilyDetail | /api/family/* | profile-mgmt.html |
| Horoscope/kundli | HoroscopeDetail | /api/horoscope/* | profile-mgmt.html |

### Key Design Points

- Profile has **OneToOne** relationship with User
- Photos and PDFs stored as **LONGBLOB** in MySQL (not file system)
- Photo served via `GET /profile/photo/{id}` (public endpoint)
- Full profile for connected users: `GET /api/profiles/{profileId}/full` (authenticated)

### Profile Search

- Endpoint: `GET /api/profiles/search`
- Controller: PublicProfileController
- Service: ProfileSearchService
- Uses ProfileSpecifications for dynamic filtering (gender, age, location, caste, etc.)
- Sample profiles seeded on startup if `app.sample-profiles.enabled=true`

### Profile Validation Examples

| Field | Validation |
|---|---|
| mobile | 10 digits |
| pincode | 6 digits |
| aadhaarNumber | 12 digits |
| panNumber | ABCDE1234F format |
| fname, lname | Required, 2-50 chars |

---

## 16. Admin Module

### Default Admin Account

Created once on first startup by AdminDataInitializer:

| Field | Value |
|---|---|
| Email | admin@matrimony.com |
| Password | Admin@123 |
| Role | ADMIN |
| Email verified | true (skips OTP) |

Configurable via application.properties:
```properties
app.admin.email=admin@matrimony.com
app.admin.password=Admin@123
```

### Admin Capabilities

- Admin page: `/admin` (admin.html)
- User management API: `/api/admin/users` (CRUD)
- Requires JWT with ROLE_ADMIN
- Frontend checks `localStorage.role === "ADMIN"`

---

## 17. Complete User Journey (Happy Path)

```
1. Visit homepage (/)
2. Click Login/Register → /login
3. Register with email, password, profileFor
4. Receive OTP email → /verify-email
5. Enter OTP → verified → JWT issued
6. Redirect to /dashboard
7. Complete profile at /profile-mgmt
   (personal, education, family, horoscope)
8. Browse matches at /find-matches
9. Send connection request to a profile
10. Other user accepts request on their dashboard
11. Conversation created automatically
12. Chat at /messages (max 5 messages)
13. Receive real-time notifications via WebSocket
```

---

## 18. API Endpoint Reference

### Authentication

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | /api/auth/register | Public | Register new user |
| POST | /api/auth/login | Public | Login, get JWT |
| POST | /api/auth/verify-email | Public | Verify OTP |
| POST | /api/auth/resend-email-otp | Public | Resend OTP |
| GET | /api/auth/mail-status | Public | Check mail config |

### User

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | /api/user/me | JWT | Current user info |

### Profiles

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | /api/profiles/search | Public | Search profiles |
| GET | /api/profiles/{id}/full | JWT | Full profile details |
| POST | /profile/save | JWT | Save profile |
| GET | /profile/me | JWT | Own profile |
| GET | /profile/photo/{id} | Public | Profile photo |

### Connection Requests

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | /api/connection-requests | JWT | Send request |
| POST | /api/connection-requests/resend | JWT | Resend after reject |
| GET | /api/connection-requests/incoming | JWT | Incoming pending |
| GET | /api/connection-requests/outgoing | JWT | Outgoing pending |
| POST | /api/connection-requests/{id}/accept | JWT | Accept request |
| POST | /api/connection-requests/{id}/reject | JWT | Reject request |
| GET | /api/connection-requests/stats | JWT | Connection stats |

### Chat

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | /api/conversations | JWT | List conversations |
| GET | /api/conversations/{id}/messages | JWT | Message history |
| POST | /api/conversations/{id}/messages | JWT | Send message (REST) |
| POST | /api/conversations/{id}/read | JWT | Mark as read |
| STOMP | /app/chat.send | JWT on CONNECT | Send message (WebSocket) |

### Notifications

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | /api/notifications/summary | JWT | Badge counts |

### Admin

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | /api/admin/users | ADMIN | List users |
| POST | /api/admin/users | ADMIN | Create user |
| PUT | /api/admin/users/{id} | ADMIN | Update user |
| DELETE | /api/admin/users/{id} | ADMIN | Delete user |

### Page Routes (HTML)

| URL | Template | Description |
|---|---|---|
| / | index.html | Landing page |
| /login | login.html | Login & Register |
| /verify-email | verify-email.html | OTP verification |
| /dashboard | dashboard.html | User dashboard |
| /profile-mgmt | profile-mgmt.html | Profile management |
| /find-matches | find-matches.html | Search matches |
| /messages | messages.html | Chat |
| /view-profile | view-profile.html | View profile |
| /admin | admin.html | Admin panel |

---

## 19. How to Run Locally

### Prerequisites Setup

```bash
# 1. Install Java 17, Maven, MySQL 8

# 2. Start MySQL on port 3307
# Create database:
CREATE DATABASE matrimony_db;

# 3. Configure email (required for registration)
# Copy application-local.properties.example to application-local.properties
# Fill in Gmail SMTP credentials and set app.mail.enabled=true

# 4. Run application
./mvnw spring-boot:run
# OR run MatrimonysiteApplication from IDE

# 5. Open browser
http://localhost:8081
```

### Demo Script for KT Session

1. Show homepage → explain landing page
2. Register new user → show OTP email
3. Verify OTP → show JWT in localStorage (DevTools)
4. Complete profile → show BLOB photo upload
5. Search matches → send connection request
6. Login as second user → accept request
7. Open messages → send chat → show WebSocket live update
8. Show admin login → user management

---

## 20. Interview Questions & Answers

**Q: Why JWT instead of session cookies?**  
A: Stateless scaling — no server-side session store needed. Frontend stores token and sends Authorization header. Suitable for SPA/API and microservices architecture.

**Q: Where is JWT validated?**  
A: JwtAuthFilter for HTTP requests; WebSocketAuthChannelInterceptor for STOMP CONNECT on WebSocket.

**Q: Why hash OTP if it expires in 10 minutes?**  
A: Defense in depth — even if database is compromised, active OTPs are not exposed in plain text.

**Q: Why are HTML pages permitAll but APIs authenticated?**  
A: Pages load the UI shell; JavaScript checks localStorage.token and calls protected APIs. Direct API access without token returns 401 JSON.

**Q: How does Hibernate relate to JPA in this project?**  
A: Entity classes use JPA annotations (@Entity, @Column); Hibernate is the provider that generates SQL and manages the persistence context.

**Q: What happens on app restart with ddl-auto=update?**  
A: Hibernate compares entity definitions to DB schema and adds new columns/tables. It does not drop existing data.

**Q: Where is the chat message limit enforced?**  
A: ChatService.sendMessage() counts existing messages in the conversation before saving a new one.

**Q: How are unread messages calculated?**  
A: conversation_read_states stores lastReadAt per user per conversation. Unread = messages from other user sent after lastReadAt.

**Q: Why store photos as BLOB instead of file system?**  
A: Simplifies deployment (single DB backup), avoids file path issues across environments. Trade-off: larger DB size.

**Q: What is the difference between ChatController and ChatWebSocketController?**  
A: ChatController handles REST HTTP requests; ChatWebSocketController handles STOMP messages for real-time delivery. Both call the same ChatService.

---

## 21. File-to-Feature Quick Reference

| Feature | Start Reading From |
|---|---|
| JWT Authentication | JwtUtil.java → JwtAuthFilter.java → SecurityConfig.java |
| Register / Login | AuthController.java → login.html |
| Email OTP | EmailVerificationService.java → EmailNotificationService.java → verify-email.html |
| Connection Requests | ConnectionRequestService.java → ConnectionRequestController.java |
| Chat (REST) | ChatController.java → ChatService.java |
| Chat (WebSocket) | WebSocketConfig.java → ChatWebSocketController.java → messages.html |
| Notifications | ChatEventPublisher.java → NotificationService.java → notifications.js |
| Profile CRUD | ProfileController.java → ProfileServiceImpl.java → profile-mgmt.html |
| Profile Search | PublicProfileController.java → ProfileSearchService.java → ProfileSpecifications.java |
| Database Entities | entity/*.java |
| Database Queries | repository/*.java |
| Admin | AdminDataInitializer.java → AdminUserController.java → admin.html |
| Startup Config | MatrimonysiteApplication.java → config/*.java |

---

## 22. Production Security Notes

1. **Change jwt.secret** to a strong 256-bit+ random key — never use default value
2. **Replace ddl-auto=update** with Flyway or Liquibase database migrations
3. **Never commit** application-local.properties (already gitignored)
4. **Use HTTPS** in production for all traffic
5. **Consider httpOnly cookies** instead of localStorage for JWT (reduces XSS risk)
6. **Remove debug logging** from JwtAuthFilter (System.out.println statements)
7. **Rate limit** OTP resend and login endpoints
8. **Use environment variables** for secrets instead of properties files
9. **Enable SQL logging** only in dev (`spring.jpa.show-sql=false` in prod)
10. **Regular dependency updates** for Spring Boot and JJWT security patches

---

## Appendix A: application.properties Reference

```properties
spring.application.name=matrimony site
server.port=8081

# JWT
jwt.secret=ChangeThisToALong256BitMinimumSecretKeyForProductionUse123456
jwt.expiration=86400000

# Database
spring.datasource.url=jdbc:mysql://localhost:3307/matrimony_db
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update

# Admin defaults
app.admin.email=admin@matrimony.com
app.admin.password=Admin@123

# Feature limits
app.connection.max-pending-outgoing=2
app.chat.max-messages=5

# Email OTP
app.verification.otp-expiry-minutes=10
app.verification.resend-cooldown-seconds=60
app.mail.enabled=false
app.base-url=http://localhost:8081

# Sample data
app.sample-profiles.enabled=true
```

---

## Appendix B: Maven Dependencies Summary (pom.xml)

```xml
spring-boot-starter-security
spring-boot-starter-data-jpa
spring-boot-starter-webmvc
spring-boot-starter-thymeleaf
spring-boot-starter-websocket
spring-boot-starter-mail
spring-boot-starter-validation
mysql-connector-j
jjwt-api, jjwt-impl, jjwt-jackson (0.12.6)
lombok
```

---

**End of Document**

*Eternal Ties Matrimony Site — Knowledge Transfer Documentation v1.0*
