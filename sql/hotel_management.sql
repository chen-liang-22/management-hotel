SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS hotel_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hotel_management;

CREATE TABLE IF NOT EXISTS hm_room_type (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  description VARCHAR(500),
  base_price DECIMAL(10,2) NOT NULL,
  weekend_price DECIMAL(10,2),
  holiday_price DECIMAL(10,2),
  max_guests INT NOT NULL DEFAULT 2,
  bed_count INT DEFAULT 1,
  bed_type VARCHAR(100),
  area DECIMAL(8,1),
  facilities VARCHAR(1000),
  images VARCHAR(2000),
  status TINYINT NOT NULL DEFAULT 1,
  sort_order INT NOT NULL DEFAULT 0,
  deleted TINYINT NOT NULL DEFAULT 0,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_hm_room_type_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS hm_room (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  room_number VARCHAR(30) NOT NULL,
  room_type_id BIGINT NOT NULL,
  floor INT NOT NULL DEFAULT 1,
  status VARCHAR(20) NOT NULL DEFAULT 'available',
  clean_status VARCHAR(20) NOT NULL DEFAULT 'clean',
  remark VARCHAR(500),
  deleted TINYINT NOT NULL DEFAULT 0,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_hm_room_number (room_number),
  KEY idx_hm_room_type (room_type_id),
  CONSTRAINT fk_hm_room_type FOREIGN KEY (room_type_id) REFERENCES hm_room_type(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS hm_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(60) NOT NULL,
  guest_id BIGINT,
  room_id BIGINT,
  room_type_id BIGINT NOT NULL,
  check_in_date DATE NOT NULL,
  check_out_date DATE NOT NULL,
  actual_check_out_date DATE,
  nights INT NOT NULL,
  guest_count INT NOT NULL DEFAULT 1,
  room_price DECIMAL(10,2) NOT NULL,
  total_price DECIMAL(10,2) NOT NULL,
  checkout_room_fee DECIMAL(10,2),
  checkout_total DECIMAL(10,2),
  deposit DECIMAL(10,2) NOT NULL DEFAULT 0,
  paid_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
  extra_charges DECIMAL(10,2) NOT NULL DEFAULT 0,
  refunded_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
  supplemented_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'pending',
  guest_name VARCHAR(50) NOT NULL,
  guest_phone VARCHAR(30) NOT NULL,
  guest_id_card VARCHAR(30),
  remark VARCHAR(500),
  check_in_time DATETIME,
  check_out_time DATETIME,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_hm_order_no(order_no),
  KEY idx_hm_order_status(status),
  KEY idx_hm_order_dates(check_in_date,check_out_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Existing databases: run the idempotent migration in sql/migrations/20261216_checkout_settlement.sql.

CREATE TABLE IF NOT EXISTS hm_inventory_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  category VARCHAR(50),
  unit VARCHAR(20),
  quantity INT NOT NULL DEFAULT 0,
  min_stock INT NOT NULL DEFAULT 10,
  price DECIMAL(10,2) NOT NULL DEFAULT 0,
  description VARCHAR(500),
  status TINYINT NOT NULL DEFAULT 1,
  deleted TINYINT NOT NULL DEFAULT 0,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_hm_inventory_name(name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS hm_inventory_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  item_id BIGINT NOT NULL,
  type VARCHAR(20) NOT NULL,
  quantity INT NOT NULL,
  before_quantity INT NOT NULL,
  after_quantity INT NOT NULL,
  room_id BIGINT,
  order_id BIGINT,
  remark VARCHAR(500),
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_hm_inventory_record_item(item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS hm_pos_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  order_no VARCHAR(60),
  item_name VARCHAR(100) NOT NULL,
  quantity INT NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL,
  total_price DECIMAL(10,2) NOT NULL,
  payment_method VARCHAR(20) NOT NULL DEFAULT 'cash',
  remark VARCHAR(500),
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_hm_pos_order(order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS hm_cleaning_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  room_id BIGINT NOT NULL,
  room_number VARCHAR(30) NOT NULL,
  task_type VARCHAR(30) NOT NULL DEFAULT 'daily',
  status VARCHAR(20) NOT NULL DEFAULT 'pending',
  assignee_id BIGINT,
  assignee_name VARCHAR(50),
  assign_time DATETIME,
  start_time DATETIME,
  finish_time DATETIME,
  remark VARCHAR(500),
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_hm_cleaning_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS hm_payment_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  payment_type VARCHAR(30) NOT NULL,
  payment_method VARCHAR(30) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'success',
  remark VARCHAR(500),
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO hm_room_type(id,name,description,base_price,weekend_price,holiday_price,max_guests,bed_count,bed_type,area,facilities,images,status,sort_order)
VALUES
 (1,'标准大床房','舒适大床，适合商务出行',198,238,268,2,1,'大床1.8米',28,'["WiFi","空调","电视"]','[]',1,1),
 (2,'豪华双床房','两张舒适单人床',298,338,368,2,2,'双床1.2米',35,'["WiFi","空调","电视","浴缸"]','[]',1,2),
 (3,'家庭套房','适合家庭入住的套房',458,528,588,4,2,'大床+沙发床',52,'["WiFi","空调","电视","厨房"]','[]',1,3);

INSERT IGNORE INTO hm_room(id,room_number,room_type_id,floor,status,clean_status,remark)
VALUES (1,'101',1,1,'available','clean','靠近电梯'),(2,'102',1,1,'available','clean',''),(3,'201',2,2,'occupied','clean',''),(4,'202',2,2,'available','dirty','待清洁'),(5,'301',3,3,'available','clean','景观房');

INSERT IGNORE INTO hm_inventory_item(id,name,category,unit,quantity,min_stock,price,description)
VALUES (1,'矿泉水','beverage','瓶',500,100,3,'550ml矿泉水'),(2,'牙刷','toiletry','支',300,50,2,'一次性软毛牙刷'),(3,'浴巾','toiletry','条',100,20,25,'纯棉浴巾'),(4,'纸巾','supplies','包',300,80,3,'抽纸');

INSERT IGNORE INTO hm_cleaning_task(id,room_id,room_number,task_type,status,remark)
VALUES (1,4,'202','checkout','pending','退房后清洁'),(2,2,'102','daily','assigned','每日巡检');

-- 酒店模块菜单，使用较大的 ID 区间避免覆盖酒店管理系统内置菜单。
INSERT IGNORE INTO sys_menu(menu_id,parent_id,menu_name,order_num,path,component,is_frame,is_cache,menu_type,visible,status,perms,icon,create_by,create_time)
VALUES
 (2000,0,'酒店业务',5,'hotel','Layout','1','0','M','0','0','','hotel','admin',NOW()),
 (2001,2000,'房务管理',1,'room','hotel/room/index','1','0','C','0','0','homestay:room:list','hotel','admin',NOW()),
 (2002,2000,'订单管理',2,'order','hotel/order/index','1','0','C','0','0','homestay:order:list','shopping','admin',NOW()),
 (2003,2000,'入住退房',3,'stay','hotel/stay/index','1','0','C','0','0','homestay:order:checkin','calendar','admin',NOW()),
 (2004,2000,'库存管理',4,'inventory','hotel/inventory/index','1','0','C','0','0','homestay:inventory:list','box','admin',NOW()),
 (2005,2000,'POS消费',5,'pos','hotel/pos/index','1','0','C','0','0','homestay:pos:list','money','admin',NOW()),
 (2006,2000,'清洁任务',6,'cleaning','hotel/cleaning/index','1','0','C','0','0','homestay:cleaning:list','tool','admin',NOW());

INSERT IGNORE INTO sys_role_menu(role_id,menu_id)
SELECT 1,menu_id FROM sys_menu WHERE menu_id BETWEEN 2000 AND 2006;
