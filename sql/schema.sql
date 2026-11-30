-- Music & Movie Physical Media Store Manager (CCINFOM S40D Group 1)

DROP DATABASE IF EXISTS media_store;
CREATE DATABASE media_store CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE media_store;

CREATE TABLE product (
  product_code    VARCHAR(20)   NOT NULL,
  title           VARCHAR(150)  NOT NULL,
  artist_director VARCHAR(120)  NOT NULL,
  `format`        ENUM('Vinyl','CD','DVD','Blu-ray') NOT NULL,
  media_category  ENUM('Music','Movie') NOT NULL,
  genre           VARCHAR(50)   NOT NULL,
  total_run_time  INT           NOT NULL COMMENT 'minutes',
  stock           INT           NOT NULL DEFAULT 0,
  price           DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (product_code),
  UNIQUE KEY uq_product_title_artist_format (title, artist_director, `format`),
  CONSTRAINT chk_product_runtime CHECK (total_run_time > 0),
  CONSTRAINT chk_product_stock   CHECK (stock >= 0),
  CONSTRAINT chk_product_price   CHECK (price >= 0),
  CONSTRAINT chk_product_format_category CHECK (
    (`format` IN ('Vinyl','CD')      AND media_category = 'Music') OR
    (`format` IN ('DVD','Blu-ray')   AND media_category = 'Movie'))
) ENGINE=InnoDB;

CREATE TABLE customer (
  customer_number   INT          NOT NULL AUTO_INCREMENT,
  last_name         VARCHAR(60)  NOT NULL,
  first_name        VARCHAR(60)  NOT NULL,
  email             VARCHAR(120) NOT NULL,
  registration_date DATE         NOT NULL,
  PRIMARY KEY (customer_number),
  UNIQUE KEY uq_customer_email (email),
  KEY idx_customer_registration (registration_date)
) ENGINE=InnoDB AUTO_INCREMENT=10001;

CREATE TABLE staff (
  staff_id        INT         NOT NULL AUTO_INCREMENT,
  last_name       VARCHAR(60) NOT NULL,
  first_name      VARCHAR(60) NOT NULL,
  `role`          ENUM('Manager','Cashier','Stock Clerk') NOT NULL,
  date_hired      DATE        NOT NULL,
  activity_status ENUM('Active','Inactive') NOT NULL DEFAULT 'Active',
  PRIMARY KEY (staff_id)
) ENGINE=InnoDB AUTO_INCREMENT=1001;

CREATE TABLE sales_transaction (
  transaction_id  INT           NOT NULL AUTO_INCREMENT,
  customer_number INT           NOT NULL,
  staff_id        INT           NOT NULL,
  product_code    VARCHAR(20)   NOT NULL,
  quantity        INT           NOT NULL,
  purchase_date   DATE          NOT NULL,
  discount        DECIMAL(5,2)  NOT NULL DEFAULT 0,
  unit_price      DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (transaction_id),
  KEY idx_sale_date (purchase_date),
  KEY idx_sale_customer (customer_number),
  KEY idx_sale_staff (staff_id),
  KEY idx_sale_product (product_code),
  CONSTRAINT fk_sale_customer FOREIGN KEY (customer_number) REFERENCES customer (customer_number),
  CONSTRAINT fk_sale_staff    FOREIGN KEY (staff_id)        REFERENCES staff (staff_id),
  CONSTRAINT fk_sale_product  FOREIGN KEY (product_code)    REFERENCES product (product_code),
  CONSTRAINT chk_sale_quantity CHECK (quantity > 0),
  CONSTRAINT chk_sale_discount CHECK (discount >= 0 AND discount <= 100),
  CONSTRAINT chk_sale_price    CHECK (unit_price >= 0)
) ENGINE=InnoDB AUTO_INCREMENT=50001;

INSERT INTO staff (last_name, first_name, `role`, date_hired, activity_status) VALUES
  ('Reyes',  'Maria',  'Manager',     '2023-01-16', 'Active'),    -- 1001 (log in with this)
  ('Santos', 'Paolo',  'Cashier',     '2024-03-04', 'Active'),    -- 1002
  ('Lim',    'Andrea', 'Cashier',     '2024-08-19', 'Active'),    -- 1003
  ('Cruz',   'Miguel', 'Stock Clerk', '2022-11-07', 'Active'),    -- 1004
  ('Tan',    'Joaquin','Cashier',     '2022-05-23', 'Inactive');  -- 1005

INSERT INTO customer (last_name, first_name, email, registration_date) VALUES
  ('Garcia',    'Isabel',  'isabel.garcia@example.com',  '2026-08-12'),
  ('Villanueva','Rafael',  'rafael.v@example.com',       '2026-09-03'),
  ('Dizon',     'Camille', 'camille.dizon@example.com',  '2026-09-27'),
  ('Aquino',    'Lorenzo', 'lorenzo.aquino@example.com', '2026-10-05'),
  ('Mendoza',   'Bea',     'bea.mendoza@example.com',    '2026-10-21'),
  ('Ramos',     'Daniel',  'daniel.ramos@example.com',   '2026-11-02');

INSERT INTO product (product_code, title, artist_director, `format`, media_category, genre, total_run_time, stock, price) VALUES
  ('VNL-001', 'Rumours',                  'Fleetwood Mac',       'Vinyl',   'Music', 'Rock',        40, 12, 1850.00),
  ('VNL-002', 'Kind of Blue',             'Miles Davis',         'Vinyl',   'Music', 'Jazz',        46,  6, 2100.00),
  ('VNL-003', 'Random Access Memories',   'Daft Punk',           'Vinyl',   'Music', 'Electronic',  74,  0, 2400.00),
  ('CD-001',  'Abbey Road',               'The Beatles',         'CD',      'Music', 'Rock',        47, 20,  650.00),
  ('CD-002',  'Thriller',                 'Michael Jackson',     'CD',      'Music', 'Pop',         42, 15,  600.00),
  ('CD-003',  'Parachute',                'Parokya ni Edgar',    'CD',      'Music', 'OPM',         45,  9,  450.00),
  ('CD-004',  'Jagged Little Pill',       'Alanis Morissette',   'CD',      'Music', 'Rock',        57,  0,  550.00),
  ('DVD-001', 'The Godfather',            'Francis Ford Coppola','DVD',     'Movie', 'Crime',      175, 10,  499.00),
  ('DVD-002', 'Spirited Away',            'Hayao Miyazaki',      'DVD',     'Movie', 'Animation',  125,  8,  550.00),
  ('DVD-003', 'Heneral Luna',             'Jerrold Tarog',       'DVD',     'Movie', 'Historical', 118, 14,  399.00),
  ('BLU-001', 'Inception',                'Christopher Nolan',   'Blu-ray', 'Movie', 'Sci-Fi',     148,  7,  899.00),
  ('BLU-002', 'Parasite',                 'Bong Joon-ho',        'Blu-ray', 'Movie', 'Thriller',   132,  5,  950.00),
  ('BLU-003', 'Spider-Man: Into the Spider-Verse','Persichetti/Ramsey/Rothman','Blu-ray','Movie','Animation',117,0,850.00);

INSERT INTO sales_transaction (customer_number, staff_id, product_code, quantity, purchase_date, discount, unit_price) VALUES
  (10001, 1002, 'VNL-001', 1, '2026-10-03',  0.00, 1850.00),
  (10002, 1002, 'CD-001',  2, '2026-10-03',  0.00,  650.00),
  (10003, 1003, 'DVD-001', 1, '2026-10-10',  5.00,  499.00),
  (10003, 1003, 'BLU-001', 1, '2026-10-10',  5.00,  899.00),
  (10004, 1002, 'VNL-003', 1, '2026-10-17', 10.00, 2400.00),
  (10001, 1003, 'CD-004',  3, '2026-10-24',  0.00,  550.00),
  (10005, 1001, 'BLU-002', 1, '2026-10-29',  0.00,  950.00),
  (10002, 1002, 'CD-002',  1, '2026-11-04',  0.00,  600.00),
  (10004, 1003, 'DVD-002', 2, '2026-11-07', 10.00,  550.00),
  (10006, 1002, 'BLU-003', 1, '2026-11-12',  0.00,  850.00),
  (10005, 1001, 'VNL-002', 1, '2026-11-14',  0.00, 2100.00),
  (10003, 1003, 'DVD-003', 2, '2026-11-18',  0.00,  399.00);
