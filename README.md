# 学生管理系统 (Student Management System)

## 项目简介

这是一个基于Spring Boot 2.7 + Vue 3 + Element Plus + MySQL 8.0的Web全栈学生管理系统。

## 技术栈

### 后端
- Spring Boot 2.7.18
- Spring Security + JWT 认证
- MyBatis Plus 3.5.3.1
- MySQL 8.0
- Maven
- JDK 11

### 前端
- Vue 3.3.4
- Element Plus 2.4.4
- Vue Router 4.2.5
- Pinia 2.1.6
- Axios 1.6.2
- Vite 5.0.8

## 项目结构

```
StudentManagementSystem/
├── src/                    # Spring Boot后端
│   └── main/
│       ├── java/com/sms/
│       │   ├── controller/     # REST API控制器
│       │   ├── service/        # 业务逻辑层
│       │   ├── mapper/         # 数据访问层
│       │   ├── entity/         # 实体类
│       │   ├── dto/            # 数据传输对象
│       │   ├── config/         # 配置类
│       │   ├── security/       # 安全配置
│       │   └── common/         # 通用类
│       └── resources/
│           └── application.yml
├── frontend/               # Vue 3前端
│   ├── src/
│   │   ├── api/             # API接口
│   │   ├── components/      # 可复用组件
│   │   ├── views/           # 页面组件
│   │   ├── router/          # 路由配置
│   │   ├── store/           # 状态管理
│   │   └── layouts/         # 布局组件
│   ├── package.json
│   └── vite.config.js
└── database/               # 数据库脚本
    ├── schema.sql          # 表结构
    └── data.sql           # 初始数据
```

## 快速开始

### 1. 数据库配置

1. 创建MySQL数据库
2. 执行 `database/schema.sql` 创建表结构
3. 执行 `database/data.sql` 导入初始数据

### 2. 后端启动

1. 修改 `src/main/resources/application.yml` 中的数据库连接信息
2. 运行 `SmsApplication.java` 或使用Maven命令：
   ```bash
   mvn spring-boot:run
   ```
3. 后端服务将在 `http://localhost:8080` 启动

### 3. 前端启动

1. 进入前端目录：
   ```bash
   cd frontend
   ```
2. 安装依赖：
   ```bash
   npm install
   ```
3. 启动开发服务器：
   ```bash
   npm run dev
   ```
4. 前端服务将在 `http://localhost:8081` 启动

## 默认账号

- 管理员：`admin` / `123456`
- 教师：`teacher1` / `123456`
- 学生：`student001` / `123456`

## 功能模块

### 已实现
- ✅ 用户认证与JWT登录
- ✅ 学生信息管理（增删改查、搜索、分页）
- ✅ 班级管理（增删改查）
- ✅ 课程管理（增删改查、搜索、分页）
- ✅ 选课管理（学生选课、批量选课）
- ✅ 成绩管理（录入、批量录入、查询、自动计算总评）
- ✅ 考勤管理（记录考勤、批量记录、查询）
- ✅ 请假审批（提交申请、审批流程）
- ✅ 奖励处分管理（增删改查）
- ✅ 数据统计报表（总体统计、成绩分布、班级统计）
- ✅ 前端完整布局和路由

## API接口

### 认证接口
- `POST /api/auth/login` - 用户登录

### 学生管理接口
- `GET /api/students/page` - 分页查询学生
- `GET /api/students/{id}` - 查询学生详情
- `POST /api/students` - 添加学生
- `PUT /api/students` - 更新学生信息
- `DELETE /api/students/{id}` - 删除学生
- `GET /api/students/class/{classId}` - 根据班级查询学生

### 班级管理接口
- `GET /api/classes` - 获取所有班级
- `GET /api/classes/{id}` - 查询班级详情
- `POST /api/classes` - 添加班级
- `PUT /api/classes` - 更新班级
- `DELETE /api/classes/{id}` - 删除班级

### 课程管理接口
- `GET /api/courses/page` - 分页查询课程
- `GET /api/courses` - 获取所有课程
- `GET /api/courses/{id}` - 查询课程详情
- `POST /api/courses` - 添加课程
- `PUT /api/courses` - 更新课程
- `DELETE /api/courses/{id}` - 删除课程

### 选课管理接口
- `POST /api/enrollments` - 学生选课
- `POST /api/enrollments/batch` - 批量选课
- `GET /api/enrollments/course/{courseId}` - 查询课程选课学生
- `GET /api/enrollments/student/{studentId}` - 查询学生选课

### 成绩管理接口
- `POST /api/grades` - 录入成绩
- `POST /api/grades/batch` - 批量录入成绩
- `GET /api/grades/page` - 分页查询成绩
- `GET /api/grades/student/{studentId}` - 查询学生成绩

### 考勤管理接口
- `POST /api/attendance` - 记录考勤
- `POST /api/attendance/batch` - 批量记录考勤
- `GET /api/attendance/page` - 分页查询考勤
- `GET /api/attendance/sheet` - 获取考勤表

### 请假管理接口
- `POST /api/leave-applications` - 提交请假申请
- `POST /api/leave-applications/{id}/approve` - 审批请假申请
- `GET /api/leave-applications/page` - 分页查询请假申请
- `GET /api/leave-applications/{id}` - 查询请假申请详情

### 奖励处分管理接口
- `GET /api/reward-punishments/page` - 分页查询奖励处分
- `GET /api/reward-punishments/{id}` - 查询奖励处分详情
- `POST /api/reward-punishments` - 添加奖励处分记录
- `PUT /api/reward-punishments` - 更新奖励处分记录
- `DELETE /api/reward-punishments/{id}` - 删除奖励处分记录

### 统计报表接口
- `GET /api/statistics/overall` - 获取总体统计

## 开发规范

- 后端遵循Java开发规范，使用Lombok简化代码
- 前端使用Composition API
- 数据库表名小写蛇形命名
- API采用RESTful风格

## 许可证

MIT License

