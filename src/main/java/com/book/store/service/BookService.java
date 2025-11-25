package com.book.store.service;

import com.book.store.dto.BookDTO;
import com.book.store.model.Book;
import com.book.store.repository.BookRepository;
import com.book.store.mapper.BookMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookService {
    
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private BookMapper bookMapper;

    public List<BookDTO> getAllBooks() {
        logger.info("Fetching all books");
        List<Book> books = bookRepository.findAll();
        return bookMapper.toDTO(books);
    }

    public Page<BookDTO> getAllBooks(Pageable pageable) {
        logger.info("Fetching books with pagination: {}", pageable);
        Page<Book> books = bookRepository.findAll(pageable);
        return books.map(bookMapper::toDTO);
    }

    public Optional<BookDTO> getBookById(Long id) {
        logger.info("Fetching book by id: {}", id);
        return bookRepository.findById(id)
                .map(bookMapper::toDTO);
    }

    public List<BookDTO> searchBooksByTitle(String title) {
        logger.info("Searching books by title: {}", title);
        List<Book> books = bookRepository.findByTitleContainingIgnoreCase(title);
        return bookMapper.toDTO(books);
    }

    public List<BookDTO> searchBooksByAuthor(String author) {
        logger.info("Searching books by author: {}", author);
        List<Book> books = bookRepository.findByAuthorContainingIgnoreCase(author);
        return bookMapper.toDTO(books);
    }

    public List<BookDTO> getBooksByCategory(String category) {
        logger.info("Fetching books by category: {}", category);
        List<Book> books = bookRepository.findByCategoryIgnoreCase(category);
        return bookMapper.toDTO(books);
    }

    public BookDTO createBook(BookDTO bookDTO) {
        logger.info("Creating new book: {}", bookDTO.getTitle());
        
        // Check if ISBN already exists
        if (bookDTO.getIsbn() != null && bookRepository.existsByIsbn(bookDTO.getIsbn())) {
            throw new IllegalArgumentException("Book with ISBN " + bookDTO.getIsbn() + " already exists");
        }
        
        Book book = bookMapper.toEntity(bookDTO);
        Book savedBook = bookRepository.save(book);
        logger.info("Book created successfully with id: {}", savedBook.getId());
        
        return bookMapper.toDTO(savedBook);
    }

    public Optional<BookDTO> updateBook(Long id, BookDTO bookDTO) {
        logger.info("Updating book with id: {}", id);
        
        return bookRepository.findById(id)
                .map(existingBook -> {
                    // Check ISBN uniqueness if changing
                    if (bookDTO.getIsbn() != null && 
                        !bookDTO.getIsbn().equals(existingBook.getIsbn()) &&
                        bookRepository.existsByIsbn(bookDTO.getIsbn())) {
                        throw new IllegalArgumentException("Book with ISBN " + bookDTO.getIsbn() + " already exists");
                    }
                    
                    // Update fields
                    existingBook.setTitle(bookDTO.getTitle());
                    existingBook.setAuthor(bookDTO.getAuthor());
                    existingBook.setPrice(bookDTO.getPrice());
                    existingBook.setIsbn(bookDTO.getIsbn());
                    existingBook.setCategory(bookDTO.getCategory());
                    existingBook.setStockQuantity(bookDTO.getStockQuantity());
                    
                    Book updatedBook = bookRepository.save(existingBook);
                    logger.info("Book updated successfully: {}", updatedBook.getId());
                    
                    return bookMapper.toDTO(updatedBook);
                });
    }

    public boolean deleteBook(Long id) {
        logger.info("Deleting book with id: {}", id);
        
        if (bookRepository.existsById(id)) {
            bookRepository.deleteById(id);
            logger.info("Book deleted successfully: {}", id);
            return true;
        }
        
        logger.warn("Book not found for deletion: {}", id);
        return false;
    }

    public boolean updateStock(Long id, Integer quantity) {
        logger.info("Updating stock for book id: {} to quantity: {}", id, quantity);
        
        return bookRepository.findById(id)
                .map(book -> {
                    book.setStockQuantity(quantity);
                    bookRepository.save(book);
                    logger.info("Stock updated successfully for book: {}", id);
                    return true;
                })
                .orElse(false);
    }

    public Long getTotalBooksCount() {
        return bookRepository.count();
    }
}