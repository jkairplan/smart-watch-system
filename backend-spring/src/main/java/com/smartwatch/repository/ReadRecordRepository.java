package com.smartwatch.repository;

import com.smartwatch.entity.ReadRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReadRecordRepository extends JpaRepository<ReadRecord, Long> {
    Optional<ReadRecord> findByUserIdAndChatTypeAndChatId(Long userId, String chatType, Long chatId);
    List<ReadRecord> findByUserId(Long userId);
}
