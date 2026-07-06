
# Budget Manager Application - Complete Documentation

## 1. Introduction
**Project Overview:** The Budget Manager is a comprehensive financial tracking application that allows users to monitor their income, expenses, budgets, and savings goals.
**Problem Statement:** Managing personal finances is difficult. People often lose track of where their money goes, leading to overspending and missed savings targets.
**Aim:** To provide a secure, user-friendly platform for tracking financial health.
**Objectives:** Track incomes and expenses, enforce category-wise monthly budgets, monitor savings goals, and visualize financial data through intuitive charts.
**Scope:** The system supports multi-user registration, secure authentication, CRUD operations for financial records, and real-time dashboard analytics.
**Motivation:** Developing a robust Spring Boot application helps consolidate core backend concepts, including security, database design, and business logic, making it a perfect project for placements.
**Real-world applications:** Personal finance apps (like Mint or YNAB), small business accounting software, and expense trackers.
**Future enhancements:** Integration with real bank APIs (Plaid), receipt scanning via OCR, and mobile application support.

---

## 2. Functional Requirements
- **User Registration:** Users can create an account using a unique username, email, and password.
- **Login:** Secure login using BCrypt encrypted passwords. Session management via Spring Security.
- **Income:** Users can add, view, and delete income records categorized by source (Salary, Business, etc.).
- **Expense:** Users can add, view, and delete expense records with descriptions and dates.
- **Category:** System provides default categories (Housing, Food, etc.), and maps expenses/incomes to them.
- **Budget:** Users can set a monthly limit for specific expense categories. The system tracks the usage.
- **Savings Goal:** Track target amounts vs current amounts for specific financial goals.
- **Dashboard:** A central hub showing total income, total expense, remaining balance, and recent transactions.
- **Monthly Report:** Aggregated view of a specific month's financial performance.
- **Charts:** Visual representation of expenses using Chart.js (Pie charts for categories, Line charts for trends).
- **Logout:** Securely invalidate the session and redirect to the login page.
- **Validation:** Server-side validation using Hibernate Validator (e.g., amount > 0, valid dates).

---

## 3. Non Functional Requirements
- **Performance:** Dashboard queries should execute in under 200ms using optimized JPA projections.
- **Security:** Passwords must be hashed using BCrypt. Endpoints must be protected against CSRF and XSS.
- **Scalability:** The layered architecture allows horizontal scaling. The database is normalized to 3NF.
- **Reliability:** ACID properties are guaranteed by the MySQL relational database.
- **Maintainability:** Code follows SOLID principles and MVC design patterns.
- **Availability:** Target 99.9% uptime by running in a containerized environment (Docker).
- **Usability:** The UI is built with Bootstrap 5, making it fully responsive on desktop and mobile.

---

## 4. Tech Stack
- **Spring Boot:** Selected for rapid application development, auto-configuration, and embedded Tomcat server.
- **Spring Security:** Provides out-of-the-box authentication, authorization, and protection against common attacks.
- **Spring Data JPA:** Simplifies database access and eliminates boilerplate JDBC code.
- **Hibernate:** The ORM implementation that maps Java objects to relational database tables seamlessly.
- **MySQL:** A robust, open-source relational database ideal for financial data requiring strict ACID compliance.
- **Maven:** Dependency management and build automation tool.
- **Bootstrap 5:** CSS framework for rapidly building a responsive, modern frontend without writing extensive custom CSS.
- **Thymeleaf:** Server-side Java template engine that integrates flawlessly with Spring MVC and Spring Security.
- **Chart.js:** Lightweight JavaScript library for beautiful, interactive charts.

---

## 5. Software Architecture
```text
Browser / Client
      ↓ (HTTP Request)
DispatcherServlet (Spring Web)
      ↓
Spring Security Filter Chain (Auth check)
      ↓
Controller Layer (@Controller - Handles routing & HTTP)
      ↓ (Passes DTOs)
Service Layer (@Service - Core Business Logic & Calculations)
      ↓ (Passes Entities)
Repository Layer (@Repository - Data Access via Spring Data JPA)
      ↓ (JPQL / SQL)
Hibernate (ORM)
      ↓ (JDBC)
MySQL Database
```
**Explanation of Layers:**
- **Client:** The browser rendering Thymeleaf HTML.
- **Controller:** Intercepts requests, validates inputs, calls the service, and returns the view name.
- **DTO:** Data Transfer Objects decouple the database entities from the presentation layer, ensuring security and loose coupling.
- **Service:** Contains the "heavy lifting" (e.g., calculating budget percentages, applying business rules).
- **Repository:** Interfaces extending `JpaRepository` for DB operations.
- **Why Layered?** Separation of concerns. Controllers don't write SQL, Repositories don't handle HTML. This makes the code testable and maintainable.

---

## 6. Complete Workflow (Example: Adding an Expense)
1. **User opens application:** Navigates to `/expenses/new`.
2. **Controller intercept:** `ExpenseController` receives the GET request and returns the empty form.
3. **Form Submission:** User fills amount, date, and clicks submit (POST to `/expenses/new`).
4. **Validation:** `@Valid` checks if amount is positive. If it fails, `BindingResult` returns the form with errors.
5. **Controller → Service:** Controller passes the `ExpenseDto` to `ExpenseService.createExpense()`.
6. **Business Logic:** `ExpenseService` gets the currently logged-in user from `SecurityContext`. It fetches the `Category` from the DB.
7. **Entity Mapping:** DTO is converted into an `Expense` entity.
8. **Database Save:** `ExpenseRepository.save()` translates to an SQL `INSERT` statement by Hibernate.
9. **Response:** Controller redirects to `/expenses` with a success flag. Dashboard is dynamically updated next time it loads.

---

## 7. Module Wise Workflow
- **Registration:** User submits form → `UserService` checks for duplicate username/email → Encodes password → Saves `User`.
- **Login:** User submits form → Spring Security intercepts via `UsernamePasswordAuthenticationFilter` → Checks BCrypt hash → Creates Session.
- **Budget Workflow:** User selects Category and sets Amount → `BudgetService` checks if budget already exists for that month → Saves Budget → Dashboard compares total expenses for that category against this budget limit.
- **Dashboard Workflow:** Request hits `DashboardController` → Calls `DashboardService` → Service makes multiple repository calls (Total Income, Total Expense, Recent 5 Transactions) → Aggregates into `DashboardMetricsDto` → Returned to Thymeleaf.
- **Report Workflow:** User selects Month/Year → `ReportService` fetches total income/expenses and group-by category aggregates → Returns structured `ReportDto`.

---

## 8. Folder Structure
```text
src/main/java/com/budgetmanager
 ├── config       # Spring Security, App configurations
 ├── constant     # Static constants (AppConstants, MessageConstants)
 ├── controller   # Web Controllers (AuthController, ExpenseController)
 ├── dto          # Data Transfer Objects (ExpenseDto, UserRegistrationDto)
 ├── entity       # JPA Entities (User, Expense, Budget)
 ├── enums        # Enumerations (Role, BudgetStatus)
 ├── exception    # GlobalExceptionHandler, Custom Exceptions
 ├── repository   # Spring Data JPA Interfaces
 ├── service      # Business Logic Interfaces
 │   └── impl     # Service Implementations
 ├── util         # Helper classes (DateUtil, CalculationUtil)
 └── BudgetManagerApplication.java

src/main/resources
 ├── templates    # Thymeleaf HTML files (base, dashboard, expense/list, etc.)
 ├── application.properties # Database & App configs
```

---

## 9. Database Design
**Entities & Relationships:**
- **User:** 1-to-Many with Income, Expense, Budget, Category, SavingsGoal.
- **Category:** 1-to-Many with Income, Expense, Budget.
- **Primary Keys:** `id` (Auto-increment BigInt).
- **Foreign Keys:** `user_id`, `category_id`.
- **Normalization:** The schema is in 3NF. No transitive dependencies. Repeating groups (like categories) are moved to a separate table.
- **Indexes:** Created automatically on Foreign Keys. In a real production app, we would add indexes on `date` columns in Income/Expense tables for faster monthly aggregation.

---

## 10. Entity Explanation
- **User:** `id`, `username`, `password`, `email`, `role`, `createdAt`. Constraints: username/email unique.
- **Category:** `id`, `name`, `type`, `user_id`. Purpose: Master list of expense/income types.
- **Expense:** `id`, `amount` (BigDecimal), `date` (LocalDate), `description`, `category_id`, `user_id`.
- **Budget:** `id`, `amount`, `month`, `year`, `category_id`, `user_id`, `status` (Enum). Tracks limits per category per month.
- **Annotations used:** `@Entity` (Marks class as JPA entity), `@Table` (Maps to DB table name), `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)` (Auto-increment), `@ManyToOne`, `@JoinColumn`, `@CreationTimestamp`.

---

## 11. Annotation Guide
- **@SpringBootApplication:** Combines @Configuration, @EnableAutoConfiguration, @ComponentScan. The starting point.
- **@Controller:** Marks a class as a Spring MVC controller. Returns view names.
- **@RestController:** Combines @Controller + @ResponseBody. Returns JSON (used if building a separate React frontend).
- **@Service:** Specialized @Component for business logic layer.
- **@Repository:** Specialized @Component for DAO layer. Translates database exceptions into Spring Data exceptions.
- **@Entity & @Table:** JPA annotations to map class to a specific DB table.
- **@OneToMany / @ManyToOne:** Defines cardinality of relationships.
- **@RequiredArgsConstructor:** Lombok annotation that generates a constructor for all `final` fields. Best practice for Dependency Injection.
- **@GetMapping / @PostMapping:** Shortcuts for `@RequestMapping(method = RequestMethod.GET/POST)`.
- **@ModelAttribute:** Binds form data to a DTO object in Thymeleaf.
- **@Valid:** Triggers Bean Validation on a DTO before entering the controller method.
- **@ControllerAdvice:** Global interceptor for exceptions across all controllers.

---

## 12. API Documentation (Internal MVC Routes)
- `GET /login`: Returns login page.
- `POST /register`: Accepts `UserRegistrationDto`. Success -> redirects to login.
- `GET /dashboard?month=X&year=Y`: Returns dashboard view with `DashboardMetricsDto`.
- `GET /expenses`: Lists all expenses.
- `POST /expenses/new`: Accepts `ExpenseDto`. Validates amount > 0.
- `GET /budgets`: Lists budgets and their usage status.
- `GET /reports`: Generates monthly summary.

---

## 13. Business Logic
- **Remaining Budget Calculation:** `budget.amount - SUM(expenses for that category in that month)`.
- **Budget Status:** Calculated using `CalculationUtil`. If `(used / budget) * 100 > 100` -> `EXCEEDED`. If `> 80` -> `WARNING`. Else `WITHIN_BUDGET`.
- **Dashboard:** Aggregates streams of data. It performs Math operations (Subtracting total expenses from total income) in the `DashboardServiceImpl`.

---

## 14. Security
- **Spring Security:** Intercepts every request. `SecurityFilterChain` defines public URLs (`/login`, `/register`, `/css/**`) and secures the rest.
- **Authentication:** Verified via `CustomUserDetailsService` which loads the user by username from the DB.
- **Password Encoding:** `BCryptPasswordEncoder` hashes the password with salt. Never store plain text passwords!
- **Session:** Tomcat uses JSESSIONID cookie to maintain the authenticated state across requests.

---

## 15. Validation
- `@NotBlank`: Ensures strings are not null and not empty (e.g., username).
- `@NotNull`: Ensures objects (like BigDecimal or LocalDate) are not null.
- `@Positive`: Ensures numerical values (Amount) are > 0.
- `@Email`: Validates email format.
- `@Size`: Restricts string length (e.g., Password must be > 6 chars).

---

## 16. Exception Handling
- **GlobalExceptionHandler:** Uses `@ControllerAdvice`.
- When a `ResourceNotFoundException` is thrown (e.g., Expense ID doesn't exist), the handler catches it and returns a generic `error.html` page with the message, preventing the user from seeing a raw 500 Whitelabel Error Page.

---

## 17. SQL Queries (Generated by Hibernate under the hood)
- **CREATE TABLE:** Generated on startup based on `@Entity` definitions (`ddl-auto=update`).
- **INSERT:** `INSERT INTO expenses (amount, date, description, category_id, user_id) VALUES (?, ?, ?, ?, ?)`.
- **SELECT / GROUP BY:** Used in `ExpenseRepository.getCategoryWiseExpenseReport`:
  `SELECT c.name, SUM(e.amount) FROM expenses e JOIN categories c ON e.category_id = c.id WHERE e.user_id = ? GROUP BY c.name`.
- **Aggregate:** `SUM(e.amount)` used heavily for reports.

---

## 18. Interview Notes
- **Q: Why did you use DTOs instead of passing Entities to the view?**
  *A: Security and decoupling. If we pass the User entity, we might accidentally expose the password hash. DTOs allow us to format data specifically for the view.*
- **Q: How does Spring Boot know to connect to MySQL?**
  *A: Through `application.properties` and the `mysql-connector-j` dependency. Spring Boot Auto-configuration detects these and configures a `DataSource` bean automatically.*
- **Q: Explain Constructor Injection vs Field Injection (@Autowired).**
  *A: Constructor injection (using `final` fields and `@RequiredArgsConstructor`) is better because it ensures the bean cannot be instantiated without its dependencies, and makes the class easier to unit test without Spring context.*

---

## 19. Whiteboard Coding (Minimum to remember)
**Entity:**
```java
@Entity @Table(name="expenses")
public class Expense {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private BigDecimal amount;
    @ManyToOne private User user;
}
```
**Repository:**
```java
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByUser(User user);
}
```
**Service:**
```java
@Service @RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {
    private final ExpenseRepository repo;
    public void save(ExpenseDto dto) { /* logic */ }
}
```

---

## 20. Flow Diagrams (ASCII)
**Authentication Flow:**
```text
[User] -> /login (POST) -> [Spring Security Filter] -> [UserDetailsService] -> [DB]
                               ↓
                       [BCrypt Match?] -> (Yes) -> Create Session -> Redirect /dashboard
                                       -> (No) -> Redirect /login?error
```

---

## 21. Sequence Diagrams
**Adding an Expense:**
```text
Client -> Controller: POST /expenses/new (ExpenseDto)
Controller -> Validator: Validate @Valid
Validator --> Controller: OK
Controller -> ExpenseService: createExpense(dto)
ExpenseService -> SecurityContext: getCurrentUser()
ExpenseService -> CategoryRepository: findById()
ExpenseService -> ExpenseRepository: save(expenseEntity)
ExpenseRepository -> Database: INSERT
Database --> ExpenseRepository: Saved Entity
ExpenseService --> Controller: Return DTO
Controller -> Client: Redirect /expenses?success
```

---

## 22. Class Diagram
```text
+----------------+       +-------------------+       +-----------------+
|      User      | 1---* |      Expense      | *---1 |     Category    |
+----------------+       +-------------------+       +-----------------+
| id, username   |       | amount, date      |       | name, type      |
+----------------+       +-------------------+       +-----------------+
```

---

## 23. API Request Lifecycle
1. **Browser** sends HTTP POST to `/expenses/new`.
2. **DispatcherServlet** (Front Controller) intercepts request.
3. Routes to `ExpenseController.createExpense()`.
4. **Controller** delegates to `ExpenseService`.
5. **Service** performs business logic and calls `ExpenseRepository`.
6. **Repository** talks to **Database** via Hibernate.
7. Result bubbles back up. Controller returns "redirect:/expenses" view string.
8. **ViewResolver** translates it to a browser redirect.

---

## 24. Spring Boot Internal Flow
- **@RestController / @Controller:** Registers beans in the ApplicationContext. DispatcherServlet maintains a HandlerMapping to route URLs to these methods.
- **Dependency Injection:** On startup, Spring creates an IoC (Inversion of Control) container. It scans for `@Service`, `@Repository`, creates singletons (Beans), and injects them where needed.
- **Hibernate SQL:** Spring Data JPA creates proxy classes at runtime for interfaces extending `JpaRepository`. When you call `findByUser()`, the proxy generates the corresponding SQL using Hibernate's AST.

---

## 25. Common Interview Mistakes
- **Putting Business Logic in Controllers:** Controllers should only handle HTTP routing and validation. Logic belongs in Services.
- **Returning Entities in APIs:** Always use DTOs to prevent LazyInitializationExceptions and data leaks.
- **Ignoring Validation:** Trusting user input is a critical security flaw. Always use `@Valid`.
- **Not using BigDecimal for Money:** Using `double` or `float` for currency causes precision loss due to floating-point arithmetic. Always use `BigDecimal`.

---

## 26. Best Practices Followed
- **SOLID:** Single Responsibility (Services do one thing), Dependency Inversion (Controllers depend on Service interfaces, not implementations).
- **Constructor Injection:** Used Lombok's `@RequiredArgsConstructor`.
- **Global Exception Handling:** Centralized via `@ControllerAdvice`.
- **Auditing:** Used `@CreationTimestamp` and `@UpdateTimestamp`.

---

## 27. Deployment
- **Database:** Install MySQL. Create a database named `budget_manager`. Update `application.properties` with your root username/password.
- **Build:** Run `mvn clean install` to download dependencies and compile.
- **Run:** Execute `mvn spring-boot:run` or run `BudgetManagerApplication.java` from your IDE.
- **Access:** Open browser at `http://localhost:8080`.

---

## 28. Learning Summary
By reading and building this project, you have mastered:
1. Building a full-stack Java application using Spring MVC and Thymeleaf.
2. Securing routes and passwords using Spring Security.
3. Handling relational data, Foreign Keys, and complex aggregations using Spring Data JPA.
4. Structuring code professionally using the Controller-Service-Repository pattern.
5. Preparing robust answers for backend developer interviews.

Best of luck with your placements!


