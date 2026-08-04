package com.matrimony.site.repository;

import com.matrimony.site.entity.Conversation;
import com.matrimony.site.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    @Query("""
            SELECT c FROM Conversation c
            JOIN FETCH c.userOne
            JOIN FETCH c.userTwo
            JOIN FETCH c.connectionRequest
            WHERE c.userOne.id = :userId OR c.userTwo.id = :userId
            ORDER BY c.createdAt DESC
            """)
    List<Conversation> findAllForUser(@Param("userId") Long userId);

    @Query("""
            SELECT c FROM Conversation c
            JOIN FETCH c.userOne
            JOIN FETCH c.userTwo
            JOIN FETCH c.connectionRequest
            WHERE c.id = :id
            """)
    Optional<Conversation> findByIdWithUsers(@Param("id") Long id);

    @Query("""
            SELECT c FROM Conversation c
            JOIN FETCH c.connectionRequest
            WHERE (c.userOne.id = :userOneId AND c.userTwo.id = :userTwoId)
               OR (c.userOne.id = :userTwoId AND c.userTwo.id = :userOneId)
            """)
    Optional<Conversation> findBetweenUsers(@Param("userOneId") Long userOneId,
                                            @Param("userTwoId") Long userTwoId);
}
