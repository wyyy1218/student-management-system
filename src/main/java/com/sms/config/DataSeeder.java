package com.sms.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sms.entity.Attendance;
import com.sms.entity.Course;
import com.sms.entity.Enrollment;
import com.sms.entity.Grade;
import com.sms.entity.LeaveApplication;
import com.sms.entity.Notification;
import com.sms.entity.RewardPunishment;
import com.sms.entity.Student;
import com.sms.entity.User;
import com.sms.mapper.AttendanceMapper;
import com.sms.mapper.ClassMapper;
import com.sms.mapper.CourseMapper;
import com.sms.mapper.EnrollmentMapper;
import com.sms.mapper.GradeMapper;
import com.sms.mapper.LeaveApplicationMapper;
import com.sms.mapper.NotificationMapper;
import com.sms.mapper.RewardPunishmentMapper;
import com.sms.mapper.StudentMapper;
import com.sms.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
/*
 * 初始化演示数据，保障各业务模块在首次启动时具备可用示例。
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserMapper userMapper;
    private final ClassMapper classMapper;
    private final StudentMapper studentMapper;
    private final CourseMapper courseMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final GradeMapper gradeMapper;
    private final AttendanceMapper attendanceMapper;
    private final LeaveApplicationMapper leaveApplicationMapper;
    private final RewardPunishmentMapper rewardPunishmentMapper;
    private final NotificationMapper notificationMapper;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserMapper userMapper,
                      ClassMapper classMapper,
                      StudentMapper studentMapper,
                      CourseMapper courseMapper,
                      EnrollmentMapper enrollmentMapper,
                      GradeMapper gradeMapper,
                      AttendanceMapper attendanceMapper,
                      LeaveApplicationMapper leaveApplicationMapper,
                      RewardPunishmentMapper rewardPunishmentMapper,
                      NotificationMapper notificationMapper,
                      PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.classMapper = classMapper;
        this.studentMapper = studentMapper;
        this.courseMapper = courseMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.gradeMapper = gradeMapper;
        this.attendanceMapper = attendanceMapper;
        this.leaveApplicationMapper = leaveApplicationMapper;
        this.rewardPunishmentMapper = rewardPunishmentMapper;
        this.notificationMapper = notificationMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // 避免重复插入：如果已有课程数据，默认认为已经完成初始化
        if (courseMapper.selectCount(null) > 0) {
            return;
        }

        User admin = ensureUser("admin", "admin", "admin@sms.edu", "13800000001");
        User teacher1 = ensureUser("teacher1", "teacher", "teacher1@sms.edu", "13800000002");
        User teacher2 = ensureUser("teacher2", "teacher", "teacher2@sms.edu", "13800000003");
        User stuUser1 = ensureUser("student001", "student", "student001@sms.edu", "13800000101");
        User stuUser2 = ensureUser("student002", "student", "student002@sms.edu", "13800000102");
        User stuUser3 = ensureUser("student003", "student", "student003@sms.edu", "13800000103");

        com.sms.entity.Class classA = ensureClass("计算机1班", "2023级", teacher1.getUserId());
        com.sms.entity.Class classB = ensureClass("网络安全1班", "2023级", teacher2.getUserId());

        Student stu1 = ensureStudent(stuUser1, "2023001", "张三", "男", 20, classA.getClassId(), "13900000001", "杭州市滨江区");
        Student stu2 = ensureStudent(stuUser2, "2023002", "李四", "女", 19, classA.getClassId(), "13900000002", "杭州市上城区");
        Student stu3 = ensureStudent(stuUser3, "2023003", "王五", "男", 20, classB.getClassId(), "13900000003", "杭州市西湖区");

        Course cs101 = ensureCourse("CS101", "数据结构", 3, teacher1.getUserId(), "数据结构与算法基础", 60);
        Course cs102 = ensureCourse("CS102", "操作系统", 4, teacher1.getUserId(), "现代操作系统原理", 60);
        Course cs201 = ensureCourse("CS201", "网络攻防", 3, teacher2.getUserId(), "网络安全攻防实践", 50);

        Enrollment e1 = ensureEnrollment(stu1.getStudentId(), cs101.getCourseId(), LocalDate.of(2025, 9, 1), "在读");
        Enrollment e2 = ensureEnrollment(stu1.getStudentId(), cs102.getCourseId(), LocalDate.of(2025, 9, 1), "在读");
        Enrollment e3 = ensureEnrollment(stu2.getStudentId(), cs101.getCourseId(), LocalDate.of(2025, 9, 1), "在读");
        Enrollment e4 = ensureEnrollment(stu3.getStudentId(), cs201.getCourseId(), LocalDate.of(2025, 9, 1), "在读");

        ensureGrade(e1.getEnrollmentId(), new BigDecimal("85"), new BigDecimal("90"), new BigDecimal("86.5"), LocalDate.of(2025, 1, 15));
        ensureGrade(e2.getEnrollmentId(), new BigDecimal("78"), new BigDecimal("85"), new BigDecimal("80.1"), LocalDate.of(2025, 1, 15));
        ensureGrade(e3.getEnrollmentId(), new BigDecimal("92"), new BigDecimal("95"), new BigDecimal("92.9"), LocalDate.of(2025, 1, 15));

        ensureAttendance(stu1.getStudentId(), cs101.getCourseId(), LocalDate.of(2025, 11, 10), "出勤", "准时到课");
        ensureAttendance(stu1.getStudentId(), cs101.getCourseId(), LocalDate.of(2025, 11, 17), "迟到", "交通拥堵");
        ensureAttendance(stu2.getStudentId(), cs101.getCourseId(), LocalDate.of(2025, 11, 10), "出勤", "");
        ensureAttendance(stu3.getStudentId(), cs201.getCourseId(), LocalDate.of(2025, 11, 11), "请假", "家中有事");

        ensureLeave(stu1.getStudentId(), LocalDate.of(2025, 11, 20), LocalDate.of(2025, 11, 21), "家中有事", "已批准", teacher1.getUserId());
        ensureLeave(stu2.getStudentId(), LocalDate.of(2025, 11, 22), LocalDate.of(2025, 11, 23), "感冒发烧", "待审批", teacher1.getUserId());

        ensureReward(stu1.getStudentId(), "奖励", "算法竞赛一等奖", "在省级算法竞赛中获得一等奖", LocalDate.of(2025, 11, 1), teacher1.getUserId());
        ensureReward(stu2.getStudentId(), "处分", "课堂纪律处分", "上课玩手机被记录", LocalDate.of(2025, 10, 20), teacher2.getUserId());

        ensureNotification("期末考试安排", "请注意查看期末考试时间表。", admin.getUserId(), "全体", null, LocalDateTime.now().minusDays(5));
        ensureNotification("安全教育会议", "周五下午召开安全教育会议，请准时参加。", teacher2.getUserId(), "班级", "[" + classB.getClassId() + "]", LocalDateTime.now().minusDays(3));

        refreshCourseEnrollmentCounts();
    }

    private User ensureUser(String username, String role, String email, String phone) {
        User existing = userMapper.selectOne(new QueryWrapper<User>().eq("username", username));
        if (existing != null) {
            return existing;
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRole(role);
        user.setEmail(email);
        user.setPhone(phone);
        user.setIsActive(true);
        userMapper.insert(user);
        return user;
    }

    private com.sms.entity.Class ensureClass(String className, String grade, Integer headTeacherId) {
        com.sms.entity.Class existing = classMapper.selectOne(new QueryWrapper<com.sms.entity.Class>().eq("class_name", className));
        if (existing != null) {
            return existing;
        }
        com.sms.entity.Class clazz = new com.sms.entity.Class();
        clazz.setClassName(className);
        clazz.setGrade(grade);
        clazz.setHeadTeacherId(headTeacherId);
        classMapper.insert(clazz);
        return clazz;
    }

    private Student ensureStudent(User user, String studentNumber, String name, String gender, int age, Integer classId, String guardianContact, String address) {
        Student existing = studentMapper.selectOne(new QueryWrapper<Student>().eq("student_number", studentNumber));
        if (existing != null) {
            return existing;
        }
        Student student = new Student();
        student.setStudentId(user.getUserId());
        student.setStudentNumber(studentNumber);
        student.setName(name);
        student.setGender(gender);
        student.setAge(age);
        student.setClassId(classId);
        student.setGuardianContact(guardianContact);
        student.setHomeAddress(address);
        studentMapper.insert(student);
        return student;
    }

    private Course ensureCourse(String code, String name, int credit, Integer teacherId, String description, int capacity) {
        Course existing = courseMapper.selectOne(new QueryWrapper<Course>().eq("course_code", code));
        if (existing != null) {
            return existing;
        }
        Course course = new Course();
        course.setCourseCode(code);
        course.setCourseName(name);
        course.setCredit(credit);
        course.setTeacherId(teacherId);
        course.setDescription(description);
        course.setCapacity(capacity);
        course.setEnrolledCount(0);
        courseMapper.insert(course);
        return course;
    }

    private Enrollment ensureEnrollment(Integer studentId, Integer courseId, LocalDate date, String status) {
        Enrollment existing = enrollmentMapper.selectOne(new QueryWrapper<Enrollment>()
                .eq("student_id", studentId)
                .eq("course_id", courseId));
        if (existing != null) {
            return existing;
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseId(courseId);
        enrollment.setEnrollmentDate(date);
        enrollment.setStatus(status);
        enrollmentMapper.insert(enrollment);
        return enrollment;
    }

    private void ensureGrade(Integer enrollmentId, BigDecimal exam, BigDecimal usual, BigDecimal total, LocalDate gradeDate) {
        Grade existing = gradeMapper.selectOne(new QueryWrapper<Grade>().eq("enrollment_id", enrollmentId));
        if (existing != null) {
            return;
        }
        Grade grade = new Grade();
        grade.setEnrollmentId(enrollmentId);
        grade.setExamScore(exam);
        grade.setUsualScore(usual);
        grade.setTotalScore(total);
        grade.setGradeDate(gradeDate);
        gradeMapper.insert(grade);
    }

    private void ensureAttendance(Integer studentId, Integer courseId, LocalDate date, String status, String notes) {
        Attendance existing = attendanceMapper.selectOne(new QueryWrapper<Attendance>()
                .eq("student_id", studentId)
                .eq("course_id", courseId)
                .eq("attendance_date", date));
        if (existing != null) {
            return;
        }
        Attendance attendance = new Attendance();
        attendance.setStudentId(studentId);
        attendance.setCourseId(courseId);
        attendance.setAttendanceDate(date);
        attendance.setStatus(status);
        attendance.setNotes(notes);
        attendanceMapper.insert(attendance);
    }

    private void ensureLeave(Integer studentId, LocalDate start, LocalDate end, String reason, String status, Integer approverId) {
        LeaveApplication existing = leaveApplicationMapper.selectOne(new QueryWrapper<LeaveApplication>()
                .eq("student_id", studentId)
                .eq("start_date", start)
                .eq("end_date", end));
        if (existing != null) {
            return;
        }
        LeaveApplication leave = new LeaveApplication();
        leave.setStudentId(studentId);
        leave.setStartDate(start);
        leave.setEndDate(end);
        leave.setReason(reason);
        leave.setStatus(status);
        leave.setApprovedBy(approverId);
        leave.setApprovedTime(LocalDateTime.now());
        leaveApplicationMapper.insert(leave);
    }

    private void ensureReward(Integer studentId, String type, String title, String description, LocalDate issueDate, Integer issuerId) {
        RewardPunishment existing = rewardPunishmentMapper.selectOne(new QueryWrapper<RewardPunishment>()
                .eq("student_id", studentId)
                .eq("title", title));
        if (existing != null) {
            return;
        }
        RewardPunishment rp = new RewardPunishment();
        rp.setStudentId(studentId);
        rp.setType(type);
        rp.setTitle(title);
        rp.setDescription(description);
        rp.setIssueDate(issueDate);
        rp.setIssuedBy(issuerId);
        rewardPunishmentMapper.insert(rp);
    }

    private void ensureNotification(String title, String content, Integer senderId, String targetType, String targetIds, LocalDateTime sendTime) {
        Notification existing = notificationMapper.selectOne(new QueryWrapper<Notification>().eq("title", title));
        if (existing != null) {
            return;
        }
        Notification notification = new Notification();
        notification.setTitle(title);
        notification.setContent(content);
        notification.setSenderId(senderId);
        notification.setTargetType(targetType);
        notification.setTargetIds(targetIds);
        notification.setSendTime(sendTime);
        notificationMapper.insert(notification);
    }

    private void refreshCourseEnrollmentCounts() {
        courseMapper.selectList(null).forEach(course -> {
            Long count = enrollmentMapper.selectCount(new QueryWrapper<Enrollment>()
                    .eq("course_id", course.getCourseId())
                    .eq("status", "在读"));
            Course update = new Course();
            update.setCourseId(course.getCourseId());
            update.setEnrolledCount(count.intValue());
            courseMapper.updateById(update);
        });
    }
}

