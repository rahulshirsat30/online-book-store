package com.book.store.repository;

import com.book.store.model.Order;
import com.book.store.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Find orders by customer email
    Page<Order> findByCustomerEmailIgnoreCase(String customerEmail, Pageable pageable);
    List<Order> findByCustomerEmailIgnoreCase(String customerEmail);
    
    // Find orders by customer name (containing search)
    Page<Order> findByCustomerNameContainingIgnoreCase(String customerName, Pageable pageable);
    
    // Find orders by status
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
    List<Order> findByStatus(OrderStatus status);
    
    // Find orders within date range
    Page<Order> findByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    // Find orders by customer email and status
    List<Order> findByCustomerEmailIgnoreCaseAndStatus(String customerEmail, OrderStatus status);
    
    // Count orders by status
    long countByStatus(OrderStatus status);
    
    // Custom query to find customer's order history ordered by date
    @Query("SELECT o FROM Order o WHERE LOWER(o.customerEmail) = LOWER(:email) ORDER BY o.orderDate DESC")
    Page<Order> findCustomerOrderHistory(@Param("email") String email, Pageable pageable);
    
    // Custom query to find recent orders (last N days)
    @Query("SELECT o FROM Order o WHERE o.orderDate >= :fromDate ORDER BY o.orderDate DESC")
    List<Order> findRecentOrders(@Param("fromDate") LocalDateTime fromDate);
    
    // Find orders with total amount greater than specified value
    Page<Order> findByTotalAmountGreaterThan(java.math.BigDecimal amount, Pageable pageable);
    
    // Custom query to get order statistics
    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> getOrderStatusStatistics();
    
    // Find orders by multiple statuses
    Page<Order> findByStatusIn(List<OrderStatus> statuses, Pageable pageable);
    
    // Custom query for order search with multiple criteria
    @Query("SELECT o FROM Order o WHERE " +
           "(:customerEmail IS NULL OR LOWER(o.customerEmail) LIKE LOWER(CONCAT('%', :customerEmail, '%'))) AND " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:startDate IS NULL OR o.orderDate >= :startDate) AND " +
           "(:endDate IS NULL OR o.orderDate <= :endDate)")
    Page<Order> searchOrders(@Param("customerEmail") String customerEmail,
                            @Param("status") OrderStatus status,
                            @Param("startDate") LocalDateTime startDate,
                            @Param("endDate") LocalDateTime endDate,
                            Pageable pageable);
}