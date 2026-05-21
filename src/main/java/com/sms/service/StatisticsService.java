package com.sms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sms.dto.AttendanceStatisticsDTO;
import com.sms.dto.StatisticsDTO;
import com.sms.entity.*;
import com.sms.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*
 * 统计服务类
 */
@Service
public class StatisticsService {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ClassMapper classMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private AttendanceMapper attendanceMapper;
    
    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private ClassService classService;

    /*
     * 获取教师相关统计（只统计该教师担任班主任的班级和教授的课程）
     */
    public StatisticsDTO getTeacherStatistics(Integer teacherId) {
        StatisticsDTO stats = new StatisticsDTO();
        
        // 获取该教师担任班主任的班级
        List<com.sms.entity.Class> teacherClasses = classService.getClassesByHeadTeacherId(teacherId);
        List<Integer> classIds = teacherClasses.stream()
                .map(com.sms.entity.Class::getClassId)
                .collect(Collectors.toList());
        
        // 获取该教师教授的课程
        QueryWrapper<Course> courseWrapper = new QueryWrapper<>();
        courseWrapper.eq("teacher_id", teacherId);
        List<Course> teacherCourses = courseMapper.selectList(courseWrapper);
        List<Integer> courseIds = teacherCourses.stream()
                .map(Course::getCourseId)
                .collect(Collectors.toList());
        
        // 统计学生总数（只统计该教师担任班主任的班级的学生）
        long totalStudents = 0;
        if (!classIds.isEmpty()) {
            QueryWrapper<Student> studentWrapper = new QueryWrapper<>();
            studentWrapper.in("class_id", classIds);
            totalStudents = studentMapper.selectCount(studentWrapper);
        }
        stats.setTotalStudents(totalStudents);
        
        // 统计课程总数（只统计该教师教授的课程）
        stats.setTotalCourses((long) teacherCourses.size());
        
        // 统计班级总数（只统计该教师担任班主任的班级）
        stats.setTotalClasses((long) teacherClasses.size());
        
        // 统计教师总数（固定为1，因为只统计自己）
        stats.setTotalTeachers(1L);
        
        // 成绩统计（只统计该教师班级学生的成绩，或该教师课程的成绩）
        List<Grade> allGrades = gradeMapper.selectList(null);
        List<Grade> relevantGrades = new ArrayList<>();
        
        if (!classIds.isEmpty() || !courseIds.isEmpty()) {
            // 获取相关学生的ID
            final List<Integer> studentIds;
            if (!classIds.isEmpty()) {
                QueryWrapper<Student> studentWrapper = new QueryWrapper<>();
                studentWrapper.in("class_id", classIds);
                List<Student> students = studentMapper.selectList(studentWrapper);
                studentIds = students.stream()
                        .map(Student::getStudentId)
                        .collect(Collectors.toList());
            } else {
                studentIds = new ArrayList<>();
            }
            
            // 过滤成绩：要么是相关学生的成绩，要么是相关课程的选课记录的成绩
            final List<Integer> finalCourseIds = courseIds;
            relevantGrades = allGrades.stream()
                    .filter(grade -> {
                        if (grade.getEnrollmentId() == null) return false;
                        
                        // 通过enrollmentId查找对应的学生和课程
                        Enrollment enrollment = enrollmentMapper.selectById(grade.getEnrollmentId());
                        if (enrollment == null) return false;
                        
                        // 检查是否是相关学生的成绩
                        if (!studentIds.isEmpty() && studentIds.contains(enrollment.getStudentId())) {
                            return true;
                        }
                        
                        // 检查是否是相关课程的选课记录的成绩
                        if (!finalCourseIds.isEmpty() && finalCourseIds.contains(enrollment.getCourseId())) {
                            return true;
                        }
                        
                        return false;
                    })
                    .collect(Collectors.toList());
        }
        
        // 计算成绩统计
        if (!relevantGrades.isEmpty()) {
            List<BigDecimal> scores = relevantGrades.stream()
                    .map(Grade::getTotalScore)
                    .filter(score -> score != null)
                    .collect(Collectors.toList());
            
            if (!scores.isEmpty()) {
                BigDecimal sum = scores.stream()
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                stats.setAverageScore(sum.divide(new BigDecimal(scores.size()), 2, RoundingMode.HALF_UP));
                stats.setHighestScore(scores.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
                stats.setLowestScore(scores.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
                
                stats.setPassCount(scores.stream()
                        .filter(score -> score.compareTo(new BigDecimal("60")) >= 0)
                        .count());
                stats.setFailCount(scores.stream()
                        .filter(score -> score.compareTo(new BigDecimal("60")) < 0)
                        .count());
            }
        }
        
        // 考勤统计（只统计相关课程的考勤）
        List<Attendance> relevantAttendance = new ArrayList<>();
        if (!courseIds.isEmpty()) {
            QueryWrapper<Attendance> attendanceWrapper = new QueryWrapper<>();
            attendanceWrapper.in("course_id", courseIds);
            relevantAttendance = attendanceMapper.selectList(attendanceWrapper);
        }
        
        if (!relevantAttendance.isEmpty()) {
            long total = relevantAttendance.size();
            long present = relevantAttendance.stream()
                    .filter(a -> "出勤".equals(a.getStatus()))
                    .count();
            long absent = relevantAttendance.stream()
                    .filter(a -> "缺席".equals(a.getStatus()))
                    .count();
            long leave = relevantAttendance.stream()
                    .filter(a -> "请假".equals(a.getStatus()))
                    .count();
            
            stats.setPresentCount(present);
            stats.setAbsentCount(absent);
            stats.setLeaveCount(leave);
            
            if (total > 0) {
                BigDecimal rate = new BigDecimal(present)
                        .divide(new BigDecimal(total), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                stats.setAttendanceRate(rate.setScale(2, RoundingMode.HALF_UP));
            }
        }
        
        // 班级统计（只统计该教师担任班主任的班级）
        List<Map<String, Object>> classStats = new ArrayList<>();
        for (com.sms.entity.Class clazz : teacherClasses) {
            Map<String, Object> classStat = new HashMap<>();
            classStat.put("classId", clazz.getClassId());
            classStat.put("className", clazz.getClassName());
            
            // 统计该班级的学生人数
            QueryWrapper<Student> studentWrapper = new QueryWrapper<>();
            studentWrapper.eq("class_id", clazz.getClassId());
            Long studentCount = studentMapper.selectCount(studentWrapper);
            classStat.put("studentCount", studentCount);
            
            classStats.add(classStat);
        }
        stats.setClassStatistics(classStats);
        
        // 性别统计（只统计相关班级的学生）
        List<Student> relevantStudents = new ArrayList<>();
        if (!classIds.isEmpty()) {
            QueryWrapper<Student> studentWrapper = new QueryWrapper<>();
            studentWrapper.in("class_id", classIds);
            relevantStudents = studentMapper.selectList(studentWrapper);
        }
        
        if (!relevantStudents.isEmpty()) {
            long maleCount = relevantStudents.stream()
                    .filter(student -> "男".equals(student.getGender()))
                    .count();
            long femaleCount = relevantStudents.stream()
                    .filter(student -> "女".equals(student.getGender()))
                    .count();

            List<Map<String, Object>> genderStats = new ArrayList<>();
            Map<String, Object> maleStat = new HashMap<>();
            maleStat.put("label", "男");
            maleStat.put("count", maleCount);
            genderStats.add(maleStat);

            Map<String, Object> femaleStat = new HashMap<>();
            femaleStat.put("label", "女");
            femaleStat.put("count", femaleCount);
            genderStats.add(femaleStat);

            stats.setGenderStatistics(genderStats);
        } else {
            stats.setGenderStatistics(new ArrayList<>());
        }
        
        // 成绩分布（只统计相关成绩）
        List<Map<String, Object>> scoreDist = new ArrayList<>();
        String[] ranges = {"0-59", "60-69", "70-79", "80-89", "90-100"};
        for (String range : ranges) {
            Map<String, Object> dist = new HashMap<>();
            dist.put("range", range);
            
            String[] parts = range.split("-");
            int min = Integer.parseInt(parts[0]);
            int max = Integer.parseInt(parts[1]);
            
            long count = relevantGrades.stream()
                    .map(Grade::getTotalScore)
                    .filter(score -> score != null)
                    .filter(score -> {
                        int scoreInt = score.intValue();
                        return scoreInt >= min && scoreInt <= max;
                    })
                    .count();
            
            dist.put("count", count);
            scoreDist.add(dist);
        }
        stats.setScoreDistribution(scoreDist);
        
        return stats;
    }

    /*
     * 获取总体统计
     */
    public StatisticsDTO getOverallStatistics() {
        StatisticsDTO stats = new StatisticsDTO();
        
        // 基础统计
        stats.setTotalStudents((long) studentMapper.selectCount(null));
        stats.setTotalCourses((long) courseMapper.selectCount(null));
        stats.setTotalClasses((long) classMapper.selectCount(null));
        
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User> teacherWrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        teacherWrapper.eq("role", "teacher");
        stats.setTotalTeachers((long) userMapper.selectCount(teacherWrapper));
        
        // 成绩统计
        List<Grade> allGrades = gradeMapper.selectList(null);
        if (!allGrades.isEmpty()) {
            List<BigDecimal> scores = allGrades.stream()
                    .map(Grade::getTotalScore)
                    .filter(score -> score != null)
                    .collect(Collectors.toList());
            
            if (!scores.isEmpty()) {
                BigDecimal sum = scores.stream()
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                stats.setAverageScore(sum.divide(new BigDecimal(scores.size()), 2, RoundingMode.HALF_UP));
                stats.setHighestScore(scores.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
                stats.setLowestScore(scores.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
                
                stats.setPassCount(scores.stream()
                        .filter(score -> score.compareTo(new BigDecimal("60")) >= 0)
                        .count());
                stats.setFailCount(scores.stream()
                        .filter(score -> score.compareTo(new BigDecimal("60")) < 0)
                        .count());
            }
        }
        
        // 考勤统计
        List<Attendance> allAttendance = attendanceMapper.selectList(null);
        if (!allAttendance.isEmpty()) {
            long total = allAttendance.size();
            long present = allAttendance.stream()
                    .filter(a -> "出勤".equals(a.getStatus()))
                    .count();
            long absent = allAttendance.stream()
                    .filter(a -> "缺席".equals(a.getStatus()))
                    .count();
            long leave = allAttendance.stream()
                    .filter(a -> "请假".equals(a.getStatus()))
                    .count();
            
            stats.setPresentCount(present);
            stats.setAbsentCount(absent);
            stats.setLeaveCount(leave);
            
            if (total > 0) {
                BigDecimal rate = new BigDecimal(present)
                        .divide(new BigDecimal(total), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                stats.setAttendanceRate(rate.setScale(2, RoundingMode.HALF_UP));
            }
        }
        
        // 班级统计
        // 查询所有班级记录
        List<com.sms.entity.Class> allClasses = classMapper.selectList(null);
        
        // 按班级名称去重，保留每个班级名称对应的第一个classId（通常是最早创建的，有学生的）
        LinkedHashMap<String, Integer> classNameToClassIdMap = new LinkedHashMap<>();
        
        // 遍历所有班级，按className去重
        for (com.sms.entity.Class clazz : allClasses) {
            String className = clazz.getClassName();
            Integer classId = clazz.getClassId();
            if (className != null && classId != null) {
                // 如果该班级名称还没有记录，则保存（保留第一次出现的classId）
                classNameToClassIdMap.putIfAbsent(className, classId);
            }
        }
        
        // 对每个唯一的班级名称进行统计
        List<Map<String, Object>> classStats = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : classNameToClassIdMap.entrySet()) {
            String className = entry.getKey();
            Integer classId = entry.getValue();
            
            Map<String, Object> classStat = new HashMap<>();
            classStat.put("classId", classId);
            classStat.put("className", className);
            
            // 统计该班级的学生人数
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Student> studentWrapper = 
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            studentWrapper.eq("class_id", classId);
            Long studentCount = studentMapper.selectCount(studentWrapper);
            classStat.put("studentCount", studentCount);
            
            classStats.add(classStat);
        }
        
        stats.setClassStatistics(classStats);

        // 性别统计
        List<Student> allStudents = studentMapper.selectList(null);
        if (!allStudents.isEmpty()) {
            long maleCount = allStudents.stream()
                    .filter(student -> "男".equals(student.getGender()))
                    .count();
            long femaleCount = allStudents.stream()
                    .filter(student -> "女".equals(student.getGender()))
                    .count();

            List<Map<String, Object>> genderStats = new ArrayList<>();
            Map<String, Object> maleStat = new HashMap<>();
            maleStat.put("label", "男");
            maleStat.put("count", maleCount);
            genderStats.add(maleStat);

            Map<String, Object> femaleStat = new HashMap<>();
            femaleStat.put("label", "女");
            femaleStat.put("count", femaleCount);
            genderStats.add(femaleStat);

            stats.setGenderStatistics(genderStats);
        } else {
            stats.setGenderStatistics(new ArrayList<>());
        }
        
        // 成绩分布
        List<Map<String, Object>> scoreDist = new ArrayList<>();
        String[] ranges = {"0-59", "60-69", "70-79", "80-89", "90-100"};
        for (String range : ranges) {
            Map<String, Object> dist = new HashMap<>();
            dist.put("range", range);
            
            String[] parts = range.split("-");
            int min = Integer.parseInt(parts[0]);
            int max = Integer.parseInt(parts[1]);
            
            long count = allGrades.stream()
                    .map(Grade::getTotalScore)
                    .filter(score -> score != null)
                    .filter(score -> {
                        int scoreInt = score.intValue();
                        return scoreInt >= min && scoreInt <= max;
                    })
                    .count();
            
            dist.put("count", count);
            scoreDist.add(dist);
        }
        stats.setScoreDistribution(scoreDist);
        
        return stats;
    }
    
    /*
     * 按学生统计考勤
     */
    public AttendanceStatisticsDTO getAttendanceStatisticsByStudent(Integer studentId, LocalDate startDate, LocalDate endDate) {
        AttendanceStatisticsDTO result = new AttendanceStatisticsDTO();
        List<AttendanceStatisticsDTO.StudentAttendanceStat> studentStats = new ArrayList<>();
        
        // 构建查询条件
        QueryWrapper<Attendance> queryWrapper = new QueryWrapper<>();
        if (studentId != null) {
            queryWrapper.eq("student_id", studentId);
        }
        if (startDate != null) {
            queryWrapper.ge("attendance_date", startDate);
        }
        if (endDate != null) {
            queryWrapper.le("attendance_date", endDate);
        }
        
        List<Attendance> attendanceList = attendanceMapper.selectList(queryWrapper);
        
        // 按学生分组统计
        Map<Integer, List<Attendance>> studentAttendanceMap = attendanceList.stream()
                .collect(Collectors.groupingBy(Attendance::getStudentId));
        
        for (Map.Entry<Integer, List<Attendance>> entry : studentAttendanceMap.entrySet()) {
            Integer sid = entry.getKey();
            List<Attendance> studentAttendances = entry.getValue();
            
            Student student = studentMapper.selectById(sid);
            if (student == null) continue;
            
            AttendanceStatisticsDTO.StudentAttendanceStat stat = new AttendanceStatisticsDTO.StudentAttendanceStat();
            stat.setStudentId(sid);
            stat.setStudentNumber(student.getStudentNumber());
            stat.setStudentName(student.getName());
            
            long present = studentAttendances.stream().filter(a -> "出勤".equals(a.getStatus())).count();
            long absent = studentAttendances.stream().filter(a -> "缺席".equals(a.getStatus())).count();
            long leave = studentAttendances.stream().filter(a -> "请假".equals(a.getStatus())).count();
            long late = studentAttendances.stream().filter(a -> "迟到".equals(a.getStatus())).count();
            long earlyLeave = studentAttendances.stream().filter(a -> "早退".equals(a.getStatus())).count();
            long total = studentAttendances.size();
            
            stat.setPresentCount(present);
            stat.setAbsentCount(absent);
            stat.setLeaveCount(leave);
            stat.setLateCount(late);
            stat.setEarlyLeaveCount(earlyLeave);
            stat.setTotalCount(total);
            
            // 计算出勤率：出勤次数 / (出勤 + 缺勤 + 请假) * 100
            long validCount = present + absent + leave;
            if (validCount > 0) {
                BigDecimal rate = new BigDecimal(present)
                        .divide(new BigDecimal(validCount), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                stat.setAttendanceRate(rate.setScale(2, RoundingMode.HALF_UP));
            } else {
                stat.setAttendanceRate(BigDecimal.ZERO);
            }
            
            studentStats.add(stat);
        }
        
        result.setStudentStats(studentStats);
        
        // 计算总体统计
        calculateOverallStats(result, attendanceList);
        
        return result;
    }
    
    /*
     * 按课程统计考勤
     */
    public AttendanceStatisticsDTO getAttendanceStatisticsByCourse(Integer courseId, LocalDate startDate, LocalDate endDate) {
        AttendanceStatisticsDTO result = new AttendanceStatisticsDTO();
        List<AttendanceStatisticsDTO.CourseAttendanceStat> courseStats = new ArrayList<>();
        
        // 构建查询条件
        QueryWrapper<Attendance> queryWrapper = new QueryWrapper<>();
        if (courseId != null) {
            queryWrapper.eq("course_id", courseId);
        }
        if (startDate != null) {
            queryWrapper.ge("attendance_date", startDate);
        }
        if (endDate != null) {
            queryWrapper.le("attendance_date", endDate);
        }
        
        List<Attendance> attendanceList = attendanceMapper.selectList(queryWrapper);
        
        // 按课程分组统计
        Map<Integer, List<Attendance>> courseAttendanceMap = attendanceList.stream()
                .collect(Collectors.groupingBy(Attendance::getCourseId));
        
        for (Map.Entry<Integer, List<Attendance>> entry : courseAttendanceMap.entrySet()) {
            Integer cid = entry.getKey();
            List<Attendance> courseAttendances = entry.getValue();
            
            Course course = courseMapper.selectById(cid);
            if (course == null) continue;
            
            AttendanceStatisticsDTO.CourseAttendanceStat stat = new AttendanceStatisticsDTO.CourseAttendanceStat();
            stat.setCourseId(cid);
            stat.setCourseName(course.getCourseName());
            
            long present = courseAttendances.stream().filter(a -> "出勤".equals(a.getStatus())).count();
            long absent = courseAttendances.stream().filter(a -> "缺席".equals(a.getStatus())).count();
            long leave = courseAttendances.stream().filter(a -> "请假".equals(a.getStatus())).count();
            long late = courseAttendances.stream().filter(a -> "迟到".equals(a.getStatus())).count();
            long earlyLeave = courseAttendances.stream().filter(a -> "早退".equals(a.getStatus())).count();
            long total = courseAttendances.size();
            
            stat.setPresentCount(present);
            stat.setAbsentCount(absent);
            stat.setLeaveCount(leave);
            stat.setLateCount(late);
            stat.setEarlyLeaveCount(earlyLeave);
            stat.setTotalRecords(total);
            
            // 统计选课学生总数
            QueryWrapper<Enrollment> enrollmentWrapper = new QueryWrapper<>();
            enrollmentWrapper.eq("course_id", cid);
            Long totalStudents = enrollmentMapper.selectCount(enrollmentWrapper);
            stat.setTotalStudents(totalStudents);
            
            // 计算出勤率
            long validCount = present + absent + leave;
            if (validCount > 0) {
                BigDecimal rate = new BigDecimal(present)
                        .divide(new BigDecimal(validCount), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                stat.setAttendanceRate(rate.setScale(2, RoundingMode.HALF_UP));
            } else {
                stat.setAttendanceRate(BigDecimal.ZERO);
            }
            
            courseStats.add(stat);
        }
        
        result.setCourseStats(courseStats);
        
        // 计算总体统计
        calculateOverallStats(result, attendanceList);
        
        return result;
    }
    
    /*
     * 按日期统计考勤（用于折线图）
     */
    public AttendanceStatisticsDTO getAttendanceStatisticsByDate(LocalDate startDate, LocalDate endDate) {
        AttendanceStatisticsDTO result = new AttendanceStatisticsDTO();
        List<AttendanceStatisticsDTO.DateAttendanceStat> dateStats = new ArrayList<>();
        
        // 构建查询条件
        QueryWrapper<Attendance> queryWrapper = new QueryWrapper<>();
        if (startDate != null) {
            queryWrapper.ge("attendance_date", startDate);
        }
        if (endDate != null) {
            queryWrapper.le("attendance_date", endDate);
        }
        
        List<Attendance> attendanceList = attendanceMapper.selectList(queryWrapper);
        
        // 按日期分组统计
        Map<LocalDate, List<Attendance>> dateAttendanceMap = attendanceList.stream()
                .collect(Collectors.groupingBy(Attendance::getAttendanceDate));
        
        for (Map.Entry<LocalDate, List<Attendance>> entry : dateAttendanceMap.entrySet()) {
            LocalDate date = entry.getKey();
            List<Attendance> dateAttendances = entry.getValue();
            
            AttendanceStatisticsDTO.DateAttendanceStat stat = new AttendanceStatisticsDTO.DateAttendanceStat();
            stat.setDate(date);
            
            long present = dateAttendances.stream().filter(a -> "出勤".equals(a.getStatus())).count();
            long absent = dateAttendances.stream().filter(a -> "缺席".equals(a.getStatus())).count();
            long leave = dateAttendances.stream().filter(a -> "请假".equals(a.getStatus())).count();
            long late = dateAttendances.stream().filter(a -> "迟到".equals(a.getStatus())).count();
            long earlyLeave = dateAttendances.stream().filter(a -> "早退".equals(a.getStatus())).count();
            long total = dateAttendances.size();
            
            stat.setPresentCount(present);
            stat.setAbsentCount(absent);
            stat.setLeaveCount(leave);
            stat.setLateCount(late);
            stat.setEarlyLeaveCount(earlyLeave);
            stat.setTotalCount(total);
            
            // 计算当日出勤率
            long validCount = present + absent + leave;
            if (validCount > 0) {
                BigDecimal rate = new BigDecimal(present)
                        .divide(new BigDecimal(validCount), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"));
                stat.setAttendanceRate(rate.setScale(2, RoundingMode.HALF_UP));
            } else {
                stat.setAttendanceRate(BigDecimal.ZERO);
            }
            
            dateStats.add(stat);
        }
        
        // 按日期排序
        dateStats.sort((a, b) -> a.getDate().compareTo(b.getDate()));
        
        result.setDateStats(dateStats);
        
        // 计算总体统计
        calculateOverallStats(result, attendanceList);
        
        return result;
    }
    
    /*
     * 计算总体统计指标
     */
    private void calculateOverallStats(AttendanceStatisticsDTO result, List<Attendance> attendanceList) {
        if (attendanceList == null || attendanceList.isEmpty()) {
            result.setOverallAttendanceRate(BigDecimal.ZERO);
            result.setTotalPresentCount(0L);
            result.setTotalAbsentCount(0L);
            result.setTotalLeaveCount(0L);
            result.setTotalLateCount(0L);
            result.setTotalEarlyLeaveCount(0L);
            return;
        }
        
        long present = attendanceList.stream().filter(a -> "出勤".equals(a.getStatus())).count();
        long absent = attendanceList.stream().filter(a -> "缺席".equals(a.getStatus())).count();
        long leave = attendanceList.stream().filter(a -> "请假".equals(a.getStatus())).count();
        long late = attendanceList.stream().filter(a -> "迟到".equals(a.getStatus())).count();
        long earlyLeave = attendanceList.stream().filter(a -> "早退".equals(a.getStatus())).count();
        
        result.setTotalPresentCount(present);
        result.setTotalAbsentCount(absent);
        result.setTotalLeaveCount(leave);
        result.setTotalLateCount(late);
        result.setTotalEarlyLeaveCount(earlyLeave);
        
        // 计算总体出勤率
        long validCount = present + absent + leave;
        if (validCount > 0) {
            BigDecimal rate = new BigDecimal(present)
                    .divide(new BigDecimal(validCount), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            result.setOverallAttendanceRate(rate.setScale(2, RoundingMode.HALF_UP));
        } else {
            result.setOverallAttendanceRate(BigDecimal.ZERO);
        }
    }
    
    /*
     * 导出考勤统计Excel
     */
    public void exportAttendanceStatistics(Integer studentId, Integer courseId, LocalDate startDate, LocalDate endDate, String type, HttpServletResponse response) {
        AttendanceStatisticsDTO statistics;
        String fileName;
        String sheetName;
        
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            if ("student".equals(type)) {
                statistics = getAttendanceStatisticsByStudent(studentId, startDate, endDate);
                fileName = "考勤统计-按学生.xlsx";
                sheetName = "学生考勤统计";
                exportStudentStatistics(workbook, sheetName, statistics);
            } else if ("course".equals(type)) {
                statistics = getAttendanceStatisticsByCourse(courseId, startDate, endDate);
                fileName = "考勤统计-按课程.xlsx";
                sheetName = "课程考勤统计";
                exportCourseStatistics(workbook, sheetName, statistics);
            } else {
                // 默认导出按日期统计
                statistics = getAttendanceStatisticsByDate(startDate, endDate);
                fileName = "考勤统计-按日期.xlsx";
                sheetName = "日期考勤统计";
                exportDateStatistics(workbook, sheetName, statistics);
            }
            
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name());
            response.setHeader("Content-Disposition", "attachment;filename=" + encodedFileName);
            workbook.write(response.getOutputStream());
        } catch (IOException e) {
            throw new RuntimeException("导出考勤统计失败", e);
        }
    }
    
    /*
     * 导出学生考勤统计
     */
    private void exportStudentStatistics(XSSFWorkbook workbook, String sheetName, AttendanceStatisticsDTO statistics) {
        org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet(sheetName);
        String[] headers = {"学号", "姓名", "出勤率(%)", "出勤次数", "缺勤次数", "请假次数", "迟到次数", "早退次数", "总次数"};
        
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
        
        List<AttendanceStatisticsDTO.StudentAttendanceStat> studentStats = statistics.getStudentStats();
        if (studentStats != null) {
            for (int i = 0; i < studentStats.size(); i++) {
                AttendanceStatisticsDTO.StudentAttendanceStat stat = studentStats.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(stat.getStudentNumber() != null ? stat.getStudentNumber() : "");
                row.createCell(1).setCellValue(stat.getStudentName() != null ? stat.getStudentName() : "");
                row.createCell(2).setCellValue(stat.getAttendanceRate() != null ? stat.getAttendanceRate().doubleValue() : 0);
                row.createCell(3).setCellValue(stat.getPresentCount() != null ? stat.getPresentCount() : 0);
                row.createCell(4).setCellValue(stat.getAbsentCount() != null ? stat.getAbsentCount() : 0);
                row.createCell(5).setCellValue(stat.getLeaveCount() != null ? stat.getLeaveCount() : 0);
                row.createCell(6).setCellValue(stat.getLateCount() != null ? stat.getLateCount() : 0);
                row.createCell(7).setCellValue(stat.getEarlyLeaveCount() != null ? stat.getEarlyLeaveCount() : 0);
                row.createCell(8).setCellValue(stat.getTotalCount() != null ? stat.getTotalCount() : 0);
            }
        }
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    /*
     * 导出课程考勤统计
     */
    private void exportCourseStatistics(XSSFWorkbook workbook, String sheetName, AttendanceStatisticsDTO statistics) {
        org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet(sheetName);
        String[] headers = {"课程名称", "出勤率(%)", "选课人数", "出勤次数", "缺勤次数", "请假次数", "迟到次数", "早退次数", "总记录数"};
        
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
        
        List<AttendanceStatisticsDTO.CourseAttendanceStat> courseStats = statistics.getCourseStats();
        if (courseStats != null) {
            for (int i = 0; i < courseStats.size(); i++) {
                AttendanceStatisticsDTO.CourseAttendanceStat stat = courseStats.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(stat.getCourseName() != null ? stat.getCourseName() : "");
                row.createCell(1).setCellValue(stat.getAttendanceRate() != null ? stat.getAttendanceRate().doubleValue() : 0);
                row.createCell(2).setCellValue(stat.getTotalStudents() != null ? stat.getTotalStudents() : 0);
                row.createCell(3).setCellValue(stat.getPresentCount() != null ? stat.getPresentCount() : 0);
                row.createCell(4).setCellValue(stat.getAbsentCount() != null ? stat.getAbsentCount() : 0);
                row.createCell(5).setCellValue(stat.getLeaveCount() != null ? stat.getLeaveCount() : 0);
                row.createCell(6).setCellValue(stat.getLateCount() != null ? stat.getLateCount() : 0);
                row.createCell(7).setCellValue(stat.getEarlyLeaveCount() != null ? stat.getEarlyLeaveCount() : 0);
                row.createCell(8).setCellValue(stat.getTotalRecords() != null ? stat.getTotalRecords() : 0);
            }
        }
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    /*
     * 导出日期考勤统计
     */
    private void exportDateStatistics(XSSFWorkbook workbook, String sheetName, AttendanceStatisticsDTO statistics) {
        org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet(sheetName);
        String[] headers = {"日期", "出勤率(%)", "出勤次数", "缺勤次数", "请假次数", "迟到次数", "早退次数", "总次数"};
        
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }
        
        List<AttendanceStatisticsDTO.DateAttendanceStat> dateStats = statistics.getDateStats();
        if (dateStats != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            for (int i = 0; i < dateStats.size(); i++) {
                AttendanceStatisticsDTO.DateAttendanceStat stat = dateStats.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(stat.getDate() != null ? stat.getDate().format(formatter) : "");
                row.createCell(1).setCellValue(stat.getAttendanceRate() != null ? stat.getAttendanceRate().doubleValue() : 0);
                row.createCell(2).setCellValue(stat.getPresentCount() != null ? stat.getPresentCount() : 0);
                row.createCell(3).setCellValue(stat.getAbsentCount() != null ? stat.getAbsentCount() : 0);
                row.createCell(4).setCellValue(stat.getLeaveCount() != null ? stat.getLeaveCount() : 0);
                row.createCell(5).setCellValue(stat.getLateCount() != null ? stat.getLateCount() : 0);
                row.createCell(6).setCellValue(stat.getEarlyLeaveCount() != null ? stat.getEarlyLeaveCount() : 0);
                row.createCell(7).setCellValue(stat.getTotalCount() != null ? stat.getTotalCount() : 0);
            }
        }
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}

