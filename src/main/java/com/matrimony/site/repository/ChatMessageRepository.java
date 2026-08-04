package com.matrimony.site.repository;

import com.matrimony.site.entity.ChatMessage;
import com.matrimony.site.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    long countByConversation(Conversation conversation);

    @Query("""
            SELECT m FROM ChatMessage m
            JOIN FETCH m.sender
            WHERE m.conversation.id = :conversationId
            ORDER BY m.sentAt ASC
            """)
    List<ChatMessage> findByConversationId(@Param("conversationId") Long conversationId);

    @Query("""
            SELECT COUNT(m) FROM ChatMessage m
            WHERE m.conversation.id = :conversationId
            AND m.sender.id <> :userId
            AND (:lastReadAt IS NULL OR m.sentAt > :lastReadAt)
            """)
    long countUnreadForUser(@Param("conversationId") Long conversationId,
                            @Param("userId") Long userId,
                            @Param("lastReadAt") java.time.LocalDateTime lastReadAt);
}
