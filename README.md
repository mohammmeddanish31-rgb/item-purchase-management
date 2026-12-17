# Item & Purchase Management System
Java 21, Spring Boot 3.5, Spring MVC, Thymeleaf HTML, CSS, Spring Data JPA, PostgreSQL. No JavaScript. The assignment's Node/MySQL stack is replaced by request; obtain evaluator approval.

## Local setup (Windows / Eclipse)
Install JDK 21, Maven 3.9+, PostgreSQL and pgAdmin. Create a database in pgAdmin named inventory_db (or run CREATE DATABASE inventory_db;). In PowerShell from this folder:

```powershell
$env:DB_URL='jdbc:postgresql://localhost:5432/inventory_db'
$env:DB_USER='postgres'
$env:DB_PASSWORD='your actual password'
mvn clean spring-boot:run
```
Open http://localhost:8080. Frontend and backend start together. In Eclipse import Existing Maven Projects and run InventoryApplication as Java Application, setting the same environment variables in Run Configurations. Hibernate creates and updates the four tables from JPA entities (ddl-auto=update). No SQL initialization runs. database/postgresql-reference.sql is retained solely as the assignment SQL deliverable. Use a fresh database for initial setup; Hibernate update is not a reliable migration mechanism for existing constraints or historical data. No sample data is inserted automatically. Add Electronics and Furniture types, then Laptop (10), Mouse (20), Chair (15).

## API (JSON)
- GET/POST /api/item-types; PUT/DELETE /api/item-types/{id}. Body {"typeName":"Electronics"}.
- GET/POST /api/items; GET/PUT/DELETE /api/items/{id}. Body {"name":"Laptop","itemTypeId":1,"purchaseDate":"2026-08-25","stockAvailable":10,"active":true}.
- GET/POST /api/purchases; GET/PUT /api/purchases/{id}. Body {"purchaseDate":"2026-08-25","items":[{"itemId":1,"quantity":2},{"itemId":2,"quantity":5}]}.
- Purchase IDs are numeric database IDs in URLs; display order IDs are unique UUID-based PO identifiers. No purchase DELETE operation.
- Update sends complete desired lines; omitted lines return stock. Inactive items may retain or reduce existing quantities, not increase. Duplicate lines rejected. Item deletion deactivates items ever used in a purchase (tracked by an additional ever_purchased column).
- Errors: 400 invalid data, 404 missing records, 409 stock or database conflicts, 500 unexpected errors.

## SQL JOIN demonstration
```sql
SELECT i.id,i.name,t.type_name,i.purchase_date,i.stock_available,i.active FROM items i JOIN item_types t ON i.item_type_id=t.id;
SELECT p.order_id,p.purchase_date,i.id AS item_id,i.name,t.type_name,pi.quantity FROM purchases p JOIN purchase_items pi ON p.id=pi.purchase_id JOIN items i ON pi.item_id=i.id JOIN item_types t ON i.item_type_id=t.id WHERE p.order_id='your-order-id';
```
Equivalent JPQL fetch joins are used in the repository package. Purchase processing uses @Transactional and pessimistic locks. Stock changes use current stock + old quantity - new quantity.

## Manual verification
Create the three sample items above. Order 2 laptops, 5 mice and 3 chairs; expect stocks 8,15,12. Try 10 laptops; expect rejection and unchanged stocks. Update first order laptop quantity to 5 (stock 5), then 2 (stock 8). Try duplicate lines via API, negative quantity, inactive item, invalid ID, empty purchase, and a multi-item order where only one line fails. Verify no partial stock change. Delete a referenced item; it should deactivate. Check historical details. Capture screenshots of item types, item list, order form, details, update, and rejected stock request for submission.

## Deploy (Render example)
1. Push this folder to a new GitHub repository. Do not commit credentials.
2. Create a PostgreSQL database on Render and note host, database, username and password.
3. Create a Web Service from the GitHub repository, choose Docker runtime, and set DB_URL=jdbc:postgresql://HOST:5432/DATABASE (add ?sslmode=require if required), DB_USER and DB_PASSWORD. Use the internal database host when supported. Render provides PORT.
4. Deploy, inspect logs, open the assigned HTTPS URL and share it. Hosting availability, pricing and UI can change; check provider before creating resources.
5. This is an unauthenticated assignment demo: anyone with the URL can modify data. Use only sample data and restrict access or add authentication before real use.

## Limitations
Source was generated but not compiled or run in the authoring environment (Maven and PostgreSQL runtime unavailable). Screenshots must be captured after running. No live hosting account was connected. The no-JavaScript form uses quantity fields instead of dynamic add/remove rows. Current purchase lines are preserved except when explicitly removed during an update; there is no separate immutable revision audit log.

## Java package organization
Entities, repositories, DTOs, controllers, service and exception handler are separated into packages under `com.example.inventory`. JPA inverse collections are excluded from JSON to avoid recursion. The service explicitly manages purchase lines; no cascade delete is configured.
