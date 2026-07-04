package com.smartwatch.repository;

import com.smartwatch.entity.DataWarehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DataWarehouseRepository extends JpaRepository<DataWarehouse, Long> {
}
