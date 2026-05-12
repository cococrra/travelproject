# 旅游业务管理系统 - 技术规格说明书

## 1. 项目概述

### 1.1 项目名称
武汉旅行社旅游业务管理系统

### 1.2 项目背景
武汉旅行社是武汉地区一家提供组团旅行的旅游公司，当前业务申请流程为手工完成，需要开发一个信息系统实现全流程数字化管理。

### 1.3 技术栈
- **后端**：Java Spring Boot + Spring MVC + MyBatis
- **数据库**：MySQL 8.0
- **前端**：HTML + CSS + JavaScript + Bootstrap
- **架构**：前后端分离

---

## 2. 数据库设计

### 2.1 ER图概览
```
employee (员工) 1:N tour_application (申请)
tour_group (旅游团) 1:N tour_application (申请)
tour_application (申请) 1:N participant (参加者)
tour_application (申请) 1:N payment_record (支付记录)
tour_application (申请) 1:N cancel_record (取消记录)
```

### 2.2 表结构设计

#### 2.2.1 员工表 (employee)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT PK | 主键 |
| username | VARCHAR(50) | 账号 |
| password | VARCHAR(100) | 密码 |
| name | VARCHAR(50) | 姓名 |
| role | VARCHAR(20) | 角色(接待/催款/财务) |
| create_time | DATETIME | 创建时间 |

#### 2.2.2 旅游团表 (tour_group)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT PK | 主键 |
| group_code | VARCHAR(50) | 团代码 |
| route_name | VARCHAR(200) | 路线名 |
| departure_date | DATE | 出发日期 |
| cutoff_date | DATE | 截止日期 |
| max_people | INT | 人数限额 |
| enrolled_people | INT | 已报名人数 |
| price | DECIMAL(10,2) | 单价 |
| status | VARCHAR(20) | 状态(招募中/已满/已出发/已结束) |
| create_time | DATETIME | 创建时间 |

#### 2.2.3 旅游申请表 (tour_application)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT PK | 主键 |
| group_id | BIGINT FK | 团ID |
| employee_id | BIGINT FK | 申请责任人ID(接待员工) |
| applicant_name | VARCHAR(50) | 申请责任人姓名 |
| applicant_phone | VARCHAR(20) | 申请责任人电话 |
| apply_date | DATE | 申请日期 |
| deposit_amount | DECIMAL(10,2) | 订金金额 |
| balance_amount | DECIMAL(10,2) | 余款金额 |
| adult_count | INT | 大人数 |
| child_count | INT | 小孩数 |
| payment_status | VARCHAR(20) | 支付状态(未付订金/订金已付/余款已付/已结清) |
| application_status | VARCHAR(20) | 申请状态(正常/部分取消/已取消) |
| create_time | DATETIME | 创建时间 |

#### 2.2.4 参加者表 (participant)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT PK | 主键 |
| application_id | BIGINT FK | 申请ID |
| name | VARCHAR(50) | 姓名 |
| gender | VARCHAR(10) | 性别 |
| birthday | DATE | 生日 |
| phone | VARCHAR(20) | 电话 |
| address | VARCHAR(200) | 地址 |
| email | VARCHAR(100) | 邮箱 |
| emergency_contact | VARCHAR(50) | 紧急联系人 |
| emergency_phone | VARCHAR(20) | 紧急联系人电话 |
| participant_type | VARCHAR(10) | 类型(大人/小孩) |
| create_time | DATETIME | 创建时间 |

#### 2.2.5 支付记录表 (payment_record)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT PK | 主键 |
| application_id | BIGINT FK | 申请ID |
| payment_type | VARCHAR(20) | 支付类型(订金/余款) |
| amount | DECIMAL(10,2) | 金额 |
| payment_date | DATE | 支付日期 |
| payment_method | VARCHAR(20) | 支付方式(现金/转账/刷卡) |
| operator_id | BIGINT FK | 操作人ID |
| remark | VARCHAR(500) | 备注 |
| create_time | DATETIME | 创建时间 |

#### 2.2.6 取消记录表 (cancel_record)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT PK | 主键 |
| application_id | BIGINT FK | 申请ID |
| cancel_date | DATE | 取消日期 |
| cancel_type | VARCHAR(20) | 取消类型(部分/全部) |
| cancel_count | INT | 取消人数 |
| service_fee | DECIMAL(10,2) | 手续费金额 |
| refund_amount | DECIMAL(10,2) | 退款金额 |
| operator_id | BIGINT FK | 操作人ID |
| remark | VARCHAR(500) | 备注 |
| create_time | DATETIME | 创建时间 |

---

## 3. 核心业务逻辑

### 3.1 订金计算规则
根据距出发日期天数按比例计算：
- **≥2个月（60天及以上）**：订金为团费的 **10%**
- **≥1个月且<2个月（30-59天）**：订金为团费的 **20%**
- **<1个月（30天以下）**：需支付 **全款**

### 3.2 申请条件校验
申请旅游团时需校验：
1. 当前日期在截止日期之前
2. 已报名人数未达到人数限额

### 3.3 余款支付期限
- 出发前30天开始催促余款
- 如果距出发日期不足10天，则从交款单发送后10天内付清

### 3.4 取消/变更手续费计算规则
| 取消时间 | 手续费比例 |
|----------|------------|
| 1个月以上 | 无手续费（0%） |
| 1个月到10天 | 20% |
| 10天到1天 | 50% |
| 出发当天 | 全款（100%） |

### 3.5 退款金额计算
```
退款金额 = 已支付金额 - 手续费
```

---

## 4. 功能模块设计

### 4.1 员工登录模块
- 员工账号密码登录
- 根据角色显示不同菜单
- 角色权限：
  - **接待**：旅游团管理、申请办理、参加者管理
  - **催款**：余款管理、申请变更/取消
  - **财务**：财务管理、文档打印
  - **管理员**：全部功能

### 4.2 旅游团管理模块
- 旅游团列表查询（按状态、路线、日期筛选）
- 新增旅游团
- 编辑旅游团信息
- 修改旅游团状态
- 删除旅游团（仅限未开始的团）

### 4.3 旅游申请办理模块
- 选择旅游团
- 申请条件校验（截止日期、人数限额）
- 录入申请责任人信息
- 录入参加人数（大人/小孩）
- 自动计算订金金额
- 记录订金支付
- 打印订金收据

### 4.4 参加者信息录入模块
- 批量录入参加者信息
- 修改参加者信息
- 删除参加者
- 按申请单查询参加者列表

### 4.5 余款管理模块
- 查看待付余款申请列表
- 生成余款交款单
- 记录余款支付
- 打印余款交款单

### 4.6 申请变更/取消模块
- 查看申请详情
- 修改参加者信息（变更）
- 部分取消申请
- 全部取消申请
- 计算并扣除手续费
- 计算退款金额

### 4.7 财务管理模块
- 每日支付记录查询
- 按日期导出支付数据（Excel格式）
- 订金/余款统计
- 对账功能

### 4.8 文档打印模块
- 旅游确认书打印
- 订金收据打印
- 余款交款单打印

---

## 5. 前后端接口设计

### 5.1 认证接口
- `POST /api/auth/login` - 员工登录
- `POST /api/auth/logout` - 退出登录
- `GET /api/auth/current` - 获取当前登录信息

### 5.2 旅游团管理接口
- `GET /api/tour-groups` - 获取旅游团列表
- `GET /api/tour-groups/{id}` - 获取旅游团详情
- `POST /api/tour-groups` - 新增旅游团
- `PUT /api/tour-groups/{id}` - 修改旅游团
- `DELETE /api/tour-groups/{id}` - 删除旅游团

### 5.3 申请管理接口
- `GET /api/applications` - 获取申请列表
- `GET /api/applications/{id}` - 获取申请详情
- `POST /api/applications` - 新建申请
- `PUT /api/applications/{id}` - 修改申请
- `POST /api/applications/{id}/deposit` - 记录订金
- `POST /api/applications/{id}/balance` - 记录余款

### 5.4 参加者管理接口
- `GET /api/applications/{id}/participants` - 获取参加者列表
- `POST /api/applications/{id}/participants` - 新增参加者
- `PUT /api/participants/{id}` - 修改参加者
- `DELETE /api/participants/{id}` - 删除参加者

### 5.5 取消/变更接口
- `POST /api/applications/{id}/cancel` - 取消申请
- `POST /api/applications/{id}/partial-cancel` - 部分取消

### 5.6 财务报表接口
- `GET /api/reports/daily-payments` - 每日支付报表
- `GET /api/reports/export` - 导出Excel

### 5.7 文档打印接口
- `GET /api/documents/confirmation/{id}` - 旅游确认书
- `GET /api/documents/receipt/{id}` - 订金收据
- `GET /api/documents/balance-notice/{id}` - 余款交款单

---

## 6. 项目结构

```
tourism-management/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/tourism/
│       │       ├── TourismApplication.java
│       │       ├── config/
│       │       │   └── WebConfig.java
│       │       ├── controller/
│       │       │   ├── AuthController.java
│       │       │   ├── TourGroupController.java
│       │       │   ├── ApplicationController.java
│       │       │   ├── ParticipantController.java
│       │       │   ├── PaymentController.java
│       │       │   ├── CancelController.java
│       │       │   └── ReportController.java
│       │       ├── service/
│       │       │   ├── AuthService.java
│       │       │   ├── TourGroupService.java
│       │       │   ├── ApplicationService.java
│       │       │   ├── ParticipantService.java
│       │       │   ├── PaymentService.java
│       │       │   └── CancelService.java
│       │       ├── mapper/
│       │       │   ├── EmployeeMapper.java
│       │       │   ├── TourGroupMapper.java
│       │       │   ├── ApplicationMapper.java
│       │       │   ├── ParticipantMapper.java
│       │       │   ├── PaymentRecordMapper.java
│       │       │   └── CancelRecordMapper.java
│       │       ├── entity/
│       │       │   ├── Employee.java
│       │       │   ├── TourGroup.java
│       │       │   ├── TourApplication.java
│       │       │   ├── Participant.java
│       │       │   ├── PaymentRecord.java
│       │       │   └── CancelRecord.java
│       │       └── util/
│       │           └── CalculationUtil.java
│       └── resources/
│           ├── application.yml
│           ├── mapper/
│           │   ├── EmployeeMapper.xml
│           │   ├── TourGroupMapper.xml
│           │   ├── ApplicationMapper.xml
│           │   ├── ParticipantMapper.xml
│           │   ├── PaymentRecordMapper.xml
│           │   └── CancelRecordMapper.xml
│           └── static/
│               ├── index.html
│               ├── login.html
│               ├── css/
│               ├── js/
│               └── pages/
├── sql/
│   └── init.sql
├── pom.xml
└── README.md
```

---

## 7. 验收标准

### 7.1 功能验收
- [ ] 员工可以登录系统，根据角色显示不同菜单
- [ ] 可以进行旅游团的增删改查操作
- [ ] 可以创建旅游申请，系统自动校验截止日期和人数限额
- [ ] 系统根据距出发日期自动计算订金比例
- [ ] 可以录入和修改参加者信息
- [ ] 可以记录订金和余款支付
- [ ] 可以处理申请取消，系统自动计算手续费和退款
- [ ] 可以导出每日支付报表
- [ ] 可以打印旅游确认书和交款单

### 7.2 技术验收
- [ ] 后端使用Spring Boot + Spring MVC + MyBatis
- [ ] 前端使用HTML + CSS + JavaScript + Bootstrap
- [ ] 数据库使用MySQL 8.0
- [ ] 前后端完全分离，通过REST API通信
- [ ] 包含完整的数据库初始化SQL脚本
- [ ] 项目结构清晰，分层明确
