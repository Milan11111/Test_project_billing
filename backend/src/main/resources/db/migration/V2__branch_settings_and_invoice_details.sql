CREATE TABLE branch_settings (
  branch_id BIGINT PRIMARY KEY,
  gst_mode ENUM('INTRA_STATE','INTER_STATE') NOT NULL DEFAULT 'INTRA_STATE',
  gstin VARCHAR(20),
  default_service_charge_rate DECIMAL(7,4) NOT NULL DEFAULT 0,
  invoice_prefix VARCHAR(20) NOT NULL DEFAULT 'INV',
  invoice_sequence BIGINT NOT NULL DEFAULT 0,
  CONSTRAINT fk_settings_branch FOREIGN KEY(branch_id) REFERENCES branches(id)
) ENGINE=InnoDB;

INSERT INTO branch_settings(branch_id) SELECT id FROM branches;

CREATE TABLE permissions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(80) NOT NULL UNIQUE,
  description VARCHAR(200) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE role_permissions (
  role_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  PRIMARY KEY(role_id,permission_id),
  CONSTRAINT fk_role_permission_role FOREIGN KEY(role_id) REFERENCES roles(id),
  CONSTRAINT fk_role_permission_permission FOREIGN KEY(permission_id) REFERENCES permissions(id)
) ENGINE=InnoDB;

INSERT INTO permissions(code,description) VALUES
 ('MENU_READ','View menu'),('MENU_WRITE','Manage menu'),
 ('ORDER_CREATE','Create orders'),('ORDER_STATUS_KITCHEN','Update kitchen status'),
 ('ORDER_STATUS_SERVICE','Update service status'),('BILLING_WRITE','Create invoices and record payments'),
 ('USER_ADMIN','Manage branch staff'),('REPORT_READ','View reports'),('INVENTORY_WRITE','Manage ingredient stock');

INSERT INTO role_permissions(role_id,permission_id)
SELECT r.id,p.id FROM roles r CROSS JOIN permissions p
WHERE r.code='ROLE_ADMIN';
INSERT INTO role_permissions(role_id,permission_id)
SELECT r.id,p.id FROM roles r JOIN permissions p ON p.code IN ('MENU_READ','ORDER_CREATE','ORDER_STATUS_SERVICE','BILLING_WRITE')
WHERE r.code='ROLE_WAITER';
INSERT INTO role_permissions(role_id,permission_id)
SELECT r.id,p.id FROM roles r JOIN permissions p ON p.code IN ('MENU_READ','ORDER_STATUS_KITCHEN')
WHERE r.code='ROLE_COOK';

CREATE TABLE menu_images (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  menu_item_id BIGINT NOT NULL,
  image_url VARCHAR(500) NOT NULL,
  alt_text VARCHAR(200),
  sort_order INT NOT NULL DEFAULT 0,
  CONSTRAINT fk_menu_image_item_branch FOREIGN KEY(menu_item_id,branch_id) REFERENCES menu_items(id,branch_id),
  INDEX idx_menu_images_item(menu_item_id,sort_order)
) ENGINE=InnoDB;

CREATE TABLE table_reservations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  dining_table_id BIGINT NOT NULL,
  customer_id BIGINT NULL,
  customer_name VARCHAR(160),
  customer_phone VARCHAR(30),
  reserved_for DATETIME NOT NULL,
  party_size INT NOT NULL,
  status ENUM('BOOKED','SEATED','CANCELLED','NO_SHOW') NOT NULL DEFAULT 'BOOKED',
  notes VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_reservation_table_branch FOREIGN KEY(dining_table_id,branch_id) REFERENCES dining_tables(id,branch_id),
  CONSTRAINT fk_reservation_customer_branch FOREIGN KEY(customer_id,branch_id) REFERENCES customers(id,branch_id),
  INDEX idx_reservation_branch_time(branch_id,reserved_for,status)
) ENGINE=InnoDB;
