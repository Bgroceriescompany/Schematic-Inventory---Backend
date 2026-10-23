-- Store complete location records in three physical tables. Keep a small identity
-- registry for the existing inventory/history foreign keys and global code uniqueness.
-- The original rows remain unchanged in location_codes_legacy_backup.
CREATE TABLE main_store_location_codes (LIKE location_codes INCLUDING DEFAULTS INCLUDING CONSTRAINTS);
CREATE TABLE stock_room_location_codes (LIKE location_codes INCLUDING DEFAULTS INCLUDING CONSTRAINTS);
CREATE TABLE warehouse_location_codes (LIKE location_codes INCLUDING DEFAULTS INCLUDING CONSTRAINTS);

CREATE TEMP TABLE location_area_split ON COMMIT DROP AS
SELECT id, CASE
    WHEN UPPER(TRIM(COALESCE(area, ''))) = 'WAREHOUSE' THEN 'WAREHOUSE'
    WHEN UPPER(TRIM(COALESCE(area, ''))) IN ('STOCK_ROOM', 'STOCK ROOM', 'STOCKROOM') THEN 'STOCK_ROOM'
    WHEN UPPER(TRIM(COALESCE(area, ''))) IN ('STORE', 'MAIN_STORE', 'MAIN STORE', 'FLOOR') THEN 'STORE'
    WHEN UPPER(COALESCE(location_type, '')) = 'WAREHOUSE' OR UPPER(code) LIKE 'WH-%' THEN 'WAREHOUSE'
    WHEN UPPER(COALESCE(location_type, '')) IN ('STOCK_ROOM', 'STAGING')
        OR UPPER(code) LIKE 'SR-%' OR UPPER(code) ~ '^R[0-9]+([-_]|$)' THEN 'STOCK_ROOM'
    ELSE 'STORE' END AS target_area
FROM location_codes;

INSERT INTO main_store_location_codes SELECT l.* FROM location_codes l JOIN location_area_split s USING (id) WHERE s.target_area = 'STORE';
INSERT INTO stock_room_location_codes SELECT l.* FROM location_codes l JOIN location_area_split s USING (id) WHERE s.target_area = 'STOCK_ROOM';
INSERT INTO warehouse_location_codes SELECT l.* FROM location_codes l JOIN location_area_split s USING (id) WHERE s.target_area = 'WAREHOUSE';

UPDATE main_store_location_codes SET area = 'STORE', location_type = 'MAIN_STORE';
UPDATE stock_room_location_codes SET area = 'STOCK_ROOM', location_type = CASE WHEN location_type = 'STAGING' THEN 'STAGING' ELSE 'STOCK_ROOM' END;
UPDATE warehouse_location_codes SET area = 'WAREHOUSE', location_type = 'WAREHOUSE';

ALTER TABLE main_store_location_codes ADD PRIMARY KEY (id), ADD CONSTRAINT chk_main_store_location_area CHECK (area = 'STORE');
ALTER TABLE stock_room_location_codes ADD PRIMARY KEY (id), ADD CONSTRAINT chk_stock_room_location_area CHECK (area = 'STOCK_ROOM');
ALTER TABLE warehouse_location_codes ADD PRIMARY KEY (id), ADD CONSTRAINT chk_warehouse_location_area CHECK (area = 'WAREHOUSE');

CREATE TABLE location_code_registry (
    id VARCHAR(64) PRIMARY KEY,
    code VARCHAR(100) NOT NULL,
    area VARCHAR(50) NOT NULL CHECK (area IN ('STORE', 'STOCK_ROOM', 'WAREHOUSE'))
);
INSERT INTO location_code_registry (id, code, area)
SELECT l.id, l.code, s.target_area FROM location_codes l JOIN location_area_split s USING (id);
CREATE UNIQUE INDEX uq_location_registry_code ON location_code_registry (LOWER(code));

-- Verify every old ID was copied exactly once before redirecting history references.
DO $$
BEGIN
    IF (SELECT COUNT(*) FROM location_codes) <>
       ((SELECT COUNT(*) FROM main_store_location_codes) +
        (SELECT COUNT(*) FROM stock_room_location_codes) +
        (SELECT COUNT(*) FROM warehouse_location_codes)) THEN
        RAISE EXCEPTION 'Location migration row counts do not match';
    END IF;
END $$;

ALTER TABLE location_codes RENAME TO location_codes_legacy_backup;

DO $$
DECLARE fk RECORD;
BEGIN
    FOR fk IN SELECT conrelid::regclass AS source_table, conname, pg_get_constraintdef(oid) AS definition
              FROM pg_constraint WHERE contype = 'f' AND confrelid = 'location_codes_legacy_backup'::regclass
    LOOP
        EXECUTE format('ALTER TABLE %s DROP CONSTRAINT %I', fk.source_table, fk.conname);
        EXECUTE format('ALTER TABLE %s ADD CONSTRAINT %I %s', fk.source_table, fk.conname,
            REPLACE(fk.definition, 'location_codes_legacy_backup', 'location_code_registry'));
    END LOOP;
END $$;

-- Each physical table maintains the shared identity in the same transaction.
CREATE FUNCTION maintain_location_code_registry() RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP = 'DELETE' THEN
        DELETE FROM location_code_registry WHERE id = OLD.id;
        RETURN OLD;
    END IF;
    IF TG_OP = 'UPDATE' AND NEW.id <> OLD.id THEN
        RAISE EXCEPTION 'Location IDs cannot be changed';
    END IF;
    IF NEW.area IS DISTINCT FROM TG_ARGV[0] THEN
        RAISE EXCEPTION 'Location area % does not belong in %', NEW.area, TG_TABLE_NAME;
    END IF;
    INSERT INTO location_code_registry (id, code, area) VALUES (NEW.id, NEW.code, NEW.area)
    ON CONFLICT (id) DO UPDATE SET code = EXCLUDED.code
        WHERE location_code_registry.area = EXCLUDED.area;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Location ID % already belongs to a different area', NEW.id;
    END IF;
    RETURN NEW;
END $$;

DO $$
DECLARE item RECORD;
BEGIN
    FOR item IN SELECT * FROM (VALUES
        ('main_store_location_codes', 'STORE', 'msloc'),
        ('stock_room_location_codes', 'STOCK_ROOM', 'srloc'),
        ('warehouse_location_codes', 'WAREHOUSE', 'whloc')
    ) AS areas(table_name, area, prefix)
    LOOP
        EXECUTE format('CREATE TRIGGER sync_location_identity BEFORE INSERT OR UPDATE ON %I FOR EACH ROW EXECUTE FUNCTION maintain_location_code_registry(%L)', item.table_name, item.area);
        EXECUTE format('CREATE TRIGGER remove_location_identity AFTER DELETE ON %I FOR EACH ROW EXECUTE FUNCTION maintain_location_code_registry(%L)', item.table_name, item.area);
        EXECUTE format('ALTER TABLE %I ADD CONSTRAINT %I FOREIGN KEY (id) REFERENCES location_code_registry(id) ON DELETE CASCADE', item.table_name, item.prefix || '_registry_fk');
        EXECUTE format('CREATE INDEX %I ON %I (code)', 'idx_' || item.prefix || '_code', item.table_name);
        EXECUTE format('CREATE INDEX %I ON %I (barcode)', 'idx_' || item.prefix || '_barcode', item.table_name);
        EXECUTE format('CREATE INDEX %I ON %I (zone)', 'idx_' || item.prefix || '_zone', item.table_name);
        EXECUTE format('CREATE INDEX %I ON %I (canonical_code)', 'idx_' || item.prefix || '_canonical', item.table_name);
    END LOOP;
END $$;
