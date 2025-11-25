# Java Full Stack Developer Interview Questions

This document contains comprehensive interview questions covering all major topics for Java Full Stack Developer positions.
## Table of Contents

1. [General Experience Questions](#general-experience-questions)
2. [Core Java](#core-java)
3. [Java 8+ Features & Stream API](#java-8-features--stream-api)
4. [Coding Questions](#coding-questions)
5. [Output Prediction Questions](#output-prediction-questions)
6. [Spring Boot](#spring-boot)
7. [Hibernate/JPA](#hibernatejpa)
8. [REST API](#rest-api)
9. [Unit Testing (Mockito)](#unit-testing-mockito)
10. [SQL Questions](#sql-questions)
11. [Microservices Architecture](#microservices-architecture)
12. [JWT Token](#jwt-token)
13. [Docker & Kubernetes](#docker--kubernetes)
14. [Message Queues & Kafka](#message-queues--kafka)
15. [JavaScript/TypeScript](#javascripttypescript)
16. [Frontend Technologies](#frontend-technologies)
17. [Vue.js Questions](#vuejs-questions)
18. [DevOps & Cloud](#devops--cloud)
19. [Advanced Algorithms](#advanced-algorithms)
20. [GCP Commands Reference](#gcp-commands-reference)
---

## General Experience Questions

- **Lead vs Individual contribution?**
- **Years of experience?**
- **Experience with Git, Spring Boot, Core Java, Microservices**
- **Tell me about yourself**
- **Last project - role and responsibility**
- **Explain high level microservice architecture of the project**
- **What was your most challenging task that you have ever worked on?**

---

## Core Java

### Access Modifiers & Keywords
- **private, public, protected, default**
- **final, static, abstract use**

**OR**

- **final vs finally vs finalize()**
- **abstract vs interface**
- **Does abstract class contain constructor?**
- **Can we overload main method?**

### Collections Framework
- **Working of HashMap?**
- **Collection hierarchy**
- **Arrays vs ArrayList**
- **ArrayList vs LinkedList?**
- **Comparable vs Comparator**
- **How to synchronize a collection / ArrayList?**

**OR**

- **HashMap working internals?**
- **Difference between Hashtable, Synchronized HashMap, ConcurrentHashMap?**

### Object-Oriented Concepts
- **How to prevent a method from overriding?**
- **Marker interface?**
- **Serializable vs Externalizable?**

### String Handling
```java
String s1 = "Demo";
String s2 = new String("Demo");
// Explain the difference - String literal vs heap allocation
```

### Exception Handling
```java
// Exception Hierarchy
try {
    // some code
}
catch (Throwable t) {
    throw t;
}
```

### Design Patterns

#### Create an Immutable Class
**Requirements:**
1. Class must be declared final
2. Set data members private & final
3. No setters method
4. Provide deep copy for data members such as any collection mostly in getter methods

#### Create a Singleton Design Pattern
**Requirements:**
1. static instance
2. Inside getInstance write synchronized(mutex) { // operation }
3. private constructor
4. Throw exception from clone method
5. `public MySingleton readResolve() { return instance }` - to make sure writing/reading of object via ObjectOutputStream
---

## Java 8+ Features & Stream API

### Core Features
- **Functional interface, lambda expressions, stream API, method reference**
- **Java 8 vs Java 11**
- **Create a Functional Interface**

### Stream API Questions

> **Use https://sharepad.io/ for coding practice**

#### Question 1: Employee Salary Update
```java
/*
Increase the salary of an employee by 1000 whose ratings > 3
and sort based on salary using Streams API
Note - All employees must be retained
*/
class Employee { 
    int id; 
    String name; 
    String address; 
    double salary; 
    int ratings; 
}
List<Employee> employeeLists = getAllEmployees();
```

---

## Coding Questions

### Remove Extra 'e' from Strings
```java
class Main {
    public static void main(String[] args) {
        List<String> list = new ArrayList<>();
        list.add("onee");
        list.add("twoe");
        list.add("threee");
        // your code
    }
}

// Answer Options:
List<String> tempList = list.stream().map(s -> {
    String temp = s.substring(0, s.length()-1);
    return temp;
}).collect(Collectors.toList());
tempList.stream().forEach(System.out::println);

// OR
s.replaceAll("e$", "");
```

### Count Duplicate Elements
```java
class Main {
    public static void main(String[] args) {
        int arr[] = {1, 2, 3, 2, 1};
        //Expected output => 1 count is 2, 2 count is 2, 3 count is 1
        countDuplicates(arr);
    }
    
    /**
     * This method counts the duplicate values inside an array.
     * @param int[] arr
     */
    public static void countDuplicates(int[] arr) {
        //Logic to print the duplicate counts
    }
}
```

### Reverse String
```java
class Main {
    public static void main(String[] args) {
        String str = "I am a Persistent developer";
        //Expected Output "developer Persistent a am I"
        reverseString(str);
    }

    /**
     * Don't use String reversing built functionality like StringBuilder,
     * StringBuffer or Stream Collections utility.
     */
    public static void reverseString(String str) {
        //Logic to reverse
        System.out.println("Program here..");
    }
}
```

### Swap Strings Without Third Variable
```java
class Main {
    public static void main(String[] args) {
        String a = "Java";
        String b = "Developer";
        //Expected Output a = "Developer", b = "Java"
        swapString(a, b);
    }
    
    /**
     * This method swaps the value of a & b without using third variable.
     * @param a, b
     */
    public static void swapString(String a, String b) {
        //Logic to swap a & b values
    }
}
```

### Find Duplicate Count using Streams
```java
// 1. list of Strings
List<String> companies = new ArrayList<String>();
// 1.1 add string elements to List
companies.add("Meta");
companies.add("Apple");
companies.add("Amazon");
companies.add("Netflix");
companies.add("Meta"); // duplicate
companies.add("Google");
companies.add("Apple"); // duplicate

// 2. get duplicate count using Map - Three different approaches:

// #1
companies.stream().collect(
    Collectors.toMap(Function.identity(), company -> 1, Integer::sum)
);

// #2
Map<String, Long> duplicateCountMap = companies.stream().collect(
    Collectors.groupingBy(Function.identity(), Collectors.counting())
);

// #3
companies.stream().collect(
    Collectors.groupingBy(i -> i, LinkedHashMap::new, Collectors.counting())
).entrySet().forEach(i -> {
    System.out.println(i.getKey() + " : " + i.getValue());
});
```

---

## Output Prediction Questions

### Question 1: Method Overloading
```java
class A {
    void doDisplay(Object o) {
        System.out.println("I am Object");
    }
    void doDisplay(String s) {
        System.out.println("I am String");
    }
}

class B {
    public static void main(String args[]) {
        A a = new A();
        a.doDisplay(null);
    }
}
// Output: "I am String" - It is overloading, String is more specific than Object
```

### Question 2: Multiple Main Methods
```java
class A {
    void doDisplay() {
        System.out.println("Hello World");
    }
}

class B {
    public static void main(String[] args) {
        A a = new A();
        a.doDisplay();
    }
    public static void main(Integer[] args) {
        A a = new A();
        a.doDisplay();
    }
}
// Will this work? Which main method will be called?
```

### Question 3: Try-Catch-Finally Return
```java
class A {
    int getValue() {
        try {
            return 1;
        }
        catch (Exception ex) {
            return 2;
        }
        finally {
            return 3;
        }
    }
}

class B {
    public static void main(String args[]) {
        A a = new A();
        System.out.println(a.getValue());
    }
}
// Output: 3 (finally block return overrides try/catch returns)
```

### Question 4: Exception in Method Overriding
```java
class A {
    void doDisplay() {
        System.out.println("I am A");
    }
}

class B extends A {
    void doDisplay() throws Exception {
        System.out.print("I am B");
    }
}

A a = new B();
a.doDisplay();
// Will this program work? (No - overriding method cannot throw broader checked exceptions)
```

---

## Spring Boot

### Core Features & Configuration
- **Features of SpringBoot**
- **I want to fill up something inside database while starting the springboot application?**
- **@SpringBootApplication annotation components**
- **Which web server you use to run the application? How you change the running port (server.port)**

### Annotations & Components
- **Difference between @Service, @Controller, @Repository?**
- **Can we create a rest controller without @Controller annotation?**
- **Controller vs RestController**
- **Difference between JPA & Hibernate**

### Dependency Injection Issues

#### Multiple Bean Implementation Error
```java
// Error - Required a single bean, but 2 were found.
// MyInterface -> MyClass, MyClass2, how will you allow to load beans successfully?

public interface MyInterface {
}

@Component
class MyClass implements MyInterface {
}

@Component
class MyClass2 implements MyInterface {
}

@Controller
class MyController {
    @Autowired
    MyInterface interface;
}
```

**Solutions:**
- **@Primary** to make use of one as default
- **@Qualifier** to make both beans available to use
- Consider marking one of the beans as @Primary, updating the consumer to accept multiple beans, or using @Qualifier to identify the bean that should be consumed

#### Circular Dependency
```java
@Component
class A {
    @Autowired
    B b;
}

@Component
class B {
    @Autowired
    A a;
}
```

**Solutions:**
1. Use setter injection
2. Use @Lazy
3. @PostConstruct
4. Restructure dependencies

### Other Concepts
- **@Resource vs @Qualifier**
- **Transaction management**
- **What is @PathVariable (vs @RequestParam)**
- **@ControllerAdvice**
- **AOP (Aspect-Oriented Programming)**
---

## Hibernate/JPA

- **JpaRepository vs CrudRepository**
- **load vs get**
- **What is lazy loading?**
- **Session vs SessionFactory?**
- **States of the object?**
  1. Transient
  2. Persistent
  3. Detached
- **OneToMany / ManyToOne relationships**
---

## REST API

### Core Concepts
- **What do you mean by statelessness in REST?**
- **Best practices of REST:**
  1. Use JSON for send/receive
  2. Use noun instead of verbs (naming convention)
