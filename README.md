# 学生管理系统 (Student Management System)

## 项目简介

这是一个基于Spring Boot 2.7 + Vue 3 + Element Plus + MySQL 8.0的Web全栈学生管理系统。系统支持多角色访问，包括管理员、教师、学生和家长四种角色，实现了完整的学生信息管理、课程管理、成绩管理、考勤管理、奖励处分管理和家长联系管理等功能。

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
- Vite 7.2.2

## 项目结构

```
StudentManagementSystem/
├── src/                           # Spring Boot后端
│   ├── main/
│   │   ├── java/com/sms/
│   │   │   ├── controller/        # REST API控制器
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── StudentController.java
│   │   │   │   ├── ClassController.java
│   │   │   │   ├── CourseController.java
│   │   │   │   ├── EnrollmentController.java
│   │   │   │   ├── GradeController.java
│   │   │   │   ├── AttendanceController.java
│   │   │   │   ├── LeaveApplicationController.java
│   │   │   │   ├── RewardPunishmentController.java
│   │   │   │   ├── ParentController.java
│   │   │   │   ├── NotificationController.java
│   │   │   │   ├── UserController.java
│   │   │   │   └── StatisticsController.java
│   │   │   ├── service/           # 业务逻辑层
│   │   │   │   ├── UserService.java
│   │   │   │   ├── StudentService.java
│   │   │   │   ├── ClassService.java
│   │   │   │   ├── CourseService.java
│   │   │   │   ├── EnrollmentService.java
│   │   │   │   ├── GradeService.java
│   │   │   │   ├── AttendanceService.java
│   │   │   │   ├── LeaveApplicationService.java
│   │   │   │   ├── RewardPunishmentService.java
│   │   │   │   ├── ParentService.java
│   │   │   │   ├── NotificationService.java
│   │   │   │   └── StatisticsService.java
│   │   │   ├── mapper/            # 数据访问层（MyBatis Plus）
│   │   │   ├── entity/            # 实体类
│   │   │   ├── dto/               # 数据传输对象
│   │   │   ├── config/            # 配置类
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── WebConfig.java
│   │   │   │   ├── MyBatisPlusConfig.java
│   │   │   │   └── DataSeeder.java
│   │   │   ├── security/          # 安全认证
│   │   │   │   └── JwtAuthenticationFilter.java
│   │   │   ├── exception/         # 异常处理
│   │   │   ├── util/              # 工具类
│   │   │   │   └── JwtUtil.java
│   │   │   ├── common/            # 通用类
│   │   │   └── SmsApplication.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/
├── frontend/                      # Vue 3前端
│   ├── src/
│   │   ├── api/                   # API接口调用
│   │   │   ├── auth.js
│   │   │   ├── student.js
│   │   │   ├── class.js
│   │   │   ├── course.js
│   │   │   ├── enrollment.js
│   │   │   ├── grade.js
│   │   │   ├── attendance.js
│   │   │   ├── leave.js
│   │   │   ├── reward.js
│   │   │   ├── parent.js
│   │   │   ├── notification.js
│   │   │   ├── user.js
│   │   │   ├── statistics.js
│   │   │   └── request.js
│   │   ├── views/                 # 页面组件
│   │   │   ├── Login.vue          # 登录页面
│   │   │   ├── Dashboard.vue      # 管理员仪表盘
│   │   │   ├── Students.vue       # 学生管理
│   │   │   ├── Classes.vue        # 班级管理
│   │   │   ├── Courses.vue        # 课程管理
│   │   │   ├── Enrollment.vue     # 选课管理
│   │   │   ├── Grades.vue         # 成绩管理
│   │   │   ├── GradeStatistics.vue # 成绩统计
│   │   │   ├── Attendance.vue     # 考勤管理
│   │   │   ├── AttendanceStatistics.vue # 考勤统计
│   │   │   ├── LeaveApplications.vue # 请假管理
│   │   │   ├── RewardPunishments.vue # 奖励处分
│   │   │   ├── Parents.vue        # 家长管理
│   │   │   ├── ParentRelation.vue # 家长关系管理
│   │   │   ├── Notifications.vue  # 通知管理
│   │   │   ├── Users.vue          # 用户管理
│   │   │   ├── ParentDashboard.vue # 家长仪表盘
│   │   │   ├── ParentStudentInfo.vue # 家长查看学生信息
│   │   │   ├── ParentGrades.vue   # 家长查看成绩
│   │   │   ├── StudentGrades.vue  # 学生查看成绩
│   │   │   ├── ParentAttendance.vue # 家长查看考勤
│   │   │   ├── ParentRewards.vue  # 家长查看奖励处分
│   │   │   └── ParentNotifications.vue # 家长查看通知
│   │   ├── router/                # 路由配置
│   │   │   └── index.js
│   │   ├── store/                 # 状态管理（Pinia）
│   │   │   └── user.js
│   │   ├── layouts/               # 布局组件
│   │   │   └── MainLayout.vue
│   │   ├── App.vue                # 根组件
│   │   └── main.js                # 入口文件
│   ├── dist/                      # 构建输出目录
│   ├── index.html                 # HTML入口
│   ├── package.json
│   ├── package-lock.json
│   ├── vite.config.js             # Vite配置
│   └── node_modules/              # 依赖包
├── database/                      # 数据库脚本
│   ├── schema.sql                 # 表结构
│   ├── data.sql                   # 初始数据
│   └── maintenance.sql            # 维护脚本
├── pom.xml                        # Maven配置
└── README.md                      # 项目说明文档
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

## 用户角色

系统支持四种用户角色，每种角色具有不同的权限：

### 管理员 (Admin)
- 系统最高权限，可管理所有功能模块
- 用户管理、学生管理、班级管理、课程管理等
- 数据统计和报表查看

### 教师 (Teacher)
- 管理所教班级的学生信息
- 录入和管理课程成绩
- 记录和管理考勤
- 审批学生请假申请
- 记录学生奖励和处分
- 向学生和家长发送通知

### 学生 (Student)
- 查看个人信息
- 选课管理
- 查看个人成绩
- 查看个人考勤记录
- 提交请假申请
- 查看个人奖励处分记录

### 家长 (Parent)
- 查看关联学生的基本信息
- 查看关联学生的成绩和学分情况
- 查看关联学生的考勤和请假记录
- 查看关联学生的奖励和处分记录
- 接收和查看学校发送的通知

## 默认账号

- **管理员**：`admin` / `123456`
- **教师**：`teacher1` / `123456`、`teacher2` / `123456`
- **学生**：`student001` / `123456`、`student002` / `123456` 等（共20个学生账号）
- **家长**：
  - `parent001` / `123456`（关联学生：student001 - 张三）
  - `parent001_m` / `123456`（关联学生：student001 - 张三，母亲）
  - `parent002` / `123456`（关联学生：student002 - 李四）
  - `parent002_f` / `123456`（关联学生：student002 - 李四，父亲）
  - `parent003` / `123456`（关联学生：student003 - 王五）
  - `parent004` / `123456`（关联学生：student004 - 赵六）
  - `parent005` / `123456`（关联学生：student005 - 孙七）
  - `parent006` / `123456`（关联学生：student006 - 周八）
  - `parent007` / `123456`（关联学生：student007 - 吴九）
  - `parent008` / `123456`（关联学生：student008 - 郑十）
  - `parent009` / `123456`（关联学生：student009 - 钱十一）
  - `parent010` / `123456`（关联学生：student010 - 陈十二）

> 注意：部分学生有多个家长账号，用于展示一个学生可以关联多个家长的功能。

## 功能模块

### 已实现功能

#### 核心功能
- ✅ 用户认证与JWT登录
- ✅ 基于角色的访问控制 (RBAC)
- ✅ 多角色权限管理

#### 学生信息管理
- ✅ 学生信息管理（增删改查、搜索、分页、导出）
- ✅ 学生详情查看
- ✅ 学生与班级关联管理

#### 班级管理
- ✅ 班级管理（增删改查）
- ✅ 班主任分配
- ✅ 班级学生统计

#### 课程管理
- ✅ 课程管理（增删改查、搜索、分页）
- ✅ 课程信息维护
- ✅ 课程与教师关联

#### 选课管理
- ✅ 学生选课
- ✅ 批量选课
- ✅ 选课记录查询
- ✅ 课程选课学生列表

#### 成绩管理
- ✅ 成绩录入（单个、批量）
- ✅ 成绩查询和统计
- ✅ 自动计算总评成绩（考试成绩×70% + 平时成绩×30%）
- ✅ 成绩导入导出（Excel）
- ✅ 成绩统计分析
- ✅ 学生成绩查询（学生、家长可查看）

#### 考勤管理
- ✅ 考勤记录（单个、批量）
- ✅ 考勤查询和统计
- ✅ 考勤表生成
- ✅ 出勤率统计
- ✅ 学生考勤查询（学生、家长可查看）

#### 请假管理
- ✅ 请假申请提交
- ✅ 请假审批流程
- ✅ 请假记录查询
- ✅ 学生请假查询（学生、家长可查看）

#### 奖励处分管理
- ✅ 奖励处分记录（增删改查）
- ✅ 奖励处分查询和筛选
- ✅ 学生奖励处分查询（学生、家长可查看）

#### 家长联系管理
- ✅ 家长信息管理（增删改查）
- ✅ 学生-家长关联管理
- ✅ 家长查看关联学生信息
- ✅ 家长查看学生成绩
- ✅ 家长查看学生考勤和请假
- ✅ 家长查看学生奖励处分
- ✅ 家长接收和查看通知

#### 通知管理
- ✅ 通知发送（全体、班级、学生、家长）
- ✅ 通知查询和管理
- ✅ 学生和家长查看个人通知

#### 数据统计
- ✅ 总体数据统计
- ✅ 成绩分布统计
- ✅ 班级统计
- ✅ 考勤统计
- ✅ 成绩统计分析

#### 前端功能
- ✅ 响应式布局设计
- ✅ 多角色菜单和路由
- ✅ 仪表盘（管理员/教师/学生/家长）
- ✅ 数据可视化展示
- ✅ 完整的用户交互体验

## API接口

### 认证接口
- `POST /api/auth/login` - 用户登录

### 学生管理接口
- `GET /api/students/page` - 分页查询学生（管理员、教师）
- `GET /api/students/{id}` - 查询学生详情（所有已登录用户，权限控制）
- `GET /api/students/my-student` - 家长查看关联学生信息（家长）
- `GET /api/students/{id}/detail` - 查询学生详细信息（管理员、教师、学生、家长）
- `POST /api/students` - 添加学生（管理员）
- `PUT /api/students` - 更新学生信息（管理员）
- `DELETE /api/students/{id}` - 删除学生（管理员）
- `GET /api/students/class/{classId}` - 根据班级查询学生
- `GET /api/students/options` - 获取学生下拉选项（管理员、教师）
- `GET /api/students/export` - 导出学生信息（管理员、教师）

### 班级管理接口
- `GET /api/classes` - 获取所有班级
- `GET /api/classes/{id}` - 查询班级详情
- `POST /api/classes` - 添加班级（管理员）
- `PUT /api/classes` - 更新班级（管理员）
- `DELETE /api/classes/{id}` - 删除班级（管理员）

### 课程管理接口
- `GET /api/courses/page` - 分页查询课程
- `GET /api/courses` - 获取所有课程
- `GET /api/courses/{id}` - 查询课程详情
- `POST /api/courses` - 添加课程（管理员）
- `PUT /api/courses` - 更新课程（管理员）
- `DELETE /api/courses/{id}` - 删除课程（管理员）

### 选课管理接口
- `POST /api/enrollments` - 学生选课（学生）
- `POST /api/enrollments/batch` - 批量选课（学生）
- `GET /api/enrollments/course/{courseId}` - 查询课程选课学生
- `GET /api/enrollments/student/{studentId}` - 查询学生选课

### 成绩管理接口
- `POST /api/grades` - 录入成绩（管理员、教师）
- `POST /api/grades/batch` - 批量录入成绩（管理员、教师）
- `GET /api/grades/page` - 分页查询成绩（所有角色，权限控制）
- `GET /api/grades/student/{studentId}` - 查询学生成绩（管理员、教师、学生、家长）
- `GET /api/grades/course/{courseId}` - 查询课程成绩（管理员、教师）
- `GET /api/grades/template` - 下载成绩模板（管理员、教师）
- `POST /api/grades/import` - Excel导入成绩（管理员、教师）
- `GET /api/grades/statistics` - 成绩统计（管理员、教师）

### 考勤管理接口
- `POST /api/attendance` - 记录考勤（管理员、教师）
- `POST /api/attendance/batch` - 批量记录考勤（管理员、教师）
- `GET /api/attendance/page` - 分页查询考勤（所有角色，权限控制）
- `GET /api/attendance/sheet` - 获取考勤表（管理员、教师）

### 请假管理接口
- `POST /api/leave-applications` - 提交请假申请（学生）
- `POST /api/leave-applications/{id}/approve` - 审批请假申请（管理员、教师）
- `GET /api/leave-applications/page` - 分页查询请假申请（所有角色，权限控制）
- `GET /api/leave-applications/{id}` - 查询请假申请详情

### 奖励处分管理接口
- `GET /api/reward-punishments/page` - 分页查询奖励处分（所有角色，权限控制）
- `GET /api/reward-punishments/{id}` - 查询奖励处分详情
- `POST /api/reward-punishments` - 添加奖励处分记录（管理员、教师）
- `PUT /api/reward-punishments` - 更新奖励处分记录（管理员、教师）
- `DELETE /api/reward-punishments/{id}` - 删除奖励处分记录（管理员）

### 家长管理接口
- `GET /api/parents/page` - 分页查询家长（管理员、教师）
- `GET /api/parents/{id}` - 查询家长详情（管理员、教师、家长）
- `GET /api/parents/student/{studentId}` - 根据学生ID查询家长列表（管理员、教师、家长）
- `POST /api/parents` - 添加家长（管理员）
- `PUT /api/parents` - 更新家长信息（管理员）
- `DELETE /api/parents/{id}` - 删除家长（管理员）

### 通知管理接口
- `POST /api/notifications` - 发送通知（管理员、教师）
- `GET /api/notifications/page` - 分页查询通知（管理员、教师）
- `GET /api/notifications/{id}` - 查询通知详情（管理员、教师）
- `GET /api/notifications/my` - 获取我的通知（学生、家长）
- `DELETE /api/notifications/{id}` - 删除通知（管理员）

### 统计报表接口
- `GET /api/statistics/overall` - 获取总体统计（管理员、教师）

## 权限说明

### 数据访问权限
- **管理员**：可访问所有数据
- **教师**：只能访问所教班级/课程的数据
- **学生**：只能访问自己的数据
- **家长**：只能访问关联学生的数据

### 操作权限
- **管理员**：所有增删改查操作
- **教师**：可录入成绩、记录考勤、审批请假、记录奖励处分、发送通知
- **学生**：可提交请假申请、选课，其他为只读
- **家长**：所有操作均为只读

## 开发规范

- 后端遵循Java开发规范，使用Lombok简化代码
- 前端使用Composition API和 `<script setup>` 语法
- 数据库表名小写蛇形命名
- API采用RESTful风格
- 统一使用JWT进行身份认证
- 前后端分离架构，通过RESTful API通信

## 安全特性

- JWT Token认证机制
- 密码BCrypt加密存储
- 基于角色的访问控制 (RBAC)
- 数据范围权限控制
- CORS跨域配置
- SQL注入防护（MyBatis Plus参数化查询）

## 许可证

MIT License
