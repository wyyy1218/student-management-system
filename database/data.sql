-- 学生管理系统初始数据
-- 注意：密码使用BCrypt加密，默认密码为：123456
-- 此文件包含必要的示例数据，用于系统测试和演示

USE sms_db;

-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 清空旧数据以避免重复
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE attendance;
TRUNCATE TABLE enrollments;
TRUNCATE TABLE grades;
TRUNCATE TABLE leave_applications;
TRUNCATE TABLE parents;
TRUNCATE TABLE reward_punishments;
TRUNCATE TABLE students;
TRUNCATE TABLE courses;
TRUNCATE TABLE classes;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 1. 用户数据
-- ============================================

-- 插入管理员用户 (密码: 123456)
INSERT INTO users (user_id, username, password, role, email, phone, is_active) VALUES
(1, 'admin', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'admin', 'admin@sms.edu', '13800000001', TRUE);

-- 插入教师用户 (密码: 123456)
INSERT INTO users (user_id, username, password, role, email, phone, is_active) VALUES
(2, 'teacher1', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'teacher', 'teacher1@sms.edu', '13800000002', TRUE),
(3, 'teacher2', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'teacher', 'teacher2@sms.edu', '13800000003', TRUE);

-- 插入学生用户 (密码: 123456) - 20名学生
INSERT INTO users (user_id, username, password, role, email, phone, is_active) VALUES
(4, 'student001', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student001@sms.edu', '13800000101', TRUE),
(5, 'student002', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student002@sms.edu', '13800000102', TRUE),
(6, 'student003', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student003@sms.edu', '13800000103', TRUE),
(7, 'student004', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student004@sms.edu', '13800000104', TRUE),
(8, 'student005', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student005@sms.edu', '13800000105', TRUE),
(9, 'student006', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student006@sms.edu', '13800000106', TRUE),
(10, 'student007', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student007@sms.edu', '13800000107', TRUE),
(11, 'student008', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student008@sms.edu', '13800000108', TRUE),
(12, 'student009', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student009@sms.edu', '13800000109', TRUE),
(13, 'student010', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student010@sms.edu', '13800000110', TRUE),
(14, 'student011', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student011@sms.edu', '13800000111', TRUE),
(15, 'student012', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student012@sms.edu', '13800000112', TRUE),
(16, 'student013', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student013@sms.edu', '13800000113', TRUE),
(17, 'student014', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student014@sms.edu', '13800000114', TRUE),
(18, 'student015', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student015@sms.edu', '13800000115', TRUE),
(19, 'student016', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student016@sms.edu', '13800000116', TRUE),
(20, 'student017', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student017@sms.edu', '13800000117', TRUE),
(21, 'student018', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student018@sms.edu', '13800000118', TRUE),
(22, 'student019', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student019@sms.edu', '13800000119', TRUE),
(23, 'student020', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'student', 'student020@sms.edu', '13800000120', TRUE);

-- 插入家长用户 (密码: 123456)
INSERT INTO users (user_id, username, password, role, email, phone, is_active) VALUES
(24, 'parent001', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'parent', 'parent001@example.com', '13900000101', TRUE),
(25, 'parent002', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'parent', 'parent002@example.com', '13900000102', TRUE),
(26, 'parent003', '$2a$10$jMyHb6QMkovYSkeI8sG6lePwBWAmyv8sehOkCvngFRvGosWwhWbXm', 'parent', 'parent003@example.com', '13900000103', TRUE);

-- ============================================
-- 2. 班级数据
-- ============================================

INSERT INTO classes (class_id, class_name, grade, head_teacher_id) VALUES
(1, '计算机1班', '2023级', 2),
(2, '计算机2班', '2023级', 3),
(3, '软件工程1班', '2024级', 2),
(4, '网络安全1班', '2024级', 3);

-- ============================================
-- 3. 学生数据
-- ============================================

INSERT INTO students (student_id, student_number, name, gender, age, class_id, guardian_contact, home_address) VALUES
-- 计算机1班 (6人)
(4, '2023001', '张三', '男', 20, 1, '13900000001', '北京市朝阳区建国路1号'),
(5, '2023002', '李四', '女', 19, 1, '13900000002', '北京市海淀区中关村大街2号'),
(6, '2023003', '王五', '男', 20, 1, '13900000003', '北京市西城区复兴门内大街3号'),
(7, '2023004', '赵六', '女', 19, 1, '13900000004', '北京市东城区王府井大街4号'),
(8, '2023005', '孙七', '男', 21, 1, '13900000005', '北京市丰台区南四环西路5号'),
(9, '2023006', '周八', '女', 20, 1, '13900000006', '北京市石景山区石景山路6号'),
-- 计算机2班 (5人)
(10, '2023007', '吴九', '男', 21, 2, '13900000007', '上海市浦东新区世纪大道7号'),
(11, '2023008', '郑十', '女', 20, 2, '13900000008', '上海市徐汇区肇嘉浜路8号'),
(12, '2023009', '钱十一', '男', 19, 2, '13900000009', '上海市长宁区延安西路9号'),
(13, '2023010', '陈十二', '女', 20, 2, '13900000010', '上海市静安区南京西路10号'),
(14, '2023011', '朱十三', '男', 21, 2, '13900000011', '上海市黄浦区外滩中山东一路11号'),
-- 软件工程1班 (5人)
(15, '2024001', '林十四', '男', 19, 3, '13900000012', '广州市天河区体育西路12号'),
(16, '2024002', '黄十五', '女', 18, 3, '13900000013', '广州市越秀区中山五路13号'),
(17, '2024003', '马十六', '男', 19, 3, '13900000014', '广州市荔湾区上下九步行街14号'),
(18, '2024004', '高十七', '女', 18, 3, '13900000015', '广州市白云区机场路15号'),
(19, '2024005', '梁十八', '男', 19, 3, '13900000016', '广州市海珠区新港中路16号'),
-- 网络安全1班 (4人)
(20, '2024006', '宋十九', '女', 18, 4, '13900000017', '深圳市南山区科技南路17号'),
(21, '2024007', '叶二十', '男', 19, 4, '13900000018', '深圳市福田区福华路18号'),
(22, '2024008', '唐廿一', '女', 18, 4, '13900000019', '深圳市罗湖区深南东路19号'),
(23, '2024009', '韩廿二', '男', 19, 4, '13900000020', '深圳市宝安区创业一路20号');

-- ============================================
-- 4. 课程数据
-- ============================================

INSERT INTO courses (course_id, course_code, course_name, credit, teacher_id, description) VALUES
(1, 'CS101', 'Java程序设计', 4, 2, 'Java基础编程课程'),
(2, 'CS102', '数据库原理', 3, 2, '数据库设计与应用'),
(3, 'CS201', 'Web开发技术', 4, 3, '前端与后端Web开发'),
(4, 'CS202', '软件工程', 3, 3, '软件工程理论与实践'),
(5, 'CS103', '数据结构与算法', 4, 2, '数据结构与算法基础'),
(6, 'SEC101', '网络安全导论', 3, 3, '网络安全基础概念与技术');

-- ============================================
-- 5. 选课数据
-- ============================================

INSERT INTO enrollments (enrollment_id, student_id, course_id, enrollment_date, status) VALUES
-- 计算机1班学生选课
(1, 4, 1, '2024-09-01', '在读'), (2, 4, 2, '2024-09-01', '在读'),
(3, 5, 1, '2024-09-01', '在读'), (4, 5, 5, '2024-09-01', '在读'),
(5, 6, 1, '2024-09-01', '在读'), (6, 6, 2, '2024-09-01', '在读'),
(7, 7, 2, '2024-09-01', '在读'), (8, 7, 5, '2024-09-01', '在读'),
(9, 8, 1, '2024-09-01', '在读'), (10, 8, 2, '2024-09-01', '在读'),
(11, 9, 1, '2024-09-01', '在读'), (12, 9, 5, '2024-09-01', '在读'),
-- 计算机2班学生选课
(13, 10, 3, '2024-09-01', '在读'), (14, 10, 4, '2024-09-01', '在读'),
(15, 11, 3, '2024-09-01', '在读'), (16, 11, 4, '2024-09-01', '在读'),
(17, 12, 3, '2024-09-01', '在读'), (18, 12, 4, '2024-09-01', '在读'),
(19, 13, 3, '2024-09-01', '在读'), (20, 13, 4, '2024-09-01', '在读'),
(21, 14, 3, '2024-09-01', '在读'), (22, 14, 4, '2024-09-01', '在读'),
-- 软件工程1班学生选课
(23, 15, 4, '2025-09-01', '在读'), (24, 15, 5, '2025-09-01', '在读'),
(25, 16, 4, '2025-09-01', '在读'), (26, 16, 1, '2025-09-01', '在读'),
(27, 17, 4, '2025-09-01', '在读'), (28, 17, 2, '2025-09-01', '在读'),
(29, 18, 4, '2025-09-01', '在读'), (30, 18, 3, '2025-09-01', '在读'),
(31, 19, 4, '2025-09-01', '在读'), (32, 19, 5, '2025-09-01', '在读'),
-- 网络安全1班学生选课
(33, 20, 6, '2025-09-01', '在读'), (34, 20, 2, '2025-09-01', '在读'),
(35, 21, 6, '2025-09-01', '在读'), (36, 21, 5, '2025-09-01', '在读'),
(37, 22, 6, '2025-09-01', '在读'), (38, 22, 1, '2025-09-01', '在读'),
(39, 23, 6, '2025-09-01', '在读'), (40, 23, 3, '2025-09-01', '在读');

-- ============================================
-- 6. 成绩数据
-- ============================================

INSERT INTO grades (enrollment_id, exam_score, usual_score, total_score, grade_date) VALUES
(1, 85.00, 90.00, 86.50, '2025-01-15'),
(2, 78.00, 85.00, 80.10, '2025-01-15'),
(3, 92.00, 95.00, 92.90, '2025-01-15'),
(4, 88.00, 90.00, 88.60, '2025-01-15'),
(5, 81.00, 84.00, 81.90, '2025-01-16'),
(6, 74.00, 88.00, 78.20, '2025-01-16'),
(7, 89.00, 91.00, 89.60, '2025-01-16'),
(8, 83.00, 85.00, 83.60, '2025-01-16'),
(9, 95.00, 92.00, 94.10, '2025-01-16'),
(10, 87.00, 88.00, 87.30, '2025-01-16'),
(11, 68.00, 75.00, 70.90, '2025-01-17'),
(12, 90.00, 93.00, 90.90, '2025-01-17'),
(13, 75.00, 80.00, 76.50, '2025-01-15'),
(14, 82.00, 88.00, 83.80, '2025-01-15'),
(15, 84.00, 82.00, 83.40, '2025-01-17'),
(16, 79.00, 88.00, 82.90, '2025-01-17'),
(17, 91.00, 86.00, 89.50, '2025-01-17'),
(18, 85.00, 87.00, 85.60, '2025-01-17'),
(19, 77.00, 83.00, 78.80, '2025-01-18'),
(20, 88.00, 90.00, 88.60, '2025-01-18'),
(23, 81.00, 86.00, 82.50, '2025-01-18'),
(24, 93.00, 95.00, 93.60, '2025-01-18'),
(25, 72.00, 80.00, 74.40, '2025-01-19'),
(26, 86.00, 84.00, 85.40, '2025-01-19'),
(33, 78.00, 82.00, 79.20, '2025-01-19'),
(34, 90.00, 88.00, 89.40, '2025-01-19');

-- ============================================
-- 7. 考勤数据
-- ============================================

INSERT INTO attendance (student_id, course_id, attendance_date, status, notes) VALUES
(4, 1, '2025-11-10', '出勤', ''),
(4, 1, '2025-11-17', '迟到', '迟到5分钟'),
(5, 1, '2025-11-10', '出勤', ''),
(15, 4, '2025-11-11', '请假', '病假'),
(20, 6, '2025-11-12', '缺席', '未说明原因');

-- ============================================
-- 8. 请假数据
-- ============================================

INSERT INTO leave_applications (student_id, start_date, end_date, reason, status, approved_by, approved_time) VALUES
(15, '2025-11-11', '2025-11-12', '急性肠胃炎，需要就医', '已批准', 2, '2025-11-11 08:30:00'),
(18, '2025-11-20', '2025-11-21', '参加全国大学生程序设计竞赛', '待审批', NULL, NULL),
(22, '2025-11-15', '2025-11-15', '个人原因，希望提前回家', '已拒绝', 3, '2025-11-14 17:00:00');

-- ============================================
-- 9. 奖励处分数据
-- ============================================

INSERT INTO reward_punishments (student_id, type, title, description, issue_date, issued_by) VALUES
(5, '奖励', '优秀学干', '担任班级学习委员，工作认真负责', '2025-10-15', 2),
(17, '奖励', '竞赛一等奖', '在省级编程竞赛中获得一等奖', '2025-11-01', 2),
(21, '处分', '上课玩手机', '在网络安全导论课上玩手机，给予警告处分', '2025-10-20', 3);

-- ============================================
-- 10. 家长数据
-- ============================================

INSERT INTO parents (parent_id, student_id, relationship, workplace) VALUES
(24, 4, '父亲', '北京市某科技公司'),
(25, 5, '母亲', '北京市某医院'),
(26, 6, '父亲', '北京市某教育机构');
