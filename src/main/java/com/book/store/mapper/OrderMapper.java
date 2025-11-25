package com.book.store.mapper;

import com.book.store.dto.OrderDTO;
import com.book.store.dto.OrderItemDTO;
import com.book.store.model.Book;
import com.book.store.model.Order;
import com.book.store.model.OrderItem;
import com.book.store.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {
    
    @Autowired
    private BookRepository bookRepository;

    public OrderDTO toDTO(Order order) {
        if (order == null) {
            return null;
        }
        
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setCustomerName(order.getCustomerName());
        dto.setCustomerEmail(order.getCustomerEmail());
        dto.setDeliveryAddress(order.getDeliveryAddress());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setOrderDate(order.getOrderDate());
        dto.setUpdatedAt(order.getUpdatedAt());
        dto.setNotes(order.getNotes());
        
        // Map order items
        if (order.getOrderItems() != null) {
            List<OrderItemDTO> itemDTOs = order.getOrderItems().stream()
                    .map(this::toDTO)
                    .collect(Collectors.toList());
            dto.setOrderItems(itemDTOs);
        }
        
        return dto;
    }

    public Order toEntity(OrderDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Order order = new Order();
        order.setId(dto.getId());
        order.setCustomerName(dto.getCustomerName());
        order.setCustomerEmail(dto.getCustomerEmail());
        order.setDeliveryAddress(dto.getDeliveryAddress());
        order.setTotalAmount(dto.getTotalAmount());
        order.setStatus(dto.getStatus());
        order.setNotes(dto.getNotes());
        
        // Map order items
        if (dto.getOrderItems() != null) {
            List<OrderItem> items = dto.getOrderItems().stream()
                    .map(itemDTO -> toEntity(itemDTO, order))
                    .collect(Collectors.toList());
            order.setOrderItems(items);
        }
        
        return order;
    }

    public OrderItemDTO toDTO(OrderItem orderItem) {
        if (orderItem == null) {
            return null;
        }
        
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(orderItem.getId());
        dto.setQuantity(orderItem.getQuantity());
        dto.setPrice(orderItem.getPrice());
        
        // Set book information
        if (orderItem.getBook() != null) {
            dto.setBookId(orderItem.getBook().getId());
            dto.setBookTitle(orderItem.getBook().getTitle());
            dto.setBookAuthor(orderItem.getBook().getAuthor());
        }
        
        return dto;
    }

    public OrderItem toEntity(OrderItemDTO dto, Order order) {
        if (dto == null) {
            return null;
        }
        
        OrderItem orderItem = new OrderItem();
        orderItem.setId(dto.getId());
        orderItem.setQuantity(dto.getQuantity());
        orderItem.setPrice(dto.getPrice());
        orderItem.setOrder(order);
        
        // Set book reference
        if (dto.getBookId() != null) {
            Book book = bookRepository.findById(dto.getBookId())
                    .orElseThrow(() -> new IllegalArgumentException("Book not found: " + dto.getBookId()));
            orderItem.setBook(book);
        }
        
        return orderItem;
    }

    public List<OrderDTO> toDTO(List<Order> orders) {
        if (orders == null) {
            return null;
        }
        
        return orders.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<Order> toEntity(List<OrderDTO> dtos) {
        if (dtos == null) {
            return null;
        }
        
        return dtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}