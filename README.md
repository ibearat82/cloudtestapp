# CST-323 Cloud Test Application – PO Tracker

A small Vendor and Purchase Order tracker used to test deployments on
Microsoft Azure, Heroku, AWS and Google Cloud throughout CST-323.

## Tech stack
- Java 17, Spring Boot 3.2.5 (Spring MVC, Spring Data JPA, Bean Validation)
- MySQL 8 (MySQL Connector/J)
- Thymeleaf views styled with Bootstrap 5.3 (loaded from CDN)
- SLF4J logging with Log4J2 (`src/main/resources/log4j2-spring.xml`)
- Maven build, Git for source control

## Pages
| Page | URL | CRUD |
|---|---|---|
| Home dashboard | `/` | Read (counts, open PO value, recent POs) |
| Vendors list | `/vendors` | Read, Delete |
| Vendor detail | `/vendors/{id}` | Read (vendor info + its POs) |
| Vendor form | `/vendors/new`, `/vendors/{id}/edit` | Create, Update |
| Purchase orders list | `/orders` | Read, Delete |
| Purchase order form | `/orders/new`, `/orders/{id}/edit` | Create, Update |

## Database
Two tables, one-to-many: `vendors` (1) → `purchase_orders` (many).
`database/schema.sql` creates the `cloudtestapp` database and both tables.
On first start the app loads 3 sample vendors and 4 sample POs if the
vendors table is empty (turn off with `SEED_DATA=false`).

## Run locally (Spring Tool Suite + MAMP/XAMPP)
1. Start MySQL in MAMP/XAMPP.
2. Run `database/schema.sql` (phpMyAdmin → SQL tab, or MySQL Workbench).
3. In STS: File → Import → Existing Maven Projects → select this folder.
4. If your MySQL user/password is not `root`/`root` or the port is not 3306,
   update the defaults in `src/main/resources/application.properties`.
5. Right-click the project → Run As → Spring Boot App.
6. Open http://localhost:8080

## Configuration for the cloud
Set these environment variables (Azure "App settings", Heroku "Config Vars",
AWS Elastic Beanstalk "Environment properties") instead of editing the file:

| Variable | Example |
|---|---|
| `DB_URL` | `jdbc:mysql://<host>:3306/cloudtestapp?useSSL=true` |
| `DB_USERNAME` | database user |
| `DB_PASSWORD` | database password |
| `PORT` | set automatically by Heroku/Azure |
| `SEED_DATA` | `true` / `false` |

## Tests
`mvn test` runs a full Create/Read/Update/Delete walkthrough of both entities
against an in-memory H2 database, so no MySQL is needed to build.

## Logs
Every service and controller method logs entry/exit with SLF4J. Output goes to
the console (what cloud platforms collect) and to `logs/cloudtestapp.log`.
Format: `2026-10-17 09:30:00 INFO  VendorService.findAll() - Entering ...`
