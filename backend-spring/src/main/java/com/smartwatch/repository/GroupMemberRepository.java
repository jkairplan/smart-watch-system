package com.smartwatch.repository;

import com.smartwatch.entity.GroupMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    List<GroupMember> findByGroupId(Long groupId);
    List<GroupMember> findByUserIdAndStatus(Long userId, String status);
    Optional<GroupMember> findByGroupIdAndUserId(Long groupId, Long userId);
}
