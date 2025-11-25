package com.book.store.service;

import com.book.store.dto.OrderDTO;
import com.book.store.dto.OrderItemDTO;
import com.book.store.mapper.OrderMapper;
import com.book.store.model.Book;
import com.book.store.model.Order;
import com.book.store.model.OrderStatus;
import com.book.store.repository.BookRepository;
import com.book.store.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private OrderMapper orderMapper;

    public Page<OrderDTO> getAllOrders(Pageable pageable) {
        logger.info("Fetching orders with pagination: {}", pageable);
        Page<Order> orders = orderRepository.findAll(pageable);
        return orders.map(orderMapper::toDTO);
    }

    public Optional<OrderDTO> getOrderById(Long id) {
        logger.info("Fetching order by id: {}", id);
        return orderRepository.findById(id)
                .map(orderMapper::toDTO);
    }

    public Page<OrderDTO> getOrdersByCustomerEmail(String email, Pageable pageable) {
        logger.info("Fetching orders for customer: {}", email);
        Page<Order> orders = orderRepository.findByCustomerEmailIgnoreCase(email, pageable);
        return orders.map(orderMapper::toDTO);
    }

    public Page<OrderDTO> getOrdersByStatus(OrderStatus status, Pageable pageable) {
        logger.info("Fetching orders with status: {}", status);
        Page<Order> orders = orderRepository.findByStatus(status, pageable);
        return orders.map(orderMapper::toDTO);
    }

    @Transactional
    public OrderDTO createOrder(OrderDTO orderDTO) {
        logger.info("Creating new order for customer: {}", orderDTO.getCustomerEmail());
        
        // Validate order items and check stock
        validateOrderItems(orderDTO.getOrderItems());
        
        // Calculate total amount
        BigDecimal calculatedTotal = calculateTotalAmount(orderDTO.getOrderItems());
        orderDTO.setTotalAmount(calculatedTotal);
        
        // Convert to entity and save
        Order order = orderMapper.toEntity(orderDTO);
        order.setStatus(OrderStatus.PENDING);
        
        // Update stock quantities
        updateBookStock(orderDTO.getOrderItems(), false);
        
        Order savedOrder = orderRepository.save(order);
        logger.info("Order created successfully with id: {}", savedOrder.getId());
        
        return orderMapper.toDTO(savedOrder);
    }

    @Transactional
    public Optional<OrderDTO> updateOrderStatus(Long id, OrderStatus newStatus) {
        logger.info("Updating order {} status to: {}", id, newStatus);
        
        return orderRepository.findById(id)
                .map(order -> {
                    OrderStatus currentStatus = order.getStatus();
                    
                    // Validate status transition
                    if (!currentStatus.canTransitionTo(newStatus)) {
                        throw new IllegalArgumentException(
                            String.format("Cannot transition from %s to %s", currentStatus, newStatus));
                    }
                    
                    // Handle stock restoration for cancelled orders
                    if (newStatus == OrderStatus.CANCELLED && currentStatus.isActive()) {
                        restoreBookStock(order);
                    }
                    
                    order.setStatus(newStatus);
                    Order updatedOrder = orderRepository.save(order);
                    logger.info("Order status updated successfully: {}", updatedOrder.getId());
                    
                    return orderMapper.toDTO(updatedOrder);
                });
    }

    @Transactional
    public boolean cancelOrder(Long id) {
        logger.info("Cancelling order with id: {}", id);
        
        return orderRepository.findById(id)
                .map(order -> {
                    if (order.getStatus().canTransitionTo(OrderStatus.CANCELLED)) {
                        // Restore stock if order was active
                        if (order.getStatus().isActive()) {
                            restoreBookStock(order);
                        }
                        
                        order.setStatus(OrderStatus.CANCELLED);
                        orderRepository.save(order);
                        logger.info("Order cancelled successfully: {}", id);
                        return true;
                    } else {
                        logger.warn("Order {} cannot be cancelled from status: {}", id, order.getStatus());
                        return false;
                    }
                })
                .orElse(false);
    }

    public Page<OrderDTO> searchOrders(String customerEmail, OrderStatus status, 
                                      LocalDateTime startDate, LocalDateTime endDate, 
                                      Pageable pageable) {
        logger.info("Searching orders with criteria - email: {}, status: {}, dates: {} to {}", 
                   customerEmail, status, startDate, endDate);
        
        Page<Order> orders = orderRepository.searchOrders(customerEmail, status, startDate, endDate, pageable);
        return orders.map(orderMapper::toDTO);
    }

    public List<Object[]> getOrderStatusStatistics() {
        logger.info("Fetching order status statistics");
        return orderRepository.getOrderStatusStatistics();
    }

    public long getOrdersCountByStatus(OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    public long getTotalOrdersCount() {
        return orderRepository.count();
    }

    // Private helper methods
    private void validateOrderItems(List<OrderItemDTO> orderItems) {
        if (orderItems == null || orderItems.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        
        for (OrderItemDTO item : orderItems) {
            // Validate book exists
            Book book = bookRepository.findById(item.getBookId())
                    .orElseThrow(() -> new IllegalArgumentException("Book not found: " + item.getBookId()));
            
            // Check stock availability
            if (book.getStockQuantity() < item.getQuantity()) {
                throw new IllegalArgumentException(
                    String.format("Insufficient stock for book '%s'. Available: %d, Requested: %d", 
                                 book.getTitle(), book.getStockQuantity(), item.getQuantity()));
            }
            
            // Validate price matches current book price
            if (item.getPrice().compareTo(book.getPrice()) != 0) {
                logger.warn("Price mismatch for book {}: order price {}, current price {}", 
                          book.getTitle(), item.getPrice(), book.getPrice());
            }
        }
    }
    
    private BigDecimal calculateTotalAmount(List<OrderItemDTO> orderItems) {
        return orderItems.stream()
                .map(OrderItemDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    private void updateBookStock(List<OrderItemDTO> orderItems, boolean restore) {
        for (OrderItemDTO item : orderItems) {
            Book book = bookRepository.findById(item.getBookId())
                    .orElseThrow(() -> new IllegalArgumentException("Book not found: " + item.getBookId()));
            
            int newStock = restore 
                ? book.getStockQuantity() + item.getQuantity()
                : book.getStockQuantity() - item.getQuantity();
            
            book.setStockQuantity(Math.max(0, newStock));
            bookRepository.save(book);
            
            logger.debug("Updated stock for book {}: {}", book.getTitle(), book.getStockQuantity());
        }
    }
    
    private void restoreBookStock(Order order) {
        logger.info("Restoring stock for cancelled order: {}", order.getId());
        order.getOrderItems().forEach(orderItem -> {
            Book book = orderItem.getBook();
            book.setStockQuantity(book.getStockQuantity() + orderItem.getQuantity());
            bookRepository.save(book);
            logger.debug("Restored {} units for book: {}", orderItem.getQuantity(), book.getTitle());
        });
    }
}