-- =============================================================
-- CST-323 Cloud Test Application - DDL script (MySQL 8)
-- Vendor and Purchase Order tracker
--
-- Cloud version: no CREATE DATABASE or USE lines, because the managed
-- database (Azure or Heroku JawsDB) is already created for you. Select
-- that database in Workbench, then run this script before
-- starting the app. It is safe to re-run: it drops and
-- recreates both tables.
-- =============================================================


DROP TABLE IF EXISTS purchase_orders;
DROP TABLE IF EXISTS vendors;

-- -------------------------------------------------------------
-- VENDORS: suppliers the company buys from
-- -------------------------------------------------------------
CREATE TABLE vendors (
    vendor_id     BIGINT        NOT NULL AUTO_INCREMENT,
    vendor_name   VARCHAR(100)  NOT NULL,
    contact_name  VARCHAR(100)  NULL,
    email         VARCHAR(120)  NOT NULL,
    phone         VARCHAR(20)   NULL,
    city          VARCHAR(60)   NULL,
    state         VARCHAR(2)    NULL,
    created_at    DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_vendors PRIMARY KEY (vendor_id)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- PURCHASE_ORDERS: orders placed with a vendor
-- One vendor can have many purchase orders (1:M)
-- -------------------------------------------------------------
CREATE TABLE purchase_orders (
    po_id         BIGINT          NOT NULL AUTO_INCREMENT,
    po_number     VARCHAR(20)     NOT NULL,
    vendor_id     BIGINT          NOT NULL,
    order_date    DATE            NOT NULL,
    description   VARCHAR(255)    NOT NULL,
    amount        DECIMAL(12, 2)  NOT NULL,
    status        VARCHAR(20)     NOT NULL DEFAULT 'OPEN',
    CONSTRAINT pk_purchase_orders PRIMARY KEY (po_id),
    CONSTRAINT uq_po_number UNIQUE (po_number),
    CONSTRAINT fk_po_vendor FOREIGN KEY (vendor_id)
        REFERENCES vendors (vendor_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_po_status CHECK (status IN ('OPEN', 'RECEIVED', 'CLOSED', 'CANCELLED')),
    CONSTRAINT ck_po_amount CHECK (amount >= 0)
) ENGINE = InnoDB;

CREATE INDEX idx_po_vendor ON purchase_orders (vendor_id);
CREATE INDEX idx_po_status ON purchase_orders (status);
