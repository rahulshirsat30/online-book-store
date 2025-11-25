// BookRepository.java
package com.book.store.repository;

import com.book.store.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    // Find books by title containing (case-insensitive)
    List<Book> findByTitleContainingIgnoreCase(String title);
    
    // Find books by author containing (case-insensitive)
    List<Book> findByAuthorContainingIgnoreCase(String author);
    
    // Find books by category (case-insensitive)
    List<Book> findByCategoryIgnoreCase(String category);
    
    // Find books by price range
    List<Book> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    // Find books in stock (stock quantity > 0)
    List<Book> findByStockQuantityGreaterThan(Integer minStock);
    
    // Check if book exists by ISBN
    boolean existsByIsbn(String isbn);
    
    // Find book by ISBN
    Book findByIsbn(String isbn);
    
    // Custom query to search books by title or author
    @Query("SELECT b FROM Book b WHERE " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.author) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Book> searchByTitleOrAuthor(@Param("searchTerm") String searchTerm);
    
    // Find books with pagination and sorting
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    
    // Get all distinct categories
    @Query("SELECT DISTINCT b.category FROM Book b WHERE b.category IS NOT NULL ORDER BY b.category")
    List<String> findAllCategories();
    
    // Count books by category
    long countByCategory(String category);
}