package com.polycafe.api.repository;

import com.polycafe.api.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);
    List<Order> findAllByOrderByOrderDateDesc();

    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.user LEFT JOIN FETCH o.staff LEFT JOIN FETCH o.orderDetails od LEFT JOIN FETCH od.product ORDER BY o.orderDate DESC")
    List<Order> findAllWithDetails();
    List<Order> findByStaffOrderByOrderDateDesc(com.polycafe.api.entity.User staff);

    @org.springframework.data.jpa.repository.Query("SELECT o FROM Order o WHERE o.staff.id = :staffId AND o.orderDate >= :startTime AND (:endTime IS NULL OR o.orderDate <= :endTime) ORDER BY o.orderDate DESC")
    List<Order> findByStaffAndTimeRange(Long staffId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime);

    List<Order> findByStatusAndUpdatedAtBefore(String status, java.time.LocalDateTime time);
    List<Order> findByOrderDateBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);

    @org.springframework.data.jpa.repository.Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status != 'CANCELLED'")
    Double getTotalRevenue();

    @org.springframework.data.jpa.repository.Query("SELECT COUNT(o) FROM Order o")
    Long getTotalOrders();

    // Doanh thu theo ngày trong 7 ngày gần nhất (SQL Server)
    @org.springframework.data.jpa.repository.Query(value = "SELECT CAST(order_date AS DATE) as date, SUM(total_amount) as amount FROM orders WHERE order_date >= DATEADD(day, -7, GETDATE()) AND status != 'CANCELLED' GROUP BY CAST(order_date AS DATE) ORDER BY date ASC", nativeQuery = true)
    List<Object[]> getRevenueLast7Days();
}
