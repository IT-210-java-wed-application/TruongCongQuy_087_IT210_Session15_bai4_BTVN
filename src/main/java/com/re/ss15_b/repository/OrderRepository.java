package com.re.ss15_b.repository;

import com.re.ss15_b.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByUserIdAndStatus(
            Long userId,
            String status,
            Pageable pageable
    );

    Page<Order> findByUserId(
            Long userId,
            Pageable pageable
    );
}