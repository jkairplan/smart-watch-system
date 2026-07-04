package com.smartwatch.repository;

import com.smartwatch.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByGroupIdOrderByCreatedAtAsc(Long groupId);
    List<ChatMessage> findBySenderIdAndReceiverIdOrderByCreatedAtAsc(Long senderId, Long receiverId);
    List<ChatMessage> findTop200ByOrderByCreatedAtDesc();
    long countBySenderIdAndReceiverIdAndCreatedAtAfter(Long senderId, Long receiverId, LocalDateTime after);
    long countByGroupIdAndSenderIdNotAndCreatedAtAfter(Long groupId, Long senderId, LocalDateTime after);
    @Query("SELECT m FROM ChatMessage m WHERE m.groupId = :gid ORDER BY m.createdAt DESC")
    List<ChatMessage> findLatestByGroup(@Param("gid") Long groupId, Pageable pageable);

    @Query("SELECT m FROM ChatMessage m WHERE (m.senderId = :u1 AND m.receiverId = :u2) OR (m.senderId = :u2 AND m.receiverId = :u1) ORDER BY m.createdAt ASC")
    List<ChatMessage> findConversationMessages(@Param("u1") Long u1, @Param("u2") Long u2);

    @Query("SELECT m FROM ChatMessage m WHERE (m.senderId = :u1 AND m.receiverId = :u2) OR (m.senderId = :u2 AND m.receiverId = :u1) ORDER BY m.createdAt DESC")
    List<ChatMessage> findLatestPrivate(@Param("u1") Long u1, @Param("u2") Long u2, Pageable pageable);
}
