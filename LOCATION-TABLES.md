# Location storage

Location records are stored in three physical tables:

| Area | Table | Entity |
| --- | --- | --- |
| Main Store (`STORE`) | `main_store_location_codes` | `MainStoreLocationCode` |
| Stock Room (`STOCK_ROOM`) | `stock_room_location_codes` | `StockRoomLocationCode` |
| Warehouse (`WAREHOUSE`) | `warehouse_location_codes` | `WarehouseLocationCode` |

`LocationCode` is an abstract JPA entity using table-per-class inheritance. Existing
combined `/api/locations` endpoints and inventory services query across these tables.
`LocationCodeWriterImpl` routes individual and bulk saves to the entity matching the
final area. Area-specific queries select the entity type, so code prefixes do not
cause locations to appear in a different area.

`location_code_registry` stores only IDs, globally unique codes and areas. Existing
stock balances, stock movements, aliases, assignments, tasks and cycle counts refer
to this registry. Database triggers update it transactionally for writes and deletes
in each location table. Existing inventory/history restrictions on deletion remain
in effect. A location ID cannot be reused across areas.

Links remain `Warehouse ↔ Stock Room ↔ Main Store`. The location tables retain the
link columns, including `linked_warehouse`. The Stock Room DTO preserves Warehouse
links in both directions of DTO conversion.

## Migration

Flyway V8 copies all records, preserving IDs and link values, checks the total count,
redirects existing foreign keys, and renames the old table to
`location_codes_legacy_backup`. The backup is a snapshot and is not used by the app.
Explicit area values determine which new table receives each old row; legacy type
and code inference is used only when the area is missing or unrecognized.

Stop older backend instances before applying V8: they still write to `location_codes`.
Start the updated backend to apply Flyway migrations. Keep a PostgreSQL dump taken
before the change for recovery. Do not use Flyway clean on the working database.

## Endpoints

- `/api/main-store-locations`
- `/api/stock-room-locations`
- `/api/warehouse-locations`
- `/api/locations` (combined API used by the existing frontend)

Each dedicated endpoint checks the area for reads, updates and deletes. All existing
`/api/mapping/...` aliases remain available.

## PostgreSQL integration verification

`SeparateLocationTablesIntegrationTest` runs only when `LOCATION_SPLIT_TEST_URL`
targets a disposable local database named `mapping_location_split_qa_*`. Restore a
copy of the working database there before running it. Tests verify migration row
counts, surviving history references, writes to all three tables, link reloads,
global duplicate rejection, area isolation and restricted deletion. Test mutations
are rolled back.
