package com.matrimony.site.serviceImpl;

import com.matrimony.site.dto.ConnectionRequestResponse;
import com.matrimony.site.dto.ConnectionStatsResponse;
import com.matrimony.site.entity.*;
import com.matrimony.site.repository.ConnectionRequestRepository;
import com.matrimony.site.repository.ConversationRepository;
import com.matrimony.site.repository.ProfileRepository;
import com.matrimony.site.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ConnectionRequestService {

    @Value("${app.connection.max-pending-outgoing:2}")
    private int maxPendingOutgoing;

    @Value("${app.chat.max-messages:5}")
    private int maxMessagesPerChat;

    @Autowired
    private ConnectionRequestRepository connectionRequestRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailNotificationService emailNotificationService;

    @Autowired
    private ChatEventPublisher chatEventPublisher;

    public ConnectionRequestResponse sendRequest(Long senderUserId, Long profileId, String message) {
        Profile targetProfile = profileRepository.findByIdWithUser(profileId)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found"));

        User sender = userRepository.findById(senderUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        User receiver = targetProfile.getUser();

        if (sender.getId().equals(receiver.getId())) {
            throw new IllegalArgumentException("You cannot send a request to yourself");
        }

        if (connectionRequestRepository.countBySenderAndStatus(sender, ConnectionRequestStatus.PENDING)
                >= maxPendingOutgoing) {
            throw new IllegalArgumentException(
                    "You can only have " + maxPendingOutgoing + " pending requests at a time");
        }

        List<ConnectionRequestStatus> activeStatuses = List.of(
                ConnectionRequestStatus.PENDING,
                ConnectionRequestStatus.ACCEPTED
        );

        Optional<ConnectionRequest> existing = connectionRequestRepository.findActiveBetweenUsers(
                sender.getId(), receiver.getId(), activeStatuses);

        if (existing.isPresent()) {
            ConnectionRequest request = existing.get();
            if (request.getStatus() == ConnectionRequestStatus.ACCEPTED) {
                throw new IllegalArgumentException("You are already connected with this member");
            }
            throw new IllegalArgumentException("A request is already pending with this member");
        }

        ConnectionRequest request = new ConnectionRequest();
        request.setSender(sender);
        request.setReceiver(receiver);
        request.setMessage(message);
        request.setStatus(ConnectionRequestStatus.PENDING);

        ConnectionRequestResponse response = toResponse(connectionRequestRepository.save(request), senderUserId);
        emailNotificationService.notifyConnectionRequest(sender, receiver);
        chatEventPublisher.publishConnectionRequest(response);
        return response;
    }

    public ConnectionRequestResponse resendRequest(Long senderUserId, Long profileId, String message) {
        Profile targetProfile = profileRepository.findByIdWithUser(profileId)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found"));

        User receiver = targetProfile.getUser();
        Optional<ConnectionRequestResponse> latest = getLatestRequestStatusBetweenUsers(senderUserId, receiver.getId());

        if (latest.isPresent()) {
            ConnectionRequestResponse last = latest.get();
            if (last.getStatus() == ConnectionRequestStatus.ACCEPTED) {
                throw new IllegalArgumentException("You are already connected with this member");
            }
            if (last.getStatus() == ConnectionRequestStatus.PENDING) {
                throw new IllegalArgumentException("A request is already pending with this member");
            }
            if (last.getStatus() == ConnectionRequestStatus.REJECTED && !"OUTGOING".equals(last.getDirection())) {
                throw new IllegalArgumentException("Only the sender can resend a rejected request");
            }
        }

        return sendRequest(senderUserId, profileId, message);
    }

    public ConnectionRequestResponse acceptRequest(Long requestId, Long currentUserId) {
        ConnectionRequest request = connectionRequestRepository.findByIdWithUsers(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        if (!request.getReceiver().getId().equals(currentUserId)) {
            throw new IllegalArgumentException("Only the receiver can accept this request");
        }

        if (request.getStatus() != ConnectionRequestStatus.PENDING) {
            throw new IllegalArgumentException("This request is no longer pending");
        }

        request.setStatus(ConnectionRequestStatus.ACCEPTED);
        connectionRequestRepository.save(request);
        createConversationIfMissing(request);

        ConnectionRequestResponse response = toResponse(request, currentUserId);
        emailNotificationService.notifyRequestAccepted(request.getSender(), request.getReceiver());
        chatEventPublisher.publishRequestUpdate(response);
        return response;
    }

    public ConnectionRequestResponse rejectRequest(Long requestId, Long currentUserId) {
        ConnectionRequest request = connectionRequestRepository.findByIdWithUsers(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        if (!request.getReceiver().getId().equals(currentUserId)) {
            throw new IllegalArgumentException("Only the receiver can reject this request");
        }

        if (request.getStatus() != ConnectionRequestStatus.PENDING) {
            throw new IllegalArgumentException("This request is no longer pending");
        }

        request.setStatus(ConnectionRequestStatus.REJECTED);
        ConnectionRequestResponse response = toResponse(connectionRequestRepository.save(request), currentUserId);
        emailNotificationService.notifyRequestRejected(request.getSender(), request.getReceiver());
        chatEventPublisher.publishRequestUpdate(response);
        return response;
    }

    @Transactional(readOnly = true)
    public List<ConnectionRequestResponse> getIncomingRequests(Long userId) {
        return connectionRequestRepository.findIncoming(userId, ConnectionRequestStatus.PENDING).stream()
                .map(request -> toResponse(request, userId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ConnectionRequestResponse> getOutgoingRequests(Long userId) {
        return connectionRequestRepository.findOutgoing(userId, ConnectionRequestStatus.PENDING).stream()
                .map(request -> toResponse(request, userId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ConnectionRequestResponse> getRecentRequests(Long userId) {
        return connectionRequestRepository.findAllForUser(userId).stream()
                .limit(10)
                .map(request -> toResponse(request, userId))
                .toList();
    }

    @Transactional(readOnly = true)
    public ConnectionStatsResponse getStats(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        long pendingOutgoing = connectionRequestRepository.countBySenderAndStatus(
                user, ConnectionRequestStatus.PENDING);
        long pendingIncoming = connectionRequestRepository.findIncoming(
                userId, ConnectionRequestStatus.PENDING).size();
        long activeConversations = conversationRepository.findAllForUser(userId).size();

        return new ConnectionStatsResponse(
                pendingIncoming,
                pendingOutgoing,
                activeConversations,
                maxPendingOutgoing,
                maxMessagesPerChat
        );
    }

    @Transactional(readOnly = true)
    public Optional<ConnectionRequestResponse> getRequestStatusBetweenUsers(Long currentUserId, Long profileId) {
        Profile profile = profileRepository.findByIdWithUser(profileId).orElse(null);
        if (profile == null) {
            return Optional.empty();
        }
        return getLatestRequestStatusBetweenUsers(currentUserId, profile.getUser().getId());
    }

    @Transactional(readOnly = true)
    public Optional<ConnectionRequestResponse> getLatestRequestStatusBetweenUsers(Long currentUserId, Long otherUserId) {
        List<ConnectionRequest> latest = connectionRequestRepository.findBetweenUsersOrderByUpdatedAtDesc(
                currentUserId, otherUserId, PageRequest.of(0, 1));
        if (latest.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(toResponse(latest.get(0), currentUserId));
    }

    private void createConversationIfMissing(ConnectionRequest request) {
        User first = request.getSender();
        User second = request.getReceiver();
        User userOne = first.getId() < second.getId() ? first : second;
        User userTwo = first.getId() < second.getId() ? second : first;

        if (conversationRepository.findBetweenUsers(userOne.getId(), userTwo.getId()).isPresent()) {
            return;
        }

        Conversation conversation = new Conversation();
        conversation.setUserOne(userOne);
        conversation.setUserTwo(userTwo);
        conversation.setConnectionRequest(request);
        conversationRepository.save(conversation);
    }

    private ConnectionRequestResponse toResponse(ConnectionRequest request, Long currentUserId) {
        User sender = request.getSender();
        User receiver = request.getReceiver();

        Long senderProfileId = profileRepository.findByUserId(sender.getId()).map(Profile::getId).orElse(null);
        Long receiverProfileId = profileRepository.findByUserId(receiver.getId()).map(Profile::getId).orElse(null);

        String direction = sender.getId().equals(currentUserId) ? "OUTGOING" : "INCOMING";

        Long conversationId = conversationRepository.findBetweenUsers(
                sender.getId(), receiver.getId())
                .map(Conversation::getId)
                .orElse(null);

        return new ConnectionRequestResponse(
                request.getId(),
                sender.getId(),
                receiver.getId(),
                senderProfileId,
                receiverProfileId,
                buildName(sender),
                buildName(receiver),
                photoUrl(senderProfileId),
                photoUrl(receiverProfileId),
                request.getStatus(),
                request.getMessage(),
                direction,
                request.getCreatedAt(),
                conversationId
        );
    }

    private String buildName(User user) {
        return user.getFirstName() + " " + user.getLastName();
    }

    private String photoUrl(Long profileId) {
        return profileId == null ? null : "/profile/photo/" + profileId;
    }
}
