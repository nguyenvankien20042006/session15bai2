package com.example.bai2.repository;

import com.example.bai2.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("UPDATE Order o SET o.status = 'CANCELLED' WHERE o.id = :orderId")
    @Modifying
    @Transactional
    public void cancelOrder(@Param("orderId") Long orderId);
}
