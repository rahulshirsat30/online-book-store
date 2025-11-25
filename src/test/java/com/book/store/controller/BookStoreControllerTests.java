package com.book.store.controller;

import com.book.store.dto.BookDTO;
import com.book.store.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookStoreController.class)
public class BookStoreControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookService bookService;

    @Test
    void testCreateBook() throws Exception {
        BookDTO bookDTO = new BookDTO("Test Book", "Test Author", new BigDecimal("29.99"));
        BookDTO savedBookDTO = new BookDTO("Test Book", "Test Author", new BigDecimal("29.99"));
        savedBookDTO.setId(1L);
        
        when(bookService.createBook(any(BookDTO.class))).thenReturn(savedBookDTO);
        
        mockMvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(bookDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Book"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void testGetAllBooks() throws Exception {
        BookDTO book1 = new BookDTO("Book 1", "Author 1", new BigDecimal("19.99"));
        book1.setId(1L);
        BookDTO book2 = new BookDTO("Book 2", "Author 2", new BigDecimal("24.99"));
        book2.setId(2L);
        
        when(bookService.getAllBooks()).thenReturn(Arrays.asList(book1, book2));
        
        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Book 1"));
    }

    @Test
    void testGetBookById() throws Exception {
        BookDTO bookDTO = new BookDTO("Test Book", "Test Author", new BigDecimal("29.99"));
        bookDTO.setId(1L);
        
        when(bookService.getBookById(1L)).thenReturn(Optional.of(bookDTO));
        
        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Book"));
    }

    @Test
    void testGetBookById_NotFound() throws Exception {
        when(bookService.getBookById(999L)).thenReturn(Optional.empty());
        
        mockMvc.perform(get("/api/v1/books/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateBook() throws Exception {
        BookDTO updatedBookDTO = new BookDTO("Updated Title", "Updated Author", new BigDecimal("29.99"));
        updatedBookDTO.setId(1L);
        
        when(bookService.updateBook(eq(1L), any(BookDTO.class))).thenReturn(Optional.of(updatedBookDTO));
        
        mockMvc.perform(put("/api/v1/books/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedBookDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"));
    }

    @Test
    void testUpdateBook_NotFound() throws Exception {
        BookDTO updatedBook = new BookDTO("Updated Title", "Updated Author", new BigDecimal("100.45"));

        when(bookService.updateBook(eq(999L), any(BookDTO.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/books/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedBook)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteBook() throws Exception {
        when(bookService.deleteBook(1L)).thenReturn(true);
        
        mockMvc.perform(delete("/api/v1/books/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testDeleteBook_NotFound() throws Exception {
        when(bookService.deleteBook(999L)).thenReturn(false);
        
        mockMvc.perform(delete("/api/v1/books/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testSearchByTitle() throws Exception {
        BookDTO bookDTO = new BookDTO("Test Book", "Test Author", new BigDecimal("29.99"));
        bookDTO.setId(1L);
        
        when(bookService.searchBooksByTitle("Test")).thenReturn(Arrays.asList(bookDTO));
        
        mockMvc.perform(get("/api/v1/books/search/title")
                .param("title", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Test Book"));
    }

    @Test
    void testSearchByAuthor() throws Exception {
        BookDTO bookDTO = new BookDTO("Test Book", "Test Author", new BigDecimal("29.99"));
        bookDTO.setId(1L);
        
        when(bookService.searchBooksByAuthor("Test")).thenReturn(Arrays.asList(bookDTO));
        
        mockMvc.perform(get("/api/v1/books/search/author")
                .param("author", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].author").value("Test Author"));
    }
}