# CCINFOM-Group1-S40D
1. Install **JDK 17+** and **MySQL 8.0+**.
2. Create the database and sample data:  `mysql -u root -p < sql/schema.sql`
3. Open `db.properties` and put your MySQL password in `db.password`.
4. Run: `run.bat` (Windows) or `./run.sh` (macOS/Linux).
   The MySQL driver is already in `lib/`.
5. Log in with a staff ID. Sample IDs: **1001** Manager, 1002/1003 Cashiers, 1004 Stock Clerk
   (1005 is Inactive and is refused).
