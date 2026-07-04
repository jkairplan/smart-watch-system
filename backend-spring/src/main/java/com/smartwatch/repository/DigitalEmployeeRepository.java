package com.smartwatch.repository;

import com.smartwatch.entity.DigitalEmployee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DigitalEmployeeRepository extends JpaRepository<DigitalEmployee, Long> {
}
