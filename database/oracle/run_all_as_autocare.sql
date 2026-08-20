-- Usage:
-- sqlplus AUTOCARE/password@localhost:1521/XEPDB1 @run_all_as_autocare.sql
-- Non-destructive first install: existing tables/sequences are never dropped.
WHENEVER SQLERROR EXIT SQL.SQLCODE
SET DEFINE OFF

@@02_create_tables.sql
@@03_constraints_indexes.sql
@@04_sequences.sql
@@05_sample_data.sql
@@06_procedures.sql
@@07_functions.sql
@@08_triggers.sql
@@09_cursors.sql
@@10_test_queries.sql

PROMPT Complete AUTOCARE Oracle schema installed successfully.
