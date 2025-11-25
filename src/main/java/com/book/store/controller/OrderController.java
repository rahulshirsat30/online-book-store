package com.book.store.controller;

import com.book.store.dto.OrderDTO;
import com.book.store.model.OrderStatus;
import com.book.store.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@Validated
public class OrderController {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderService orderService;

    // GET all orders with pagination
    @GetMapping
    public ResponseEntity<Page<OrderDTO>> getAllOrders(
            @RequestParam(required = false, defaultValue = "0") @Min(0) int page,
            @RequestParam(required = false, defaultValue = "10") @Min(1) int size,
            @RequestParam(required = false, defaultValue = "orderDate") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortDirection) {
        
        try {
            Sort sort = sortDirection.equalsIgnoreCase("desc") 
                ? Sort.by(sortBy).descending() 
                : Sort.by(sortBy).ascending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<OrderDTO> orders = orderService.getAllOrders(pageable);
            
            logger.info("Retrieved {} orders (page {}/{})", 
                       orders.getContent().size(), page + 1, orders.getTotalPages());
            
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Error retrieving orders", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // GET an order by ID
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable @Min(1) Long id) {
        logger.info("Fetching order with id: {}", id);
        
        return orderService.getOrderById(id)
                .map(order -> {
                    logger.info("Order found: {}", order.getId());
                    return ResponseEntity.ok(order);
                })
                .orElseGet(() -> {
                    logger.warn("Order not found with id: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    // GET orders by customer email
    @GetMapping("/customer/{email}")
    public ResponseEntity<Page<OrderDTO>> getOrdersByCustomer(
            @PathVariable String email,
            @RequestParam(required = false, defaultValue = "0") @Min(0) int page,
            @RequestParam(required = false, defaultValue = "10") @Min(1) int size) {
        
        try {
            logger.info("Fetching orders for customer: {}", email);
            Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
            Page<OrderDTO> orders = orderService.getOrdersByCustomerEmail(email, pageable);
            
            logger.info("Found {} orders for customer: {}", orders.getContent().size(), email);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Error fetching orders for customer: {}", email, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // GET orders by status
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<OrderDTO>> getOrdersByStatus(
            @PathVariable OrderStatus status,
            @RequestParam(required = false, defaultValue = "0") @Min(0) int page,
            @RequestParam(required = false, defaultValue = "10") @Min(1) int size) {
        
        try {
            logger.info("Fetching orders with status: {}", status);
            Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
            Page<OrderDTO> orders = orderService.getOrdersByStatus(status, pageable);
            
            logger.info("Found {} orders with status: {}", orders.getContent().size(), status);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Error fetching orders by status: {}", status, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // POST - create a new order
    @PostMapping
    public ResponseEntity<?> createOrder(@Valid @RequestBody OrderDTO orderDTO) {
        try {
            logger.info("Creating new order for customer: {}", orderDTO.getCustomerEmail());
            OrderDTO createdOrder = orderService.createOrder(orderDTO);
            
            logger.info("Order created successfully with id: {}", createdOrder.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
        } catch (IllegalArgumentException e) {
            logger.error("Validation error creating order: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error creating order", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error"));
        }
    }

    // PATCH - update order status
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable @Min(1) Long id, 
            @RequestParam OrderStatus status) {
        
        try {
            logger.info("Updating order {} status to: {}", id, status);
            return orderService.updateOrderStatus(id, status)
                    .map(updatedOrder -> {
                        logger.info("Order status updated successfully: {}", updatedOrder.getId());
                        return ResponseEntity.ok(updatedOrder);
                    })
                    .orElseGet(() -> {
                        logger.warn("Order not found for status update: {}", id);
                        return ResponseEntity.notFound().build();
                    });
        } catch (IllegalArgumentException e) {
            logger.error("Invalid status transition: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error updating order status", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error"));
        }
    }

    // DELETE - cancel an order
    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable @Min(1) Long id) {
        try {
            logger.info("Cancelling order with id: {}", id);
            boolean cancelled = orderService.cancelOrder(id);
            
            if (cancelled) {
                logger.info("Order cancelled successfully: {}", id);
                return ResponseEntity.ok(Map.of("message", "Order cancelled successfully"));
            } else {
                logger.warn("Order not found or cannot be cancelled: {}", id);
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Order cannot be cancelled"));
            }
        } catch (Exception e) {
            logger.error("Error cancelling order", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error"));
        }
    }

    // GET - search orders with multiple criteria
    @GetMapping("/search")
    public ResponseEntity<Page<OrderDTO>> searchOrders(
            @RequestParam(required = false) String customerEmail,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false, defaultValue = "0") @Min(0) int page,
            @RequestParam(required = false, defaultValue = "10") @Min(1) int size) {
        
        try {
            logger.info("Searching orders with criteria - email: {}, status: {}, dates: {} to {}", 
                       customerEmail, status, startDate, endDate);
            
            Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());
            Page<OrderDTO> orders = orderService.searchOrders(customerEmail, status, startDate, endDate, pageable);
            
            logger.info("Found {} orders matching search criteria", orders.getContent().size());
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Error searching orders", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // GET - order statistics
    @GetMapping("/statistics")
    public ResponseEntity<?> getOrderStatistics() {
        try {
            logger.info("Fetching order statistics");
            List<Object[]> statistics = orderService.getOrderStatusStatistics();
            long totalOrders = orderService.getTotalOrdersCount();
            
            Map<String, Object> stats = Map.of(
                "statusStatistics", statistics,
                "totalOrders", totalOrders
            );
            
            logger.info("Retrieved order statistics");
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            logger.error("Error getting order statistics", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error"));
        }
    }

    // GET - count orders by status
    @GetMapping("/count/status/{status}")
    public ResponseEntity<Map<String, Long>> getOrdersCountByStatus(@PathVariable OrderStatus status) {
        try {
            Long count = orderService.getOrdersCountByStatus(status);
            logger.info("Orders with status {}: {}", status, count);
            return ResponseEntity.ok(Map.of("count", count));
        } catch (Exception e) {
            logger.error("Error getting orders count by status", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}