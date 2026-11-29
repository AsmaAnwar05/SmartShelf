# SmartShelf — Super Shop Inventory & Expiry Management System

## Member 1 — Database & Foundation Setup

This folder contains the Member 1 Database & Foundation deliverables (`Java 21`, `Maven`, `JDBC`, `SQLite`).

### Included Files
- `pom.xml` — Java 21 configuration, `org.xerial:sqlite-jdbc`, JUnit 5, compiler/surefire/exec plugins
- `.gitignore` — Excludes `target/`, `database/smartshelf.db`, and IDE metadata
- `database/schema.sql` — SQLite schema for the 3 retained tables (`users`, `products`, `batches`), foreign keys, `CHECK` constraints, and indexes
- `database/sample_data.sql` — Sample test records for `products` and `batches`
- `src/main/java/com/smartshelf/config/DatabaseConnection.java` — JDBC connection factory (`PRAGMA foreign_keys = ON`) and automatic schema creation (`database/smartshelf.db`)
- `src/main/java/com/smartshelf/dao/*` — `UserDAO`, `ProductDAO`, `BatchDAO`, `DaoSupport`
- `src/test/java/com/smartshelf/dao/DatabaseLayerTest.java` — Integration tests for schema, constraints, and DAO methods

> **Note:** The `com.smartshelf.model` classes (`User`, `Product`, `Batch`) are owned by Member 2 and are required in the project before compiling or running `mvn test`.
