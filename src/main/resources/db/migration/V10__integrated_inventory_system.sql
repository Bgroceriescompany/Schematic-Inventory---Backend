-- ============================================================================
-- V10__integrated_inventory_system.sql
-- Complete Integrated Inventory System: Receiving, Issues, Transfers, Reports
-- Links: Products, Location Codes, Stock Movement, Quantities, Refill, Audit
-- ============================================================================

-- 1. RECEIVING MODULE
-- Purchase Orders and Receiving Documents
CREATE TABLE IF NOT EXISTS purchase_orders (
    id VARCHAR(64) PRIMARY KEY,
    po_number VARCHAR(100) NOT NULL UNIQUE,
    supplier_id VARCHAR(64),
    supplier_name VARCHAR(255) NOT NULL,
    supplier_code VARCHAR(100),
    order_date DATE NOT NULL,
    expected_delivery_date DATE,
    actual_delivery_date DATE,
    delivery_location_id VARCHAR(64) REFERENCES location_code_registry(id),
    delivery_location_code VARCHAR(100),
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT', -- DRAFT, SUBMITTED, APPROVED, RECEIVING, COMPLETED, CANCELLED
    currency VARCHAR(10) DEFAULT 'USD',
    total_amount DECIMAL(15,2),
    notes TEXT,
    created_by VARCHAR(100),
    approved_by VARCHAR(100),
    received_by VARCHAR(100),
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    approved_at TIMESTAMP WITHOUT TIME ZONE,
    completed_at TIMESTAMP WITHOUT TIME ZONE
);

CREATE INDEX idx_po_number ON purchase_orders (po_number);
CREATE INDEX idx_po_supplier ON purchase_orders (supplier_name);
CREATE INDEX idx_po_status ON purchase_orders (status);
CREATE INDEX idx_po_delivery_loc ON purchase_orders (delivery_location_id);

-- Purchase Order Line Items
CREATE TABLE IF NOT EXISTS purchase_order_lines (
    id VARCHAR(64) PRIMARY KEY,
    po_id VARCHAR(64) NOT NULL REFERENCES purchase_orders(id) ON DELETE CASCADE,
    line_number INTEGER NOT NULL,
    product_id VARCHAR(64) NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    product_sku VARCHAR(100),
    product_name VARCHAR(255),
    ordered_qty INTEGER NOT NULL,
    received_qty INTEGER DEFAULT 0,
    unit_price DECIMAL(15,4),
    line_total DECIMAL(15,2),
    batch_no VARCHAR(100),
    expiry_date DATE,
    notes VARCHAR(255),
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_pol_ordered_qty CHECK (ordered_qty > 0),
    CONSTRAINT chk_pol_received_qty CHECK (received_qty >= 0 AND received_qty <= ordered_qty)
);

CREATE INDEX idx_pol_po ON purchase_order_lines (po_id);
CREATE INDEX idx_pol_product ON purchase_order_lines (product_id);
CREATE UNIQUE INDEX idx_pol_po_line ON purchase_order_lines (po_id, line_number);

-- Receiving Documents (GRN - Goods Received Notes)
CREATE TABLE IF NOT EXISTS receiving_documents (
    id VARCHAR(64) PRIMARY KEY,
    grn_number VARCHAR(100) NOT NULL UNIQUE,
    po_id VARCHAR(64) REFERENCES purchase_orders(id) ON DELETE SET NULL,
    po_number VARCHAR(100),
    supplier_name VARCHAR(255) NOT NULL,
    receiving_location_id VARCHAR(64) NOT NULL REFERENCES location_code_registry(id),
    receiving_location_code VARCHAR(100),
    received_date TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    received_by VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT', -- DRAFT, VERIFIED, POSTED, CANCELLED
    total_lines INTEGER DEFAULT 0,
    verified_lines INTEGER DEFAULT 0,
    discrepancy_lines INTEGER DEFAULT 0,
    notes TEXT,
    driver_name VARCHAR(255),
    vehicle_number VARCHAR(100),
    delivery_note_ref VARCHAR(100),
    photos_json TEXT,
    verified_by VARCHAR(100),
    posted_by VARCHAR(100),
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    verified_at TIMESTAMP WITHOUT TIME ZONE,
    posted_at TIMESTAMP WITHOUT TIME ZONE
);

CREATE INDEX idx_grn_number ON receiving_documents (grn_number);
CREATE INDEX idx_grn_po ON receiving_documents (po_id);
CREATE INDEX idx_grn_location ON receiving_documents (receiving_location_id);
CREATE INDEX idx_grn_status ON receiving_documents (status);
CREATE INDEX idx_grn_date ON receiving_documents (received_date DESC);

-- Receiving Document Lines
CREATE TABLE IF NOT EXISTS receiving_lines (
    id VARCHAR(64) PRIMARY KEY,
    grn_id VARCHAR(64) NOT NULL REFERENCES receiving_documents(id) ON DELETE CASCADE,
    line_number INTEGER NOT NULL,
    pol_id VARCHAR(64) REFERENCES purchase_order_lines(id),
    product_id VARCHAR(64) NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    product_sku VARCHAR(100),
    product_name VARCHAR(255),
    expected_qty INTEGER,
    received_qty INTEGER NOT NULL,
    accepted_qty INTEGER NOT NULL,
    rejected_qty INTEGER DEFAULT 0,
    damage_qty INTEGER DEFAULT 0,
    location_id VARCHAR(64) REFERENCES location_code_registry(id),
    location_code VARCHAR(100),
    batch_no VARCHAR(100),
    expiry_date DATE,
    manufacturing_date DATE,
    unit_cost DECIMAL(15,4),
    line_total DECIMAL(15,2),
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, VERIFIED, DISCREPANCY, REJECTED
    rejection_reason VARCHAR(255),
    notes VARCHAR(255),
    movement_id VARCHAR(64) REFERENCES stock_movement(id),
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_rl_received_qty CHECK (received_qty >= 0),
    CONSTRAINT chk_rl_accepted_qty CHECK (accepted_qty >= 0 AND accepted_qty <= received_qty),
    CONSTRAINT chk_rl_rejected_qty CHECK (rejected_qty >= 0),
    CONSTRAINT chk_rl_damage_qty CHECK (damage_qty >= 0),
    CONSTRAINT chk_rl_qty_balance CHECK (accepted_qty + rejected_qty + damage_qty = received_qty)
);

CREATE INDEX idx_rl_grn ON receiving_lines (grn_id);
CREATE INDEX idx_rl_product ON receiving_lines (product_id);
CREATE INDEX idx_rl_location ON receiving_lines (location_id);
CREATE INDEX idx_rl_status ON receiving_lines (status);
CREATE UNIQUE INDEX idx_rl_grn_line ON receiving_lines (grn_id, line_number);

-- 2. ISSUE MODULE
-- Issue Requests (Material Requisition)
CREATE TABLE IF NOT EXISTS issue_requests (
    id VARCHAR(64) PRIMARY KEY,
    issue_number VARCHAR(100) NOT NULL UNIQUE,
    request_type VARCHAR(50) NOT NULL DEFAULT 'SALES_FLOOR', -- SALES_FLOOR, PRODUCTION, DEPARTMENT, DAMAGE, ADJUSTMENT
    requested_by VARCHAR(100) NOT NULL,
    department VARCHAR(100),
    from_location_id VARCHAR(64) NOT NULL REFERENCES location_code_registry(id),
    from_location_code VARCHAR(100),
    to_location_id VARCHAR(64) REFERENCES location_code_registry(id),
    to_location_code VARCHAR(100),
    request_date TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    required_date TIMESTAMP WITHOUT TIME ZONE,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT', -- DRAFT, SUBMITTED, APPROVED, PICKING, ISSUED, COMPLETED, CANCELLED
    priority VARCHAR(20) DEFAULT 'NORMAL', -- URGENT, HIGH, NORMAL, LOW
    total_lines INTEGER DEFAULT 0,
    picked_lines INTEGER DEFAULT 0,
    issued_lines INTEGER DEFAULT 0,
    notes TEXT,
    approved_by VARCHAR(100),
    picked_by VARCHAR(100),
    issued_by VARCHAR(100),
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    approved_at TIMESTAMP WITHOUT TIME ZONE,
    issued_at TIMESTAMP WITHOUT TIME ZONE
);

CREATE INDEX idx_issue_number ON issue_requests (issue_number);
CREATE INDEX idx_issue_from_loc ON issue_requests (from_location_id);
CREATE INDEX idx_issue_to_loc ON issue_requests (to_location_id);
CREATE INDEX idx_issue_status ON issue_requests (status);
CREATE INDEX idx_issue_date ON issue_requests (request_date DESC);
CREATE INDEX idx_issue_type ON issue_requests (request_type);

-- Issue Request Lines
CREATE TABLE IF NOT EXISTS issue_lines (
    id VARCHAR(64) PRIMARY KEY,
    issue_id VARCHAR(64) NOT NULL REFERENCES issue_requests(id) ON DELETE CASCADE,
    line_number INTEGER NOT NULL,
    product_id VARCHAR(64) NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    product_sku VARCHAR(100),
    product_name VARCHAR(255),
    requested_qty INTEGER NOT NULL,
    picked_qty INTEGER DEFAULT 0,
    issued_qty INTEGER DEFAULT 0,
    location_id VARCHAR(64) REFERENCES location_code_registry(id),
    location_code VARCHAR(100),
    batch_no VARCHAR(100),
    expiry_date DATE,
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, PICKING, PICKED, ISSUED, SHORT, CANCELLED
    shortage_qty INTEGER DEFAULT 0,
    notes VARCHAR(255),
    movement_id VARCHAR(64) REFERENCES stock_movement(id),
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_il_requested_qty CHECK (requested_qty > 0),
    CONSTRAINT chk_il_picked_qty CHECK (picked_qty >= 0),
    CONSTRAINT chk_il_issued_qty CHECK (issued_qty >= 0 AND issued_qty <= requested_qty)
);

CREATE INDEX idx_il_issue ON issue_lines (issue_id);
CREATE INDEX idx_il_product ON issue_lines (product_id);
CREATE INDEX idx_il_location ON issue_lines (location_id);
CREATE INDEX idx_il_status ON issue_lines (status);
CREATE UNIQUE INDEX idx_il_issue_line ON issue_lines (issue_id, line_number);

-- 3. STOCK TRANSFER MODULE
-- Transfer Orders between locations
CREATE TABLE IF NOT EXISTS transfer_orders (
    id VARCHAR(64) PRIMARY KEY,
    transfer_number VARCHAR(100) NOT NULL UNIQUE,
    transfer_type VARCHAR(50) NOT NULL DEFAULT 'LOCATION', -- LOCATION, STORE, WAREHOUSE, INTER_BRANCH
    from_location_id VARCHAR(64) NOT NULL REFERENCES location_code_registry(id),
    from_location_code VARCHAR(100),
    to_location_id VARCHAR(64) NOT NULL REFERENCES location_code_registry(id),
    to_location_code VARCHAR(100),
    transfer_date TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT', -- DRAFT, APPROVED, IN_TRANSIT, RECEIVED, COMPLETED, CANCELLED
    requested_by VARCHAR(100) NOT NULL,
    approved_by VARCHAR(100),
    shipped_by VARCHAR(100),
    received_by VARCHAR(100),
    total_lines INTEGER DEFAULT 0,
    shipped_lines INTEGER DEFAULT 0,
    received_lines INTEGER DEFAULT 0,
    discrepancy_lines INTEGER DEFAULT 0,
    notes TEXT,
    vehicle_number VARCHAR(100),
    driver_name VARCHAR(255),
    shipping_date TIMESTAMP WITHOUT TIME ZONE,
    expected_arrival TIMESTAMP WITHOUT TIME ZONE,
    actual_arrival TIMESTAMP WITHOUT TIME ZONE,
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    approved_at TIMESTAMP WITHOUT TIME ZONE,
    completed_at TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT chk_to_different_locations CHECK (from_location_id != to_location_id)
);

CREATE INDEX idx_to_number ON transfer_orders (transfer_number);
CREATE INDEX idx_to_from_loc ON transfer_orders (from_location_id);
CREATE INDEX idx_to_to_loc ON transfer_orders (to_location_id);
CREATE INDEX idx_to_status ON transfer_orders (status);
CREATE INDEX idx_to_date ON transfer_orders (transfer_date DESC);
CREATE INDEX idx_to_type ON transfer_orders (transfer_type);

-- Transfer Order Lines
CREATE TABLE IF NOT EXISTS transfer_lines (
    id VARCHAR(64) PRIMARY KEY,
    transfer_id VARCHAR(64) NOT NULL REFERENCES transfer_orders(id) ON DELETE CASCADE,
    line_number INTEGER NOT NULL,
    product_id VARCHAR(64) NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    product_sku VARCHAR(100),
    product_name VARCHAR(255),
    requested_qty INTEGER NOT NULL,
    shipped_qty INTEGER DEFAULT 0,
    received_qty INTEGER DEFAULT 0,
    variance_qty INTEGER DEFAULT 0,
    batch_no VARCHAR(100),
    expiry_date DATE,
    from_bin_location VARCHAR(100),
    to_bin_location VARCHAR(100),
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, SHIPPED, IN_TRANSIT, RECEIVED, VARIANCE, CANCELLED
    notes VARCHAR(255),
    movement_id_out VARCHAR(64) REFERENCES stock_movement(id),
    movement_id_in VARCHAR(64) REFERENCES stock_movement(id),
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_tl_requested_qty CHECK (requested_qty > 0),
    CONSTRAINT chk_tl_shipped_qty CHECK (shipped_qty >= 0),
    CONSTRAINT chk_tl_received_qty CHECK (received_qty >= 0)
);

CREATE INDEX idx_tl_transfer ON transfer_lines (transfer_id);
CREATE INDEX idx_tl_product ON transfer_lines (product_id);
CREATE INDEX idx_tl_status ON transfer_lines (status);
CREATE UNIQUE INDEX idx_tl_transfer_line ON transfer_lines (transfer_id, line_number);

-- 4. ENHANCED STOCK MOVEMENT WITH DOCUMENT REFERENCES
-- Add columns to existing stock_movement for better tracking
ALTER TABLE stock_movement ADD COLUMN IF NOT EXISTS document_type VARCHAR(50);
ALTER TABLE stock_movement ADD COLUMN IF NOT EXISTS document_id VARCHAR(64);
ALTER TABLE stock_movement ADD COLUMN IF NOT EXISTS document_number VARCHAR(100);
ALTER TABLE stock_movement ADD COLUMN IF NOT EXISTS line_id VARCHAR(64);
ALTER TABLE stock_movement ADD COLUMN IF NOT EXISTS unit_cost DECIMAL(15,4);
ALTER TABLE stock_movement ADD COLUMN IF NOT EXISTS total_cost DECIMAL(15,2);

CREATE INDEX IF NOT EXISTS idx_mov_doc_type ON stock_movement (document_type);
CREATE INDEX IF NOT EXISTS idx_mov_doc_id ON stock_movement (document_id);
CREATE INDEX IF NOT EXISTS idx_mov_doc_number ON stock_movement (document_number);

-- 5. SUPPLIERS MODULE
CREATE TABLE IF NOT EXISTS suppliers (
    id VARCHAR(64) PRIMARY KEY,
    supplier_code VARCHAR(100) NOT NULL UNIQUE,
    supplier_name VARCHAR(255) NOT NULL,
    contact_person VARCHAR(255),
    phone VARCHAR(50),
    email VARCHAR(255),
    address TEXT,
    city VARCHAR(100),
    country VARCHAR(100),
    payment_terms VARCHAR(100),
    credit_limit DECIMAL(15,2),
    tax_id VARCHAR(100),
    status VARCHAR(50) DEFAULT 'ACTIVE',
    notes TEXT,
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_supplier_code ON suppliers (supplier_code);
CREATE INDEX idx_supplier_name ON suppliers (supplier_name);
CREATE INDEX idx_supplier_status ON suppliers (status);

-- 6. ENHANCED PRODUCTS TABLE
-- Add additional fields for better inventory management
ALTER TABLE products ADD COLUMN IF NOT EXISTS product_group_id VARCHAR(64);
ALTER TABLE products ADD COLUMN IF NOT EXISTS brand_id VARCHAR(64);
ALTER TABLE products ADD COLUMN IF NOT EXISTS supplier_id VARCHAR(64);
ALTER TABLE products ADD COLUMN IF NOT EXISTS reorder_point INTEGER DEFAULT 0;
ALTER TABLE products ADD COLUMN IF NOT EXISTS reorder_qty INTEGER DEFAULT 0;
ALTER TABLE products ADD COLUMN IF NOT EXISTS lead_time_days INTEGER DEFAULT 0;
ALTER TABLE products ADD COLUMN IF NOT EXISTS average_cost DECIMAL(15,4);
ALTER TABLE products ADD COLUMN IF NOT EXISTS last_cost DECIMAL(15,4);
ALTER TABLE products ADD COLUMN IF NOT EXISTS is_serialized BOOLEAN DEFAULT FALSE;
ALTER TABLE products ADD COLUMN IF NOT EXISTS is_batch_tracked BOOLEAN DEFAULT FALSE;
ALTER TABLE products ADD COLUMN IF NOT EXISTS shelf_life_days INTEGER;

-- Locations are stored in separate physical tables since V8. Foreign keys use
-- the shared registry; reporting reads all three areas through this view.
CREATE OR REPLACE VIEW v_inventory_locations AS
SELECT id, code, full_code, area, zone, zone_name, aisle, bay, shelf FROM main_store_location_codes
UNION ALL
SELECT id, code, full_code, area, zone, zone_name, aisle, bay, shelf FROM stock_room_location_codes
UNION ALL
SELECT id, code, full_code, area, zone, zone_name, aisle, bay, shelf FROM warehouse_location_codes;

-- 7. STOCK VALUATION VIEW
-- Real-time stock value by location
CREATE OR REPLACE VIEW v_stock_valuation AS
SELECT
    soh.id,
    soh.product_id,
    p.sku,
    p.name_en,
    p.name_km,
    soh.location_id,
    lc.code as location_code,
    lc.full_code,
    lc.area,
    lc.zone,
    soh.batch_no,
    soh.expiry_date,
    soh.qty,
    COALESCE(p.average_cost, p.price, 0) as unit_cost,
    soh.qty * COALESCE(p.average_cost, p.price, 0) as total_value,
    soh.updated_at
FROM stock_on_hand soh
JOIN products p ON soh.product_id = p.id
JOIN v_inventory_locations lc ON soh.location_id = lc.id
WHERE soh.qty > 0;

-- 8. STOCK MOVEMENT SUMMARY VIEW
CREATE OR REPLACE VIEW v_stock_movement_summary AS
SELECT
    sm.product_id,
    p.sku,
    p.name_en,
    sm.type as movement_type,
    sm.document_type,
    sm.document_number,
    floc.code as from_location,
    floc.area as from_area,
    tloc.code as to_location,
    tloc.area as to_area,
    SUM(sm.qty) as total_qty,
    SUM(sm.total_cost) as total_value,
    COUNT(*) as movement_count,
    DATE(sm.created_at) as movement_date
FROM stock_movement sm
JOIN products p ON sm.product_id = p.id
LEFT JOIN v_inventory_locations floc ON sm.from_location_id = floc.id
LEFT JOIN v_inventory_locations tloc ON sm.to_location_id = tloc.id
GROUP BY
    sm.product_id, p.sku, p.name_en, sm.type, sm.document_type,
    sm.document_number, floc.code, floc.area, tloc.code, tloc.area,
    DATE(sm.created_at);

-- 9. INVENTORY BY LOCATION VIEW
CREATE OR REPLACE VIEW v_inventory_by_location AS
SELECT
    lc.id as location_id,
    lc.code as location_code,
    lc.full_code,
    lc.area,
    lc.zone,
    lc.zone_name,
    lc.aisle,
    lc.bay,
    lc.shelf,
    COUNT(DISTINCT soh.product_id) as product_count,
    SUM(soh.qty) as total_units,
    SUM(soh.qty * COALESCE(p.average_cost, p.price, 0)) as total_value
FROM v_inventory_locations lc
LEFT JOIN stock_on_hand soh ON lc.id = soh.location_id AND soh.qty > 0
LEFT JOIN products p ON soh.product_id = p.id
GROUP BY lc.id, lc.code, lc.full_code, lc.area, lc.zone, lc.zone_name, lc.aisle, lc.bay, lc.shelf;

-- 10. LOW STOCK ALERT VIEW
CREATE OR REPLACE VIEW v_low_stock_alerts AS
SELECT
    p.id as product_id,
    p.sku,
    p.name_en,
    p.name_km,
    soh.location_id,
    lc.code as location_code,
    lc.area,
    soh.qty as current_qty,
    pa.min_qty as min_threshold,
    pa.max_qty as max_capacity,
    (pa.max_qty - soh.qty) as refill_needed,
    CASE
        WHEN soh.qty = 0 THEN 'OUT_OF_STOCK'
        WHEN soh.qty < (pa.min_qty * 0.5) THEN 'CRITICAL'
        WHEN soh.qty < pa.min_qty THEN 'LOW'
        ELSE 'OK'
    END as alert_level,
    soh.updated_at as last_updated
FROM products p
JOIN stock_on_hand soh ON p.id = soh.product_id
JOIN v_inventory_locations lc ON soh.location_id = lc.id
LEFT JOIN planogram_assignment pa ON p.id = pa.product_id AND lc.id = pa.location_id
WHERE soh.qty < COALESCE(pa.min_qty, p.reorder_point, 5)
   OR soh.qty = 0;

-- 11. PRODUCT MOVEMENT HISTORY VIEW
CREATE OR REPLACE VIEW v_product_movement_history AS
SELECT
    sm.id,
    sm.product_id,
    p.sku,
    p.name_en,
    sm.type,
    sm.document_type,
    sm.document_number,
    sm.from_location_id,
    fl.code as from_location_code,
    sm.to_location_id,
    tl.code as to_location_code,
    sm.qty,
    sm.batch_no,
    sm.expiry_date,
    sm.unit_cost,
    sm.total_cost,
    sm.ref_doc,
    sm.reason,
    sm.user_id,
    sm.created_at
FROM stock_movement sm
JOIN products p ON sm.product_id = p.id
LEFT JOIN v_inventory_locations fl ON sm.from_location_id = fl.id
LEFT JOIN v_inventory_locations tl ON sm.to_location_id = tl.id
ORDER BY sm.created_at DESC;

-- 12. AUDIT TRAIL ENHANCEMENTS
-- Add audit columns to all transaction tables
ALTER TABLE purchase_orders ADD COLUMN IF NOT EXISTS audit_json TEXT;
ALTER TABLE receiving_documents ADD COLUMN IF NOT EXISTS audit_json TEXT;
ALTER TABLE issue_requests ADD COLUMN IF NOT EXISTS audit_json TEXT;
ALTER TABLE transfer_orders ADD COLUMN IF NOT EXISTS audit_json TEXT;

-- Create comprehensive audit log
CREATE TABLE IF NOT EXISTS inventory_audit_log (
    id VARCHAR(64) PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL, -- PRODUCT, LOCATION, RECEIVING, ISSUE, TRANSFER, STOCK
    entity_id VARCHAR(64) NOT NULL,
    action VARCHAR(50) NOT NULL, -- CREATE, UPDATE, DELETE, APPROVE, CANCEL, POST
    old_value_json TEXT,
    new_value_json TEXT,
    changed_fields_json TEXT,
    user_id VARCHAR(64),
    username VARCHAR(100),
    user_role VARCHAR(50),
    ip_address VARCHAR(50),
    user_agent TEXT,
    session_id VARCHAR(100),
    reason TEXT,
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_entity ON inventory_audit_log (entity_type, entity_id);
CREATE INDEX idx_audit_user ON inventory_audit_log (username);
CREATE INDEX idx_audit_action ON inventory_audit_log (action);
CREATE INDEX idx_audit_created ON inventory_audit_log (created_at DESC);

-- 13. SEQUENCE GENERATORS FOR DOCUMENT NUMBERS
CREATE SEQUENCE IF NOT EXISTS seq_po_number START 1000;
CREATE SEQUENCE IF NOT EXISTS seq_grn_number START 1000;
CREATE SEQUENCE IF NOT EXISTS seq_issue_number START 1000;
CREATE SEQUENCE IF NOT EXISTS seq_transfer_number START 1000;

-- 14. STOCK SNAPSHOT TABLE (for reporting and historical analysis)
CREATE TABLE IF NOT EXISTS stock_snapshots (
    id VARCHAR(64) PRIMARY KEY,
    snapshot_date DATE NOT NULL,
    location_id VARCHAR(64) NOT NULL REFERENCES location_code_registry(id),
    product_id VARCHAR(64) NOT NULL REFERENCES products(id),
    batch_no VARCHAR(100),
    qty INTEGER NOT NULL,
    unit_cost DECIMAL(15,4),
    total_value DECIMAL(15,2),
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uq_snapshot ON stock_snapshots (snapshot_date, location_id, product_id, COALESCE(batch_no, 'DEFAULT'));

CREATE INDEX idx_snapshot_date ON stock_snapshots (snapshot_date);
CREATE INDEX idx_snapshot_location ON stock_snapshots (location_id);
CREATE INDEX idx_snapshot_product ON stock_snapshots (product_id);

-- 15. TRIGGERS FOR AUTOMATIC AUDIT LOGGING
CREATE OR REPLACE FUNCTION log_inventory_change()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO inventory_audit_log (
        id,
        entity_type,
        entity_id,
        action,
        old_value_json,
        new_value_json,
        username,
        created_at
    ) VALUES (
        'audit-' || gen_random_uuid()::text,
        TG_TABLE_NAME,
        CASE
            WHEN TG_OP = 'DELETE' THEN OLD.id
            ELSE NEW.id
        END,
        TG_OP,
        CASE WHEN TG_OP != 'INSERT' THEN row_to_json(OLD)::text ELSE NULL END,
        CASE WHEN TG_OP != 'DELETE' THEN row_to_json(NEW)::text ELSE NULL END,
        current_user,
        CURRENT_TIMESTAMP
    );

    RETURN CASE WHEN TG_OP = 'DELETE' THEN OLD ELSE NEW END;
END;
$$ LANGUAGE plpgsql;

-- Apply audit triggers to key tables
DROP TRIGGER IF EXISTS trg_audit_receiving ON receiving_documents;
CREATE TRIGGER trg_audit_receiving
AFTER INSERT OR UPDATE OR DELETE ON receiving_documents
FOR EACH ROW EXECUTE FUNCTION log_inventory_change();

DROP TRIGGER IF EXISTS trg_audit_issues ON issue_requests;
CREATE TRIGGER trg_audit_issues
AFTER INSERT OR UPDATE OR DELETE ON issue_requests
FOR EACH ROW EXECUTE FUNCTION log_inventory_change();

DROP TRIGGER IF EXISTS trg_audit_transfers ON transfer_orders;
CREATE TRIGGER trg_audit_transfers
AFTER INSERT OR UPDATE OR DELETE ON transfer_orders
FOR EACH ROW EXECUTE FUNCTION log_inventory_change();

-- 16. INITIAL DATA SEED
-- Insert default receiving staging location if not exists
INSERT INTO stock_room_location_codes (
    id, code, full_code, canonical_code, store, store_name,
    zone, zone_name, area, location_type, status
) VALUES (
    'loc-receiving-stage',
    'RECEIVING',
    'RECEIVING-STAGE',
    'BG01-SR-RCV',
    'BG01',
    'B''Groceries Central',
    'SR',
    'Stock Room',
    'STOCK_ROOM',
    'STAGING',
    'ACTIVE'
) ON CONFLICT (id) DO NOTHING;

-- Insert default damage location
INSERT INTO stock_room_location_codes (
    id, code, full_code, canonical_code, store, store_name,
    zone, zone_name, area, location_type, status
) VALUES (
    'loc-damage',
    'DAMAGE',
    'DAMAGE-HOLD',
    'BG01-SR-DMG',
    'BG01',
    'B''Groceries Central',
    'SR',
    'Stock Room',
    'STOCK_ROOM',
    'HOLDING',
    'ACTIVE'
) ON CONFLICT (id) DO NOTHING;

-- Comment documentation
COMMENT ON TABLE purchase_orders IS 'Purchase orders for receiving inventory';
COMMENT ON TABLE receiving_documents IS 'Goods received notes (GRN) for incoming stock';
COMMENT ON TABLE issue_requests IS 'Material requisitions and stock issues';
COMMENT ON TABLE transfer_orders IS 'Stock transfers between locations';
COMMENT ON TABLE stock_snapshots IS 'Daily inventory snapshots for historical reporting';
COMMENT ON TABLE inventory_audit_log IS 'Complete audit trail for all inventory transactions';
