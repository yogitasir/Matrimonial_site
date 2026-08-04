package com.matrimony.site.repository;

import com.matrimony.site.entity.Conversation;
import com.matrimony.site.entity.ConversationReadState;
import com.matrimony.site.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConversationReadStateRepository extends JpaRepository<ConversationReadState, Long> {
    Optional<ConversationReadState> findByUserAndConversation(User user, Conversation conversation);
}
