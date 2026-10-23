-- ============================================================================
-- V9__cascade_delete_products.sql
-- Allow deleting products by cascading foreign keys on dependent records
-- ============================================================================

-- 1. stock_on_hand: cascade delete when product is deleted
ALTER TABLE stock_on_hand DROP CONSTRAINT IF EXISTS stock_on_hand_product_id_fkey;
ALTER TABLE stock_on_hand ADD CONSTRAINT stock_on_hand_product_id_fkey
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE;

-- 2. stock_movement: cascade delete when product is deleted
ALTER TABLE stock_movement DROP CONSTRAINT IF EXISTS stock_movement_product_id_fkey;
ALTER TABLE stock_movement ADD CONSTRAINT stock_movement_product_id_fkey
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE;

-- 3. count_line: cascade delete when product is deleted
ALTER TABLE count_line DROP CONSTRAINT IF EXISTS count_line_product_id_fkey;
ALTER TABLE count_line ADD CONSTRAINT count_line_product_id_fkey
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE;
