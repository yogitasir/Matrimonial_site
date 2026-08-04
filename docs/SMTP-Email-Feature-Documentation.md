# Eternal Ties — SMTP & Email Feature Documentation

**Module:** Email verification (OTP), SMTP configuration, and notification emails  
**SMTP Provider:** Gmail (smtp.gmail.com:587 with STARTTLS)  
**Spring Dependency:** `spring-boot-starter-mail`  
**Core Library:** `JavaMailSender` (Spring Mail)

---

## Table of Contents

1. [Feature Overview](#1-feature-overview)
2. [Two Types of Email in This Project](#2-two-types-of-email-in-this-project)
3. [All Related Files](#3-all-related-files)
4. [SMTP Configuration Setup](#4-smtp-configuration-setup)
5. [Database Fields for Email Verification](#5-database-fields-for-email-verification)
6. [Stage-by-Stage Flow (End to End)](#6-stage-by-stage-flow-end-to-end)
7. [Stage 1 — Application Startup & Mail Check](#7-stage-1--application-startup--mail-check)
8. [Stage 2 — User Registration](#8-stage-2--user-registration)
9. [Stage 3 — OTP Generation & Storage](#9-stage-3--otp-generation--storage)
10. [Stage 4 — SMTP Email Sent (Verification OTP)](#10-stage-4--smtp-email-sent-verification-otp)
11. [Stage 5 — User Enters OTP on verify-email Page](#11-stage-5--user-enters-otp-on-verify-email-page)
12. [Stage 6 — OTP Validation & Account Activation](#12-stage-6--otp-validation--account-activation)
13. [Stage 7 — Resend OTP Flow](#13-stage-7--resend-otp-flow)
14. [Stage 8 — Login Blocked Until Verified](#14-stage-8--login-blocked-until-verified)
15. [Notification Emails (Non-OTP)](#15-notification-emails-non-otp)
16. [send() vs sendOrThrow() — Two Email Sending Modes](#16-send-vs-sendorthrow--two-email-sending-modes)
17. [REST API Reference](#17-rest-api-reference)
18. [DTOs (Data Transfer Objects)](#18-dtos-data-transfer-objects)
19. [Security Design](#19-security-design)
20. [Key Code Walkthrough by File](#20-key-code-walkthrough-by-file)
21. [Common Errors & Messages](#21-common-errors--messages)
22. [How to Configure Gmail SMTP (Step by Step)](#22-how-to-configure-gmail-smtp-step-by-step)
23. [How to Test Email Feature Manually](#23-how-to-test-email-feature-manually)
24. [Quick Reference — File & Call Chain Map](#24-quick-reference--file--call-chain-map)

---

## 1. Feature Overview

The email system in Eternal Ties handles:

| Type | Purpose | Must Succeed? |
|---|---|---|
| **Verification OTP** | Confirm user owns the email during registration | Yes — registration fails if email not sent |
| **Connection request** | Notify receiver someone wants to connect | No — logged if fails, app continues |
| **Request accepted/rejected** | Notify sender of connection status | No — async, non-blocking |
| **New chat message** | Notify recipient of new message | No — async, non-blocking |

**Technology stack:**

```
Spring Boot Mail Starter
    └── JavaMailSender (auto-configured bean)
            └── Gmail SMTP (smtp.gmail.com:587)
                    └── SimpleMailMessage (plain text emails)
```

**OTP rules:**

- 6-digit numeric code
- Expires in **10 minutes**
- Stored as **BCrypt hash** in database (never plain text)
- Resend cooldown: **60 seconds**
- Admin users skip verification
- Demo accounts (`@matrimony.demo`) auto-verified on startup

---

## 2. Two Types of Email in This Project

### Type A — Strict Email (Registration OTP)

- Uses `sendOrThrow()` method
- If SMTP fails → user account is **deleted** (rollback)
- Registration returns HTTP 500
- User cannot proceed without receiving OTP

### Type B — Notification Email (Optional)

- Uses `send()` method with `@Async`
- If SMTP fails → warning logged, app continues
- Used for: connection requests, chat messages, accept/reject

```
Registration OTP     → sendOrThrow()  → MUST work
Notifications        → send() @Async  → nice-to-have
```

---

## 3. All Related Files

### Configuration Files

| File | Location | Role |
|---|---|---|
| `application.properties` | src/main/resources/ | Default mail settings, OTP expiry, feature flag |
| `application-local.properties` | project root (gitignored) | Gmail username + App Password (secrets) |
| `application-local.properties.example` | project root | Template for developers to copy |

### Backend — Java Services

| File | Package | Role |
|---|---|---|
| `EmailVerificationService.java` | serviceImpl/ | OTP generate, validate, resend, verify logic |
| `EmailNotificationService.java` | serviceImpl/ | All SMTP sending (OTP + notifications) |
| `MailStartupConfig.java` | config/ | Logs mail status on app startup |
| `EmailVerificationBackfill.java` | config/ | Auto-verifies admin + demo accounts on startup |
| `AdminDataInitializer.java` | config/ | Creates admin with emailVerified=true |

### Backend — Controllers

| File | Endpoints | Role |
|---|---|---|
| `AuthController.java` | `/api/auth/register`, `/login`, `/verify-email`, `/resend-email-otp` | Auth + verification API |
| `MailStatusController.java` | `/api/auth/mail-status` | Check if SMTP is configured |
| `HomeController.java` | `/verify-email` | Serves verify-email.html page |

### Backend — Entity & Repository

| File | Role |
|---|---|
| `User.java` | Stores emailVerified, OTP hash, expiry, sentAt fields |
| `UserRepository.java` | findByEmail, existsByEmail, find unverified users |

### Backend — DTOs

| File | Role |
|---|---|
| `RegisterRequest.java` | Registration form data |
| `VerifyEmailRequest.java` | `{ email, otp }` for verification |
| `ResendEmailOtpRequest.java` | `{ email }` for resend |
| `AuthResponse.java` | JWT + user info after verify/login |
| `LoginRequest.java` | Login credentials |

### Backend — Callers of EmailNotificationService

| File | Method Called | When |
|---|---|---|
| `EmailVerificationService.java` | `sendVerificationOtp()` | After registration / resend OTP |
| `ConnectionRequestService.java` | `notifyConnectionRequest()` | Connection request sent |
| `ConnectionRequestService.java` | `notifyRequestAccepted()` | Request accepted |
| `ConnectionRequestService.java` | `notifyRequestRejected()` | Request rejected |
| `ChatEventPublisher.java` | `notifyNewChatMessage()` | New chat message sent |

### Frontend

| File | Role |
|---|---|
| `login.html` | Register form → calls `/api/auth/register`; login redirects if unverified |
| `verify-email.html` | OTP input page → calls `/verify-email` and `/resend-email-otp` |

### Maven Dependency

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

### Application Entry

```java
// MatrimonysiteApplication.java
@EnableAsync  // Required for @Async email notifications
```

---

## 4. SMTP Configuration Setup

### application.properties (committed — no secrets)

```properties
# Import local secrets file (optional)
spring.config.import=optional:file:./application-local.properties

# OTP settings
app.verification.otp-expiry-minutes=10
app.verification.resend-cooldown-seconds=60
app.base-url=http://localhost:8081

# Mail feature flag (default OFF)
app.mail.enabled=false
app.mail.from-name=Eternal Ties

# Gmail SMTP defaults
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

### application-local.properties (gitignored — your secrets)

```properties
app.mail.enabled=true
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=YOUR_GMAIL@gmail.com
spring.mail.password=YOUR_GMAIL_APP_PASSWORD
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
app.base-url=http://localhost:8081
```

### How Spring Boot Auto-Configures Mail

When `spring.mail.username` and `spring.mail.password` are set:

1. Spring Boot reads mail properties
2. Auto-creates `JavaMailSender` bean
3. `EmailNotificationService` injects it via `@Autowired(required = false)`
4. If not configured → `mailSender` is null → emails logged to console only

### isMailConfigured() Check

```java
// EmailVerificationService.java
public boolean isMailConfigured() {
    return mailEnabled && mailUsername != null && !mailUsername.isBlank();
}
```

Both conditions required:
- `app.mail.enabled=true`
- `spring.mail.username` is set

---

## 5. Database Fields for Email Verification

**Table:** `users`

| Column | Java Field | Type | Purpose |
|---|---|---|---|
| email_verified | emailVerified | Boolean | true = account activated |
| email_verified_at | emailVerifiedAt | DateTime | When verification completed |
| email_otp_hash | emailOtpHash | String | BCrypt hash of current OTP |
| email_otp_expires_at | emailOtpExpiresAt | DateTime | OTP expiry (now + 10 min) |
| email_otp_sent_at | emailOtpSentAt | DateTime | Last OTP send time (for cooldown) |

**Security notes:**
- OTP plain text is **never stored** in DB
- OTP fields are `@JsonIgnore` — never exposed in API responses
- After verification, all OTP fields are cleared (set to null)

**User entity snippet:**

```java
@Column(nullable = false)
private Boolean emailVerified = false;

private LocalDateTime emailVerifiedAt;

@JsonIgnore
private String emailOtpHash;

@JsonIgnore
private LocalDateTime emailOtpExpiresAt;

@JsonIgnore
private LocalDateTime emailOtpSentAt;
```

---

## 6. Stage-by-Stage Flow (End to End)

```
STAGE 1: App starts → MailStartupConfig logs mail status
              ↓
STAGE 2: User fills register form on login.html
              ↓
STAGE 3: POST /api/auth/register → user saved (emailVerified=false)
              ↓
STAGE 4: EmailVerificationService.generateOtp() → BCrypt hash saved to DB
              ↓
STAGE 5: EmailNotificationService.sendVerificationOtp() → Gmail SMTP sends email
              ↓
STAGE 6: User redirected to /verify-email?email=...
              ↓
STAGE 7: User enters 6-digit OTP from email inbox
              ↓
STAGE 8: POST /api/auth/verify-email → validate OTP → emailVerified=true
              ↓
STAGE 9: JWT token issued → redirect to /dashboard
              ↓
STAGE 10: User can now login normally
```

---

## 7. Stage 1 — Application Startup & Mail Check

### MailStartupConfig.java

Runs on every app start as a `CommandLineRunner`.

**If mail disabled (`app.mail.enabled=false`):**

```
======================================================
EMAIL IS DISABLED — verification links are NOT sent.
To receive real emails on your Gmail inbox:
  1. Open: application-local.properties (project root)
  2. Set spring.mail.username=your@gmail.com
  3. Set spring.mail.password=your Gmail App Password
  4. Set app.mail.enabled=true
  5. Restart this application
======================================================
```

**If enabled but username empty:**

```
app.mail.enabled=true but spring.mail.username is empty!
Add your Gmail address in application-local.properties
```

**If properly configured:**

```
Email sending ENABLED — verification links will be sent from your@gmail.com
```

### EmailVerificationBackfill.java

On startup, auto-verifies existing accounts that should skip OTP:

```java
private boolean shouldAutoVerify(User user) {
    if (user.getRole() == Role.ADMIN) return true;
    return email != null && email.endsWith("@matrimony.demo");
}
```

Clears OTP fields and sets `emailVerified=true`.

### AdminDataInitializer.java

Creates default admin with verification already done:

```java
admin.setEmailVerified(true);
admin.setEmailVerifiedAt(LocalDateTime.now());
// No OTP needed for admin
```

---

## 8. Stage 2 — User Registration

### Frontend — login.html

```javascript
async function handleRegister() {
    const response = await fetch(`${API_BASE}/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ firstName, lastName, email, password, profileFor })
    });

    if (!response.ok) { showError(...); return; }

    localStorage.setItem("pendingVerificationEmail", email);
    window.location.href = `/verify-email?email=${encodeURIComponent(email)}`;
}
```

### Backend — AuthController.register()

**Step-by-step:**

```java
@PostMapping("/register")
public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

    // STEP 1: Block registration if mail not configured
    if (!emailVerificationService.isMailConfigured()) {
        return 503 SERVICE_UNAVAILABLE
            "Email verification is not configured. Contact administrator."
    }

    // STEP 2: Normalize and check duplicate email
    String email = normalizeEmail(request.getEmail());  // trim + lowercase
    if (userRepository.existsByEmail(email)) {
        return 400 "Email already registered"
    }

    // STEP 3: Create user with emailVerified = false
    User user = new User();
    user.setEmail(email);
    user.setPassword(passwordEncoder.encode(request.getPassword()));
    user.setRole(Role.USER);
    user.setEmailVerified(false);
    userRepository.save(user);

    // STEP 4: Send OTP — if fails, DELETE user (rollback)
    try {
        emailVerificationService.sendVerificationOtp(user);
    } catch (Exception ex) {
        userRepository.delete(user);   // rollback registration
        return 500 "Could not send verification OTP..."
    }

    // STEP 5: Success response
    return 200 {
        "message": "Registration successful. Enter the 6-digit OTP sent to your email.",
        "email": email,
        "needsVerification": true
    }
}
```

**Important:** Registration is **atomic with OTP send**. If email fails, no orphan user account remains.

---

## 9. Stage 3 — OTP Generation & Storage

**File:** `EmailVerificationService.java` → `sendVerificationOtp()`

### Full Method Flow

```java
public void sendVerificationOtp(User user) {

    // 1. Ensure SMTP is configured
    ensureMailConfigured();

    // 2. Skip if already verified
    if (user.getEmailVerified() == true) return;

    // 3. Enforce 60-second resend cooldown
    if (user.getEmailOtpSentAt() != null
            && user.getEmailOtpSentAt().plusSeconds(60).isAfter(now)) {
        throw "Please wait before requesting a new OTP"
    }

    // 4. Generate 6-digit OTP
    String otp = generateOtp();  // SecureRandom → "482913"

    // 5. Hash OTP with BCrypt (same encoder as passwords)
    user.setEmailOtpHash(passwordEncoder.encode(otp));
    user.setEmailOtpExpiresAt(now.plusMinutes(10));
    user.setEmailOtpSentAt(now);
    userRepository.save(user);

    // 6. Send plain OTP via email (only place OTP exists in plain text)
    emailNotificationService.sendVerificationOtp(user, otp);
}
```

### OTP Generation

```java
private String generateOtp() {
    int value = RANDOM.nextInt(1_000_000);  // 0 to 999999
    return String.format("%06d", value);     // always 6 digits: "000042"
}
```

Uses `SecureRandom` — cryptographically secure random number generator.

### What Gets Stored in DB

```
email_otp_hash     = "$2a$10$xyz..."  (BCrypt of "482913")
email_otp_expires_at = 2026-08-03 12:44:00
email_otp_sent_at    = 2026-08-03 12:34:00
email_verified       = false
```

---

## 10. Stage 4 — SMTP Email Sent (Verification OTP)

**File:** `EmailNotificationService.java` → `sendVerificationOtp()`

### Email Content Built

```java
public void sendVerificationOtp(User user, String otp) {
    // Build verification page link with email in query param
    String verifyPageLink = baseUrl + "/verify-email?email="
            + URLEncoder.encode(user.getEmail(), UTF_8);

    String subject = "Your Eternal Ties verification code";

    String body = """
            Hello %s,

            Your email verification code is:

            %s

            Enter this code on the verification page to activate your account:
            %s

            This code expires in 10 minutes and can only be used for this email address.

            If you did not create an account, ignore this email.

            — Eternal Ties Team
            """.formatted(user.getFirstName(), otp, verifyPageLink);

    sendOrThrow(user.getEmail(), subject, body);  // strict send
}
```

### Actual SMTP Send (sendOrThrow)

```java
private void sendOrThrow(String to, String subject, String body) {
    SimpleMailMessage message = new SimpleMailMessage();
    message.setFrom("Eternal Ties <your@gmail.com>");   // fromName + fromEmail
    message.setTo(to);                                   // user's email
    message.setSubject(subject);
    message.setText(body);
    mailSender.send(message);   // → Gmail SMTP → user's inbox
}
```

### SMTP Connection Details

```
Host:     smtp.gmail.com
Port:     587
Auth:     true (username + App Password)
TLS:      STARTTLS enabled and required
From:     Eternal Ties <your@gmail.com>
To:       user@example.com
```

---

## 11. Stage 5 — User Enters OTP on verify-email Page

**Route:** `GET /verify-email` → `verify-email.html`  
**Controller:** `HomeController.verifyEmail()`

### Page Load Logic

```javascript
// Read email from URL or localStorage
const email = params.get("email") || localStorage.getItem("pendingVerificationEmail");

if (!email) window.location.href = "/login";  // redirect if no email

document.getElementById("email-display").textContent = email;
localStorage.setItem("pendingVerificationEmail", email);
```

### OTP Input Validation (Frontend)

```javascript
// HTML input constraints
<input id="otp" type="text" inputmode="numeric" maxlength="6" pattern="[0-9]{6}" required>

// JavaScript validation before API call
if (!/^\d{6}$/.test(otp)) {
    showError("Please enter the 6-digit OTP from your email.");
    return;
}
```

### Submit OTP

```javascript
async function handleVerify(event) {
    const response = await fetch("/api/auth/verify-email", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, otp })
    });
    // On success: store JWT + redirect to dashboard
}
```

---

## 12. Stage 6 — OTP Validation & Account Activation

**Endpoint:** `POST /api/auth/verify-email`  
**Controller:** `AuthController.verifyEmail()`  
**Service:** `EmailVerificationService.verifyEmail()`

### Controller

```java
@PostMapping("/verify-email")
public ResponseEntity<?> verifyEmail(@RequestBody VerifyEmailRequest request) {
    User user = emailVerificationService.verifyEmail(request.getEmail(), request.getOtp());
    return ResponseEntity.ok(buildAuthResponse(user));  // returns JWT token
}
```

### Service — verifyEmail()

```java
public User verifyEmail(String email, String otp) {
    User user = userRepository.findByEmail(normalizeEmail(email))
            .orElseThrow(() -> "Account not found");

    if (user.getEmailVerified()) return user;  // already verified

    validateOtp(user, otp);
    return markVerified(user);
}
```

### validateOtp() — All Checks

```java
private void validateOtp(User user, String otp) {
    // Check 1: OTP not blank
    if (otp == null || otp.isBlank()) → "OTP is required"

    // Check 2: Must be exactly 6 digits
    if (!otp.trim().matches("\\d{6}")) → "OTP must be a 6-digit number"

    // Check 3: OTP exists in DB
    if (user.getEmailOtpHash() == null) → "No OTP found. Please request a new one."

    // Check 4: Not expired
    if (user.getEmailOtpExpiresAt().isBefore(now)) → "OTP has expired."

    // Check 5: BCrypt match
    if (!passwordEncoder.matches(otp, user.getEmailOtpHash()))
        → "Invalid OTP. Check the code sent to your email."
}
```

### markVerified() — Activate Account

```java
private User markVerified(User user) {
    user.setEmailVerified(true);
    user.setEmailVerifiedAt(LocalDateTime.now());
    user.setEmailOtpHash(null);        // clear OTP data
    user.setEmailOtpExpiresAt(null);
    user.setEmailOtpSentAt(null);
    return userRepository.save(user);
}
```

### JWT Issued After Verification

```java
private AuthResponse buildAuthResponse(User user) {
    String token = jwtUtil.generateToken(user.getEmail());
    return new AuthResponse(token, user.getEmail(), user.getFirstName(),
                            user.getRole().name(), true);
}
```

Frontend stores token and redirects to dashboard — **no need to login again**.

---

## 13. Stage 7 — Resend OTP Flow

**Endpoint:** `POST /api/auth/resend-email-otp`  
**Frontend:** "Resend OTP" button on verify-email.html

### Frontend

```javascript
async function resendOtp() {
    const response = await fetch("/api/auth/resend-email-otp", {
        method: "POST",
        body: JSON.stringify({ email })
    });
    // Shows success or error message
}
```

### Backend

```java
@PostMapping("/resend-email-otp")
public ResponseEntity<?> resendEmailOtp(@RequestBody ResendEmailOtpRequest request) {
    emailVerificationService.resendVerificationOtp(request.getEmail());
    return ok("A new OTP has been sent to your registered email address.");
}

// Service
public void resendVerificationOtp(String email) {
    User user = findByEmail(email);
    if (user.getEmailVerified()) throw "Email is already verified";
    sendVerificationOtp(user);  // generates NEW OTP, replaces old hash
}
```

**Resend rules:**
- Must wait 60 seconds between resends
- Old OTP becomes invalid (new hash overwrites old)
- New 10-minute expiry starts

---

## 14. Stage 8 — Login Blocked Until Verified

If user tries to login before verifying email:

### AuthController.login()

```java
// Password is correct, but check verification
if (emailVerificationService.isVerificationRequired(user)) {
    return 403 FORBIDDEN {
        "message": "Please verify your email with the OTP sent to your inbox before logging in.",
        "needsVerification": true,
        "email": user.getEmail()
    }
}
```

### isVerificationRequired()

```java
public boolean isVerificationRequired(User user) {
    if (user.getRole() == Role.ADMIN) return false;  // admin skips
    return !user.getEmailVerified();
}
```

### Frontend Handling — login.html

```javascript
if (!response.ok) {
    if (data.needsVerification) {
        localStorage.setItem("pendingVerificationEmail", data.email);
        window.location.href = `/verify-email?email=${encodeURIComponent(data.email)}`;
        return;
    }
}
```

User is automatically redirected to OTP page if they try to login unverified.

---

## 15. Notification Emails (Non-OTP)

These use `@Async send()` — failure does not break the app.

### 1. Connection Request Sent

**Triggered by:** `ConnectionRequestService.sendRequest()`  
**Method:** `notifyConnectionRequest(sender, receiver)`

```
To:      receiver's email
Subject: "Priya sent you a connection request"
Body:    Sender name + link to dashboard
```

### 2. Connection Request Accepted

**Triggered by:** `ConnectionRequestService.acceptRequest()`  
**Method:** `notifyRequestAccepted(sender, receiver)`

```
To:      sender's email (person who sent request)
Subject: "Rahul accepted your connection request"
Body:    Receiver name + link to /messages
```

### 3. Connection Request Rejected

**Triggered by:** `ConnectionRequestService.rejectRequest()`  
**Method:** `notifyRequestRejected(sender, receiver)`

```
To:      sender's email
Subject: "Update on your connection request"
Body:    Receiver name + link to /find-matches
```

### 4. New Chat Message

**Triggered by:** `ChatEventPublisher.publishChatMessage()`  
**Method:** `notifyNewChatMessage(recipient, sender, preview)`

```
To:      recipient's email
Subject: "New message from Priya"
Body:    Message preview (max 80 chars) + link to /messages
```

All notification methods are `@Async` — run in background thread pool.

---

## 16. send() vs sendOrThrow() — Two Email Sending Modes

### send() — Soft Send (Notifications)

```java
@Async
private void send(String to, String subject, String body) {
    if (!mailEnabled || mailSender == null) {
        log.info("[Email notification -> {}] Subject: {} | Body: {}", to, subject, body);
        return;  // just log, don't crash
    }
    try {
        mailSender.send(message);
        log.info("Email sent to {}", to);
    } catch (Exception ex) {
        log.warn("Failed to send email to {}: {}", to, ex.getMessage());
        // swallow error — app continues
    }
}
```

### sendOrThrow() — Strict Send (OTP)

```java
private void sendOrThrow(String to, String subject, String body) {
    if (mailSender == null || fromEmail.isBlank()) {
        throw new IllegalStateException("Email is enabled but SMTP is not configured...");
    }
    try {
        mailSender.send(message);
    } catch (Exception ex) {
        throw new IllegalStateException("Failed to send verification email: " + ex.getMessage(), ex);
        // propagates up → AuthController deletes user account
    }
}
```

| Method | Used For | On Failure |
|---|---|---|
| `send()` | Notifications | Log warning, continue |
| `sendOrThrow()` | Registration OTP | Throw exception, rollback user |

---

## 17. REST API Reference

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register + send OTP email |
| POST | `/api/auth/verify-email` | Public | Verify OTP → get JWT |
| POST | `/api/auth/resend-email-otp` | Public | Resend OTP to email |
| POST | `/api/auth/login` | Public | Login (blocked if unverified) |
| GET | `/api/auth/mail-status` | Public | Check SMTP configuration status |
| GET | `/verify-email` | Public | OTP verification page (HTML) |

### Mail Status API Response

**GET /api/auth/mail-status**

```json
{
  "mailEnabled": true,
  "smtpConfigured": true,
  "fromEmail": "your@gmail.com",
  "readyToSend": true,
  "hint": "Real verification emails will be sent to users."
}
```

When not configured:

```json
{
  "mailEnabled": false,
  "smtpConfigured": false,
  "fromEmail": "",
  "readyToSend": false,
  "hint": "Edit application-local.properties in the project root..."
}
```

---

## 18. DTOs (Data Transfer Objects)

### RegisterRequest (Registration Input)

```java
public class RegisterRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private ProfileFor profileFor;  // MYSELF, SON, DAUGHTER, SIBLING, FRIEND
}
```

### VerifyEmailRequest (OTP Verification Input)

```java
public class VerifyEmailRequest {
    private String email;
    private String otp;   // 6-digit string e.g. "482913"
}
```

### ResendEmailOtpRequest (Resend Input)

```java
public class ResendEmailOtpRequest {
    private String email;
}
```

### AuthResponse (Returned after verify/login)

```java
public class AuthResponse {
    private String token;         // JWT
    private String email;
    private String firstName;
    private String role;          // USER or ADMIN
    private boolean emailVerified;
}
```

---

## 19. Security Design

### Why OTP is BCrypt Hashed

```
Plain OTP "482913" → BCrypt → "$2a$10$N9qo8uLOickgx2ZMRZoMye..."
```

Even if database is compromised:
- Attacker cannot read active OTP
- Same security level as password storage

### OTP Never in API Response

All OTP fields on `User` entity have `@JsonIgnore`:
- `emailOtpHash`
- `emailOtpExpiresAt`
- `emailOtpSentAt`

### OTP Plain Text Only in Email

The plain OTP exists in memory only during:
1. `generateOtp()` → immediately passed to email service
2. Email body construction → sent via SMTP
3. Never logged, never stored, never returned in API

### Registration Rollback on Email Failure

```java
try {
    emailVerificationService.sendVerificationOtp(user);
} catch (Exception ex) {
    userRepository.delete(user);  // no partial account
}
```

### Admin & Demo Bypass

| Account Type | Verification Required? | How |
|---|---|---|
| Regular USER | Yes | Must verify OTP |
| ADMIN | No | Created with emailVerified=true |
| @matrimony.demo | No | Auto-verified by EmailVerificationBackfill |

### Auth Endpoints are Public

```java
// SecurityConfig.java
.requestMatchers("/api/auth/**").permitAll()
```

Register, verify, resend do not need JWT — user doesn't have token yet.

---

## 20. Key Code Walkthrough by File

### EmailVerificationService.java — OTP Brain

| Method | Visibility | What It Does |
|---|---|---|
| `sendVerificationOtp(user)` | public | Generate OTP, hash, save, trigger email |
| `verifyEmail(email, otp)` | public | Find user, validate OTP, mark verified |
| `resendVerificationOtp(email)` | public | Find unverified user, call sendVerificationOtp |
| `isVerificationRequired(user)` | public | Returns true if USER and not verified |
| `isMailConfigured()` | public | Checks app.mail.enabled + username set |
| `markVerified(user)` | private | Set verified=true, clear OTP fields |
| `validateOtp(user, otp)` | private | 5 validation checks on OTP |
| `generateOtp()` | private | SecureRandom 6-digit code |
| `ensureMailConfigured()` | private | Throws if mail not set up |
| `normalizeEmail(email)` | private | trim + lowercase |

### EmailNotificationService.java — SMTP Sender

| Method | Async? | Send Mode | Trigger |
|---|---|---|---|
| `sendVerificationOtp(user, otp)` | No | sendOrThrow | Registration / resend |
| `notifyConnectionRequest()` | Yes | send | Connection request sent |
| `notifyRequestAccepted()` | Yes | send | Request accepted |
| `notifyRequestRejected()` | Yes | send | Request rejected |
| `notifyNewChatMessage()` | Yes | send | Chat message sent |
| `send(to, subject, body)` | Yes | soft | Internal — notifications |
| `sendOrThrow(to, subject, body)` | No | strict | Internal — OTP |

### AuthController.java — API Gateway

| Endpoint | Service Called | On Success | On Failure |
|---|---|---|---|
| POST /register | sendVerificationOtp | Redirect to verify page | 503/400/500 |
| POST /verify-email | verifyEmail | JWT + dashboard | 400 bad OTP |
| POST /resend-email-otp | resendVerificationOtp | "OTP sent" message | 400/500 |
| POST /login | isVerificationRequired | JWT + dashboard | 403 if unverified |

### MailStatusController.java — Diagnostics

```java
@GetMapping("/mail-status")
public Map<String, Object> mailStatus() {
    boolean configured = mailUsername != null && !mailUsername.isBlank();
    return Map.of(
        "mailEnabled", mailEnabled,
        "smtpConfigured", configured,
        "fromEmail", configured ? mailUsername : "",
        "readyToSend", mailEnabled && configured,
        "hint", "..."
    );
}
```

Use this endpoint to verify SMTP is working before testing registration.

### MailStartupConfig.java — Startup Logger

Single purpose: print clear instructions in console if mail is not configured. Helps developers know immediately why registration fails.

### EmailVerificationBackfill.java — Data Migration Helper

Runs once on startup. Finds all unverified users and auto-verifies admin/demo accounts that existed before email verification was added.

---

## 21. Common Errors & Messages

| Error Message | HTTP | Cause | Fix |
|---|---|---|---|
| `"Email verification is not configured. Contact administrator."` | 503 | app.mail.enabled=false | Set up application-local.properties |
| `"Email already registered"` | 400 | Duplicate email | Use different email or login |
| `"Could not send verification OTP..."` | 500 | SMTP send failed | Check Gmail App Password |
| `"Please wait before requesting a new OTP"` | 400 | Resend within 60 seconds | Wait and retry |
| `"OTP must be a 6-digit number"` | 400 | Invalid OTP format | Enter exactly 6 digits |
| `"OTP has expired. Please request a new one."` | 400 | OTP older than 10 min | Click Resend OTP |
| `"Invalid OTP. Check the code sent to your email."` | 400 | Wrong OTP entered | Re-check email inbox |
| `"No OTP found for this email."` | 400 | OTP fields cleared/expired | Click Resend OTP |
| `"Please verify your email before logging in."` | 403 | Login before verification | Go to /verify-email |
| `"Email is already verified"` | 400 | Resend on verified account | Just login normally |

---

## 22. How to Configure Gmail SMTP (Step by Step)

### Step 1 — Enable 2-Factor Authentication on Gmail

Go to Google Account → Security → 2-Step Verification → Enable

### Step 2 — Generate App Password

Google Account → Security → App Passwords → Generate for "Mail"

Copy the 16-character password (e.g. `abcd efgh ijkl mnop`)

### Step 3 — Create Local Properties File

```bash
# In project root
copy application-local.properties.example application-local.properties
```

### Step 4 — Fill in Credentials

```properties
app.mail.enabled=true
spring.mail.username=yourname@gmail.com
spring.mail.password=abcdefghijklmnop
app.base-url=http://localhost:8081
```

### Step 5 — Restart Application

Watch console for:
```
Email sending ENABLED — verification links will be sent from yourname@gmail.com
```

### Step 6 — Verify Configuration

```
GET http://localhost:8081/api/auth/mail-status
```

Expected: `"readyToSend": true`

---

## 23. How to Test Email Feature Manually

### Test 1 — Mail Status

```
GET /api/auth/mail-status
→ readyToSend should be true
```

### Test 2 — Full Registration + OTP Flow

```
1. Open http://localhost:8081/login
2. Switch to Register tab
3. Fill: name, email (use real email you can access), password
4. Click Register
5. Check Gmail inbox for "Your Eternal Ties verification code"
6. Copy 6-digit OTP from email
7. On /verify-email page → enter OTP → Verify
8. Should redirect to /dashboard with JWT in localStorage
```

### Test 3 — Login Block Before Verification

```
1. Register but do NOT verify
2. Try to login with same credentials
3. Should redirect to /verify-email (403 response)
```

### Test 4 — Resend OTP

```
1. On verify-email page → click "Resend OTP"
2. Wait for new email (old OTP now invalid)
3. Enter new OTP → should verify successfully
```

### Test 5 — OTP Expiry

```
1. Register and wait 11 minutes
2. Try old OTP → "OTP has expired"
3. Click Resend → enter new OTP → success
```

### Test 6 — Resend Cooldown

```
1. Click Resend OTP
2. Immediately click again → "Please wait before requesting a new OTP"
3. Wait 60 seconds → resend works
```

### Test 7 — Notification Email

```
1. Register and verify two users
2. User A sends connection request to User B
3. Check User B's inbox for connection request email
4. User B accepts → check User A's inbox for acceptance email
5. Send chat message → check recipient inbox for message email
```

### Verify in Database

```sql
-- Check user verification status
SELECT email, email_verified, email_verified_at,
       email_otp_hash, email_otp_expires_at
FROM users WHERE email = 'test@example.com';

-- After verification: email_verified=1, OTP fields=NULL
```

---

## 24. Quick Reference — File & Call Chain Map

```
CONFIGURATION
  application.properties
      app.mail.enabled=false (default)
      app.verification.otp-expiry-minutes=10
      app.verification.resend-cooldown-seconds=60
      spring.mail.host=smtp.gmail.com
      spring.mail.port=587
          ↓
  application-local.properties (secrets, gitignored)
      app.mail.enabled=true
      spring.mail.username=your@gmail.com
      spring.mail.password=APP_PASSWORD

STARTUP
  MailStartupConfig.run()
      → logs mail enabled/disabled status
  EmailVerificationBackfill.run()
      → auto-verifies ADMIN + @matrimony.demo users
  AdminDataInitializer.run()
      → creates admin with emailVerified=true

REGISTRATION FLOW
  login.html → handleRegister()
      → POST /api/auth/register
          → AuthController.register()
              → isMailConfigured() check
              → User saved (emailVerified=false)
              → EmailVerificationService.sendVerificationOtp()
                  → generateOtp() → SecureRandom 6 digits
                  → passwordEncoder.encode(otp) → save hash to DB
                  → EmailNotificationService.sendVerificationOtp()
                      → sendOrThrow() → JavaMailSender → Gmail SMTP
              → (on fail) userRepository.delete(user)
      → redirect /verify-email?email=...

VERIFICATION FLOW
  verify-email.html → handleVerify()
      → POST /api/auth/verify-email { email, otp }
          → AuthController.verifyEmail()
              → EmailVerificationService.verifyEmail()
                  → validateOtp() [5 checks]
                  → markVerified() → emailVerified=true, clear OTP
              → JwtUtil.generateToken()
              → AuthResponse { token, email, role }
      → localStorage.setItem("token")
      → redirect /dashboard

RESEND FLOW
  verify-email.html → resendOtp()
      → POST /api/auth/resend-email-otp { email }
          → EmailVerificationService.resendVerificationOtp()
              → sendVerificationOtp() [with 60s cooldown]

LOGIN GUARD
  login.html → handleLogin()
      → POST /api/auth/login
          → password OK but isVerificationRequired()=true
          → 403 + needsVerification=true
          → redirect /verify-email

NOTIFICATION EMAILS (async, non-blocking)
  ConnectionRequestService
      → notifyConnectionRequest()
      → notifyRequestAccepted()
      → notifyRequestRejected()
  ChatEventPublisher
      → notifyNewChatMessage()
          → EmailNotificationService.send() [@Async]
              → JavaMailSender → Gmail SMTP
```

---

**End of SMTP & Email Feature Documentation**

*Eternal Ties Matrimony Site — Email Module v1.0*
