# ATM Demo Application

A Spring Boot-based ATM demonstration application with multi-language support.

## Project Structure

```
atm-demo/
├── src/
│   ├── main/
│   │   ├── java/com/example/atm/
│   │   │   ├── controller/      # REST endpoints
│   │   │   ├── service/          # Business logic
│   │   │   ├── repository/       # Data access
│   │   │   ├── model/            # Domain entities
│   │   │   ├── conversation/     # Language services
│   │   │   └── AtmDemoApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/atm/
└── pom.xml
```

## Technologies

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database (in-memory)
- jqwik (property-based testing)
- Maven

## Building the Project

```bash
mvn clean install
```

## Running the Application

```bash
mvn spring-boot:run
```

## Running Tests

```bash
mvn test
```

## H2 Console

Access the H2 database console at: http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:mem:atmdb`
- Username: `sa`
- Password: (leave blank)
