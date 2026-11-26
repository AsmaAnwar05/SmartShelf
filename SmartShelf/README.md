# SmartShelf — Super Shop Inventory & Expiry Management System

## Member 1 — Database & Foundation Setup

This project implements the Member 1 Database & Foundation contract from the SmartShelf Blueprint (`Java 21`, `Maven`, `JDBC`, `SQLite`), along with the shared `model` classes required for the DAO layer to compile cleanly.

### Included Files
- `pom.xml` — Java 21 configuration, `org.xerial:sqlite-jdbc`, JUnit 5, compiler/surefire/exec plugins
- `.gitignore` — Excludes `target/`, `database/smartshelf.db`, and IDE metadata
- `database/schema.sql` — SQLite tables (`users`, `categories`, `products`, `batches`, `discount_rules`, `notifications`), foreign keys, `CHECK` constraints, and indexes
- `database/sample_data.sql` — Sample test records for categories, products, batches, discount rules, and notifications
- `src/main/java/com/smartshelf/config/DatabaseConnection.java` — JDBC connection factory (`PRAGMA foreign_keys = ON`) and automatic schema creation (`database/smartshelf.db`)
- `src/main/java/com/smartshelf/model/*` — `User`, `Category`, `Product`, `Batch`, `DiscountRule`, `Notification`
- `src/main/java/com/smartshelf/dao/*` — `UserDAO`, `CategoryDAO`, `ProductDAO`, `BatchDAO`, `DiscountRuleDAO`, `NotificationDAO`
- `src/test/java/com/smartshelf/dao/DatabaseLayerTest.java` — Integration tests for schema, constraints, and DAO methods

### How to Build & Test
1. Open the `SmartShelf` folder in IntelliJ IDEA as a Maven project (Project SDK: **JDK 21**) and reload Maven.
2. Run tests:
   ```bash
   mvn test
   ```
3. In `Main.java` (once added), call `DatabaseConnection.initializeDatabase();` on startup before launching the UI.
