package com.example.ecommerce_be.repository;

import com.example.ecommerce_be.model.EOrderStatus;
import com.example.ecommerce_be.model.Order;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserId(Long userId, Sort sort);

    @Query("SELECT o FROM Order o WHERE o.user.id = :userId AND o.status = :status ORDER BY o.id DESC")
    List<Order> getOrdersByUserIdAndStatus(long userId, EOrderStatus status);

    List<Order> findByPstatus(String paid);


}