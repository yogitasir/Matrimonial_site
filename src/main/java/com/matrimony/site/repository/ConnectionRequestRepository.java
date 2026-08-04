package com.matrimony.site.repository;

import com.matrimony.site.entity.ConnectionRequest;
import com.matrimony.site.entity.ConnectionRequestStatus;
import com.matrimony.site.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ConnectionRequestRepository extends JpaRepository<ConnectionRequest, Long> {

    long countBySenderAndStatus(User sender, ConnectionRequestStatus status);

    @Query("""
            SELECT cr FROM ConnectionRequest cr
            JOIN FETCH cr.sender
            JOIN FETCH cr.receiver
            WHERE cr.receiver.id = :userId AND cr.status = :status
            ORDER BY cr.createdAt DESC
            """)
    List<ConnectionRequest> findIncoming(@Param("userId") Long userId,
                                         @Param("status") ConnectionRequestStatus status);

    @Query("""
            SELECT cr FROM ConnectionRequest cr
            JOIN FETCH cr.sender
            JOIN FETCH cr.receiver
            WHERE cr.sender.id = :userId AND cr.status = :status
            ORDER BY cr.createdAt DESC
            """)
    List<ConnectionRequest> findOutgoing(@Param("userId") Long userId,
                                         @Param("status") ConnectionRequestStatus status);

    @Query("""
            SELECT cr FROM ConnectionRequest cr
            WHERE (cr.sender.id = :userId OR cr.receiver.id = :userId)
            ORDER BY cr.updatedAt DESC
            """)
    List<ConnectionRequest> findAllForUser(@Param("userId") Long userId);

    @Query("""
            SELECT cr FROM ConnectionRequest cr
            WHERE ((cr.sender.id = :userOne AND cr.receiver.id = :userTwo)
                OR (cr.sender.id = :userTwo AND cr.receiver.id = :userOne))
            AND cr.status IN :statuses
            """)
    Optional<ConnectionRequest> findActiveBetweenUsers(@Param("userOne") Long userOne,
                                                       @Param("userTwo") Long userTwo,
                                                       @Param("statuses") List<ConnectionRequestStatus> statuses);

    @Query("""
            SELECT cr FROM ConnectionRequest cr
            JOIN FETCH cr.sender
            JOIN FETCH cr.receiver
            WHERE cr.id = :id
            """)
    Optional<ConnectionRequest> findByIdWithUsers(@Param("id") Long id);

    @Query("""
            SELECT cr FROM ConnectionRequest cr
            JOIN FETCH cr.sender
            JOIN FETCH cr.receiver
            WHERE (cr.sender.id = :userOne AND cr.receiver.id = :userTwo)
               OR (cr.sender.id = :userTwo AND cr.receiver.id = :userOne)
            ORDER BY cr.updatedAt DESC
            """)
    List<ConnectionRequest> findBetweenUsersOrderByUpdatedAtDesc(@Param("userOne") Long userOne,
                                                                 @Param("userTwo") Long userTwo,
                                                                 Pageable pageable);
}
