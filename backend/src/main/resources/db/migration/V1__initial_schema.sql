CREATE TABLE businesses (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(160) NOT NULL,
  legal_name VARCHAR(200),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE branches (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  business_id BIGINT NOT NULL,
  code VARCHAR(30) NOT NULL,
  name VARCHAR(160) NOT NULL,
  address_line VARCHAR(255),
  city VARCHAR(100),
  state VARCHAR(100),
  postal_code VARCHAR(20),
  country_code CHAR(2) NOT NULL DEFAULT 'IN',
  timezone VARCHAR(60) NOT NULL DEFAULT 'Asia/Kolkata',
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_branch_business FOREIGN KEY (business_id) REFERENCES businesses(id),
  CONSTRAINT uq_branch_business_code UNIQUE (business_id, code),
  CONSTRAINT uq_branch_id_business UNIQUE (id, business_id)
) ENGINE=InnoDB;

CREATE TABLE roles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(40) NOT NULL UNIQUE,
  name VARCHAR(80) NOT NULL
) ENGINE=InnoDB;

INSERT INTO roles(code,name) VALUES
 ('ROLE_ADMIN','Administrator'),('ROLE_WAITER','Waiter'),('ROLE_COOK','Cook');

CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  business_id BIGINT NOT NULL,
  username VARCHAR(80) NOT NULL,
  email VARCHAR(190) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  display_name VARCHAR(160) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  failed_login_attempts INT NOT NULL DEFAULT 0,
  locked_until TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_user_business FOREIGN KEY (business_id) REFERENCES businesses(id),
  CONSTRAINT uq_user_business_username UNIQUE (business_id, username),
  CONSTRAINT uq_user_business_email UNIQUE (business_id, email),
  CONSTRAINT uq_user_id_business UNIQUE (id, business_id),
  INDEX idx_users_username (username),
  INDEX idx_users_email (email)
) ENGINE=InnoDB;

CREATE TABLE user_branch_roles (
  user_id BIGINT NOT NULL,
  business_id BIGINT NOT NULL,
  branch_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY(user_id, branch_id, role_id),
  CONSTRAINT fk_ubr_user FOREIGN KEY(user_id,business_id) REFERENCES users(id,business_id),
  CONSTRAINT fk_ubr_branch FOREIGN KEY(branch_id,business_id) REFERENCES branches(id,business_id),
  CONSTRAINT fk_ubr_role FOREIGN KEY(role_id) REFERENCES roles(id)
) ENGINE=InnoDB;

CREATE TABLE menu_categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  name VARCHAR(100) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_category_branch FOREIGN KEY(branch_id) REFERENCES branches(id),
  CONSTRAINT uq_category_branch_name UNIQUE(branch_id,name),
  CONSTRAINT uq_category_id_branch UNIQUE(id,branch_id)
) ENGINE=InnoDB;

CREATE TABLE menu_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  category_id BIGINT NOT NULL,
  sku VARCHAR(50),
  name VARCHAR(160) NOT NULL,
  description TEXT,
  image_url VARCHAR(500),
  price DECIMAL(12,2) NOT NULL,
  tax_rate DECIMAL(7,4) NOT NULL DEFAULT 0,
  available BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_item_category_branch FOREIGN KEY(category_id,branch_id) REFERENCES menu_categories(id,branch_id),
  CONSTRAINT fk_item_branch FOREIGN KEY(branch_id) REFERENCES branches(id),
  CONSTRAINT uq_item_id_branch UNIQUE(id,branch_id),
  CONSTRAINT uq_item_branch_sku UNIQUE(branch_id,sku),
  INDEX idx_menu_items_branch_available(branch_id,available)
) ENGINE=InnoDB;

CREATE TABLE dining_tables (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  table_code VARCHAR(30) NOT NULL,
  capacity INT NOT NULL,
  status ENUM('AVAILABLE','OCCUPIED','RESERVED','OUT_OF_SERVICE') NOT NULL DEFAULT 'AVAILABLE',
  CONSTRAINT fk_table_branch FOREIGN KEY(branch_id) REFERENCES branches(id),
  CONSTRAINT uq_table_branch_code UNIQUE(branch_id,table_code),
  CONSTRAINT uq_table_id_branch UNIQUE(id,branch_id)
) ENGINE=InnoDB;

CREATE TABLE customers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  name VARCHAR(160) NOT NULL,
  phone VARCHAR(30),
  email VARCHAR(190),
  notes TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_customer_branch FOREIGN KEY(branch_id) REFERENCES branches(id),
  CONSTRAINT uq_customer_id_branch UNIQUE(id,branch_id),
  INDEX idx_customer_phone(branch_id,phone)
) ENGINE=InnoDB;

CREATE TABLE orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  order_number VARCHAR(40) NOT NULL,
  customer_id BIGINT NULL,
  dining_table_id BIGINT NULL,
  created_by BIGINT NOT NULL,
  order_type ENUM('DINE_IN','TAKEAWAY','DELIVERY') NOT NULL DEFAULT 'DINE_IN',
  status ENUM('ORDER_RECEIVED','IN_KITCHEN','COOKING','READY','DELIVERED','BILLABLE','PAID','CLOSED','CANCELLED') NOT NULL DEFAULT 'ORDER_RECEIVED',
  notes TEXT,
  subtotal DECIMAL(12,2) NOT NULL DEFAULT 0,
  discount_total DECIMAL(12,2) NOT NULL DEFAULT 0,
  tax_total DECIMAL(12,2) NOT NULL DEFAULT 0,
  service_charge DECIMAL(12,2) NOT NULL DEFAULT 0,
  grand_total DECIMAL(12,2) NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_order_branch FOREIGN KEY(branch_id) REFERENCES branches(id),
  CONSTRAINT fk_order_customer_branch FOREIGN KEY(customer_id,branch_id) REFERENCES customers(id,branch_id),
  CONSTRAINT fk_order_table_branch FOREIGN KEY(dining_table_id,branch_id) REFERENCES dining_tables(id,branch_id),
  CONSTRAINT fk_order_creator FOREIGN KEY(created_by) REFERENCES users(id),
  CONSTRAINT uq_order_branch_number UNIQUE(branch_id,order_number),
  CONSTRAINT uq_order_id_branch UNIQUE(id,branch_id),
  INDEX idx_orders_status(branch_id,status),
  INDEX idx_orders_customer(customer_id),
  INDEX idx_orders_date(branch_id,created_at)
) ENGINE=InnoDB;

CREATE TABLE order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  branch_id BIGINT NOT NULL,
  menu_item_id BIGINT NOT NULL,
  item_name_snapshot VARCHAR(160) NOT NULL,
  unit_price DECIMAL(12,2) NOT NULL,
  quantity DECIMAL(10,3) NOT NULL,
  tax_rate_snapshot DECIMAL(7,4) NOT NULL DEFAULT 0,
  discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  line_total DECIMAL(12,2) NOT NULL,
  customization_notes TEXT,
  CONSTRAINT fk_order_item_order_branch FOREIGN KEY(order_id,branch_id) REFERENCES orders(id,branch_id),
  CONSTRAINT fk_order_item_menu_branch FOREIGN KEY(menu_item_id,branch_id) REFERENCES menu_items(id,branch_id),
  INDEX idx_order_items_order(order_id)
) ENGINE=InnoDB;

CREATE TABLE order_status_history (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  old_status VARCHAR(30),
  new_status VARCHAR(30) NOT NULL,
  changed_by BIGINT NOT NULL,
  changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  note VARCHAR(500),
  CONSTRAINT fk_status_order FOREIGN KEY(order_id) REFERENCES orders(id),
  CONSTRAINT fk_status_user FOREIGN KEY(changed_by) REFERENCES users(id),
  INDEX idx_status_history_order(order_id,changed_at)
) ENGINE=InnoDB;

CREATE TABLE payments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  order_id BIGINT NOT NULL,
  payment_method ENUM('CASH','CARD','UPI','WALLET','OTHER') NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  reference_number VARCHAR(120),
  status ENUM('PENDING','SUCCESS','FAILED','REFUNDED') NOT NULL DEFAULT 'PENDING',
  payment_date TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_payment_branch FOREIGN KEY(branch_id) REFERENCES branches(id),
  CONSTRAINT fk_payment_order_branch FOREIGN KEY(order_id,branch_id) REFERENCES orders(id,branch_id),
  INDEX idx_payment_date(branch_id,payment_date)
) ENGINE=InnoDB;

CREATE TABLE invoices (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  order_id BIGINT NOT NULL,
  invoice_number VARCHAR(60) NOT NULL,
  invoice_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  customer_name_snapshot VARCHAR(160),
  subtotal DECIMAL(12,2) NOT NULL,
  discount_total DECIMAL(12,2) NOT NULL,
  cgst_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  sgst_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  igst_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  service_charge DECIMAL(12,2) NOT NULL DEFAULT 0,
  grand_total DECIMAL(12,2) NOT NULL,
  CONSTRAINT fk_invoice_branch FOREIGN KEY(branch_id) REFERENCES branches(id),
  CONSTRAINT fk_invoice_order_branch FOREIGN KEY(order_id,branch_id) REFERENCES orders(id,branch_id),
  CONSTRAINT uq_invoice_branch_number UNIQUE(branch_id,invoice_number),
  CONSTRAINT uq_invoice_order UNIQUE(order_id),
  INDEX idx_invoice_date(branch_id,invoice_date)
) ENGINE=InnoDB;

CREATE TABLE ingredients (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  name VARCHAR(160) NOT NULL,
  unit VARCHAR(30) NOT NULL,
  quantity_on_hand DECIMAL(12,3) NOT NULL DEFAULT 0,
  reorder_level DECIMAL(12,3) NOT NULL DEFAULT 0,
  CONSTRAINT fk_ingredient_branch FOREIGN KEY(branch_id) REFERENCES branches(id),
  CONSTRAINT uq_ingredient_id_branch UNIQUE(id,branch_id),
  CONSTRAINT uq_ingredient_branch_name UNIQUE(branch_id,name)
) ENGINE=InnoDB;

CREATE TABLE stock_movements (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  ingredient_id BIGINT NOT NULL,
  movement_type ENUM('PURCHASE','CONSUMPTION','ADJUSTMENT','TRANSFER_IN','TRANSFER_OUT') NOT NULL,
  quantity DECIMAL(12,3) NOT NULL,
  reference_type VARCHAR(40),
  reference_id BIGINT,
  created_by BIGINT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_stock_branch FOREIGN KEY(branch_id) REFERENCES branches(id),
  CONSTRAINT fk_stock_ingredient_branch FOREIGN KEY(ingredient_id,branch_id) REFERENCES ingredients(id,branch_id),
  CONSTRAINT fk_stock_user FOREIGN KEY(created_by) REFERENCES users(id),
  INDEX idx_stock_ingredient_date(ingredient_id,created_at)
) ENGINE=InnoDB;

CREATE TABLE discounts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  name VARCHAR(120) NOT NULL,
  discount_type ENUM('PERCENT','FIXED') NOT NULL,
  discount_value DECIMAL(12,2) NOT NULL,
  starts_at TIMESTAMP NULL,
  ends_at TIMESTAMP NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_discount_branch FOREIGN KEY(branch_id) REFERENCES branches(id)
) ENGINE=InnoDB;

CREATE TABLE coupons (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  code VARCHAR(50) NOT NULL,
  discount_id BIGINT NOT NULL,
  usage_limit INT,
  used_count INT NOT NULL DEFAULT 0,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_coupon_branch FOREIGN KEY(branch_id) REFERENCES branches(id),
  CONSTRAINT fk_coupon_discount FOREIGN KEY(discount_id) REFERENCES discounts(id),
  CONSTRAINT uq_coupon_branch_code UNIQUE(branch_id,code)
) ENGINE=InnoDB;

CREATE TABLE notifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  recipient_user_id BIGINT,
  event_type VARCHAR(80) NOT NULL,
  payload JSON,
  read_at TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notification_branch FOREIGN KEY(branch_id) REFERENCES branches(id),
  CONSTRAINT fk_notification_user FOREIGN KEY(recipient_user_id) REFERENCES users(id),
  INDEX idx_notifications_inbox(branch_id,recipient_user_id,read_at,created_at)
) ENGINE=InnoDB;

CREATE TABLE audit_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  business_id BIGINT NOT NULL,
  branch_id BIGINT NULL,
  actor_user_id BIGINT NULL,
  action VARCHAR(100) NOT NULL,
  entity_type VARCHAR(80) NOT NULL,
  entity_id BIGINT,
  before_json JSON,
  after_json JSON,
  ip_address VARCHAR(45),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_audit_business FOREIGN KEY(business_id) REFERENCES businesses(id),
  CONSTRAINT fk_audit_branch FOREIGN KEY(branch_id) REFERENCES branches(id),
  CONSTRAINT fk_audit_actor FOREIGN KEY(actor_user_id) REFERENCES users(id),
  INDEX idx_audit_branch_date(branch_id,created_at)
) ENGINE=InnoDB;
