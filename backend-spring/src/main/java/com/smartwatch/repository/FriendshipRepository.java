package com.smartwatch.repository;

import com.smartwatch.entity.Friendship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {
    List<Friendship> findByUserIdOrFriendIdAndStatus(Long userId, Long friendId, String status);
    List<Friendship> findByFriendIdAndStatus(Long friendId, String status);
    @Query("SELECT f FROM Friendship f WHERE (f.userId = ?1 AND f.friendId = ?2) OR (f.userId = ?2 AND f.friendId = ?1)")
    Optional<Friendship> findByUserIds(Long userId, Long friendId);
}
