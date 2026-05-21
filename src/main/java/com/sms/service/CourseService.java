package com.sms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.dto.CourseDto;
import com.sms.entity.Course;
import com.sms.entity.Enrollment;
import com.sms.entity.User;
import com.sms.mapper.CourseMapper;
import com.sms.mapper.EnrollmentMapper;
import com.sms.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*
 * 课程服务类
 */
@Service
public class CourseService {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    /*
     * 添加课程
     */
    @Transactional
    public boolean addCourse(CourseDto dto) {
        // 检查课程代码唯一性
        QueryWrapper<Course> wrapper = new QueryWrapper<>();
        wrapper.eq("course_code", dto.getCourseCode());
        Course exist = courseMapper.selectOne(wrapper);
        if (exist != null) {
            throw new RuntimeException("课程代码已存在");
        }

        Course course = new Course();
        BeanUtils.copyProperties(dto, course);
        return courseMapper.insert(course) > 0;
    }

    /*
     * 更新课程
     */
    @Transactional
    public boolean updateCourse(CourseDto dto) {
        Course course = new Course();
        BeanUtils.copyProperties(dto, course);
        return courseMapper.updateById(course) > 0;
    }

    /*
     * 删除课程
     */
    @Transactional
    public boolean deleteCourse(Integer courseId) {
        return courseMapper.deleteById(courseId) > 0;
    }

    /*
     * 根据ID查询课程
     */
    public CourseDto getCourseById(Integer courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            return null;
        }
        CourseDto dto = new CourseDto();
        BeanUtils.copyProperties(course, dto);
        if (course.getTeacherId() != null) {
            User teacher = userMapper.selectById(course.getTeacherId());
            if (teacher != null) {
                dto.setTeacherName(teacher.getUsername());
            }
        }
        return dto;
    }

    /*
     * 分页查询课程 (Admin/Teacher view)
     */
    public Page<CourseDto> getCoursePage(Integer current, Integer size, String keyword, Integer teacherId) {
        Page<Course> page = new Page<>(current, size);
        QueryWrapper<Course> wrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("course_code", keyword)
                    .or().like("course_name", keyword));
        }
        
        if (teacherId != null) {
            wrapper.eq("teacher_id", teacherId);
        }
        
        wrapper.orderByDesc("created_time");
        Page<Course> coursePage = courseMapper.selectPage(page, wrapper);
        
        Page<CourseDto> dtoPage = new Page<>(current, size, coursePage.getTotal());
        List<CourseDto> dtoList = coursePage.getRecords().stream().map(course -> {
            CourseDto dto = new CourseDto();
            BeanUtils.copyProperties(course, dto);
            if (course.getTeacherId() != null) {
                User teacher = userMapper.selectById(course.getTeacherId());
                if (teacher != null) {
                    dto.setTeacherName(teacher.getUsername());
                }
            }
            return dto;
        }).collect(Collectors.toList());
        
        dtoPage.setRecords(dtoList);
        return dtoPage;
    }

    /*
     * 分页查询课程 (Student view)
     */
    public Page<CourseDto> getStudentCoursePage(Integer current, Integer size, String keyword, Integer studentId) {
        Page<CourseDto> page = getCoursePage(current, size, keyword, null);

        List<Integer> courseIds = page.getRecords().stream().map(CourseDto::getCourseId).collect(Collectors.toList());
        if (courseIds.isEmpty()) {
            return page;
        }

        QueryWrapper<Enrollment> enrollmentWrapper = new QueryWrapper<>();
        enrollmentWrapper.in("course_id", courseIds).eq("student_id", studentId);
        List<Enrollment> enrollments = enrollmentMapper.selectList(enrollmentWrapper);
        Map<Integer, Enrollment> enrollmentMap = enrollments.stream().collect(Collectors.toMap(Enrollment::getCourseId, e -> e));

        page.getRecords().forEach(dto -> {
            dto.setEnrolled(enrollmentMap.containsKey(dto.getCourseId()) && "在读".equals(enrollmentMap.get(dto.getCourseId()).getStatus()));
            dto.setFull(dto.getCapacity() != null && dto.getCapacity() > 0 && dto.getEnrolledCount() >= dto.getCapacity());
        });

        return page;
    }

    /*
     * 获取所有课程
     */
    public List<CourseDto> getAllCourses() {
        List<Course> courses = courseMapper.selectList(null);
        return courses.stream().map(course -> {
            CourseDto dto = new CourseDto();
            BeanUtils.copyProperties(course, dto);
            if (course.getTeacherId() != null) {
                User teacher = userMapper.selectById(course.getTeacherId());
                if (teacher != null) {
                    dto.setTeacherName(teacher.getUsername());
                }
            }
            return dto;
        }).collect(Collectors.toList());
    }

    /*
     * 根据教师ID获取所有课程
     */
    public List<CourseDto> getAllCoursesByTeacherId(Integer teacherId) {
        QueryWrapper<Course> wrapper = new QueryWrapper<>();
        wrapper.eq("teacher_id", teacherId);
        List<Course> courses = courseMapper.selectList(wrapper);
        return courses.stream().map(course -> {
            CourseDto dto = new CourseDto();
            BeanUtils.copyProperties(course, dto);
            if (course.getTeacherId() != null) {
                User teacher = userMapper.selectById(course.getTeacherId());
                if (teacher != null) {
                    dto.setTeacherName(teacher.getUsername());
                }
            }
            return dto;
        }).collect(Collectors.toList());
    }
}
