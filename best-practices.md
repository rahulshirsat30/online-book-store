# Best Practices Guide

This document outlines the coding standards and best practices for the Online Book Store project based on the established codebase and industry standards.

## Table of Contents

1. [Project Structure](#project-structure)
2. [REST API Guidelines](#rest-api-guidelines)
3. [Spring Framework Best Practices](#spring-framework-best-practices)
4. [JPA and Database Guidelines](#jpa-and-database-guidelines)
5. [Controller Layer Guidelines](#controller-layer-guidelines)
6. [Service Layer Guidelines](#service-layer-guidelines)
7. [Model/Entity Guidelines](#model-entity-guidelines)
8. [Exception Handling](#exception-handling)
9. [Java 8+ Features](#java-8-features)
10. [Testing Guidelines](#testing-guidelines)
11. [Maven Configuration](#maven-configuration)
12. [Git Configuration](#git-configuration)

---

## Project Structure

Based on the `overview.json` and project files, this is a multi-tier Spring Boot application with the following structure:

```
online-book-store/
├── .gitattributes              # Git line ending configuration
├── .gitignore                  # Git ignore rules
├── mvnw, mvnw.cmd             # Maven wrapper scripts
├── pom.xml                    # Maven project configuration
├── server/                    # Node.js backend (alternative/legacy)
│   └── index.js
└── src/
    ├── main/java/com/book/store/
    │   ├── controller/        # REST controllers
    │   ├── model/            # JPA entities
    │   ├── repository/       # Data access layer
    │   └── service/          # Business logic
    ├── main/resources/       # Configuration files
    └── test/java/            # Unit and integration tests
```

### Key Insights:
- **Primary Stack**: Spring Boot 3.4.4 with Java 17
- **Database**: H2 (embedded database for development)
- **Testing**: 2 Java test files (109 lines of code)
- **Frontend**: TypeScript/Angular (218 lines of code)
- **Total Codebase**: 525 lines across 31 files

---

## REST API Guidelines

### Resource Naming Conventions

Following REST best practices as implemented in the project:

#### ✅ Correct Examples (from `src/main/java/com/book/store/controller/`):
```java
@RequestMapping("/api/v1/books")     // Collection resource
@RequestMapping("/api/v1/orders")    // Collection resource
```

#### Resource Archetypes:

1. **Collection Resources** (plural nouns):
   ```
   GET    /api/v1/books          # Get all books
   POST   /api/v1/books          # Create new book
   GET    /api/v1/orders         # Get all orders
   POST   /api/v1/orders         # Create new order
   ```

2. **Document Resources** (singular identification):
   ```
   GET    /api/v1/books/{id}     # Get specific book
   PUT    /api/v1/books/{id}     # Update specific book
   DELETE /api/v1/books/{id}     # Delete specific book
   GET    /api/v1/orders/{id}    # Get specific order
   ```

3. **Controller Resources** (verbs for actions):
   ```
   GET    /api/v1/books/search/title     # Search books by title
   GET    /api/v1/books/search/author    # Search books by author
   GET    /api/v1/orders/search          # Complex order search
   ```

### URL Structure Rules

#### ✅ Following Project Conventions:
```java
// Hierarchical relationships with forward slashes
@GetMapping("/customer/{email}")           // Orders by customer
@GetMapping("/status/{status}")           // Orders by status
@GetMapping("/search/title")              // Search functionality
@GetMapping("/search/author")             // Search functionality

// Query parameters for filtering and pagination
@RequestParam(required = false, defaultValue = "0") @Min(0) int page
@RequestParam(required = false, defaultValue = "10") @Min(1) int size
@RequestParam(required = false, defaultValue = "orderDate") String sortBy
```

#### ❌ Avoid:
- Trailing slashes: `/api/v1/books/`
- Underscores: `/api/v1/book_search`
- File extensions: `/api/v1/books.json`
- CRUD verbs in URLs: `/api/v1/books/getAll`

---

## Spring Framework Best Practices

### Core Guidelines

Based on the project's Spring Boot 3.4.4 configuration in `pom.xml`:

#### ✅ Dependency Injection Pattern:
```java
@RestController
@RequestMapping("/api/v1/orders")
@Validated
public class OrderController {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    
    @Autowired  // Consider constructor injection instead
    private OrderService orderService;
}
```

#### ✅ Recommended Improvement:
```java
@RestController
@RequestMapping("/api/v1/orders")
@Validated
@Slf4j  // Use Lombok for logging
public class OrderController {
    
    private final OrderService orderService;  // Final for immutability
    
    // Constructor injection (preferred)
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
}
```

### Configuration Classes

Create separate configuration classes for different concerns:

```java
@Configuration
@EnableJpaRepositories
public class DatabaseConfig {
    // Database configuration
}

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    // Security configuration
}
```

---

## JPA and Database Guidelines

### Entity Classes

Based on the `src/main/java/com/book/store/model/Order.java` patterns:

#### ✅ Lifecycle Methods:
```java
@PrePersist
protected void onCreate() {
    orderDate = LocalDateTime.now();
    updatedAt = LocalDateTime.now();
    if (status == null) {
        status = OrderStatus.PENDING;
    }
}

@PreUpdate
protected void onUpdate() {
    updatedAt = LocalDateTime.now();
}
```

#### ✅ Relationship Management:
```java
public void addOrderItem(OrderItem orderItem) {
    orderItems.add(orderItem);
    orderItem.setOrder(this);  // Maintain bi-directional relationship
}

public void removeOrderItem(OrderItem orderItem) {
    orderItems.remove(orderItem);
    orderItem.setOrder(null);
}
```

#### ✅ Business Logic in Entities:
```java
public BigDecimal calculateTotalAmount() {
    return orderItems.stream()
            .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
}
```

### Repository Layer

#### Query Method Priority:

1. **Spring Data Method Names** (as seen in `BookRepository.java`):
   ```java
   Book findByIsbn(String isbn);
   ```

2. **Derived Query Methods**:
   ```java
   List<Book> findByTitleContainingIgnoreCase(String title);
   List<Book> findByAuthorOrderByTitleAsc(String author);
   ```

3. **Custom Queries with @Query**:
   ```java
   @Query("SELECT b FROM Book b WHERE b.category = :category")
   List<Book> findByCategory(@Param("category") String category);
   ```

4. **Native Queries** (when necessary):
   ```java
   @Query(value = "SELECT * FROM books WHERE isbn = ?1", nativeQuery = true)
   Book findByIsbnNative(String isbn);
   ```

---

## Controller Layer Guidelines

Based on the controller patterns in the project:

### ✅ Standard Controller Structure:
```java
@RestController
@RequestMapping("/api/v1/orders")
@Validated
@Api(tags = {"Order Management API"})  // Swagger documentation
public class OrderController {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    
    private final OrderService orderService;
    
    // Constructor injection
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @GetMapping
    @ApiOperation(value = "Get all orders with pagination")
    public ResponseEntity<Page<OrderDTO>> getAllOrders(
            @RequestParam(required = false, defaultValue = "0") @Min(0) int page,
            @RequestParam(required = false, defaultValue = "10") @Min(1) int size,
            @RequestParam(required = false, defaultValue = "orderDate") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortDirection) {
        
        // Implementation
        return ResponseEntity.ok(orders);
    }
}
```

### Validation and Error Handling

#### ✅ Parameter Validation:
```java
@GetMapping("/{id}")
public ResponseEntity<OrderDTO> getOrderById(@PathVariable @Min(1) Long id) {
    // Method implementation
}

@GetMapping("/customer/{email}")
public ResponseEntity<Page<OrderDTO>> getOrdersByCustomer(
        @PathVariable @Email String email,  // Email validation
        @RequestParam(required = false, defaultValue = "0") @Min(0) int page,
        @RequestParam(required = false, defaultValue = "10") @Min(1) int size) {
    // Method implementation
}
```

### Pagination and Sorting

#### ✅ Consistent Pagination Pattern:
```java
@GetMapping
public ResponseEntity<Page<OrderDTO>> getAllOrders(
        @RequestParam(required = false, defaultValue = "0") @Min(0) int page,
        @RequestParam(required = false, defaultValue = "10") @Min(1) int size,
        @RequestParam(required = false, defaultValue = "orderDate") String sortBy,
        @RequestParam(required = false, defaultValue = "desc") String sortDirection) {
    
    Sort sort = sortDirection.equalsIgnoreCase("desc") 
        ? Sort.by(sortBy).descending() 
        : Sort.by(sortBy).ascending();
    
    Pageable pageable = PageRequest.of(page, size, sort);
    Page<OrderDTO> orders = orderService.getAllOrders(pageable);
    
    return ResponseEntity.ok(orders);
}
```

---

## Service Layer Guidelines

### Business Logic Separation

```java
@Service
@Slf4j
@Transactional
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    
    public OrderService(OrderRepository orderRepository, BookRepository bookRepository) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
    }
    
    @Transactional(readOnly = true)
    public Page<OrderDTO> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(this::convertToDTO);
    }
    
    @Transactional
    public OrderDTO createOrder(CreateOrderDTO createOrderDTO) {
        // Business logic for order creation
        // Validation, inventory checks, calculations, etc.
        return convertToDTO(savedOrder);
    }
    
    private OrderDTO convertToDTO(Order order) {
        // Conversion logic or use MapStruct
    }
}
```

---

## Model/Entity Guidelines

### Date Handling

Based on the project's Java 17 configuration, use `java.time` API:

```java
@Entity
@Table(name = "orders")
public class Order {
    
    @Column(name = "order_date")
    private LocalDateTime orderDate;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;  // For date-only fields
    
    @PrePersist
    protected void onCreate() {
        orderDate = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

### Entity Relationships

```java
@Entity
public class Order {
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems = new ArrayList<>();
    
    // Helper methods for relationship management
    public void addOrderItem(OrderItem orderItem) {
        orderItems.add(orderItem);
        orderItem.setOrder(this);
    }
    
    public void removeOrderItem(OrderItem orderItem) {
        orderItems.remove(orderItem);
        orderItem.setOrder(null);
    }
}
```

---

## Exception Handling

### Global Exception Handler

```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleEntityNotFoundException(EntityNotFoundException ex) {
        log.error("Entity not found: ", ex);
        return ErrorResponse.builder()
                .message("Resource not found")
                .details(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidationException(ConstraintViolationException ex) {
        log.error("Validation error: ", ex);
        return ErrorResponse.builder()
                .message("Validation failed")
                .details(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();
    }
}
```

---

## Java 8+ Features

### Stream API Usage

#### ✅ Use Streams for Collection Processing:
```java
public BigDecimal calculateTotalAmount() {
    return orderItems.stream()
            .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
}

public List<String> getBookTitles() {
    return books.stream()
            .filter(book -> book.isAvailable())
            .map(Book::getTitle)
            .sorted()
            .collect(Collectors.toList());
}
```

### Optional Usage

```java
@Service
public class BookService {
    
    public Optional<BookDTO> findById(Long id) {
        return bookRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    public BookDTO getRequiredBook(Long id) {
        return bookRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new EntityNotFoundException("Book not found with id: " + id));
    }
}
```

---

## Testing Guidelines

Based on the project structure showing 2 test files with 109 lines of code:

### Unit Testing Structure

```java
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    
    @Mock
    private OrderRepository orderRepository;
    
    @Mock
    private BookRepository bookRepository;
    
    @InjectMocks
    private OrderService orderService;
    
    @Test
    @DisplayName("Should create order successfully")
    void shouldCreateOrderSuccessfully() {
        // Given
        CreateOrderDTO createOrderDTO = CreateOrderDTO.builder()
                .customerEmail("test@example.com")
                .build();
        
        Order savedOrder = new Order();
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        
        // When
        OrderDTO result = orderService.createOrder(createOrderDTO);
        
        // Then
        assertThat(result).isNotNull();
        verify(orderRepository).save(any(Order.class));
    }
}
```

### Integration Testing

```java
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class OrderControllerIntegrationTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:13");
    
    @Test
    void shouldReturnOrdersWithPagination() {
        // Test implementation
    }
}
```

---

## Maven Configuration

Based on the `pom.xml` configuration:

### Project Information
```xml
<groupId>com.book</groupId>
<artifactId>store</artifactId>
<version>0.0.1-SNAPSHOT</version>
<name>store</name>
<description>Online Book Store - Complete E-commerce Solution</description>
```

### Key Dependencies
```xml
<!-- Spring Boot Parent -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.4.4</version>
</parent>

<!-- Java Version -->
<properties>
    <java.version>17</java.version>
</properties>

<!-- Core Dependencies -->
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
    </dependency>
</dependencies>
```

### Maven Wrapper

The project uses Maven Wrapper (`mvnw`, `mvnw.cmd`) version 3.3.2 for consistent build environments across different machines.

---

## Git Configuration

Based on the `.gitattributes` file:

### Line Ending Configuration
```
/mvnw text eol=lf
*.cmd text eol=crlf
```

This ensures:
- Unix shell scripts (`mvnw`) use LF line endings
- Windows command files (`*.cmd`) use CRLF line endings

---

## Development Workflow

### Running the Application

1. **Using Maven Wrapper**:
   ```bash
   # Linux/MacOS
   ./mvnw spring-boot:run
   
   # Windows
   mvnw.cmd spring-boot:run
   ```

2. **Alternative Node.js Backend** (in `server/` directory):
   ```bash
   cd server
   npm install
   node index.js
   ```

### API Endpoints

Based on the controller structure, the application provides:

- **Books API**: `/api/v1/books`
- **Orders API**: `/api/v1/orders`
- **Search functionality**: `/api/v1/books/search/*`

### Database

The application uses H2 in-memory database for development, as configured in `pom.xml`.

---

## Summary

This best practices guide reflects the actual implementation patterns found in the Online Book Store project. The codebase demonstrates:

- **Modern Spring Boot 3.4.4** with Java 17
- **RESTful API design** with proper resource naming
- **JPA lifecycle management** with `@PrePersist` and `@PreUpdate`
- **Pagination and validation** patterns
- **Multi-tier architecture** with clear separation of concerns
- **Maven wrapper** for consistent builds
- **H2 database** for development simplicity

Follow these established patterns when extending the application to maintain consistency and code quality.