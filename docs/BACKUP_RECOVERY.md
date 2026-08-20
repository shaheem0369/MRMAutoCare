# Backup and Recovery Plan

## Objectives

- Target recovery point (RPO): 15 minutes for operational data.
- Target recovery time (RTO): 2 hours for the coursework-sized deployment.
- Keep three copies on two media types, with one encrypted off-site copy.
- Test restores; an untested backup is not evidence of recoverability.

## Oracle

1. Run Oracle in `ARCHIVELOG` mode in production and configure the Fast Recovery Area.
2. Use RMAN for weekly level-0 and daily level-1 incremental backups plus archived
   redo-log backups every 15 minutes.
3. Use Data Pump for a logical `AUTOCARE` schema export before application releases:

```text
expdp system@XEPDB1 schemas=AUTOCARE directory=DATA_PUMP_DIR dumpfile=autocare_%U.dmp logfile=autocare_export.log
```

4. Encrypt backup media, retain daily/weekly/monthly generations, and copy them
   outside the database host.
5. Validate with `RMAN VALIDATE`, inspect logs and perform a monthly restore into an
   isolated database. Test point-in-time recovery and Data Pump schema import.

## MongoDB

1. For a standalone coursework database, schedule `mongodump --oplog`-style
   consistent backups only after deploying a replica set; a standalone server has no
   oplog option.
2. In production use a replica set and filesystem/cloud snapshots coordinated with
   MongoDB backup tooling.
3. Logical example:

```text
mongodump --uri="mongodb://localhost:27017/autocare_mongodb" --out="backup/autocare"
mongorestore --drop --uri="mongodb://localhost:27017/autocare_mongodb" "backup/autocare/autocare_mongodb"
```

4. Encrypt, checksum and copy the dump off-site. Restore quarterly to an isolated
   MongoDB instance and verify document counts, validators and indexes.

## Coordinated recovery

Record an application backup-set ID and timestamps for both databases. Restore
Oracle first because it owns master identifiers, then restore MongoDB to the closest
consistent time. Run the cross-database reconciliation checks and quarantine any
MongoDB documents whose Oracle references do not exist at the restored point.
