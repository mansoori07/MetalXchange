package com.example.security.repositories;

import com.example.security.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);

    @Query("SELECT o FROM Order o WHERE o.orderDate >= :start AND o.orderDate < :end")
    List<Order> findOrdersPlacedBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
