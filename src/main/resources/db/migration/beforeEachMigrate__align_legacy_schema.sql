-- V1 called the English zone name "name"; V4 and the entity use "name_en".
-- Normalize before V4 on fresh installs without changing applied migration checksums.
-- Existing installations with name_en already present are unchanged.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = current_schema() AND table_name = 'zones' AND column_name = 'name')
       AND NOT EXISTS (SELECT 1 FROM information_schema.columns
                       WHERE table_schema = current_schema() AND table_name = 'zones' AND column_name = 'name_en') THEN
        ALTER TABLE zones RENAME COLUMN name TO name_en;
    END IF;
    -- V3 used 100-character foreign-key columns for 64-character IDs. Align
    -- them before V10 creates reporting views that prevent Hibernate resizing.
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = current_schema() AND table_name = 'planogram_assignment'
                 AND column_name = 'location_id' AND character_maximum_length = 100)
       AND to_regclass('v_low_stock_alerts') IS NULL THEN
        ALTER TABLE planogram_assignment ALTER COLUMN location_id TYPE VARCHAR(64);
        ALTER TABLE planogram_assignment ALTER COLUMN product_id TYPE VARCHAR(64);
    END IF;
END $$;
