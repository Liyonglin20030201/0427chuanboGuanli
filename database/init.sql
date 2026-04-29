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

-- 维修计划-备件关联表
CREATE TABLE IF NOT EXISTS maintenance_plan_spare_parts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    required_quantity DECIMAL(18, 2),
    actual_used_quantity DECIMAL(18, 2),
    status VARCHAR(20) DEFAULT 'PENDING',
    description TEXT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    maintenance_plan_id BIGINT NOT NULL,
    spare_part_id BIGINT NOT NULL,
    FOREIGN KEY (maintenance_plan_id) REFERENCES maintenance_plans(id) ON DELETE CASCADE,
    FOREIGN KEY (spare_part_id) REFERENCES spare_part_inventories(id) ON DELETE CASCADE,
    INDEX idx_maintenance_plan_id (maintenance_plan_id),
    INDEX idx_spare_part_id (spare_part_id)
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

-- 船舶状态历史记录表（用于轨迹回放和航次分析）
CREATE TABLE IF NOT EXISTS ship_status_history (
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
    record_time DATETIME,
    ship_id BIGINT NOT NULL,
    voyage_plan_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    FOREIGN KEY (voyage_plan_id) REFERENCES voyage_plans(id),
    INDEX idx_ship_id (ship_id),
    INDEX idx_record_time (record_time),
    INDEX idx_voyage_plan_id (voyage_plan_id)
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

-- 燃油加注表
CREATE TABLE IF NOT EXISTS fuel_refuels (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    refuel_number VARCHAR(100),
    fuel_type VARCHAR(100),
    quantity DECIMAL(18, 2),
    unit_price DECIMAL(18, 2),
    total_amount DECIMAL(18, 2),
    supplier VARCHAR(200),
    refuel_time DATETIME,
    location VARCHAR(200),
    invoice_number VARCHAR(100),
    operator VARCHAR(100),
    status VARCHAR(20) DEFAULT 'COMPLETED',
    description TEXT,
    ship_id BIGINT NOT NULL,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    INDEX idx_refuel_number (refuel_number),
    INDEX idx_refuel_time (refuel_time),
    INDEX idx_ship_id (ship_id)
);

-- 油耗记录表
CREATE TABLE IF NOT EXISTS fuel_consumptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    consumption_number VARCHAR(100),
    fuel_type VARCHAR(100),
    main_engine_consumption DECIMAL(18, 2),
    aux_engine_consumption DECIMAL(18, 2),
    boiler_consumption DECIMAL(18, 2),
    total_consumption DECIMAL(18, 2),
    voyage_distance DECIMAL(18, 2),
    average_speed DECIMAL(10, 2),
    average_draft DECIMAL(10, 2),
    consumption_per_nautical_mile DECIMAL(18, 4),
    carbon_emission DECIMAL(18, 2),
    weather_condition VARCHAR(200),
    sea_condition VARCHAR(200),
    start_time DATETIME,
    end_time DATETIME,
    duration_hours DECIMAL(10, 2),
    status VARCHAR(20) DEFAULT 'NORMAL',
    alert_level VARCHAR(20) DEFAULT 'NORMAL',
    description TEXT,
    ship_id BIGINT NOT NULL,
    voyage_log_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    FOREIGN KEY (voyage_log_id) REFERENCES voyage_logs(id),
    INDEX idx_consumption_number (consumption_number),
    INDEX idx_start_time (start_time),
    INDEX idx_alert_level (alert_level),
    INDEX idx_ship_id (ship_id)
);

-- 发动机运行小时记录表
CREATE TABLE IF NOT EXISTS engine_running_hours (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    record_number VARCHAR(100),
    engine_type VARCHAR(50),
    engine_name VARCHAR(100),
    previous_hours DECIMAL(18, 2),
    current_hours DECIMAL(18, 2),
    increment_hours DECIMAL(18, 2),
    record_time DATETIME,
    operator VARCHAR(100),
    status VARCHAR(20) DEFAULT 'NORMAL',
    description TEXT,
    ship_id BIGINT NOT NULL,
    fuel_consumption_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    FOREIGN KEY (fuel_consumption_id) REFERENCES fuel_consumptions(id),
    INDEX idx_record_number (record_number),
    INDEX idx_record_time (record_time),
    INDEX idx_engine_type (engine_type),
    INDEX idx_ship_id (ship_id)
);

-- 能效设置表
CREATE TABLE IF NOT EXISTS energy_efficiency_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    standard_consumption_per_nm DECIMAL(18, 4),
    warning_threshold_percent DECIMAL(10, 2) DEFAULT 10.00,
    alert_threshold_percent DECIMAL(10, 2) DEFAULT 20.00,
    carbon_emission_factor DECIMAL(10, 4) DEFAULT 3.1600,
    auto_alert_enabled BOOLEAN DEFAULT TRUE,
    setting_type VARCHAR(50),
    description TEXT,
    ship_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id),
    INDEX idx_ship_id (ship_id)
);

-- 备件分类表
CREATE TABLE IF NOT EXISTS spare_part_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_code VARCHAR(100) NOT NULL UNIQUE,
    category_name VARCHAR(200) NOT NULL,
    description TEXT,
    sort_order INT,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    parent_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (parent_id) REFERENCES spare_part_categories(id),
    INDEX idx_category_code (category_code),
    INDEX idx_sort_order (sort_order)
);

-- 备件库存表
CREATE TABLE IF NOT EXISTS spare_part_inventories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    part_code VARCHAR(100) NOT NULL UNIQUE,
    part_name VARCHAR(200) NOT NULL,
    specification VARCHAR(500),
    model VARCHAR(200),
    unit VARCHAR(50),
    current_quantity DECIMAL(18, 2) DEFAULT 0,
    reserved_quantity DECIMAL(18, 2) DEFAULT 0,
    available_quantity DECIMAL(18, 2) DEFAULT 0,
    minimum_stock DECIMAL(18, 2),
    maximum_stock DECIMAL(18, 2),
    unit_price DECIMAL(18, 2),
    total_value DECIMAL(18, 2),
    supplier VARCHAR(200),
    manufacturer VARCHAR(200),
    warranty_period VARCHAR(100),
    last_received_date DATETIME,
    last_issued_date DATETIME,
    location VARCHAR(200),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    alert_level VARCHAR(20) DEFAULT 'NORMAL',
    description TEXT,
    category_id BIGINT,
    ship_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (category_id) REFERENCES spare_part_categories(id),
    FOREIGN KEY (ship_id) REFERENCES ships(id),
    INDEX idx_part_code (part_code),
    INDEX idx_part_name (part_name),
    INDEX idx_alert_level (alert_level),
    INDEX idx_category_id (category_id),
    INDEX idx_ship_id (ship_id)
);

-- 库存交易记录表
CREATE TABLE IF NOT EXISTS inventory_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_number VARCHAR(100) NOT NULL UNIQUE,
    transaction_type VARCHAR(50) NOT NULL,
    quantity DECIMAL(18, 2),
    unit_price DECIMAL(18, 2),
    total_amount DECIMAL(18, 2),
    transaction_time DATETIME,
    operator VARCHAR(100),
    reference_number VARCHAR(100),
    status VARCHAR(20) DEFAULT 'COMPLETED',
    description TEXT,
    previous_balance DECIMAL(18, 2),
    current_balance DECIMAL(18, 2),
    part_id BIGINT NOT NULL,
    maintenance_plan_id BIGINT,
    ship_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (part_id) REFERENCES spare_part_inventories(id) ON DELETE CASCADE,
    FOREIGN KEY (maintenance_plan_id) REFERENCES maintenance_plans(id),
    FOREIGN KEY (ship_id) REFERENCES ships(id),
    INDEX idx_transaction_number (transaction_number),
    INDEX idx_transaction_time (transaction_time),
    INDEX idx_transaction_type (transaction_type),
    INDEX idx_part_id (part_id)
);

-- 库存盘点记录表
CREATE TABLE IF NOT EXISTS inventory_check_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    check_number VARCHAR(100),
    check_type VARCHAR(50),
    check_time DATETIME,
    check_person VARCHAR(100),
    system_quantity DECIMAL(18, 2),
    actual_quantity DECIMAL(18, 2),
    difference DECIMAL(18, 2),
    difference_reason TEXT,
    status VARCHAR(20) DEFAULT 'PENDING',
    approved_by VARCHAR(100),
    approved_time DATETIME,
    description TEXT,
    part_id BIGINT NOT NULL,
    ship_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (part_id) REFERENCES spare_part_inventories(id) ON DELETE CASCADE,
    FOREIGN KEY (ship_id) REFERENCES ships(id),
    INDEX idx_check_number (check_number),
    INDEX idx_check_time (check_time),
    INDEX idx_status (status),
    INDEX idx_part_id (part_id)
);

-- 备件使用履历表
CREATE TABLE IF NOT EXISTS spare_part_usages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usage_number VARCHAR(100),
    quantity DECIMAL(18, 2),
    usage_time DATETIME,
    location VARCHAR(200),
    operator VARCHAR(100),
    work_order_number VARCHAR(100),
    status VARCHAR(20) DEFAULT 'INSTALLED',
    service_life_hours DECIMAL(18, 2),
    installed_date DATETIME,
    removed_date DATETIME,
    removal_reason TEXT,
    quality_status VARCHAR(50),
    description TEXT,
    part_id BIGINT NOT NULL,
    ship_id BIGINT NOT NULL,
    maintenance_plan_id BIGINT,
    replacement_part_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (part_id) REFERENCES spare_part_inventories(id) ON DELETE CASCADE,
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    FOREIGN KEY (maintenance_plan_id) REFERENCES maintenance_plans(id),
    FOREIGN KEY (replacement_part_id) REFERENCES spare_part_inventories(id),
    INDEX idx_usage_number (usage_number),
    INDEX idx_usage_time (usage_time),
    INDEX idx_part_id (part_id),
    INDEX idx_ship_id (ship_id)
);

-- 采购建议表
CREATE TABLE IF NOT EXISTS purchase_suggestions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    suggestion_number VARCHAR(100),
    suggest_time DATETIME,
    suggested_quantity DECIMAL(18, 2),
    suggested_reason TEXT,
    unit_price DECIMAL(18, 2),
    estimated_amount DECIMAL(18, 2),
    supplier VARCHAR(200),
    urgency VARCHAR(20) DEFAULT 'NORMAL',
    status VARCHAR(20) DEFAULT 'PENDING',
    expected_delivery_date DATE,
    approved_by VARCHAR(100),
    approved_time DATETIME,
    description TEXT,
    part_id BIGINT NOT NULL,
    ship_id BIGINT,
    maintenance_plan_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (part_id) REFERENCES spare_part_inventories(id) ON DELETE CASCADE,
    FOREIGN KEY (ship_id) REFERENCES ships(id),
    FOREIGN KEY (maintenance_plan_id) REFERENCES maintenance_plans(id),
    INDEX idx_suggestion_number (suggestion_number),
    INDEX idx_suggest_time (suggest_time),
    INDEX idx_status (status),
    INDEX idx_urgency (urgency),
    INDEX idx_part_id (part_id)
);

-- 初始化备件分类数据
INSERT INTO spare_part_categories (category_code, category_name, description, sort_order, status) VALUES
('CAT001', '主机备件', '船舶主机相关备件', 1, 'ACTIVE'),
('CAT002', '辅机备件', '船舶辅机相关备件', 2, 'ACTIVE'),
('CAT003', '电气设备', '船舶电气设备及备件', 3, 'ACTIVE'),
('CAT004', '导航设备', '船舶导航设备及备件', 4, 'ACTIVE'),
('CAT005', '甲板设备', '船舶甲板设备及备件', 5, 'ACTIVE'),
('CAT006', '管系阀门', '船舶管系及阀门备件', 6, 'ACTIVE'),
('CAT007', '润滑油', '各类润滑油、油脂', 7, 'ACTIVE'),
('CAT008', '清洁用品', '船舶清洁用品', 8, 'ACTIVE')
ON DUPLICATE KEY UPDATE category_code=category_code;

-- 初始化能效设置（默认设置）
INSERT INTO energy_efficiency_settings (standard_consumption_per_nm, warning_threshold_percent, alert_threshold_percent, carbon_emission_factor, auto_alert_enabled, setting_type, description) VALUES
(0.5000, 10.00, 20.00, 3.1600, TRUE, 'DEFAULT', '系统默认能效设置')
ON DUPLICATE KEY UPDATE setting_type=setting_type;

-- 航次计划表
CREATE TABLE IF NOT EXISTS voyage_plans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    voyage_number VARCHAR(100) NOT NULL UNIQUE,
    voyage_type VARCHAR(50),
    planned_departure_time DATETIME,
    departure_port VARCHAR(100),
    planned_arrival_time DATETIME,
    arrival_port VARCHAR(100),
    actual_departure_time DATETIME,
    actual_arrival_time DATETIME,
    planned_loading_start_time VARCHAR(100),
    planned_loading_end_time VARCHAR(100),
    planned_unloading_start_time VARCHAR(100),
    planned_unloading_end_time VARCHAR(100),
    actual_loading_start_time VARCHAR(100),
    actual_loading_end_time VARCHAR(100),
    actual_unloading_start_time VARCHAR(100),
    actual_unloading_end_time VARCHAR(100),
    cargo_type VARCHAR(100),
    cargo_weight DECIMAL(18, 2),
    cargo_description TEXT,
    planned_route TEXT,
    actual_route TEXT,
    delay_hours DECIMAL(10, 2) DEFAULT 0,
    delay_reason TEXT,
    delay_analysis TEXT,
    status VARCHAR(20) DEFAULT 'DRAFT',
    description TEXT,
    ship_id BIGINT NOT NULL,
    captain_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    FOREIGN KEY (captain_id) REFERENCES crew_members(id),
    INDEX idx_voyage_number (voyage_number),
    INDEX idx_status (status),
    INDEX idx_ship_id (ship_id),
    INDEX idx_planned_departure_time (planned_departure_time),
    INDEX idx_actual_departure_time (actual_departure_time)
);

-- 在航行日志表添加航次计划关联字段
ALTER TABLE voyage_logs ADD COLUMN IF NOT EXISTS voyage_plan_id BIGINT;
ALTER TABLE voyage_logs ADD CONSTRAINT fk_voyage_log_plan FOREIGN KEY (voyage_plan_id) REFERENCES voyage_plans(id);
ALTER TABLE voyage_logs ADD INDEX IF NOT EXISTS idx_voyage_plan_id (voyage_plan_id);

-- 气象数据表
CREATE TABLE IF NOT EXISTS weather_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    data_source VARCHAR(100),
    observation_time DATETIME,
    latitude DECIMAL(10, 6),
    longitude DECIMAL(10, 6),
    location_name VARCHAR(200),
    wind_speed DECIMAL(10, 2),
    wind_direction VARCHAR(50),
    wind_gust DECIMAL(10, 2),
    wave_height DECIMAL(10, 2),
    wave_period DECIMAL(10, 2),
    wave_direction VARCHAR(50),
    visibility DECIMAL(10, 2),
    air_temperature DECIMAL(10, 2),
    water_temperature DECIMAL(10, 2),
    pressure DECIMAL(10, 2),
    weather_condition VARCHAR(100),
    precipitation VARCHAR(50),
    typhoon_name VARCHAR(100),
    typhoon_latitude DECIMAL(10, 6),
    typhoon_longitude DECIMAL(10, 6),
    typhoon_radius DECIMAL(10, 2),
    typhoon_wind_speed DECIMAL(10, 2),
    typhoon_direction VARCHAR(50),
    typhoon_forecast_radius DECIMAL(10, 2),
    alert_level VARCHAR(20) DEFAULT 'NORMAL',
    status VARCHAR(20) DEFAULT 'ACTIVE',
    description TEXT,
    ship_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id),
    INDEX idx_observation_time (observation_time),
    INDEX idx_alert_level (alert_level),
    INDEX idx_ship_id (ship_id),
    INDEX idx_typhoon_name (typhoon_name)
);

-- 气象预警设置表
CREATE TABLE IF NOT EXISTS weather_alert_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    setting_name VARCHAR(200),
    wind_speed_threshold DECIMAL(10, 2),
    wave_height_threshold DECIMAL(10, 2),
    visibility_threshold DECIMAL(10, 2),
    typhoon_radius_threshold DECIMAL(10, 2),
    air_temp_high_threshold DECIMAL(10, 2),
    air_temp_low_threshold DECIMAL(10, 2),
    water_temp_threshold DECIMAL(10, 2),
    alert_level VARCHAR(20) DEFAULT 'WARNING',
    enabled BOOLEAN DEFAULT TRUE,
    notify_users TEXT,
    notify_channels VARCHAR(200),
    description TEXT,
    ship_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id),
    INDEX idx_enabled (enabled),
    INDEX idx_ship_id (ship_id)
);

-- 气象预警通知表
CREATE TABLE IF NOT EXISTS weather_alert_notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    notification_number VARCHAR(100) NOT NULL UNIQUE,
    alert_type VARCHAR(100),
    alert_level VARCHAR(20),
    title VARCHAR(500),
    message TEXT,
    suggestion TEXT,
    alert_time DATETIME,
    wind_speed DECIMAL(10, 2),
    wave_height DECIMAL(10, 2),
    visibility DECIMAL(10, 2),
    typhoon_name VARCHAR(100),
    typhoon_distance DECIMAL(10, 2),
    affected_area VARCHAR(200),
    latitude DECIMAL(10, 6),
    longitude DECIMAL(10, 6),
    notified_users TEXT,
    notify_status VARCHAR(20) DEFAULT 'PENDING',
    notify_time DATETIME,
    read_by VARCHAR(100),
    read_time DATETIME,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    description TEXT,
    ship_id BIGINT,
    weather_data_id BIGINT,
    alert_setting_id BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id),
    FOREIGN KEY (weather_data_id) REFERENCES weather_data(id),
    FOREIGN KEY (alert_setting_id) REFERENCES weather_alert_settings(id),
    INDEX idx_notification_number (notification_number),
    INDEX idx_alert_time (alert_time),
    INDEX idx_alert_level (alert_level),
    INDEX idx_status (status),
    INDEX idx_notify_status (notify_status),
    INDEX idx_ship_id (ship_id)
);

-- 初始化气象预警设置（默认设置）
INSERT INTO weather_alert_settings (setting_name, wind_speed_threshold, wave_height_threshold, visibility_threshold, typhoon_radius_threshold, alert_level, enabled, description) VALUES
('大风预警', 30.00, NULL, NULL, NULL, 'WARNING', TRUE, '风速超过30节触发预警'),
('大浪预警', NULL, 3.00, NULL, NULL, 'WARNING', TRUE, '浪高超过3米触发预警'),
('低能见度预警', NULL, NULL, 2.00, NULL, 'WARNING', TRUE, '能见度低于2海里触发预警'),
('台风预警', NULL, NULL, NULL, 200.00, 'CRITICAL', TRUE, '台风距离船舶200海里内触发预警')
ON DUPLICATE KEY UPDATE setting_name=setting_name;

-- 安全检查表
CREATE TABLE IF NOT EXISTS safety_inspections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    inspection_number VARCHAR(100) NOT NULL UNIQUE,
    inspection_type VARCHAR(50),
    inspection_date DATE,
    inspection_agency VARCHAR(200),
    inspection_location VARCHAR(200),
    inspector_name VARCHAR(100),
    overall_result VARCHAR(50),
    total_defects INT DEFAULT 0,
    critical_defects INT DEFAULT 0,
    major_defects INT DEFAULT 0,
    minor_defects INT DEFAULT 0,
    next_inspection_date DATE,
    certificate_number VARCHAR(100),
    issue_date DATE,
    expiry_date DATE,
    status VARCHAR(20) DEFAULT 'OPEN',
    description TEXT,
    remark TEXT,
    ship_id BIGINT NOT NULL,
    assigned_to BIGINT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_to) REFERENCES crew_members(id),
    INDEX idx_inspection_number (inspection_number),
    INDEX idx_inspection_type (inspection_type),
    INDEX idx_inspection_date (inspection_date),
    INDEX idx_status (status),
    INDEX idx_ship_id (ship_id),
    INDEX idx_next_inspection_date (next_inspection_date),
    INDEX idx_expiry_date (expiry_date)
);

-- 检查缺陷表
CREATE TABLE IF NOT EXISTS inspection_defects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    defect_code VARCHAR(100) UNIQUE,
    defect_severity VARCHAR(20),
    defect_category VARCHAR(100),
    defect_location VARCHAR(200),
    defect_description TEXT,
    requirement TEXT,
    discovery_date DATE,
    rectification_deadline DATE,
    rectification_date DATE,
    status VARCHAR(20) DEFAULT 'OPEN',
    progress_percent INT DEFAULT 0,
    rectification_method TEXT,
    rectification_cost DECIMAL(18, 2),
    verify_result VARCHAR(50),
    verify_date DATE,
    verify_remark TEXT,
    remark TEXT,
    inspection_id BIGINT NOT NULL,
    assigned_to BIGINT,
    ship_id BIGINT NOT NULL,
    is_overdue BOOLEAN DEFAULT FALSE,
    days_remaining INT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (inspection_id) REFERENCES safety_inspections(id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_to) REFERENCES crew_members(id),
    FOREIGN KEY (ship_id) REFERENCES ships(id) ON DELETE CASCADE,
    INDEX idx_defect_code (defect_code),
    INDEX idx_defect_severity (defect_severity),
    INDEX idx_status (status),
    INDEX idx_rectification_deadline (rectification_deadline),
    INDEX idx_inspection_id (inspection_id),
    INDEX idx_ship_id (ship_id),
    INDEX idx_is_overdue (is_overdue)
);

-- 缺陷附件表
CREATE TABLE IF NOT EXISTS defect_attachments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_name VARCHAR(255),
    original_file_name VARCHAR(255),
    file_path VARCHAR(500),
    file_type VARCHAR(50),
    file_size BIGINT,
    attachment_type VARCHAR(50),
    description VARCHAR(500),
    uploaded_by VARCHAR(100),
    defect_id BIGINT NOT NULL,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (defect_id) REFERENCES inspection_defects(id) ON DELETE CASCADE,
    INDEX idx_defect_id (defect_id)
);

-- 缺陷整改日志表
CREATE TABLE IF NOT EXISTS defect_rectification_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    log_type VARCHAR(50),
    log_date DATE,
    progress_percent INT,
    content TEXT,
    action_taken TEXT,
    next_steps TEXT,
    recorded_by VARCHAR(100),
    defect_id BIGINT NOT NULL,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    FOREIGN KEY (defect_id) REFERENCES inspection_defects(id) ON DELETE CASCADE,
    INDEX idx_defect_id (defect_id),
    INDEX idx_log_date (log_date)
);

-- 通知日志表
CREATE TABLE IF NOT EXISTS notification_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    notification_type VARCHAR(50),
    notification_title VARCHAR(200),
    notification_message TEXT,
    related_type VARCHAR(50),
    related_id BIGINT,
    related_code VARCHAR(100),
    related_name VARCHAR(200),
    ship_id BIGINT,
    ship_name VARCHAR(100),
    reminder_level VARCHAR(20),
    is_read BOOLEAN DEFAULT FALSE,
    read_time DATETIME,
    is_sent BOOLEAN DEFAULT FALSE,
    sent_time DATETIME,
    notify_users TEXT,
    description TEXT,
    created_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    INDEX idx_notification_type (notification_type),
    INDEX idx_related_type (related_type),
    INDEX idx_related_id (related_id),
    INDEX idx_ship_id (ship_id),
    INDEX idx_is_read (is_read),
    INDEX idx_is_sent (is_sent),
    INDEX idx_created_at (created_at)
);