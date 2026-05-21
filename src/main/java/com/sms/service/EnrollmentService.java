package com.sms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sms.entity.Course;
import com.sms.entity.Enrollment;
import com.sms.mapper.CourseMapper;
import com.sms.mapper.EnrollmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/*
 * 选课服务类
 */
@Service
public class EnrollmentService {

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private CourseMapper courseMapper;

    /*
     * 学生选课
     */
    @Transactional
    public boolean enrollCourse(Integer studentId, Integer courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        // A capacity of 0 or null means unlimited
        if (course.getCapacity() != null && course.getCapacity() > 0) {
            if (course.getEnrolledCount() >= course.getCapacity()) {
                throw new RuntimeException("选课人数已满");
            }
        }

        // Check if already enrolled
        QueryWrapper<Enrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", studentId);
        wrapper.eq("course_id", courseId);
        Enrollment exist = enrollmentMapper.selectOne(wrapper);
        if (exist != null) {
            if ("退课".equals(exist.getStatus())) {
                exist.setStatus("在读");
                exist.setEnrollmentDate(LocalDate.now());
                enrollmentMapper.updateById(exist);
                course.setEnrolledCount(course.getEnrolledCount() + 1);
                courseMapper.updateById(course);
                return true;
            }
            throw new RuntimeException("该课程已选");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseId(courseId);
        enrollment.setEnrollmentDate(LocalDate.now());
        enrollment.setStatus("在读");
        boolean success = enrollmentMapper.insert(enrollment) > 0;
        if (success) {
            course.setEnrolledCount(course.getEnrolledCount() + 1);
            courseMapper.updateById(course);
        }
        return success;
    }

    /*
     * 学生退课
     */
    @Transactional
    public boolean withdrawCourse(Integer studentId, Integer courseId) {
        QueryWrapper<Enrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", studentId);
        wrapper.eq("course_id", courseId);
        wrapper.eq("status", "在读");

        Enrollment enrollment = enrollmentMapper.selectOne(wrapper);
        if (enrollment == null) {
            throw new RuntimeException("未找到该选课记录或课程不是在读状态");
        }

        enrollment.setStatus("退课");
        boolean success = enrollmentMapper.updateById(enrollment) > 0;
        if (success) {
            Course course = courseMapper.selectById(courseId);
            if (course != null && course.getEnrolledCount() > 0) {
                course.setEnrolledCount(course.getEnrolledCount() - 1);
                courseMapper.updateById(course);
            }
        }
        return success;
    }

    /*
     * 批量选课
     */
    @Transactional
    public boolean batchEnroll(Integer courseId, List<Integer> studentIds) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }

        if (course.getCapacity() != null && course.getCapacity() > 0) {
            if (course.getEnrolledCount() + studentIds.size() > course.getCapacity()) {
                throw new RuntimeException("选课人数超过课程容量");
            }
        }

        for (Integer studentId : studentIds) {
            enrollCourse(studentId, courseId);
        }
        return true;
    }

    /*
     * 根据课程ID查询选课学生
     */
    public List<Enrollment> getEnrollmentsByCourseId(Integer courseId) {
        QueryWrapper<Enrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("course_id", courseId);
        wrapper.eq("status", "在读");
        return enrollmentMapper.selectList(wrapper);
    }

    /*
     * 根据学生ID查询选课
     */
    public List<Enrollment> getEnrollmentsByStudentId(Integer studentId) {
        QueryWrapper<Enrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", studentId);
        return enrollmentMapper.selectList(wrapper);
    }
}
