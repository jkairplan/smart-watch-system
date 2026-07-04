package com.smartwatch.repository;

import com.smartwatch.entity.EmployeeTool;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EmployeeToolRepository extends JpaRepository<EmployeeTool, Long> {
    List<EmployeeTool> findByEmployeeId(Long employeeId);
    void deleteByEmployeeId(Long employeeId);
    void deleteByEmployeeIdAndToolId(Long employeeId, Long toolId);
}
