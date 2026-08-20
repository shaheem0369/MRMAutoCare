# M.R.M AutoCare

Vehicle Service & Maintenance Management System built with Java 17, Spring Boot,
Thymeleaf, Oracle Database, PL/SQL, and MongoDB.

## Features

- Oracle CRUD: customers, vehicles, service bookings, technicians, spare parts,
  invoices, invoice items, and payments.
- MongoDB CRUD: job cards, technician notes, service history, complaints and
  feedback, and diagnostic summaries.
- Secure staff login, remember-me support, protected application routes, and sign out.
- Customer directory with summaries, search, contact links, profile validation,
  duplicate-email protection, and complete add/edit/delete operations.
- Job-card spare-part selection with stock validation, live totals, and automatic
  transfer into Oracle invoice line items.
- Friendly delete warnings that keep users on the record list when linked data
  prevents deletion.
- Oracle ID validation before related MongoDB documents are saved.
- Invoice total calculation, payment status updates, inventory alerts, dashboard,
  printable invoices, responsive dark UI, and official branding.
- Repeatable Oracle and MongoDB installation scripts with realistic linked samples.

## IntelliJ IDEA

1. Open the `MRMAutoCare` folder in IntelliJ IDEA and import the Maven project.
2. Select a complete Java 17 SDK.
3. Initialize Oracle and MongoDB using [docs/SETUP.md](docs/SETUP.md).
4. In the `MrmAutoCareApplication` run configuration, set
   `AUTOCARE_DB_PASSWORD` to the password used to create the `AUTOCARE` schema.
5. Run `com.mrmautocare.MrmAutoCareApplication` and open <http://localhost:8080>.

## Application login

The default local staff account is:

- Username: `admin`
- Password: `Admin@123`

For a private installation, set `AUTOCARE_ADMIN_USERNAME` and
`AUTOCARE_ADMIN_PASSWORD` in the IntelliJ run configuration or operating-system
environment before starting the application.

Database credentials are environment variables. Never commit a real database
password to `application.properties`.
