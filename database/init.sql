-- 船舶信息管理系统数据库初始化脚本
-- 数据库: ship_management

CREATE DATABASE IF NOT EXISTS ship_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ship_management;

-- 角色表
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3)
);

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    enabled BOOLEAN DEFAULT TRUE,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3)
);

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- 船舶表
CREATE TABLE IF NOT EXISTS ships (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ship_number VARCHAR(50) NOT NULL UNIQUE,
    ship_name VARCHAR(100) NOT NULL,
    imo_number VARCHAR(20),
    call_sign VARCHAR(20),
    ship_type VARCHAR(50),
    tonnage DECIMAL(18, 2),
    length DECIMAL(10, 2),
    width DECIMAL(10, 2),
    draft DECIMAL(10, 2),
    flag VARCHAR(50),
    home_port VARCHAR(100),
    build_date DATETIME,
    shipping_company VARCHAR(200),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    description TEXT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    INDEX idx_ship_number (ship_number),
    INDEX idx_ship_name (ship_name)
);

-- 船舶证书表
CREATE TABLE IF NOT EXISTS ship_certificates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    certificate_number VARCHAR(100) NOT NULL,
    certificate_type VARCHAR(100),
    certificate_name VARCHAR(200) NOT NULL,
    issue_date DATE,
    expiry_date DATE,
    issuing_authority VARCHAR(200),
    attachment_path VARCHAR(500),
    attachment_name VARCHAR(255),
    status VARCHAR(20) DEFAULT 'VALID',
    description TEXT,
    ship_id BIGINT NOT NULL,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    INDEX idx_expiry_date (expiry_date),
    INDEX idx_status (status)
);

-- 船员表
CREATE TABLE IF NOT EXISTS crew_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_number VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    birth_date DATE,
    id_card VARCHAR(20),
    phone VARCHAR(20),
    email VARCHAR(100),
    position VARCHAR(100),
    rank VARCHAR(50),
    certificate_type VARCHAR(100),
    certificate_number VARCHAR(100),
    certificate_expiry DATE,
    status VARCHAR(20) DEFAULT 'AVAILABLE',
    description TEXT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    INDEX idx_employee_number (employee_number),
    INDEX idx_name (name)
);

-- 船员指派表
CREATE TABLE IF NOT EXISTS crew_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    onboard_date DATE,
    offboard_date DATE,
    position VARCHAR(100),
    rank VARCHAR(50),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    description TEXT,
    ship_id BIGINT NOT NULL,
    crew_member_id BIGINT NOT NULL,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    FOREIGN KEY (crew_member_id) REFERENCES crew_members(id) ON DELETE CASCADE,
    INDEX idx_status (status)
);

-- 维修保养计划表
CREATE TABLE IF NOT EXISTS maintenance_plans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_number VARCHAR(100) NOT NULL,
    plan_name VARCHAR(200) NOT NULL,
    equipment_name VARCHAR(200),
    equipment_location VARCHAR(200),
    maintenance_type VARCHAR(100),
    maintenance_description TEXT,
    plan_date DATE,
    actual_date DATE,
    frequency VARCHAR(50),
    cycle_days INT,
    next_maintenance_date DATE,
    responsible_person VARCHAR(100),
    status VARCHAR(20) DEFAULT 'PENDING',
    result TEXT,
    description TEXT,
    ship_id BIGINT NOT NULL,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    INDEX idx_plan_date (plan_date),
    INDEX idx_status (status)
);

-- 航行日志表
CREATE TABLE IF NOT EXISTS voyage_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    voyage_number VARCHAR(100),
    voyage_type VARCHAR(50),
    departure_time DATETIME,
    departure_port VARCHAR(100),
    arrival_time DATETIME,
    arrival_port VARCHAR(100),
    cargo_type VARCHAR(100),
    cargo_weight DECIMAL(18, 2),
    cargo_description TEXT,
    event_type VARCHAR(50),
    event_description TEXT,
    event_time DATETIME,
    recorded_by VARCHAR(100),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    description TEXT,
    ship_id BIGINT NOT NULL,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    INDEX idx_voyage_number (voyage_number)
);

-- 船舶状态表
CREATE TABLE IF NOT EXISTS ship_status (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    latitude DECIMAL(10, 6),
    longitude DECIMAL(10, 6),
    location VARCHAR(200),
    speed DECIMAL(10, 2),
    draft DECIMAL(10, 2),
    heading DECIMAL(10, 2),
    status VARCHAR(20),
    weather VARCHAR(100),
    sea_condition VARCHAR(100),
    last_update_time DATETIME,
    ship_id BIGINT NOT NULL UNIQUE,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    INDEX idx_ship_id (ship_id)
);

-- 初始化角色数据
INSERT INTO roles (name, description) VALUES
('ADMIN', '系统管理员 - 拥有所有权限'),
('MANAGER', '管理人员 - 拥有管理权限'),
('USER', '普通用户 - 拥有查看和部分操作权限')
ON DUPLICATE KEY UPDATE name=name;

-- 初始化管理员用户 (密码: admin123, 使用BCrypt加密)
-- 注意: 实际使用时需要使用正确的BCrypt加密密码
-- 以下密码是通过 BCryptPasswordEncoder 加密的 "admin123"
INSERT INTO users (username, password, real_name, email, phone, enabled) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAtkfGq', '系统管理员', 'admin@ship.com', '13800000000', TRUE),
('user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAtkfGq', '普通用户', 'user@ship.com', '13800000001', TRUE)
ON DUPLICATE KEY UPDATE username=username;

-- 关联用户角色
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r 
WHERE u.username = 'admin' AND r.name = 'ADMIN'
ON DUPLICATE KEY UPDATE user_id=user_id;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r 
WHERE u.username = 'user' AND r.name = 'USER'
ON DUPLICATE KEY UPDATE user_id=user_id;