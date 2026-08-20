# Local Database and IntelliJ Setup

## Prerequisites

- Complete Java 17 JDK
- IntelliJ IDEA with Maven import enabled
- Oracle XE 21c (`XEPDB1`) or an equivalent Oracle service
- MongoDB on `localhost:27017`

## Oracle installation

From SQL*Plus as SYSDBA, run `database/oracle/01_create_user.sql` and pass a strong
local password. Then connect as `AUTOCARE` to `XEPDB1` and run
`database/oracle/run_all_as_autocare.sql`. The installer creates the schema,
constraints, indexes, sequences, realistic sample data, PL/SQL objects and test
queries.

If the local service is not `XEPDB1`, set `AUTOCARE_DB_URL` rather than changing Java
code.

## MongoDB installation

Run `database/mongodb/run_all.js` with `mongosh`, or start the Spring application.
The application initializer creates/updates all five collections, strict validators
and indexes. Set `AUTOCARE_SEED_SAMPLE_DATA=true` for the first application start if
the linked Oracle sample IDs `1001`-`1003` are installed.

## IntelliJ run configuration

Open **Run > Edit Configurations** for `MrmAutoCareApplication` and set:

```text
AUTOCARE_DB_PASSWORD=<your local AUTOCARE password>
AUTOCARE_DB_URL=jdbc:oracle:thin:@localhost:1521/XEPDB1
AUTOCARE_DB_USERNAME=AUTOCARE
AUTOCARE_MONGODB_URI=mongodb://localhost:27017/autocare_mongodb
```

Only the password is normally required because the other values have safe local
defaults. Run the main class and open <http://localhost:8080>.

## Build verification

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd test
```
