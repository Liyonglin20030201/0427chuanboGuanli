# 船舶信息管理系统

一个基于Web的船舶信息管理系统，采用前后端分离架构。

## 技术栈

### 后端
- Spring Boot 2.7.18
- Spring Security (JWT认证)
- Spring Data JPA
- MySQL 8.0+
- JJWT (JSON Web Token)
- Lombok
- SpringDoc OpenAPI (Swagger UI)

### 前端
- React 18.2.0
- Ant Design 5.12.0
- React Router 6
- Axios
- Day.js

## 功能模块

### 1. 船舶档案管理
- 船舶基础信息增删改查
- 船舶证书管理
- 证书附件上传

### 2. 动态监控
- 实时展示船舶位置、航速、吃水深度
- 船舶状态管理（航行中、停靠港口、维修保养等）

### 3. 维修保养计划
- 创建维修保养计划
- 自动生成完工提醒
- 周期保养管理

### 4. 证书预警
- 基于有效期自动高亮超期或临期证书
- 证书状态管理（有效、即将过期、已过期）

### 5. 船员指派
- 船员信息管理
- 船舶与船员关联
- 记录职务与上船时间

### 6. 航行日志记录
- 进出港时间记录
- 装载货物信息
- 操作事件记录

### 7. 用户权限管理
- 基于Spring Security的角色权限控制
- JWT Token认证
- 角色：ADMIN（管理员）、MANAGER（经理）、USER（普通用户）

## 快速开始

### 环境要求
- JDK 1.8+
- Node.js 14+
- MySQL 8.0+
- Maven 3.6+

### 数据库配置

1. 创建数据库并导入初始化脚本：
```bash
mysql -u root -p < database/init.sql
```

2. 修改后端配置文件 `backend/src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ship_management?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password  # 修改为您的密码
```

### 启动后端

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动

API文档地址：http://localhost:8080/swagger-ui.html

### 启动前端

```bash
cd frontend
npm install
npm start
```

前端应用将在 http://localhost:3000 启动

## 默认账号

- 管理员：admin / admin123
- 普通用户：user / user123

## 项目结构

```
0427chuanboGuanli/
├── backend/                    # 后端项目
│   ├── src/main/java/com/ship/management/
│   │   ├── config/            # 配置类
│   │   ├── controller/        # 控制器
│   │   ├── dto/               # 数据传输对象
│   │   ├── entity/            # 实体类
│   │   ├── repository/        # 数据访问层
│   │   ├── security/          # 安全配置
│   │   └── service/           # 业务逻辑层
│   └── pom.xml
├── frontend/                   # 前端项目
│   ├── public/
│   ├── src/
│   │   ├── components/        # 组件
│   │   ├── pages/             # 页面
│   │   ├── utils/             # 工具类
│   │   ├── App.js
│   │   ├── index.js
│   │   └── index.css
│   └── package.json
├── database/                   # 数据库脚本
│   └── init.sql
└── README.md
```

## API接口

### 认证接口
- POST /api/auth/login - 用户登录
- POST /api/auth/register - 用户注册
- GET /api/auth/me - 获取当前用户信息

### 船舶管理接口
- GET /api/ships - 获取船舶列表
- GET /api/ships/{id} - 获取船舶详情
- POST /api/ships - 创建船舶
- PUT /api/ships/{id} - 更新船舶
- DELETE /api/ships/{id} - 删除船舶

### 证书管理接口
- GET /api/certificates/ship/{shipId} - 获取船舶证书列表
- GET /api/certificates/expiring/{days} - 获取即将过期证书
- GET /api/certificates/expired - 获取已过期证书
- POST /api/certificates/ship/{shipId} - 创建证书
- PUT /api/certificates/{id} - 更新证书
- DELETE /api/certificates/{id} - 删除证书

### 动态监控接口
- GET /api/status - 获取所有船舶状态
- GET /api/status/ship/{shipId} - 获取指定船舶状态
- PUT /api/status/ship/{shipId} - 更新船舶状态

### 维修保养接口
- GET /api/maintenance/ship/{shipId} - 获取船舶保养计划
- GET /api/maintenance/upcoming/{days} - 获取即将到期的保养计划
- POST /api/maintenance/ship/{shipId} - 创建保养计划
- PUT /api/maintenance/{id} - 更新保养计划
- PUT /api/maintenance/{id}/complete - 完成保养计划
- DELETE /api/maintenance/{id} - 删除保养计划

### 船员指派接口
- GET /api/crew - 获取船员列表
- GET /api/assignments/ship/{shipId} - 获取船舶船员指派
- POST /api/assignments - 创建船员指派
- PUT /api/assignments/{id} - 更新船员指派
- DELETE /api/assignments/{id} - 删除船员指派

### 航行日志接口
- GET /api/voyage-logs - 获取航行日志列表
- GET /api/voyage-logs/ship/{shipId} - 获取船舶航行日志
- POST /api/voyage-logs/ship/{shipId} - 创建航行日志
- PUT /api/voyage-logs/{id} - 更新航行日志
- DELETE /api/voyage-logs/{id} - 删除航行日志

## 注意事项

1. 首次运行时，系统会自动创建数据库表结构（通过JPA的ddl-auto: update）
2. 默认管理员密码是BCrypt加密的，如需修改请在DataInitializer.java中修改
3. 文件上传目录默认为 ./uploads/，请确保有写入权限

## 开发说明

### 后端开发
- 使用Spring Boot 2.7.x版本（支持JDK 8）
- 使用Spring Data JPA进行数据访问
- 使用Spring Security + JWT进行认证授权

### 前端开发
- 使用React 18 + Ant Design 5
- 使用React Router进行路由管理
- 使用Axios进行HTTP请求
- 使用Day.js处理日期

## 许可证

MIT License