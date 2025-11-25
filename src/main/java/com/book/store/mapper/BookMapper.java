package com.book.store.mapper;

import com.book.store.dto.BookDTO;
import com.book.store.model.Book;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class BookMapper {

    public BookDTO toDTO(Book book) {
        if (book == null) {
            return null;
        }
        
        BookDTO dto = new BookDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setPrice(book.getPrice());
        dto.setIsbn(book.getIsbn());
        dto.setCategory(book.getCategory());
        dto.setStockQuantity(book.getStockQuantity());
        
        return dto;
    }

    public Book toEntity(BookDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Book book = new Book();
        book.setId(dto.getId());
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setPrice(dto.getPrice());
        book.setIsbn(dto.getIsbn());
        book.setCategory(dto.getCategory());
        book.setStockQuantity(dto.getStockQuantity());
        
        return book;
    }

    public List<BookDTO> toDTO(List<Book> books) {
        if (books == null) {
            return null;
        }
        
        return books.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<Book> toEntity(List<BookDTO> dtos) {
        if (dtos == null) {
            return null;
        }
        
        return dtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}