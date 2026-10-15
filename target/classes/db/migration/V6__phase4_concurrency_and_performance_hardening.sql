-- ============================================================================
-- V6__phase4_concurrency_and_performance_hardening.sql
-- Concurrency lock table, non-negative stock constraint & batch query indexes
-- ============================================================================

-- 1. Table for atomic sale idempotency locking (enforces 1 lock per ref_doc at DB level)
CREATE TABLE IF NOT EXISTS sale_idempotency_lock (
    ref_doc VARCHAR(100) PRIMARY KEY,
    status VARCHAR(50) NOT NULL DEFAULT 'COMPLETED',
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. Non-negative check constraint on stock_on_hand
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'chk_stock_on_hand_qty_non_negative'
    ) THEN
        ALTER TABLE stock_on_hand ADD CONSTRAINT chk_stock_on_hand_qty_non_negative CHECK (qty >= 0);
    END IF;
END $$;

-- 3. Non-negative check constraint on count_line.counted_qty
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'chk_count_line_counted_qty_non_negative'
    ) THEN
        ALTER TABLE count_line ADD CONSTRAINT chk_count_line_counted_qty_non_negative CHECK (counted_qty IS NULL OR counted_qty >= 0);
    END IF;
END $$;

-- 4. Fix character encoding artifact for staging location staff guide
UPDATE location_codes 
SET staff_guide_name = 'Stock Room • Receiving Staging Area'
WHERE id = 'loc-staging-rcv';

UPDATE location_alias 
SET alias_code = 'Stock Room • Receiving Staging Area'
WHERE id = 'alias-rcv-sg';

-- 5. Performance composite indexes for batch queries
CREATE INDEX IF NOT EXISTS idx_soh_loc_qty ON stock_on_hand (location_id, qty);
CREATE INDEX IF NOT EXISTS idx_soh_prod_loc_qty ON stock_on_hand (product_id, location_id, qty);
CREATE INDEX IF NOT EXISTS idx_pa_loc_valid ON planogram_assignment (location_id, valid_from, valid_to);
