package com.example.ecommerce_be.repository;

import com.example.ecommerce_be.model.EOrderStatus;
import com.example.ecommerce_be.model.Order;
import com.example.ecommerce_be.model.OrderDetail;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
    @Query("SELECT od FROM OrderDetail od WHERE od.order.user.id = :userId AND od.order.status = :status ORDER BY od.id DESC")
    List<OrderDetail> getOrdersByUserIdAndStatus(int userId, EOrderStatus status);

    @Query("select od from OrderDetail od where od.order.id = :orderId")
    List<OrderDetail> getOrderDetailByOrderId(int orderId);

    List<OrderDetail> findByOrder(Order order);
    @Query("SELECT DISTINCT od.order.id FROM OrderDetail od WHERE od.product.id = :productId AND od.order.pstatus = 'Success'")
    List<Long> findOrderIdsByProductId(@Param("productId") Long productId);

    @Query("SELECT DISTINCT od.product.id FROM OrderDetail od WHERE od.order.id IN :orderIds AND od.order.pstatus = 'Success'")
    List<Long> findProductIdsByOrderIds(@Param("orderIds") List<Long> orderIds);

    List<OrderDetail> findByOrderId(Long id);
}