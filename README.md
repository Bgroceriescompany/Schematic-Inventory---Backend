# B'Groceries Store Location Mapping & Smart Refill System — Backend REST API

For Railway deployment from GitHub, see [RAILWAY.md](RAILWAY.md) and [railway.env.example](railway.env.example).
For Render Docker with Neon, see [RENDER.md](RENDER.md) and [render.env.example](render.env.example).

This repository contains the enterprise backend server for the **B'Groceries Store Location Mapping & Refill System**, developed using **Java 17/21** and **Spring Boot 3.3.4**.

For the complete end-to-end documentation across both Frontend and Backend, refer to the root [System README](../README.md).

---

## 🚀 Key Responsibilities & Capabilities

1. **Authentication & Role-Based Access Control (RBAC)**:
   - Stateless JWT Bearer token authentication (`io.jsonwebtoken 0.12.6`).
   - BCrypt password hashing.
   - Roles: `ROLE_ADMIN`, `ROLE_MANAGER`, `ROLE_STAFF`.
   - Mandatory initial password change enforcement.

2. **Dual-Location Code Management**:
   - Location code database schema supporting physical zones, aisles, bays, shelves, positions, and barcodes.
   - Area classification: `STORE` (Main Store floor) vs. `STOCK_ROOM` (warehouse backup reserves).
   - Bulk upsert REST endpoints for high-performance Excel imports.

3. **Product & Inventory Management**:
   - Products CRUD with SKU, Barcode, English & Khmer names, Base Price, Average Cost, On-Hand quantities.
   - Dual-location associations (`mainStoreLocationCode` and `stockRoomLocationCode`).

4. **Category Architecture with Scope Separation**:
   - Distinguishes between `PRODUCT` (merchandise inventory catalog) and `LOCATION` (physical shelf schematic planogram layout) categories.
   - Query filtering via `?type=PRODUCT` and `?type=LOCATION`.
   - Bulk category sync endpoint (`POST /api/categories/bulk`).

5. **Store Refill & Replenishment Tracking**:
   - Refill request submission, approval, completion, and movement logging (`RefillLog`).
   - Audit trail of all movements between Stock Room warehouse bins and Store shelves.

6. **Interactive Store Spatial Mapping**:
   - Persists 2D/3D floor layouts, zones, blocks, tables, and product-to-slot assignments (`SlotMapping`).

---

## 🛠️ Tech Stack & Dependencies

- **Language**: Java 17 / 21
- **Framework**: Spring Boot 3.3.4
- **Database**: PostgreSQL (Driver `org.postgresql:postgresql`)
- **ORM / Persistence**: Spring Data JPA / Hibernate (`ddl-auto=update`)
- **Security**: Spring Security 6, JJWT 0.12.6
- **Build Tool**: Apache Maven Wrapper (`mvnw`)

---

## ⚙️ Configuration (`src/main/resources/application.properties`)

```properties
server.port=8083

# PostgreSQL Datasource
spring.datasource.url=jdbc:postgresql://localhost:5432/store_mapping_db
spring.datasource.username=root
spring.datasource.password=admin@123
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true

# JWT Configuration
jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
jwt.expiration-ms=86400000
```

---

## 💻 Running the Server

```powershell
.\start.ps1
```
The server will start listening on `http://localhost:8083`.

The Windows launcher uses `JAVA_HOME` (Java 17 or newer) and the Maven cache
in your Windows user profile. This also works when `java` on PATH points to Java 8.
Check the running server and database at `http://localhost:8083/health`.
The launcher also enables the existing NIO2 connector to avoid Windows/JDK
selector loopback errors. Set `APP_SERVER_NIO2=false` to use the default connector.
