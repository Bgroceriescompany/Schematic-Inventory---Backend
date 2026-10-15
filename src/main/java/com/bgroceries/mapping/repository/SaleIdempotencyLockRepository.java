package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.SaleIdempotencyLock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SaleIdempotencyLockRepository extends JpaRepository<SaleIdempotencyLock, String> {
}
