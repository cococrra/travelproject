-- ============================================
-- 旅游业务管理系统 - 数据库初始化脚本
-- 数据库: MySQL 8.0
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS tourism_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE tourism_management;

-- ============================================
-- 1. 员工表 (employee)
-- ============================================
DROP TABLE IF EXISTS employee;
CREATE TABLE employee (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '账号',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    role VARCHAR(20) NOT NULL COMMENT '角色(接待/催款/财务/管理员)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

-- 插入默认管理员账号 (密码: admin123)
INSERT INTO employee (username, password, name, role) VALUES
('admin', 'admin123', '系统管理员', '管理员'),
('reception1', 'reception123', '张接待', '接待'),
('finance1', 'finance123', '李财务', '财务'),
('collection1', 'collection123', '王催款', '催款');

-- ============================================
-- 2. 旅游团表 (tour_group)
-- ============================================
DROP TABLE IF EXISTS tour_group;
CREATE TABLE tour_group (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    group_code VARCHAR(50) NOT NULL UNIQUE COMMENT '团代码',
    route_name VARCHAR(200) NOT NULL COMMENT '路线名',
    departure_date DATE NOT NULL COMMENT '出发日期',
    cutoff_date DATE NOT NULL COMMENT '截止日期',
    max_people INT NOT NULL DEFAULT 30 COMMENT '人数限额',
    enrolled_people INT NOT NULL DEFAULT 0 COMMENT '已报名人数',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    status VARCHAR(20) NOT NULL DEFAULT '招募中' COMMENT '状态(招募中/已满/已出发/已结束)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_group_code (group_code),
    INDEX idx_departure_date (departure_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='旅游团表';

-- 插入示例旅游团数据
INSERT INTO tour_group (group_code, route_name, departure_date, cutoff_date, max_people, enrolled_people, price, status) VALUES
('TG2026001', '武汉-张家界-凤凰古城5日游', '2026-06-15', '2026-05-15', 30, 5, 2999.00, '招募中'),
('TG2026002', '武汉-桂林山水6日游', '2026-07-01', '2026-06-01', 25, 12, 3599.00, '招募中'),
('TG2026003', '武汉-西藏圣地拉萨10日游', '2026-08-10', '2026-06-10', 20, 20, 8999.00, '已满'),
('TG2026004', '武汉-三亚海滨5日游', '2026-05-20', '2026-04-25', 30, 8, 2499.00, '招募中'),
('TG2026005', '武汉-日本东京大阪6日游', '2026-09-15', '2026-07-15', 25, 0, 6999.00, '招募中');

-- ============================================
-- 3. 旅游申请表 (tour_application)
-- ============================================
DROP TABLE IF EXISTS tour_application;
CREATE TABLE tour_application (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    group_id BIGINT NOT NULL COMMENT '团ID',
    employee_id BIGINT NOT NULL COMMENT '申请责任人ID(接待员工)',
    applicant_name VARCHAR(50) NOT NULL COMMENT '申请责任人姓名',
    applicant_phone VARCHAR(20) NOT NULL COMMENT '申请责任人电话',
    apply_date DATE NOT NULL COMMENT '申请日期',
    deposit_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '订金金额',
    balance_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '余款金额',
    total_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '总金额',
    adult_count INT NOT NULL DEFAULT 0 COMMENT '大人数',
    child_count INT NOT NULL DEFAULT 0 COMMENT '小孩数',
    payment_status VARCHAR(20) NOT NULL DEFAULT '未付订金' COMMENT '支付状态(未付订金/订金已付/余款已付/已结清)',
    application_status VARCHAR(20) NOT NULL DEFAULT '正常' COMMENT '申请状态(正常/部分取消/已取消)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (group_id) REFERENCES tour_group(id),
    FOREIGN KEY (employee_id) REFERENCES employee(id),
    INDEX idx_group_id (group_id),
    INDEX idx_employee_id (employee_id),
    INDEX idx_apply_date (apply_date),
    INDEX idx_payment_status (payment_status),
    INDEX idx_application_status (application_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='旅游申请表';

-- 插入示例申请数据
INSERT INTO tour_application (group_id, employee_id, applicant_name, applicant_phone, apply_date, deposit_amount, balance_amount, total_amount, adult_count, child_count, payment_status, application_status) VALUES
(1, 2, '王小明', '13800138001', '2026-04-10', 299.90, 2699.10, 2999.00, 1, 0, '订金已付', '正常'),
(1, 2, '李大红', '13800138002', '2026-04-12', 599.80, 2399.20, 2999.00, 2, 0, '订金已付', '正常'),
(2, 2, '张三分', '13800138003', '2026-04-15', 719.80, 2879.20, 3599.00, 2, 0, '订金已付', '正常'),
(4, 2, '赵小七', '13800138004', '2026-04-18', 2499.00, 0, 2499.00, 1, 1, '已结清', '正常');

-- ============================================
-- 4. 参加者表 (participant)
-- ============================================
DROP TABLE IF EXISTS participant;
CREATE TABLE participant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL COMMENT '申请ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) COMMENT '性别',
    birthday DATE COMMENT '生日',
    phone VARCHAR(20) COMMENT '电话',
    address VARCHAR(200) COMMENT '地址',
    email VARCHAR(100) COMMENT '邮箱',
    emergency_contact VARCHAR(50) COMMENT '紧急联系人',
    emergency_phone VARCHAR(20) COMMENT '紧急联系人电话',
    participant_type VARCHAR(10) NOT NULL DEFAULT '大人' COMMENT '类型(大人/小孩)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (application_id) REFERENCES tour_application(id),
    INDEX idx_application_id (application_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='参加者表';

-- 插入示例参加者数据
INSERT INTO participant (application_id, name, gender, birthday, phone, address, email, emergency_contact, emergency_phone, participant_type) VALUES
(1, '王小明', '男', '1985-06-15', '13800138001', '武汉市武昌区', 'wangxm@email.com', '王大小', '13900139001', '大人'),
(2, '李大红', '女', '1988-03-20', '13800138002', '武汉市汉口区', 'lidh@email.com', '李大强', '13900139002', '大人'),
(2, '李小红', '女', '2015-08-10', '13800138012', '武汉市汉口区', 'lixh@email.com', '李大红', '13800138002', '小孩'),
(3, '张三分', '男', '1990-01-01', '13800138003', '武汉市洪山区', 'zhangsf@email.com', '张开', '13900139003', '大人'),
(4, '赵小七', '男', '1982-12-05', '13800138004', '武汉市青山区', 'zhaoxq@email.com', '赵老七', '13900139004', '大人'),
(4, '赵八', '男', '2018-05-15', '13800138014', '武汉市青山区', 'zhaob@email.com', '赵小七', '13800138004', '小孩');

-- ============================================
-- 5. 支付记录表 (payment_record)
-- ============================================
DROP TABLE IF EXISTS payment_record;
CREATE TABLE payment_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL COMMENT '申请ID',
    payment_type VARCHAR(20) NOT NULL COMMENT '支付类型(订金/余款)',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额',
    payment_date DATE NOT NULL COMMENT '支付日期',
    payment_method VARCHAR(20) NOT NULL COMMENT '支付方式(现金/转账/刷卡)',
    operator_id BIGINT COMMENT '操作人ID',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (application_id) REFERENCES tour_application(id),
    FOREIGN KEY (operator_id) REFERENCES employee(id),
    INDEX idx_application_id (application_id),
    INDEX idx_payment_date (payment_date),
    INDEX idx_payment_type (payment_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- 插入示例支付记录
INSERT INTO payment_record (application_id, payment_type, amount, payment_date, payment_method, operator_id, remark) VALUES
(1, '订金', 299.90, '2026-04-10', '现金', 2, '支付宝转账'),
(2, '订金', 599.80, '2026-04-12', '转账', 2, '银行转账'),
(3, '订金', 719.80, '2026-04-15', '刷卡', 2, 'POS机刷卡'),
(4, '订金', 2499.00, '2026-04-18', '转账', 2, '微信转账'),
(4, '余款', 0, '2026-04-18', '转账', 2, '余款已免');

-- ============================================
-- 6. 取消记录表 (cancel_record)
-- ============================================
DROP TABLE IF EXISTS cancel_record;
CREATE TABLE cancel_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL COMMENT '申请ID',
    cancel_date DATE NOT NULL COMMENT '取消日期',
    cancel_type VARCHAR(20) NOT NULL COMMENT '取消类型(部分/全部)',
    cancel_count INT NOT NULL DEFAULT 0 COMMENT '取消人数',
    service_fee DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '手续费金额',
    refund_amount DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '退款金额',
    operator_id BIGINT COMMENT '操作人ID',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (application_id) REFERENCES tour_application(id),
    FOREIGN KEY (operator_id) REFERENCES employee(id),
    INDEX idx_application_id (application_id),
    INDEX idx_cancel_date (cancel_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='取消记录表';

-- ============================================
-- 验证数据
-- ============================================
SELECT '员工表数据:' AS '';
SELECT * FROM employee;

SELECT '旅游团表数据:' AS '';
SELECT * FROM tour_group;

SELECT '旅游申请表数据:' AS '';
SELECT * FROM tour_application;

SELECT '参加者表数据:' AS '';
SELECT * FROM participant;

SELECT '支付记录表数据:' AS '';
SELECT * FROM payment_record;

-- 数据库初始化完成
SELECT '数据库初始化完成!' AS 'Status';
