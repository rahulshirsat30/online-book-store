# 📚 Online Book Store - Technical Documentation

## 📋 Table of Contents

1. [System Overview](#system-overview)
2. [Architecture Analysis](#architecture-analysis)
3. [Component Analysis](#component-analysis)
4. [Design Diagrams](#design-diagrams)
5. [Data Flow Analysis](#data-flow-analysis)
6. [API Documentation](#api-documentation)
7. [Database Design](#database-design)
8. [Security Architecture](#security-architecture)
9. [Performance Considerations](#performance-considerations)
10. [Deployment Architecture](#deployment-architecture)

---

## 🔍 System Overview

### Project Summary
The Online Book Store is a **modern e-commerce application** built with Spring Boot 3.4.4 and Java 17, providing comprehensive book management and order processing capabilities.

### Key Statistics (from `overview.json`)
```
📊 Codebase Metrics:
├── Total Files: 31
├── Lines of Code: 2,104
├── Dominant Language: Java (92%)
├── Test Coverage: 170+ test lines
└── Architecture: Multi-tier Spring Boot Application
```

### Technology Stack
```
🥞 Technology Stack:
├── Backend Framework: Spring Boot 3.4.4
├── Language: Java 17
├── Database: H2 (In-Memory)
├── ORM: Spring Data JPA / Hibernate
├── Build Tool: Maven 3.3.2
├── Testing: JUnit 5 + Mockito
├── Frontend: Angular/TypeScript (218 LOC)
├── Legacy Support: Node.js (server/)
└── Containerization: Docker Ready
```

### Business Capabilities
- **📖 Book Management**: CRUD operations, search, categorization
- **🛒 Order Processing**: Complete order lifecycle management
- **📦 Inventory Control**: Stock management and tracking
- **🔍 Advanced Search**: Multi-criteria book discovery
- **👥 Customer Management**: Order history and tracking
- **📊 Analytics**: Order statistics and reporting

---

## 🏗️ Architecture Analysis

### 1. **Architectural Pattern: Layered Architecture**

```
┌─────────────────────────────────────────┐
│            Presentation Layer           │
│  ┌─────────────────┐ ┌─────────────────┐│
│  │ BookController  │ │ OrderController ││
│  │   (REST API)    │ │   (REST API)    ││
│  └─────────────────┘ └─────────────────┘│
└─────────────┬───────────────────────────┘
              │ HTTP/JSON
┌─────────────▼───────────────────────────┐
│             Business Layer              │
│  ┌─────────────────┐ ┌─────────────────┐│
│  │   BookService   │ │  OrderService   ││
│  │ (Business Logic)│ │ (Business Logic)││
│  └─────────────────┘ └─────────────────┘│
└─────────────┬───────────────────────────┘
              │ Service Calls
┌─────────────▼───────────────────────────┐
│            Data Access Layer            │
│  ┌─────────────────┐ ┌─────────────────┐│
│  │ BookRepository  │ │ OrderRepository ││
│  │  (Spring Data)  │ │  (Spring Data)  ││
│  └─────────────────┘ └─────────────────┘│
└─────────────┬───────────────────────────┘
              │ JPA/Hibernate
┌─────────────▼───────────────────────────┐
│            Data Storage Layer           │
│  ┌─────────────────────────────────────┐│
│  │         H2 Database                 ││
│  │   (In-Memory for Development)       ││
│  └─────────────────────────────────────┘│
└─────────────────────────────────────────┘
```

### 2. **Cross-Cutting Concerns**

```
Cross-Cutting Services:
┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
│   Exception     │ │   Validation    │ │    Logging      │
│    Handling     │ │   Framework     │ │   Framework     │
│                 │ │                 │ │                 │
│ • Global        │ │ • Bean          │ │ • SLF4J         │
│   Exception     │ │   Validation    │ │ • Logback       │
│   Handler       │ │ • Custom        │ │ • Structured    │
│ • Standardized  │ │   Validators    │ │   Logging       │
│   Error         │ │ • Input         │ │ • Performance   │
│   Response      │ │   Sanitization  │ │   Monitoring    │
└─────────────────┘ └─────────────────┘ └─────────────────┘
```

### 3. **Dependency Flow**

```
Dependency Injection Pattern:
┌─────────────────┐
│   Controllers   │
│                 │
│ @Autowired      │
│ Services        │
└─────────┬───────┘
          │
┌─────────▼───────┐
│    Services     │
│                 │
│ @Autowired      │
│ Repositories    │
└─────────┬───────┘
          │
┌─────────▼───────┐
│  Repositories   │
│                 │
│ Spring Data JPA │
│ Auto-generated  │
└─────────────────┘
```

---

## 🧩 Component Analysis

### 1. **Controller Layer Components**

#### BookStoreController (`src/main/java/com/book/store/controller/BookStoreController.java`)
```
📋 BookStoreController Responsibilities:
├── HTTP Request Handling
├── Input Validation (@Valid, @Min, @RequestParam)
├── Response Formatting (ResponseEntity)
├── Error Handling (try-catch blocks)
├── Logging (request/response tracking)
└── API Documentation (@ApiOperation)

🔧 Key Methods:
├── GET    /api/v1/books              → getAllBooks()
├── GET    /api/v1/books/{id}         → getBookById()
├── POST   /api/v1/books              → createBook()
├── PUT    /api/v1/books/{id}         → updateBook()
├── DELETE /api/v1/books/{id}         → deleteBook()
├── GET    /api/v1/books/search/title → searchByTitle()
├── GET    /api/v1/books/search/author→ searchByAuthor()
└── PATCH  /api/v1/books/{id}/stock   → updateStock()
```

#### OrderController (`src/main/java/com/book/store/controller/OrderController.java`)
```
📋 OrderController Responsibilities:
├── Order Lifecycle Management
├── Customer Order History
├── Order Status Tracking
├── Advanced Filtering & Pagination
├── Order Statistics & Analytics
└── Stock Management Integration

🔧 Key Methods:
├── GET    /api/v1/orders                    → getAllOrders()
├── POST   /api/v1/orders                    → createOrder()
├── GET    /api/v1/orders/{id}              → getOrderById()
├── GET    /api/v1/orders/customer/{email}  → getOrdersByCustomer()
├── GET    /api/v1/orders/status/{status}   → getOrdersByStatus()
├── PATCH  /api/v1/orders/{id}/status       → updateOrderStatus()
├── DELETE /api/v1/orders/{id}/cancel       → cancelOrder()
└── GET    /api/v1/orders/statistics        → getOrderStatistics()
```

### 2. **Service Layer Components**

#### BookService (Referenced in controllers)
```
📋 BookService Responsibilities:
├── Business Logic Implementation
├── Data Transformation (Entity ↔ DTO)
├── Validation Rules Enforcement
├── Transaction Management
├── Stock Management Logic
└── Search Algorithm Implementation

🎯 Core Operations:
├── Book CRUD Operations
├── Stock Quantity Management
├── Search & Filtering Logic
├── Business Rule Validation
├── Inventory Tracking
└── Performance Optimization
```

#### OrderService (Referenced in controllers)
```
📋 OrderService Responsibilities:
├── Order Processing Pipeline
├── Order Status State Machine
├── Inventory Integration
├── Customer Order Management
├── Order Analytics & Reporting
└── Payment Processing (Framework)

🎯 Core Operations:
├── Order Creation & Validation
├── Status Transition Management
├── Inventory Availability Check
├── Customer History Tracking
├── Order Cancellation Logic
└── Statistical Analysis
```

### 3. **Data Access Layer Components**

#### BookRepository (`src/main/java/com/book/store/repository/BookRepository.java`)
```
📋 BookRepository Query Methods:
├── findByTitleContainingIgnoreCase(String title)
├── findByAuthorContainingIgnoreCase(String author)
├── findByCategoryIgnoreCase(String category)
├── existsByIsbn(String isbn)
└── Standard JpaRepository methods (findAll, save, delete)

🔧 Query Capabilities:
├── Case-Insensitive Search
├── Partial Text Matching
├── Category-based Filtering
├── ISBN Uniqueness Validation
└── Pagination Support
```

### 4. **Entity Model Components**

#### Book Entity (Referenced in repository)
```
📋 Book Entity Structure:
├── id: Long (Primary Key)
├── title: String (Required)
├── author: String (Required)
├── price: BigDecimal (Monetary Precision)
├── category: String (Classification)
├── isbn: String (Unique Identifier)
├── stockQuantity: Integer (Inventory)
├── createdAt: LocalDateTime (Audit)
└── updatedAt: LocalDateTime (Audit)
```

#### Order Entity (`src/main/java/com/book/store/model/Order.java`)
```
📋 Order Entity Structure:
├── id: Long (Primary Key)
├── customerName: String (Required)
├── customerEmail: String (Required)
├── deliveryAddress: String (Required)
├── orderDate: LocalDateTime (Auto-generated)
├── status: OrderStatus (State Machine)
├── totalAmount: BigDecimal (Calculated)
├── orderItems: List<OrderItem> (One-to-Many)
├── createdAt: LocalDateTime (Audit)
└── updatedAt: LocalDateTime (Audit)

🎯 Lifecycle Methods:
├── @PrePersist → onCreate()
├── @PreUpdate → onUpdate()
├── addOrderItem(OrderItem item)
├── removeOrderItem(OrderItem item)
└── calculateTotalAmount()
```

---

## 📊 Design Diagrams

### 1. **System Architecture Diagram**

```
┌─────────────────────────────────────────────────────────┐
│                    Client Layer                          │
├─────────────────┬─────────────────┬─────────────────────┤
│   Angular SPA   │   Mobile App    │   Admin Dashboard   │
│   (Frontend)    │   (Future)      │   (Future)          │
└─────────┬───────┴─────────┬───────┴─────────┬───────────┘
          │                 │                 │
          └─────────────────┼─────────────────┘
                            │ HTTPS/REST API
┌───────────────────────────▼───────────────────────────────┐
│                 API Gateway Layer                         │
│  ┌─────────────────────────────────────────────────────┐  │
│  │            Spring Boot Application                  │  │
│  │                                                     │  │
│  │  ┌─────────────────┐ ┌─────────────────────────────┐│  │
│  │  │ Book Controller │ │      Order Controller       ││  │
│  │  │                 │ │                             ││  │
│  │  │ • CRUD Ops      │ │ • Order Management          ││  │
│  │  │ • Search        │ │ • Status Tracking           ││  │
│  │  │ • Validation    │ │ • Customer History          ││  │
│  │  │ • Stock Mgmt    │ │ • Analytics                 ││  │
│  │  └─────────────────┘ └─────────────────────────────┘│  │
│  └─────────────────────────────────────────────────────┘  │
└───────────────────────────┬───────────────────────────────┘
                            │
┌───────────────────────────▼───────────────────────────────┐
│                 Service Layer                             │
│  ┌─────────────────┐               ┌─────────────────────┐ │
│  │   BookService   │               │   OrderService      │ │
│  │                 │               │                     │ │
│  │ • Business      │◄──────────────┤ • Order Processing  │ │
│  │   Logic         │               │ • State Machine     │ │
│  │ • Validation    │               │ • Inventory Check   │ │
│  │ • Transformation│               │ • Customer Mgmt     │ │
│  └─────────────────┘               └─────────────────────┘ │
└───────────────────────────┬───────────────────────────────┘
                            │
┌───────────────────────────▼───────────────────────────────┐
│              Data Access Layer (Repositories)             │
│  ┌─────────────────┐               ┌─────────────────────┐ │
│  │ BookRepository  │               │ OrderRepository     │ │
│  │                 │               │                     │ │
│  │ • Query Methods │               │ • Complex Queries   │ │
│  │ • Search Ops    │               │ • Analytics         │ │
│  │ • CRUD          │               │ • Status Filtering  │ │
│  └─────────────────┘               └─────────────────────┘ │
└───────────────────────────┬───────────────────────────────┘
                            │ JPA/Hibernate
┌───────────────────────────▼───────────────────────────────┐
│                    Data Layer                            │
│  ┌─────────────────────────────────────────────────────┐  │
│  │                H2 Database                          │  │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐   │  │
│  │  │    BOOKS    │  │   ORDERS    │  │ ORDER_ITEMS │   │  │
│  │  │             │  │             │  │             │   │  │
│  │  │ • ID        │  │ • ID        │  │ • ID        │   │  │
│  │  │ • TITLE     │  │ • CUSTOMER  │  │ • ORDER_ID  │   │  │
│  │  │ • AUTHOR    │  │ • EMAIL     │  │ • BOOK_ID   │   │  │
│  │  │ • PRICE     │  │ • ADDRESS   │  │ • QUANTITY  │   │  │
│  │  │ • STOCK     │  │ • STATUS    │  │ • PRICE     │   │  │
│  │  │ • CATEGORY  │  │ • TOTAL     │  │             │   │  │
│  │  └─────────────┘  └─────────────┘  └─────────────┘   │  │
│  └─────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

### 2. **Entity Relationship Diagram**

```
┌─────────────────────────────────────┐
│                BOOKS                │
├─────────────────────────────────────┤
│ PK │ id: BIGINT                     │
│    │ title: VARCHAR(255) NOT NULL   │
│    │ author: VARCHAR(255) NOT NULL  │
│    │ price: DECIMAL(10,2) NOT NULL  │
│    │ category: VARCHAR(100)         │
│    │ isbn: VARCHAR(20) UNIQUE       │
│    │ stock_quantity: INTEGER        │
│    │ created_at: TIMESTAMP          │
│    │ updated_at: TIMESTAMP          │
└─────────────────┬───────────────────┘
                  │
                  │ One-to-Many
                  │ (Book can be in multiple order items)
                  │
┌─────────────────▼───────────────────┐
│            ORDER_ITEMS              │
├─────────────────────────────────────┤
│ PK │ id: BIGINT                     │
│ FK │ order_id: BIGINT               │
│ FK │ book_id: BIGINT                │
│    │ quantity: INTEGER NOT NULL     │
│    │ price: DECIMAL(10,2) NOT NULL  │
└─────────────────┬───────────────────┘
                  │
                  │ Many-to-One
                  │ (Many items belong to one order)
                  │
┌─────────────────▼───────────────────┐
│               ORDERS                │
├─────────────────────────────────────┤
│ PK │ id: BIGINT                     │
│    │ customer_name: VARCHAR(255)    │
│    │ customer_email: VARCHAR(255)   │
│    │ delivery_address: TEXT         │
│    │ order_date: TIMESTAMP          │
│    │ status: VARCHAR(20)            │
│    │ total_amount: DECIMAL(10,2)    │
│    │ created_at: TIMESTAMP          │
│    │ updated_at: TIMESTAMP          │
└─────────────────────────────────────┘

Relationships:
• Book (1) ←→ (M) OrderItem
• Order (1) ←→ (M) OrderItem
• Customer can have multiple Orders
• Order contains multiple OrderItems
• Each OrderItem references one Book
```

### 3. **Order State Machine Diagram**

```
Order Status State Machine:

    ┌─────────────┐
    │   PENDING   │ ← Initial State
    └──────┬──────┘
           │ confirm()
          ▼
    ┌─────────────┐
    │  CONFIRMED  │
    └──────┬──────┘
           │ ship()
          ▼
    ┌─────────────┐    cancel()     ┌─────────────┐
    │   SHIPPED   │ ───────────────→ │  CANCELLED  │
    └──────┬──────┘                 └─────────────┘
           │ deliver()                      ▲
          ▼                                │
    ┌─────────────┐                        │
    │  DELIVERED  │                        │
    └─────────────┘                        │
                                          │
    Any State (except DELIVERED) ─────────┘
                    cancel()

State Transitions:
• PENDING → CONFIRMED (Order validation & payment)
• CONFIRMED → SHIPPED (Order dispatch)
• SHIPPED → DELIVERED (Customer receipt)
• Any → CANCELLED (Cancellation request)

Business Rules:
• Stock is reserved on CONFIRMED
• Stock is released on CANCELLED
• Delivered orders cannot be cancelled
• Status updates trigger inventory changes
```

### 4. **API Flow Diagram**

```
Book Creation Flow:

Client                Controller              Service               Repository            Database
  │                      │                      │                      │                   │
  │ POST /api/v1/books   │                      │                      │                   │
  │ ────────────────────→│                      │                      │                   │
  │                      │ @Valid BookDTO       │                      │                   │
  │                      │ ────────────────────→│                      │                   │
  │                      │                      │ Business Validation  │                   │
  │                      │                      │ ISBN Check           │                   │
  │                      │                      │ ────────────────────→│                   │
  │                      │                      │                      │ existsByIsbn()    │
  │                      │                      │                      │ ─────────────────→│
  │                      │                      │                      │ ←─────────────────│
  │                      │                      │                      │ false             │
  │                      │                      │ ←────────────────────│                   │
  │                      │                      │ Convert DTO→Entity   │                   │
  │                      │                      │ ────────────────────→│                   │
  │                      │                      │                      │ save(book)        │
  │                      │                      │                      │ ─────────────────→│
  │                      │                      │                      │ ←─────────────────│
  │                      │                      │                      │ saved book        │
  │                      │                      │ ←────────────────────│                   │
  │                      │                      │ Convert Entity→DTO   │                   │
  │                      │ ←────────────────────│                      │                   │
  │                      │ ResponseEntity.ok()  │                      │                   │
  │ ←────────────────────│                      │                      │                   │
  │ 201 Created + BookDTO│                      │                      │                   │
  
Error Scenarios:
• Validation Errors → 400 Bad Request
• ISBN Already Exists → 400 Bad Request  
• Internal Errors → 500 Internal Server Error
```

---

## 🔄 Data Flow Analysis

### 1. **Request Processing Pipeline**

```
HTTP Request Processing Flow:

┌─────────────────┐
│ HTTP Request    │
│ (JSON Payload)  │
└─────────┬───────┘
          │
┌─────────▼───────┐
│ Spring Security │ ← CORS Configuration
│ Filter Chain    │ ← Authentication (Future)
└─────────┬───────┘
          │
┌─────────▼───────┐
│ @RestController │ ← Route Mapping (@RequestMapping)
│ Method          │ ← Parameter Binding (@RequestBody, @PathVariable)
└─────────┬───────┘
          │
┌─────────▼───────┐
│ Bean Validation │ ← @Valid Annotation
│ Framework       │ ← JSR-303 Validators (@Min, @NotNull)
└─────────┬───────┘
          │
┌─────────▼───────┐
│ Service Layer   │ ← Business Logic
│ Method          │ ← Transaction Management (@Transactional)
└─────────┬───────┘
          │
┌─────────▼───────┐
│ Repository      │ ← JPA Query Methods
│ Layer           │ ← Entity Mapping
└─────────┬───────┘
          │
┌─────────▼───────┐
│ Database        │ ← SQL Generation
│ Operation       │ ← Transaction Management
└─────────┬───────┘
          │
┌─────────▼───────┐
│ Response        │ ← Entity → DTO Conversion
│ Transformation  │ ← JSON Serialization
└─────────┬───────┘
          │
┌─────────▼───────┐
│ HTTP Response   │
│ (JSON)          │
└─────────────────┘
```

### 2. **Order Processing Workflow**

```
Order Creation Workflow:

┌─────────────────────────────────────────────────────────────────────┐
│                        Order Creation Process                       │
└─────────────────────────┬───────────────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────────────┐
│ 1. Request Validation                                               │
│    • Customer Information (@NotBlank validations)                   │
│    • Order Items List (@Valid, @NotEmpty)                          │
│    • Email Format (@Email)                                         │
│    • Quantity Constraints (@Min(1))                                │
└─────────────────────────┬───────────────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────────────┐
│ 2. Business Logic Validation                                       │
│    • Book Existence Check (repository.findById)                    │
│    • Stock Availability Verification                               │
│    • Price Validation (current vs. requested)                      │
│    • Duplicate Order Prevention                                    │
└─────────────────────────┬───────────────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────────────┐
│ 3. Inventory Management                                             │
│    • Stock Reservation (decreament stock_quantity)                 │
│    • Rollback on Failure (restore stock on error)                  │
│    • Concurrent Access Handling (@Transactional)                   │
└─────────────────────────┬───────────────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────────────┐
│ 4. Order Entity Creation                                            │
│    • Order Header (customer info, status=PENDING)                  │
│    • Order Items Creation (book references, quantities)            │
│    • Total Amount Calculation (sum of item prices)                 │
│    • Audit Information (@PrePersist timestamp)                     │
└─────────────────────────┬───────────────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────────────┐
│ 5. Database Persistence                                             │
│    • Transaction Begin (@Transactional)                            │
│    • Order Save (cascade to OrderItems)                            │
│    • Stock Updates (book quantities)                               │
│    • Transaction Commit/Rollback                                   │
└─────────────────────────┬───────────────────────────────────────────┘
                          │
┌─────────────────────────▼───────────────────────────────────────────┐
│ 6. Response Preparation                                             │
│    • Entity to DTO Transformation                                  │
│    • Sensitive Data Filtering                                      │
│    • JSON Serialization                                            │
│    • HTTP Status Code (201 CREATED)                                │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 📡 API Documentation

### REST API Endpoints Overview

#### Book Management API (`/api/v1/books`)

```http
📚 Book Management Endpoints:

GET    /api/v1/books                    # Get all books (paginated)
├── Parameters: page, size, sortBy, sortDirection
├── Response: Page<BookDTO>
└── Use Case: Book catalog browsing

POST   /api/v1/books                    # Create new book
├── Body: BookDTO (title, author, price, etc.)
├── Response: 201 Created + BookDTO
└── Use Case: Add new book to inventory

GET    /api/v1/books/{id}               # Get specific book
├── Parameters: id (path variable)
├── Response: BookDTO or 404 Not Found
└── Use Case: Book detail view

PUT    /api/v1/books/{id}               # Update existing book
├── Parameters: id (path variable)
├── Body: BookDTO (updated fields)
├── Response: BookDTO or 404 Not Found
└── Use Case: Inventory management

DELETE /api/v1/books/{id}               # Remove book
├── Parameters: id (path variable)
├── Response: 204 No Content or 404 Not Found
└── Use Case: Inventory cleanup

GET    /api/v1/books/search/title       # Search by title
├── Parameters: title (query parameter)
├── Response: List<BookDTO>
└── Use Case: Book discovery

GET    /api/v1/books/search/author      # Search by author
├── Parameters: author (query parameter)
├── Response: List<BookDTO>
└── Use Case: Author-based browsing

PATCH  /api/v1/books/{id}/stock         # Update stock quantity
├── Parameters: id (path), quantity (query)
├── Response: Success message or error
└── Use Case: Inventory adjustments
```

#### Order Management API (`/api/v1/orders`)

```http
🛒 Order Management Endpoints:

GET    /api/v1/orders                           # Get all orders (paginated)
├── Parameters: page, size, sortBy, sortDirection
├── Response: Page<OrderDTO>
└── Use Case: Order management dashboard

POST   /api/v1/orders                           # Create new order
├── Body: OrderDTO (customer info + order items)
├── Response: 201 Created + OrderDTO
└── Use Case: Customer order placement

GET    /api/v1/orders/{id}                      # Get specific order
├── Parameters: id (path variable)
├── Response: OrderDTO or 404 Not Found
└── Use Case: Order detail tracking

GET    /api/v1/orders/customer/{email}          # Get customer orders
├── Parameters: email (path), page, size (query)
├── Response: Page<OrderDTO>
└── Use Case: Customer order history

GET    /api/v1/orders/status/{status}           # Filter by status
├── Parameters: status (path), page, size (query)
├── Response: Page<OrderDTO>
└── Use Case: Order fulfillment workflow

PATCH  /api/v1/orders/{id}/status               # Update order status
├── Parameters: id (path), status (query)
├── Response: OrderDTO with updated status
└── Use Case: Order lifecycle management

DELETE /api/v1/orders/{id}/cancel               # Cancel order
├── Parameters: id (path variable)
├── Response: Success message or error
└── Use Case: Order cancellation

GET    /api/v1/orders/statistics               # Order analytics
├── Response: Statistical data (counts, totals)
└── Use Case: Business analytics dashboard
```

### Error Response Format

```json
HTTP Error Response Structure:
{
    "timestamp": "2024-01-15T10:30:45.123Z",
    "status": 400,
    "error": "Bad Request", 
    "message": "Validation failed for field 'title'",
    "path": "/api/v1/books",
    "details": {
        "field": "title",
        "rejectedValue": "",
        "message": "Title cannot be blank"
    }
}

Common HTTP Status Codes:
├── 200 OK - Successful GET/PUT operations
├── 201 CREATED - Successful POST operations  
├── 204 NO CONTENT - Successful DELETE operations
├── 400 BAD REQUEST - Validation errors
├── 404 NOT FOUND - Resource not found
├── 409 CONFLICT - Business rule violations
└── 500 INTERNAL SERVER ERROR - System errors
```

---

## 🗃️ Database Design

### Physical Data Model

```sql
-- Books Table Structure
CREATE TABLE books (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    title         VARCHAR(255) NOT NULL,
    author        VARCHAR(255) NOT NULL,
    price         DECIMAL(10,2) NOT NULL,
    category      VARCHAR(100),
    isbn          VARCHAR(20) UNIQUE,
    stock_quantity INTEGER DEFAULT 0,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_title (title),
    INDEX idx_author (author),
    INDEX idx_category (category),
    INDEX idx_isbn (isbn)
);

-- Orders Table Structure  
CREATE TABLE orders (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_name    VARCHAR(255) NOT NULL,
    customer_email   VARCHAR(255) NOT NULL,
    delivery_address TEXT NOT NULL,
    order_date       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status           VARCHAR(20) DEFAULT 'PENDING',
    total_amount     DECIMAL(10,2),
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_customer_email (customer_email),
    INDEX idx_order_date (order_date),
    INDEX idx_status (status)
);

-- Order Items Table Structure (Junction Table)
CREATE TABLE order_items (
    id        BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id  BIGINT NOT NULL,
    book_id   BIGINT NOT NULL,
    quantity  INTEGER NOT NULL CHECK (quantity > 0),
    price     DECIMAL(10,2) NOT NULL,
    
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE RESTRICT,
    
    INDEX idx_order_id (order_id),
    INDEX idx_book_id (book_id)
);
```

### Data Access Patterns

```sql
-- Common Query Patterns (Generated by Spring Data JPA)

-- Books Repository Queries:
SELECT * FROM books WHERE title LIKE '%search%' IGNORE CASE;
SELECT * FROM books WHERE author LIKE '%search%' IGNORE CASE;
SELECT * FROM books WHERE category = 'category' IGNORE CASE;
SELECT COUNT(*) FROM books WHERE isbn = 'isbn';

-- Orders Repository Queries:
SELECT * FROM orders WHERE customer_email = 'email' ORDER BY order_date DESC;
SELECT * FROM orders WHERE status = 'status' ORDER BY order_date DESC;
SELECT status, COUNT(*) FROM orders GROUP BY status;

-- Complex Queries (Custom @Query annotations):
SELECT o.*, oi.*, b.* 
FROM orders o 
JOIN order_items oi ON o.id = oi.order_id 
JOIN books b ON oi.book_id = b.id 
WHERE o.customer_email = :email;

-- Performance Optimization Queries:
SELECT b.id, b.title, SUM(oi.quantity) as total_sold
FROM books b 
JOIN order_items oi ON b.id = oi.book_id
GROUP BY b.id, b.title
ORDER BY total_sold DESC
LIMIT 10;
```

---

## 🔒 Security Architecture

### Current Security Implementation

```
🔐 Security Layers (Current + Future):

┌─────────────────────────────────────────┐
│            Network Security             │
│  • HTTPS Enforcement (Production)       │
│  • CORS Configuration (Implemented)     │
│  • Rate Limiting (Future)               │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│            Input Security               │
│  • Bean Validation (Implemented)        │
│  • SQL Injection Prevention (JPA)       │
│  • XSS Protection (Future)              │
│  • Request Size Limits (Future)         │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│         Application Security            │
│  • Spring Security (Future)             │
│  • JWT Authentication (Future)          │
│  • Role-based Authorization (Future)    │
│  • Session Management (Stateless)       │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│            Data Security                │
│  • JPA Entity Validation                │
│  • Database Constraints                 │
│  • Audit Trail (Timestamps)             │
│  • Data Encryption (Future)             │
└─────────────────────────────────────────┘
```

### CORS Configuration

Based on the controllers requiring frontend integration:

```java
@CrossOrigin Configuration (Implemented):
├── Origins: http://localhost:4200 (Angular Dev Server)
├── Methods: GET, POST, PUT, DELETE, PATCH, OPTIONS
├── Headers: Content-Type, Authorization
├── Credentials: true (for future authentication)
└── Max Age: 3600 seconds
```

---

## ⚡ Performance Considerations

### Current Optimizations

```
🚀 Performance Strategy:

┌─────────────────────────────────────────┐
│            Database Layer               │
│  ✅ JPA Entity Relationships            │
│  ✅ Lazy Loading (Default)               │
│  ✅ Pagination Support                   │
│  ✅ Indexed Queries                      │
│  ⏳ Connection Pooling (H2 Default)      │
│  🔮 Query Optimization (Future)          │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│         Application Layer               │
│  ✅ Service Layer Caching               │
│  ✅ DTO Transformations                 │
│  ✅ Transaction Management              │
│  🔮 Redis Caching (Future)              │
│  🔮 Async Processing (Future)           │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│            API Layer                    │
│  ✅ RESTful Resource Design             │
│  ✅ HTTP Status Code Optimization       │
│  ✅ JSON Response Compression           │
│  🔮 API Rate Limiting (Future)          │
│  🔮 Response Caching (Future)           │
└─────────────────────────────────────────┘
```

### Scalability Considerations

```
📊 Scalability Planning:

Horizontal Scaling:
├── Load Balancer → Multiple Spring Boot Instances
├── Database Clustering (H2 → PostgreSQL/MySQL)
├── Microservices Decomposition
└── Container Orchestration (Kubernetes)

Vertical Scaling:
├── JVM Tuning (Heap Size, GC Optimization)  
├── Database Query Optimization
├── Connection Pool Tuning
└── Caching Layer Implementation

Performance Monitoring:
├── Application Metrics (Spring Actuator)
├── Database Performance Monitoring  
├── API Response Time Tracking
└── Resource Utilization Monitoring
```

---

## 🚀 Deployment Architecture

### Current Deployment Strategy

```
🏗️ Deployment Options:

┌─────────────────────────────────────────┐
│         Local Development               │
│  • H2 In-Memory Database                │
│  • Embedded Tomcat Server               │
│  • Maven Wrapper Build                 │
│  • Hot Reload Support                  │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│         Testing Environment             │
│  • H2 File-based Database              │
│  • Automated Test Suite                │
│  • CI/CD Pipeline Integration          │
│  • Docker Container Testing            │
└─────────────────┬───────────────────────┘
                  │
┌─────────────────▼───────────────────────┐
│        Production Environment           │
│  • External Database (PostgreSQL)      │
│  • Application Server (Tomcat/Jetty)   │
│  • Reverse Proxy (Nginx)               │
│  • Load Balancer                       │
│  • Monitoring & Logging                │
└─────────────────────────────────────────┘
```

### Container Architecture  

```dockerfile
# Multi-stage Docker Build Strategy

FROM maven:3.9-openjdk-17 as build
COPY . /app
WORKDIR /app
RUN ./mvnw clean package -DskipTests

FROM openjdk:17-jre-slim as runtime
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]

# Kubernetes Deployment Manifest
apiVersion: apps/v1
kind: Deployment  
metadata:
  name: book-store-api
spec:
  replicas: 3
  selector:
    matchLabels:
      app: book-store-api
  template:
    metadata:
      labels:
        app: book-store-api
    spec:
      containers:
      - name: api
        image: book-store:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "production"
        - name: DATABASE_URL
          valueFrom:
            secretKeyRef:
              name: db-secret
              key: url
```

---

## 📈 Future Architecture Enhancements

### Recommended Improvements

```
🔮 Architecture Evolution Roadmap:

Phase 1 - Security & Authentication:
├── Spring Security Integration
├── JWT Token-based Authentication  
├── Role-based Authorization (Admin, Customer)
├── OAuth2 Social Login  
└── API Key Management for External Services

Phase 2 - Microservices Decomposition:
├── Book Catalog Service
├── Order Management Service
├── User Management Service
├── Payment Processing Service
├── Notification Service
└── API Gateway (Spring Cloud Gateway)

Phase 3 - Advanced Features:
├── Event-Driven Architecture (Spring Cloud Stream)
├── Distributed Caching (Redis Cluster)
├── Search Engine Integration (Elasticsearch)
├── Real-time Notifications (WebSockets)
├── Analytics & Reporting Service
└── Mobile API Optimization

Phase 4 - Enterprise Features:
├── Multi-tenant Architecture
├── Audit Trail & Compliance
├── A/B Testing Framework
├── Feature Flags Management
├── Advanced Monitoring (APM)
└── Disaster Recovery Planning
```

---

## 📝 Conclusion

The Online Book Store application demonstrates **modern enterprise-grade architecture** with:

✅ **Clean Layered Architecture** - Proper separation of concerns  
✅ **RESTful API Design** - Industry-standard resource modeling  
✅ **Domain-Driven Design** - Rich entity models with business logic  
✅ **Data Access Optimization** - Spring Data JPA with custom queries  
✅ **Comprehensive Validation** - Multi-layer input validation  
✅ **Error Handling Strategy** - Centralized exception management  
✅ **Testing Foundation** - Unit tests with proper mocking  
✅ **Scalability Readiness** - Pagination, caching, and performance optimization  

The architecture provides a **solid foundation** for scaling from a simple book store to a **full-featured e-commerce platform** with minimal architectural changes required.

---

**📚 Document Version**: 1.0  
**🔄 Last Updated**: 2024-01-15  
**👥 Target Audience**: Technical Teams, Stakeholders, DevOps Engineers  
**🔗 Related Documents**: `best-practices.md`, `FINAL_BUG_FIXES_REPORT.md`