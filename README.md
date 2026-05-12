# 武汉旅行社旅游业务管理系统


这是dev分支的测试内容！！！
## 项目简介

本系统是武汉旅行社旅游业务管理系统，实现旅游业务的数字化全流程管理，包括旅游团管理、报名申请、参加者信息管理、收款管理、取消变更和财务报表等功能。

## 技术栈

- **后端**：Java Spring Boot 2.7 + Spring MVC + MyBatis
- **数据库**：MySQL 8.0
- **前端**：HTML5 + CSS3 + JavaScript + Bootstrap 5
- **架构**：前后端分离

## 项目结构

```
tourism-management/
├── src/main/java/com/tourism/
│   ├── TourismApplication.java          # Spring Boot启动类
│   ├── config/
│   │   └── WebConfig.java                # Web配置(CORS等)
│   ├── controller/
│   │   ├── AuthController.java           # 认证控制器
│   │   ├── TourGroupController.java       # 旅游团控制器
│   │   ├── ApplicationController.java     # 申请控制器
│   │   ├── ParticipantController.java      # 参加者控制器
│   │   ├── PaymentController.java         # 支付控制器
│   │   ├── CancelController.java           # 取消控制器
│   │   ├── ReportController.java          # 报表控制器
│   │   └── DocumentController.java        # 文档控制器
│   ├── service/
│   │   ├── AuthService.java               # 认证服务
│   │   ├── TourGroupService.java          # 旅游团服务
│   │   ├── ApplicationService.java        # 申请服务
│   │   ├── ParticipantService.java        # 参加者服务
│   │   ├── PaymentService.java            # 支付服务
│   │   └── CancelService.java             # 取消服务
│   ├── mapper/
│   │   ├── EmployeeMapper.java
│   │   ├── TourGroupMapper.java
│   │   ├── TourApplicationMapper.java
│   │   ├── ParticipantMapper.java
│   │   ├── PaymentRecordMapper.java
│   │   └── CancelRecordMapper.java
│   ├── entity/
│   │   ├── Employee.java
│   │   ├── TourGroup.java
│   │   ├── TourApplication.java
│   │   ├── Participant.java
│   │   ├── PaymentRecord.java
│   │   └── CancelRecord.java
│   └── util/
│       └── CalculationUtil.java            # 计算工具类
├── src/main/resources/
│   ├── application.yml                     # 应用配置
│   ├── mapper/*.xml                       # MyBatis映射文件
│   └── static/
│       ├── login.html                     # 登录页面
│       └── index.html                     # 主页面
├── sql/
│   └── init.sql                           # 数据库初始化脚本
├── pom.xml                                # Maven配置
└── README.md                              # 项目说明
```

## 快速开始

### 1. 环境要求

- JDK 11+
- MySQL 8.0
- Maven 3.6+

### 2. 数据库初始化

1. 登录MySQL：
```bash
mysql -u root -p
```

2. 执行数据库初始化脚本：
```bash
source d:/lvyou/sql/init.sql
```

或：
```bash
mysql -u root -p < d:/lvyou/sql/init.sql
```

### 3. 修改数据库配置

编辑 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/tourism_management?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your_username
    password: your_password
```

### 4. 编译运行

```bash
cd d:/lvyou
mvn clean install
mvn spring-boot:run
```

### 5. 访问系统

打开浏览器访问：`http://localhost:8080/login.html`

## 默认账号

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | admin123 | 管理员 |
| reception1 | reception123 | 接待 |
| finance1 | finance123 | 财务 |
| collection1 | collection123 | 催款 |

## 功能模块

### 1. 工作台
- 系统数据统计概览
- 最新申请列表

### 2. 旅游团管理
- 旅游团列表（按状态筛选）
- 新增/编辑旅游团
- 旅游团状态管理

### 3. 旅游申请
- 申请列表（按支付状态筛选）
- 创建新申请（自动校验截止日期和人数限额）
- 订金自动计算（根据距出发日期计算比例）

### 4. 参加者管理
- 参加者列表查询
- 添加/编辑/删除参加者
- 批量导入参加者

### 5. 收款管理
- 订金记录
- 余款记录
- 支付记录查询

### 6. 取消/变更
- 部分取消（按比例计算手续费）
- 全部取消（自动计算退款金额）

### 7. 财务报表
- 每日支付记录查询
- 日期范围统计
- Excel导出功能

### 8. 文档打印
- 旅游确认书
- 订金收据
- 余款交款单

## 业务规则

### 订金计算规则
| 距出发日期 | 订金比例 |
|------------|----------|
| ≥2个月(60天) | 10% |
| ≥1个月且<2个月 | 20% |
| <1个月 | 全款 |

### 取消手续费规则
| 取消时间 | 手续费比例 |
|----------|------------|
| 1个月以上 | 0% |
| 1个月到10天 | 20% |
| 10天到1天 | 50% |
| 出发当天 | 100% |

## 角色权限

| 角色 | 可用功能 |
|------|----------|
| 管理员 | 全部功能 |
| 接待 | 旅游团管理、旅游申请、参加者管理 |
| 催款 | 参加者管理、取消/变更 |
| 财务 | 财务报表 |

## 数据库表说明

- `employee` - 员工表
- `tour_group` - 旅游团表
- `tour_application` - 旅游申请表
- `participant` - 参加者表
- `payment_record` - 支付记录表
- `cancel_record` - 取消记录表

## 注意事项

1. 首次使用请先初始化数据库
2. 确保MySQL服务已启动
3. 确认JDK和Maven环境已配置
4. 如遇到端口冲突，修改 `application.yml` 中的 `server.port`
