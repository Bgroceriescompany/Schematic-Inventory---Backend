-- ============================================================================
-- V1__init_baseline.sql
-- Baseline initial database schema for B'Groceries Store Mapping System
-- ============================================================================

CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(64) PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    role VARCHAR(50) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    must_change_password BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE
);

CREATE TABLE IF NOT EXISTS categories (
    id VARCHAR(64) PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    name_kh VARCHAR(255),
    category_type VARCHAR(50) DEFAULT 'PRODUCT',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE
);

CREATE TABLE IF NOT EXISTS brands (
    id VARCHAR(64) PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    name_kh VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE
);

CREATE TABLE IF NOT EXISTS product_groups (
    id VARCHAR(64) PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    name_kh VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE
);

CREATE TABLE IF NOT EXISTS units_of_measure (
    id VARCHAR(64) PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    name_kh VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITHOUT TIME ZONE,
    updated_at TIMESTAMP WITHOUT TIME ZONE
);

CREATE TABLE IF NOT EXISTS floors (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    width DOUBLE PRECISION NOT NULL,
    height DOUBLE PRECISION NOT NULL,
    scale DOUBLE PRECISION NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS zones (
    id VARCHAR(64) PRIMARY KEY,
    floor_id VARCHAR(64),
    code VARCHAR(50),
    name VARCHAR(255),
    name_km VARCHAR(255),
    color VARCHAR(50),
    x DOUBLE PRECISION NOT NULL DEFAULT 0,
    y DOUBLE PRECISION NOT NULL DEFAULT 0,
    width DOUBLE PRECISION NOT NULL DEFAULT 0,
    height DOUBLE PRECISION NOT NULL DEFAULT 0,
    area VARCHAR(50) DEFAULT 'STORE',
    number INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS blocks (
    id VARCHAR(64) PRIMARY KEY,
    zone_id VARCHAR(64),
    code VARCHAR(50),
    name VARCHAR(255),
    type VARCHAR(50),
    x DOUBLE PRECISION NOT NULL DEFAULT 0,
    y DOUBLE PRECISION NOT NULL DEFAULT 0,
    width DOUBLE PRECISION NOT NULL DEFAULT 0,
    height DOUBLE PRECISION NOT NULL DEFAULT 0,
    rotation DOUBLE PRECISION NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS tables (
    id VARCHAR(64) PRIMARY KEY,
    block_id VARCHAR(64),
    code VARCHAR(50),
    name VARCHAR(255),
    rows INTEGER NOT NULL DEFAULT 1,
    cols INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS slot_mappings (
    id VARCHAR(64) PRIMARY KEY,
    table_id VARCHAR(64),
    row INTEGER NOT NULL DEFAULT 0,
    col INTEGER NOT NULL DEFAULT 0,
    product_id VARCHAR(64),
    location_code VARCHAR(100),
    max_capacity INTEGER DEFAULT 0,
    current_stock INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS location_codes (
    id VARCHAR(64) PRIMARY KEY,
    code VARCHAR(100) NOT NULL,
    full_code VARCHAR(100),
    store VARCHAR(50),
    store_name VARCHAR(255),
    zone VARCHAR(50),
    zone_name VARCHAR(255),
    zone_name_km VARCHAR(255),
    aisle VARCHAR(50),
    round VARCHAR(50),
    side VARCHAR(20),
    bay VARCHAR(50),
    block VARCHAR(50),
    shelf VARCHAR(50),
    cell VARCHAR(50),
    position VARCHAR(50),
    category_desc VARCHAR(255),
    category_en VARCHAR(255),
    category_km VARCHAR(255),
    barcode VARCHAR(100),
    remark VARCHAR(255),
    area VARCHAR(50) DEFAULT 'STORE',
    location_type VARCHAR(50) DEFAULT 'MAIN_STORE',
    status VARCHAR(50) DEFAULT 'ACTIVE',
    block_id VARCHAR(64),
    product_id VARCHAR(64),
    linked_store_location TEXT,
    linked_stock_room TEXT,
    main_store_location_code TEXT,
    stock_room_location_code TEXT
);

CREATE TABLE IF NOT EXISTS products (
    id VARCHAR(64) PRIMARY KEY,
    sku VARCHAR(100) NOT NULL UNIQUE,
    name_en VARCHAR(255) NOT NULL,
    name_km VARCHAR(255) NOT NULL,
    category VARCHAR(100),
    category_desc VARCHAR(255),
    barcode VARCHAR(100),
    price DOUBLE PRECISION,
    unit VARCHAR(50),
    stock_qty INTEGER DEFAULT 0,
    image TEXT,
    status VARCHAR(50) DEFAULT 'ACTIVE',
    main_store_location_code VARCHAR(100),
    stock_room_location_code VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS refill_logs (
    id VARCHAR(64) PRIMARY KEY,
    location_code VARCHAR(100) NOT NULL,
    main_store_location_code VARCHAR(100),
    stock_room_location_code VARCHAR(100),
    area VARCHAR(50) DEFAULT 'STORE',
    product_id VARCHAR(64),
    product_sku VARCHAR(100),
    product_name VARCHAR(255),
    barcode VARCHAR(100),
    quantity INTEGER DEFAULT 0,
    previous_stock INTEGER DEFAULT 0,
    new_stock INTEGER DEFAULT 0,
    batch_lot VARCHAR(100),
    po_number VARCHAR(100),
    supplier_name VARCHAR(255),
    expiry_date VARCHAR(50),
    operator VARCHAR(100),
    notes TEXT,
    photo_proof_url TEXT,
    verification_status VARCHAR(50) DEFAULT 'VERIFIED',
    action_type VARCHAR(50) DEFAULT 'REFILL',
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS audit_posts (
    id VARCHAR(64) PRIMARY KEY,
    title VARCHAR(255),
    content TEXT,
    location_code VARCHAR(100),
    author_id VARCHAR(64),
    author_username VARCHAR(100),
    author_full_name VARCHAR(255),
    author_role VARCHAR(50),
    author_avatar_bg VARCHAR(30),
    tags_json TEXT,
    photos_json TEXT,
    likes_json TEXT,
    comments_json TEXT,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
