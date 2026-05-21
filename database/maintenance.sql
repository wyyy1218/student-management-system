-- Recreate the courses table to ensure the schema is up-to-date.
-- WARNING: This will delete all existing data in the courses table.

DROP TABLE IF EXISTS courses;

CREATE TABLE courses (
    course_id INT PRIMARY KEY AUTO_INCREMENT,
    course_code VARCHAR(20) UNIQUE NOT NULL COMMENT '课程代码',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    credit INT NOT NULL COMMENT '学分',
    teacher_id INT NOT NULL COMMENT '授课教师ID',
    description TEXT COMMENT '课程描述',
    capacity INT DEFAULT 0 COMMENT '选课容量',
    enrolled_count INT DEFAULT 0 COMMENT '已选人数',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (teacher_id) REFERENCES users(user_id) ON DELETE RESTRICT,
    INDEX idx_course_code (course_code),
    INDEX idx_teacher_id (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';
