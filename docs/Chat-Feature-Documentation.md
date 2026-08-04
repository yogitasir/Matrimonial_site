# Eternal Ties — Chat Messaging Feature Documentation

**Module:** Real-time chat between connected matrimony members  
**Page URL:** `http://localhost:8081/messages`  
**API Base:** `/api/conversations`  
**WebSocket Endpoint:** `/ws` (STOMP over SockJS)

---

## Table of Contents

1. [Feature Overview](#1-feature-overview)
2. [Prerequisites Before Chat Starts](#2-prerequisites-before-chat-starts)
3. [All Related Files](#3-all-related-files)
4. [Database Tables Used by Chat](#4-database-tables-used-by-chat)
5. [Configuration & Limits](#5-configuration--limits)
6. [Stage-by-Stage Flow (End to End)](#6-stage-by-stage-flow-end-to-end)
7. [Stage 1 — Connection Request Accepted → Conversation Created](#7-stage-1--connection-request-accepted--conversation-created)
8. [Stage 2 — User Opens Messages Page](#8-stage-2--user-opens-messages-page)
9. [Stage 3 — WebSocket Connection Established](#9-stage-3--websocket-connection-established)
10. [Stage 4 — Load Conversations & Message History (REST)](#10-stage-4--load-conversations--message-history-rest)
11. [Stage 5 — Send Message (WebSocket Primary Path)](#11-stage-5--send-message-websocket-primary-path)
12. [Stage 6 — Send Message (REST Fallback Path)](#12-stage-6--send-message-rest-fallback-path)
13. [Stage 7 — Real-Time Broadcast & Notifications](#13-stage-7--real-time-broadcast--notifications)
14. [Stage 8 — Mark Conversation as Read](#14-stage-8--mark-conversation-as-read)
15. [Stage 9 — Message Limit Reached (5 Messages)](#15-stage-9--message-limit-reached-5-messages)
16. [WebSocket Topics Reference](#16-websocket-topics-reference)
17. [REST API Reference](#17-rest-api-reference)
18. [Security — How JWT Protects Chat](#18-security--how-jwt-protects-chat)
19. [DTOs (Data Transfer Objects)](#19-dtos-data-transfer-objects)
20. [Key Code Walkthrough by File](#20-key-code-walkthrough-by-file)
21. [Common Errors & Messages](#21-common-errors--messages)
22. [How to Test Chat Manually](#22-how-to-test-chat-manually)

---

## 1. Feature Overview

The chat feature allows two matrimony members to exchange messages **only after** their connection request has been **accepted**. It supports:

- Listing all active conversations
- Loading message history
- Sending messages in real time via **WebSocket (STOMP)**
- REST API fallback when WebSocket is disconnected
- Unread message badges
- Browser push notifications
- Email notification when a new message arrives
- **5 message limit** per conversation (configurable)

**Architecture pattern:**

```
Frontend (messages.html)
    ├── REST API  → load history, mark read, fallback send
    └── WebSocket → real-time send + receive

Backend
    ├── ChatController        (REST)
    ├── ChatWebSocketController (STOMP)
    ├── ChatService           (business logic)
    └── ChatEventPublisher    (broadcast events)
```

---

## 2. Prerequisites Before Chat Starts

Chat is **not available** until all of these conditions are met:

| # | Condition | Where Enforced |
|---|---|---|
| 1 | User is logged in (JWT in localStorage) | `messages.html` line 67 |
| 2 | Connection request sent | `ConnectionRequestService.sendRequest()` |
| 3 | Connection request **ACCEPTED** | `ConnectionRequestService.acceptRequest()` |
| 4 | Conversation record created | `ConnectionRequestService.createConversationIfMissing()` |
| 5 | User is part of the conversation | `ChatService.getConversationForUser()` |

**Important:** Sending a connection request alone does NOT enable chat. The receiver must accept first.

---

## 3. All Related Files

### Backend — Java

| File | Package / Path | Role |
|---|---|---|
| `ChatService.java` | serviceImpl/ | Core business logic: send, list, read, limits |
| `ChatController.java` | controller/ | REST endpoints under `/api/conversations` |
| `ChatWebSocketController.java` | controller/ | STOMP handler for `/app/chat.send` |
| `ChatEventPublisher.java` | serviceImpl/ | Publishes WebSocket events + triggers email |
| `ConnectionRequestService.java` | serviceImpl/ | Creates conversation when request accepted |
| `NotificationService.java` | serviceImpl/ | Computes unread + pending request counts |
| `EmailNotificationService.java` | serviceImpl/ | Sends email on new chat message |
| `WebSocketConfig.java` | config/ | Registers `/ws`, STOMP broker, prefixes |
| `WebSocketAuthChannelInterceptor.java` | config/ | Validates JWT on WebSocket CONNECT |
| `SecurityConfig.java` | util/ | `/api/conversations/**` requires authentication |
| `ChatMessage.java` | entity/ | JPA entity → `chat_messages` table |
| `Conversation.java` | entity/ | JPA entity → `conversations` table |
| `ConversationReadState.java` | entity/ | JPA entity → `conversation_read_states` table |
| `ConnectionRequest.java` | entity/ | Linked to conversation (must be ACCEPTED) |
| `ChatMessageRepository.java` | repository/ | DB queries for messages |
| `ConversationRepository.java` | repository/ | DB queries for conversations |
| `ConversationReadStateRepository.java` | repository/ | DB queries for read state |
| `ChatMessageResponse.java` | dto/ | API response for a single message |
| `ConversationResponse.java` | dto/ | API response for conversation list item |
| `SendMessageDto.java` | dto/ | REST request body `{ content }` |
| `WebSocketChatPayload.java` | dto/ | WebSocket payload `{ conversationId, content }` |
| `ConversationMetaUpdate.java` | dto/ | WebSocket meta event payload |
| `HomeController.java` | controller/ | Maps `/messages` → `messages.html` |

### Frontend

| File | Path | Role |
|---|---|---|
| `messages.html` | templates/ | Main chat UI page |
| `notifications.js` | static/js/ | Shared badges, WebSocket subscriptions, mark read |
| `find-matches.html` | templates/ | Shows chat limit info from stats API |
| `dashboard.html` | templates/ | Connection request accept/reject → enables chat |

### Configuration

| File | Setting |
|---|---|
| `application.properties` | `app.chat.max-messages=5` |

---

## 4. Database Tables Used by Chat

### `conversations`

| Column | Description |
|---|---|
| id | Primary key |
| user_one_id | First user (lower user ID) |
| user_two_id | Second user (higher user ID) |
| connection_request_id | FK to accepted connection request |
| created_at | When conversation was created |

**Unique constraint:** `(user_one_id, user_two_id)` — prevents duplicate chats.

### `chat_messages`

| Column | Description |
|---|---|
| id | Primary key |
| conversation_id | FK to conversations |
| sender_id | FK to users |
| content | Message text (max 1000 chars) |
| sent_at | Timestamp (auto-set on save) |

### `conversation_read_states`

| Column | Description |
|---|---|
| id | Primary key |
| user_id | FK to users |
| conversation_id | FK to conversations |
| last_read_at | When user last opened/read the chat |

**Unique constraint:** `(user_id, conversation_id)`

### Relationship Diagram

```
connection_requests (ACCEPTED)
        │
        ▼
  conversations ──────► chat_messages
        │
        ▼
conversation_read_states (per user)
```

---

## 5. Configuration & Limits

**File:** `src/main/resources/application.properties`

```properties
app.chat.max-messages=5
```

**Read in backend:**

```java
// ChatService.java
@Value("${app.chat.max-messages:5}")
private int maxMessagesPerChat;
```

**What the limit means:**
- Each conversation allows a **total of 5 messages** (combined from both users)
- After 5 messages, `canSendMessage = false` in API response
- Frontend hides the send form and shows upgrade message
- Backend throws error if someone tries to send a 6th message

**To change limit:** Edit `application.properties` and restart the app.

---

## 6. Stage-by-Stage Flow (End to End)

```
STAGE 1: User A sends connection request to User B
              ↓
STAGE 2: User B accepts request
              ↓
STAGE 3: Conversation created in DB (conversations table)
              ↓
STAGE 4: User opens /messages page
              ↓
STAGE 5: JWT checked → load user → load conversations (REST)
              ↓
STAGE 6: WebSocket connects to /ws with JWT
              ↓
STAGE 7: User selects a conversation → load messages (REST)
              ↓
STAGE 8: User sends message → WebSocket /app/chat.send
              ↓
STAGE 9: ChatService saves to DB → ChatEventPublisher broadcasts
              ↓
STAGE 10: Both users see message instantly + email/notification sent
              ↓
STAGE 11: After 5 messages → chat disabled
```

---

## 7. Stage 1 — Connection Request Accepted → Conversation Created

**Trigger:** Receiver clicks "Accept" on dashboard.

**File:** `ConnectionRequestService.java` → `acceptRequest()`

**Steps:**

1. Validate request is PENDING and current user is the receiver
2. Set status to `ACCEPTED`
3. Call `createConversationIfMissing(request)`

**Conversation creation logic:**

```java
private void createConversationIfMissing(ConnectionRequest request) {
    User first = request.getSender();
    User second = request.getReceiver();
    // Order users by ID to avoid duplicate conversations
    User userOne = first.getId() < second.getId() ? first : second;
    User userTwo = first.getId() < second.getId() ? second : first;

    if (conversationRepository.findBetweenUsers(userOne.getId(), userTwo.getId()).isPresent()) {
        return; // already exists
    }

    Conversation conversation = new Conversation();
    conversation.setUserOne(userOne);
    conversation.setUserTwo(userTwo);
    conversation.setConnectionRequest(request);
    conversationRepository.save(conversation);
}
```

**Result:** A row is inserted into `conversations` table. Chat is now possible.

---

## 8. Stage 2 — User Opens Messages Page

**Route:** `GET /messages`  
**Controller:** `HomeController.java`

```java
@GetMapping("/messages")
public String messages() {
    return "messages";
}
```

**Frontend init** (`messages.html`):

```javascript
const token = localStorage.getItem("token");
if (!token) window.location.href = "/login";

(async function init() {
  await loadCurrentUser();      // GET /api/user/me
  await loadConversations();    // GET /api/conversations
  connectWebSocket();           // SockJS + STOMP to /ws
  EternalNotifications.init({ userId: currentUserId, ... });
})();
```

---

## 9. Stage 3 — WebSocket Connection Established

### Backend Setup — `WebSocketConfig.java`

```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    // Broker delivers messages to subscribers
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");           // subscribe prefix
        config.setApplicationDestinationPrefixes("/app"); // send prefix
    }

    // Client connects here
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }

    // JWT auth on CONNECT
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(webSocketAuthChannelInterceptor);
    }
}
```

### JWT on WebSocket — `WebSocketAuthChannelInterceptor.java`

On STOMP `CONNECT` frame:
1. Read `Authorization: Bearer <token>` header
2. Validate JWT using `JwtUtil`
3. Set authenticated user on the WebSocket session

### Frontend Connection — `messages.html`

```javascript
function connectWebSocket() {
  const socket = new SockJS("/ws");
  stompClient = Stomp.over(socket);

  stompClient.connect(
    { Authorization: "Bearer " + token },  // JWT sent on CONNECT
    onConnected,
    onError  // auto-reconnect after 3 seconds
  );
}
```

**Live indicator:** Green dot = connected, Red dot = reconnecting.

---

## 10. Stage 4 — Load Conversations & Message History (REST)

### List Conversations

**Request:**
```
GET /api/conversations
Authorization: Bearer <token>
```

**Controller:** `ChatController.listConversations()`  
**Service:** `ChatService.getConversations(userId)`

**Response example (ConversationResponse):**
```json
[
  {
    "id": 1,
    "otherUserId": 5,
    "otherProfileId": 3,
    "otherUserName": "Priya Sharma",
    "otherPhotoUrl": "/profile/photo/3",
    "createdAt": "2026-08-01T10:00:00",
    "messageCount": 2,
    "maxMessages": 5,
    "canSendMessage": true,
    "lastMessage": "Hello!",
    "unreadCount": 1
  }
]
```

### Load Message History

**Request:**
```
GET /api/conversations/{id}/messages
Authorization: Bearer <token>
```

**Service checks:**
1. Conversation exists
2. Current user is part of conversation (`conversation.involves(userId)`)
3. Connection request status is `ACCEPTED` (`ensureAccepted()`)

**Response example (ChatMessageResponse):**
```json
[
  {
    "id": 10,
    "conversationId": 1,
    "senderUserId": 5,
    "senderName": "Priya Sharma",
    "senderPhotoUrl": "/profile/photo/3",
    "content": "Hello!",
    "sentAt": "2026-08-01T10:05:00",
    "mine": false
  }
]
```

### Open a Conversation (Frontend)

```javascript
async function openConversation(id) {
  activeConversation = conversations.find(c => c.id === id);
  await loadMessages(id);                              // REST: get history
  await EternalNotifications.markConversationRead(id); // REST: mark read
  subscribeToConversation(id);                       // WebSocket: subscribe to topics
  // Show/hide send form based on canSendMessage
}
```

---

## 11. Stage 5 — Send Message (WebSocket Primary Path)

This is the **preferred** way to send messages when WebSocket is connected.

### Frontend Send

```javascript
// messages.html — form submit handler
if (stompClient && stompClient.connected) {
  stompClient.send("/app/chat.send", {}, JSON.stringify({
    conversationId: activeConversation.id,
    content: "Hello!"
  }));
}
```

### Backend Receive — `ChatWebSocketController.java`

```java
@MessageMapping("/chat.send")
public void sendChatMessage(@Payload WebSocketChatPayload payload, Principal principal) {
    User user = userRepository.findByEmail(principal.getName()).orElseThrow();
    ChatMessageResponse response = chatService.sendMessage(
            payload.getConversationId(), user.getId(), payload.getContent());
    chatEventPublisher.publishChatMessage(response);
    chatEventPublisher.publishConversationUpdate(response.getConversationId());
}
```

**Flow:**
```
Browser → STOMP /app/chat.send
       → ChatWebSocketController
       → ChatService.sendMessage()  [validate + save to DB]
       → ChatEventPublisher.publishChatMessage()
       → WebSocket broadcast to subscribers
       → Browser receives message on /topic/conversations/{id}
```

### ChatService.sendMessage() Validations

```java
public ChatMessageResponse sendMessage(Long conversationId, Long userId, String content) {
    // 1. Content not empty
    if (content == null || content.isBlank())
        throw new IllegalArgumentException("Message cannot be empty");

    // 2. User belongs to conversation
    Conversation conversation = getConversationForUser(conversationId, userId);

    // 3. Connection must be ACCEPTED
    ensureAccepted(conversation);

    // 4. Message limit check
    long messageCount = chatMessageRepository.countByConversation(conversation);
    if (messageCount >= maxMessagesPerChat)
        throw new IllegalArgumentException("Message limit reached...");

    // 5. Save message
    ChatMessage message = new ChatMessage();
    message.setConversation(conversation);
    message.setSender(sender);
    message.setContent(content.trim());
    return toMessageResponse(chatMessageRepository.save(message), userId);
}
```

---

## 12. Stage 6 — Send Message (REST Fallback Path)

Used when WebSocket is **not connected** (e.g., connection failed).

**Request:**
```
POST /api/conversations/{id}/messages
Authorization: Bearer <token>
Content-Type: application/json

{ "content": "Hello!" }
```

**Controller:** `ChatController.sendMessage()`

```java
@PostMapping("/{id}/messages")
public ResponseEntity<?> sendMessage(@PathVariable Long id,
                                     @RequestBody SendMessageDto dto,
                                     Authentication authentication) {
    ChatMessageResponse response = chatService.sendMessage(
            id, getCurrentUser(authentication).getId(), dto.getContent());
    chatEventPublisher.publishChatMessage(response);
    chatEventPublisher.publishConversationUpdate(id);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
```

Same `ChatService.sendMessage()` logic runs. Same WebSocket broadcast happens after save.

---

## 13. Stage 7 — Real-Time Broadcast & Notifications

**File:** `ChatEventPublisher.java`

When a message is saved, this service publishes to multiple WebSocket topics:

```java
public void publishChatMessage(ChatMessageResponse message) {
    // 1. Broadcast to everyone subscribed to this conversation
    messagingTemplate.convertAndSend(
            "/topic/conversations/" + message.getConversationId(), message);

    // 2. Send to recipient's personal inbox topic
    messagingTemplate.convertAndSend(
            "/topic/user/" + recipient.getId() + "/messages", message);

    // 3. Update notification badge counts
    publishNotificationSummary(recipient.getId());

    // 4. Send email notification
    emailNotificationService.notifyNewChatMessage(recipient, sender, preview);
}

public void publishConversationUpdate(Long conversationId) {
    messagingTemplate.convertAndSend(
            "/topic/conversations/" + conversationId + "/meta",
            new ConversationMetaUpdate(conversationId, "CONVERSATION_UPDATED"));
}
```

### What Happens on Receiver's Browser

1. **If on messages page and conversation is open:**
   - Subscribed to `/topic/conversations/{id}`
   - `appendMessage()` adds bubble to chat UI instantly

2. **If on any page with notifications.js:**
   - Subscribed to `/topic/user/{userId}/messages`
   - Badge count updates
   - Browser push notification shown (if permission granted)

3. **Email:**
   - `EmailNotificationService.notifyNewChatMessage()` sends email with message preview

---

## 14. Stage 8 — Mark Conversation as Read

**When triggered:**
- User opens a conversation (`openConversation()`)
- User receives a message while conversation is open

**Request:**
```
POST /api/conversations/{id}/read
Authorization: Bearer <token>
```

**Service logic (`ChatService.markConversationRead`):**

```java
public void markConversationRead(Long conversationId, Long userId) {
    Conversation conversation = getConversationForUser(conversationId, userId);
    ConversationReadState state = conversationReadStateRepository
            .findByUserAndConversation(user, conversation)
            .orElseGet(() -> { /* create new read state */ });

    state.setLastReadAt(LocalDateTime.now());
    conversationReadStateRepository.save(state);
}
```

**Unread count query (`ChatMessageRepository`):**

```sql
SELECT COUNT(m) FROM ChatMessage m
WHERE m.conversation.id = :conversationId
AND m.sender.id <> :userId          -- messages from OTHER user
AND (:lastReadAt IS NULL OR m.sentAt > :lastReadAt)
```

**Frontend:** `EternalNotifications.markConversationRead(conversationId)` in `notifications.js`

---

## 15. Stage 9 — Message Limit Reached (5 Messages)

### Backend Enforcement

```java
// ChatService.java
long messageCount = chatMessageRepository.countByConversation(conversation);
if (messageCount >= maxMessagesPerChat) {  // default: 5
    throw new IllegalArgumentException(
        "Message limit reached. You can send up to " + maxMessagesPerChat + " messages in this chat.");
}
```

### API Response Flag

```java
// ConversationResponse built in toConversationResponse()
messageCount < maxMessagesPerChat  // → canSendMessage: true/false
```

### Frontend Behavior

```javascript
// messages.html
if (activeConversation.canSendMessage) {
  form.classList.remove("hidden");       // show send box
} else {
  form.classList.add("hidden");          // hide send box
  disabled.textContent = `Message limit reached (${activeConversation.maxMessages} messages)...`;
}
```

**Conversation list also shows:** `2/5 messages` counter per chat.

---

## 16. WebSocket Topics Reference

| Topic | Direction | Purpose |
|---|---|---|
| `/ws` | Client → Server | SockJS connection endpoint |
| `/app/chat.send` | Client → Server | Send a chat message |
| `/topic/conversations/{id}` | Server → Client | New message in conversation |
| `/topic/conversations/{id}/meta` | Server → Client | Conversation updated (count, limit) |
| `/topic/user/{userId}/messages` | Server → Client | Personal message inbox alert |
| `/topic/user/{userId}/notifications` | Server → Client | Badge count update |
| `/topic/user/{userId}/requests` | Server → Client | Connection request updates |

---

## 17. REST API Reference

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| GET | `/api/conversations` | List all conversations for logged-in user | JWT |
| GET | `/api/conversations/{id}/messages` | Get message history | JWT |
| POST | `/api/conversations/{id}/messages` | Send message (REST fallback) | JWT |
| POST | `/api/conversations/{id}/read` | Mark conversation as read | JWT |
| GET | `/api/notifications/summary` | Get unread counts | JWT |
| GET | `/api/user/me` | Get current user info | JWT |
| GET | `/messages` | Load chat page (HTML) | Public page, JS checks JWT |

---

## 18. Security — How JWT Protects Chat

### REST API Protection

`SecurityConfig.java`:
```java
.requestMatchers("/api/conversations/**").authenticated()
```

Every REST call must include:
```
Authorization: Bearer <jwt_token>
```

`JwtAuthFilter` validates token before request reaches `ChatController`.

### WebSocket Protection

`/ws` endpoint is permitAll, but authentication happens on STOMP CONNECT:

```java
// WebSocketAuthChannelInterceptor.java
if (accessor.getCommand() != StompCommand.CONNECT) return message;

String token = resolveToken(accessor);  // from Authorization header
String email = jwtUtil.extractEmail(token);
if (!jwtUtil.isTokenValid(token, userDetails))
    throw new IllegalArgumentException("Invalid or expired WebSocket token");
```

### Authorization Inside ChatService

Even with valid JWT, user can only access their own conversations:

```java
if (!conversation.involves(userId)) {
    throw new IllegalArgumentException("You are not part of this conversation");
}
```

---

## 19. DTOs (Data Transfer Objects)

### WebSocketChatPayload (Client → Server)

```java
public class WebSocketChatPayload {
    private Long conversationId;
    private String content;
}
```

### SendMessageDto (REST Request)

```java
public class SendMessageDto {
    private String content;
}
```

### ChatMessageResponse (Server → Client)

```java
public class ChatMessageResponse {
    private Long id;
    private Long conversationId;
    private Long senderUserId;
    private String senderName;
    private String senderPhotoUrl;
    private String content;
    private LocalDateTime sentAt;
    private boolean mine;   // true if current user sent it
}
```

### ConversationResponse (Server → Client)

```java
public class ConversationResponse {
    private Long id;
    private Long otherUserId;
    private Long otherProfileId;
    private String otherUserName;
    private String otherPhotoUrl;
    private LocalDateTime createdAt;
    private long messageCount;
    private int maxMessages;        // 5
    private boolean canSendMessage; // false when limit reached
    private String lastMessage;
    private long unreadCount;
}
```

### ConversationMetaUpdate (Server → Client via WebSocket)

```java
public class ConversationMetaUpdate {
    private Long conversationId;
    private String type;  // "CONVERSATION_UPDATED"
}
```

---

## 20. Key Code Walkthrough by File

### `ChatService.java` — Brain of Chat

| Method | What It Does |
|---|---|
| `getConversations(userId)` | List all chats for user with counts and unread |
| `getMessages(conversationId, userId)` | Load message history (oldest first) |
| `sendMessage(conversationId, userId, content)` | Validate + save + return response |
| `markConversationRead(conversationId, userId)` | Update lastReadAt timestamp |
| `getUnreadCount(conversationId, userId)` | Count unread messages from other user |
| `getTotalUnreadCount(userId)` | Sum unread across all conversations |
| `getConversationForUser()` | Security: user must be in conversation |
| `ensureAccepted()` | Business rule: connection must be ACCEPTED |
| `toConversationResponse()` | Build API response with limits and counts |
| `toMessageResponse()` | Build message response with sender info |

### `ChatController.java` — REST Gateway

| Endpoint | Calls |
|---|---|
| `GET /` | `chatService.getConversations()` |
| `GET /{id}/messages` | `chatService.getMessages()` |
| `POST /{id}/messages` | `chatService.sendMessage()` + `chatEventPublisher` |
| `POST /{id}/read` | `chatService.markConversationRead()` + notification update |

### `ChatWebSocketController.java` — WebSocket Gateway

| Mapping | Calls |
|---|---|
| `@MessageMapping("/chat.send")` | `chatService.sendMessage()` + `chatEventPublisher` |

### `ChatEventPublisher.java` — Event Broadcaster

| Method | Publishes To |
|---|---|
| `publishChatMessage()` | `/topic/conversations/{id}` + `/topic/user/{id}/messages` |
| `publishConversationUpdate()` | `/topic/conversations/{id}/meta` |
| `publishNotificationSummary()` | `/topic/user/{id}/notifications` |

### `messages.html` — Chat UI

| Function | Purpose |
|---|---|
| `connectWebSocket()` | Connect to `/ws` with JWT |
| `subscribeToConversation(id)` | Subscribe to message + meta topics |
| `loadConversations()` | Fetch and render conversation list |
| `openConversation(id)` | Open chat, load history, mark read |
| `loadMessages(id)` | Fetch message history via REST |
| `renderMessageBubble()` | Render sent/received message UI |
| `appendMessage()` | Add new message to chat window |
| Form submit handler | Send via WebSocket (or REST fallback) |

### `notifications.js` — Shared Notification Module

| Function | Purpose |
|---|---|
| `init()` | Setup badges + WebSocket subscriptions |
| `connectWebSocket(userId)` | Subscribe to user-specific topics |
| `markConversationRead(id)` | POST /read + update badges |
| `refreshSummary()` | GET /api/notifications/summary |
| `showBrowserNotification()` | Native browser push alert |

---

## 21. Common Errors & Messages

| Error Message | Cause | File |
|---|---|---|
| `"Message cannot be empty"` | Blank message submitted | ChatService |
| `"Conversation not found"` | Invalid conversation ID | ChatService |
| `"You are not part of this conversation"` | User trying to access someone else's chat | ChatService |
| `"Chat is available only after the request is accepted"` | Connection not yet accepted | ChatService |
| `"Message limit reached. You can send up to 5 messages..."` | 5 message limit hit | ChatService |
| `"Missing authentication token for WebSocket connection"` | No JWT on STOMP CONNECT | WebSocketAuthChannelInterceptor |
| `"Invalid or expired WebSocket token"` | Bad/expired JWT on WebSocket | WebSocketAuthChannelInterceptor |
| Redirect to `/login` | No token in localStorage | messages.html |

---

## 22. How to Test Chat Manually

### Setup (Two Users Required)

```
User A: register + verify + complete profile
User B: register + verify + complete profile
```

### Test Steps

```
1. Login as User A → /find-matches
2. Send connection request to User B's profile
3. Login as User B → /dashboard
4. Accept the connection request
5. Both users: open /messages
6. User A: select conversation → type "Hello" → Send
7. Verify User B sees message instantly (WebSocket)
8. Exchange messages until 5 total sent
9. Verify send box disappears on 6th attempt
10. Check email inbox for new message notification
11. Check unread badge on dashboard navigation
```

### Verify in Database

```sql
-- Check conversation created
SELECT * FROM conversations;

-- Check messages
SELECT * FROM chat_messages ORDER BY sent_at;

-- Check read state
SELECT * FROM conversation_read_states;
```

### Verify WebSocket in Browser DevTools

1. Open `/messages`
2. Open DevTools → Network → WS tab
3. Look for `/ws` connection
4. Send a message → see STOMP frames on `/app/chat.send` and `/topic/conversations/{id}`

---

## Quick Reference — Chat Feature File Map

```
PREREQUISITE
  ConnectionRequestService.acceptRequest()
      └── createConversationIfMissing()
              └── ConversationRepository.save()

CHAT PAGE LOAD
  HomeController → messages.html
      ├── GET /api/user/me
      ├── GET /api/conversations          → ChatController → ChatService
      └── SockJS /ws                      → WebSocketConfig

SEND MESSAGE (WebSocket)
  messages.html → /app/chat.send
      └── ChatWebSocketController
              └── ChatService.sendMessage()
                      └── ChatMessageRepository.save()
              └── ChatEventPublisher.publishChatMessage()
                      ├── /topic/conversations/{id}
                      ├── /topic/user/{id}/messages
                      └── EmailNotificationService

SEND MESSAGE (REST fallback)
  POST /api/conversations/{id}/messages
      └── ChatController → same flow as above

READ / UNREAD
  POST /api/conversations/{id}/read
      └── ChatService.markConversationRead()
              └── ConversationReadStateRepository

LIMIT
  application.properties → app.chat.max-messages=5
      └── ChatService.sendMessage() count check
              └── ConversationResponse.canSendMessage
                      └── messages.html hide send form
```

---

**End of Chat Feature Documentation**

*Eternal Ties Matrimony Site — Chat Module v1.0*
