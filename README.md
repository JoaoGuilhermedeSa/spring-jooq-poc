# jOOQ Spring Boot POC

This is a proof-of-concept project that demonstrates how to use jOOQ with Spring Boot.

## What is jOOQ?

jOOQ (Java Object Oriented Querying) is a popular library for building type-safe SQL queries in Java. It generates Java code from your database schema, allowing you to write queries with a fluent API that is similar to SQL.

Key features of jOOQ include:

*   **Type safety:** jOOQ generates Java classes that represent your database tables, columns, and other objects. This allows you to write queries that are checked by the Java compiler, preventing many common SQL errors.
*   **Fluent API:** jOOQ provides a fluent API for building queries that is similar to SQL. This makes it easy to write complex queries in a readable and maintainable way.
*   **SQL standard support:** jOOQ supports the full SQL standard, as well as many vendor-specific features.
*   **Spring integration:** jOOQ integrates seamlessly with the Spring Framework, making it easy to use in Spring Boot applications.

## How to run this application

1.  **Prerequisites:**

    *   Java 23 or later
    *   Maven 3.6.3 or later

2.  **Build the project:**

    ```bash
    mvn clean install
    ```

3.  **Run the application:**

    ```bash
    mvn spring-boot:run
    ```

4.  **Access the application:**

    Once the application is running, you can access the following endpoints:

    *   `http://localhost:8080/authors`
    *   `http://localhost:8080/authors/{id}`
    *   `http://localhost:8080/authors/stats`
    *   `http://localhost:8080/books`
    *   `http://localhost:8080/authors/{authorId}/books`
    *   `http://localhost:8080/books/{bookId}/authors`
    *   `http://localhost:8080/books/search?title={title}`
