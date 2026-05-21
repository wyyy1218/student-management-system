# 数据库文件说明

## 文件结构

```
database/
├── schema.sql          # 数据库表结构定义（11张表）
├── data.sql            # 初始示例数据（精简版）
├── maintenance.sql     # 数据库维护脚本（清理重复数据、修复约束等）
└── README.md           # 本文件
```

## 文件说明

### 1. schema.sql
数据库表结构定义文件，包含以下11张表：
- `users` - 用户表（管理员、教师、学生、家长）
- `classes` - 班级表
- `students` - 学生表
- `courses` - 课程表
- `enrollments` - 选课表
- `grades` - 成绩表（已添加唯一约束，防止重复）
- `attendance` - 考勤表
- `leave_applications` - 请假表
- `reward_punishments` - 奖励处分表
- `parents` - 家长表
- `notifications` - 通知表

### 2. data.sql
初始示例数据文件，包含：
- 1个管理员账户
- 2个教师账户
- 5个学生账户
- 3个班级
- 5门课程
- 必要的选课、成绩、考勤、请假、奖励处分等示例数据

**注意**：此文件仅包含必要的示例数据，用于系统测试和演示。生产环境请根据实际需求添加数据。

### 3. maintenance.sql
数据库维护脚本，包含：
- 清理重复成绩记录
- 添加唯一约束
- 数据完整性检查
- 清理过期数据（可选）

## 数据库初始化步骤

### 方法1：在MySQL客户端中直接执行（推荐）

```sql
-- 打开MySQL客户端
mysql -u root -p

-- 然后执行以下命令（使用相对路径，需要在项目根目录下执行）
source database/schema.sql;
source database/data.sql;
```

**注意**：如果使用相对路径不工作，可以使用绝对路径（Windows路径需要转换为正斜杠）：
```sql
source D:/2025-2026 S1/软件工程/实验/StudentManagementSystem/database/schema.sql;
source D:/2025-2026 S1/软件工程/实验/StudentManagementSystem/database/data.sql;
```

### 方法2：PowerShell命令（Windows）

```powershell
# 1. 创建数据库和表结构
Get-Content database\schema.sql | mysql -u root -p

# 2. 导入初始数据
Get-Content database\data.sql | mysql -u root -p
```

### 方法3：CMD命令（Windows）

```cmd
# 1. 创建数据库和表结构
mysql -u root -p < database\schema.sql

# 2. 导入初始数据
mysql -u root -p < database\data.sql
```

### 方法4：Linux/Mac Bash

```bash
# 1. 创建数据库和表结构
mysql -u root -p < database/schema.sql

# 2. 导入初始数据
mysql -u root -p < database/data.sql
```

## 数据库维护

### MySQL客户端（推荐）

```sql
-- 1. 备份现有数据库（重要！）
-- 退出MySQL客户端，在命令行执行：
-- mysqldump -u root -p sms_db > sms_db_backup.sql

-- 2. 执行维护脚本
source database/maintenance.sql;
```

### PowerShell命令

```powershell
# 1. 备份现有数据库（重要！）
$date = Get-Date -Format "yyyyMMdd"
mysqldump -u root -p sms_db > "sms_db_backup_$date.sql"

# 2. 执行维护脚本
Get-Content database\maintenance.sql | mysql -u root -p
```

## 默认账户信息

所有账户的默认密码都是：`123456`

- **管理员**：`admin`
- **教师**：`teacher1`, `teacher2`
- **学生**：`student001` ~ `student005`
- **家长**：`parent001` ~ `parent003`

## 注意事项

1. **执行前备份**：执行任何数据库操作前，请务必备份数据库
2. **唯一约束**：`grades` 表已添加唯一约束，确保每个选课记录只有一条成绩记录
3. **数据清理**：如果发现重复数据，请使用 `maintenance.sql` 中的脚本清理
4. **字符集**：数据库使用 `utf8mb4` 字符集，支持中文和emoji

## 常见问题

### Q: 如何清理重复的成绩记录？
A: 执行 `maintenance.sql` 中的清理脚本，或手动执行：
```sql
DELETE g1 FROM grades g1
INNER JOIN grades g2
WHERE g1.enrollment_id = g2.enrollment_id
AND g1.grade_id < g2.grade_id
AND (
    g1.grade_date < g2.grade_date
    OR (g1.grade_date = g2.grade_date AND g1.created_time < g2.created_time)
);
```

### Q: 如何添加更多测试数据？
A: 可以修改 `data.sql` 文件，添加更多INSERT语句，或通过系统界面添加。

### Q: 数据库连接配置在哪里？
A: 后端配置文件：`src/main/resources/application.yml`

### Q: PowerShell中无法使用 `<` 重定向？
A: PowerShell不支持 `<` 重定向，请使用以下方法之一：
1. 在MySQL客户端中使用 `source` 命令（推荐）：`source database/schema.sql;`
2. 使用 `Get-Content` 管道：`Get-Content database\schema.sql | mysql -u root -p`
3. 使用CMD命令：`mysql -u root -p < database\schema.sql`

