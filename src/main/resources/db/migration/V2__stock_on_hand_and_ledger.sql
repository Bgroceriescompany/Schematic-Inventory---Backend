-- ============================================================================
-- V2__stock_on_hand_and_ledger.sql
-- Phase 1: Stock-per-location and append-only stock movement ledger
-- ============================================================================

-- 1. Create stock_on_hand table
CREATE TABLE IF NOT EXISTS stock_on_hand (
    id VARCHAR(64) PRIMARY KEY,
    product_id VARCHAR(64) NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    location_id VARCHAR(64) NOT NULL REFERENCES location_codes(id) ON DELETE RESTRICT,
    batch_no VARCHAR(100),
    expiry_date VARCHAR(50),
    qty INTEGER NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_soh_qty_non_negative CHECK (qty >= 0)
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_stock_on_hand_prod_loc_batch 
ON stock_on_hand (product_id, location_id, COALESCE(batch_no, 'DEFAULT_BATCH'));

CREATE INDEX IF NOT EXISTS idx_soh_product_id ON stock_on_hand (product_id);
CREATE INDEX IF NOT EXISTS idx_soh_location_id ON stock_on_hand (location_id);
CREATE INDEX IF NOT EXISTS idx_soh_qty ON stock_on_hand (qty);

-- 2. Create append-only stock_movement table
CREATE TABLE IF NOT EXISTS stock_movement (
    id VARCHAR(64) PRIMARY KEY,
    product_id VARCHAR(64) NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    from_location_id VARCHAR(64) REFERENCES location_codes(id) ON DELETE RESTRICT,
    to_location_id VARCHAR(64) REFERENCES location_codes(id) ON DELETE RESTRICT,
    qty INTEGER NOT NULL,
    type VARCHAR(50) NOT NULL, -- RECEIVE, PUTAWAY, REPLENISH, TRANSFER, SALE, ADJUST, DAMAGE
    ref_doc VARCHAR(100),
    reason VARCHAR(255),
    user_id VARCHAR(64),
    batch_no VARCHAR(100),
    expiry_date VARCHAR(50),
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_mov_qty_positive CHECK (qty > 0)
);

CREATE INDEX IF NOT EXISTS idx_mov_product_id ON stock_movement (product_id);
CREATE INDEX IF NOT EXISTS idx_mov_from_loc ON stock_movement (from_location_id);
CREATE INDEX IF NOT EXISTS idx_mov_to_loc ON stock_movement (to_location_id);
CREATE INDEX IF NOT EXISTS idx_mov_type ON stock_movement (type);
CREATE INDEX IF NOT EXISTS idx_mov_created_at ON stock_movement (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_mov_ref_doc ON stock_movement (ref_doc);

-- 3. Link movement to refill_logs
ALTER TABLE refill_logs ADD COLUMN IF NOT EXISTS movement_id VARCHAR(64);
CREATE INDEX IF NOT EXISTS idx_refill_movement_id ON refill_logs (movement_id);

-- 4. Temperature class support
ALTER TABLE products ADD COLUMN IF NOT EXISTS temperature_class VARCHAR(50) DEFAULT 'AMBIENT';
ALTER TABLE location_codes ADD COLUMN IF NOT EXISTS temperature_class VARCHAR(50) DEFAULT 'AMBIENT';

-- 5. Data Migration: seed stock_on_hand from existing product quantities
-- Match products with location_codes via main_store_location_code
INSERT INTO stock_on_hand (id, product_id, location_id, batch_no, expiry_date, qty, version, created_at, updated_at)
SELECT 
    'soh-' || p.id || '-' || lc.id,
    p.id,
    lc.id,
    NULL,
    NULL,
    p.stock_qty,
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM products p
JOIN location_codes lc ON (lc.code = p.main_store_location_code OR lc.full_code = p.main_store_location_code)
WHERE p.stock_qty > 0 
  AND p.main_store_location_code IS NOT NULL 
  AND p.main_store_location_code != ''
ON CONFLICT (product_id, location_id, COALESCE(batch_no, 'DEFAULT_BATCH')) DO NOTHING;

-- Also record initial ledger entry for seeded quantities
INSERT INTO stock_movement (id, product_id, from_location_id, to_location_id, qty, type, ref_doc, reason, user_id, created_at)
SELECT 
    'mov-init-' || soh.id,
    soh.product_id,
    NULL,
    soh.location_id,
    soh.qty,
    'RECEIVE',
    'INITIAL_MIGRATION',
    'Migrated from existing product inventory baseline',
    'SYSTEM',
    CURRENT_TIMESTAMP
FROM stock_on_hand soh
WHERE soh.qty > 0
ON CONFLICT (id) DO NOTHING;
