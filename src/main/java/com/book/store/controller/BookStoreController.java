// BookStoreController.java
package com.book.store.controller;

import com.book.store.dto.BookDTO;
import com.book.store.service.BookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/books")
@Validated
public class BookStoreController {
    
    private static final Logger logger = LoggerFactory.getLogger(BookStoreController.class);

    @Autowired
    private BookService bookService;

    // GET all books with optional pagination
    @GetMapping
    public ResponseEntity<List<BookDTO>> getAllBooks(
            @RequestParam(required = false, defaultValue = "0") @Min(0) int page,
            @RequestParam(required = false, defaultValue = "10") @Min(1) int size,
            @RequestParam(required = false, defaultValue = "id") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDirection) {
        
        try {
            if (page == 0 && size == 10) {
                // Return all books if default pagination
                List<BookDTO> books = bookService.getAllBooks();
                logger.info("Retrieved {} books", books.size());
                return ResponseEntity.ok(books);
            } else {
                // Return paginated results
                Sort sort = sortDirection.equalsIgnoreCase("desc") 
                    ? Sort.by(sortBy).descending() 
                    : Sort.by(sortBy).ascending();
                
                Pageable pageable = PageRequest.of(page, size, sort);
                Page<BookDTO> books = bookService.getAllBooks(pageable);
                logger.info("Retrieved {} books (page {}/{})", books.getContent().size(), page + 1, books.getTotalPages());
                
                return ResponseEntity.ok(books.getContent());
            }
        } catch (Exception e) {
            logger.error("Error retrieving books", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // GET a book by ID
    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> getBookById(@PathVariable @Min(1) Long id) {
        logger.info("Fetching book with id: {}", id);
        
        return bookService.getBookById(id)
                .map(book -> {
                    logger.info("Book found: {}", book.getTitle());
                    return ResponseEntity.ok(book);
                })
                .orElseGet(() -> {
                    logger.warn("Book not found with id: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    // POST - create a new book
    @PostMapping
    public ResponseEntity<?> createBook(@Valid @RequestBody BookDTO bookDTO) {
        try {
            logger.info("Creating new book: {}", bookDTO.getTitle());
            BookDTO createdBook = bookService.createBook(bookDTO);
            logger.info("Book created successfully with id: {}", createdBook.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdBook);
        } catch (IllegalArgumentException e) {
            logger.error("Validation error creating book: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error creating book", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error"));
        }
    }

    // PUT - update a book by ID
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBook(@PathVariable @Min(1) Long id, @Valid @RequestBody BookDTO bookDTO) {
        try {
            logger.info("Updating book with id: {}", id);
            return bookService.updateBook(id, bookDTO)
                    .map(updatedBook -> {
                        logger.info("Book updated successfully: {}", updatedBook.getId());
                        return ResponseEntity.ok(updatedBook);
                    })
                    .orElseGet(() -> {
                        logger.warn("Book not found for update: {}", id);
                        return ResponseEntity.notFound().build();
                    });
        } catch (IllegalArgumentException e) {
            logger.error("Validation error updating book: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error updating book", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error"));
        }
    }

    // DELETE - remove a book by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable @Min(1) Long id) {
        try {
            logger.info("Deleting book with id: {}", id);
            boolean deleted = bookService.deleteBook(id);
            
            if (deleted) {
                logger.info("Book deleted successfully: {}", id);
                return ResponseEntity.noContent().build();
            } else {
                logger.warn("Book not found for deletion: {}", id);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Error deleting book", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // GET - search books by title
    @GetMapping("/search/title")
    public ResponseEntity<List<BookDTO>> searchByTitle(@RequestParam String title) {
        try {
            logger.info("Searching books by title: {}", title);
            List<BookDTO> books = bookService.searchBooksByTitle(title);
            logger.info("Found {} books matching title: {}", books.size(), title);
            return ResponseEntity.ok(books);
        } catch (Exception e) {
            logger.error("Error searching books by title", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // GET - search books by author
    @GetMapping("/search/author")
    public ResponseEntity<List<BookDTO>> searchByAuthor(@RequestParam String author) {
        try {
            logger.info("Searching books by author: {}", author);
            List<BookDTO> books = bookService.searchBooksByAuthor(author);
            logger.info("Found {} books by author: {}", books.size(), author);
            return ResponseEntity.ok(books);
        } catch (Exception e) {
            logger.error("Error searching books by author", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // GET - get books by category
    @GetMapping("/category/{category}")
    public ResponseEntity<List<BookDTO>> getBooksByCategory(@PathVariable String category) {
        try {
            logger.info("Fetching books by category: {}", category);
            List<BookDTO> books = bookService.getBooksByCategory(category);
            logger.info("Found {} books in category: {}", books.size(), category);
            return ResponseEntity.ok(books);
        } catch (Exception e) {
            logger.error("Error fetching books by category", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // PATCH - update stock quantity
    @PatchMapping("/{id}/stock")
    public ResponseEntity<?> updateStock(@PathVariable @Min(1) Long id, @RequestParam @Min(0) Integer quantity) {
        try {
            logger.info("Updating stock for book id: {} to quantity: {}", id, quantity);
            boolean updated = bookService.updateStock(id, quantity);
            
            if (updated) {
                logger.info("Stock updated successfully for book: {}", id);
                return ResponseEntity.ok(Map.of("message", "Stock updated successfully"));
            } else {
                logger.warn("Book not found for stock update: {}", id);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Error updating stock", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error"));
        }
    }

    // GET - get total count of books
    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getTotalCount() {
        try {
            Long count = bookService.getTotalBooksCount();
            logger.info("Total books count: {}", count);
            return ResponseEntity.ok(Map.of("totalBooks", count));
        } catch (Exception e) {
            logger.error("Error getting books count", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}