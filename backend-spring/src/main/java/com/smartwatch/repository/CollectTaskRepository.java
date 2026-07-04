package com.smartwatch.repository;

import com.smartwatch.entity.CollectTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CollectTaskRepository extends JpaRepository<CollectTask, Long> {
}
