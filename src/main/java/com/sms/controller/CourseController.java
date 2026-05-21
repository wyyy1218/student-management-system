package com.sms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.common.Result;
import com.sms.dto.CourseDto;
import com.sms.entity.User;
import com.sms.service.CourseService;
import com.sms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

/*
 * 课程管理控制器
 */
@RestController
@RequestMapping("/api/courses")
@CrossOrigin
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;

    /*
     * 分页查询课程 (Admin/Teacher view)
     * 管理员可以看到所有课程，教师只能看到自己教授的课程
     */
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<CourseDto>> getCoursePage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer teacherId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是管理员
        boolean isAdmin = authorities.stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        
        // 如果是教师且没有指定teacherId，自动使用当前登录教师的ID
        if (!isAdmin && teacherId == null) {
            Integer currentUserId = getCurrentUserId();
            teacherId = currentUserId;
        }
        
        Page<CourseDto> page = courseService.getCoursePage(current, size, keyword, teacherId);
        return Result.success(page);
    }

    /*
     * 获取当前登录用户ID
     */
    private Integer getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (principal instanceof User) {
            return ((User) principal).getUserId();
        }
        String username = principal.toString();
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("无法获取当前用户信息");
        }
        return user.getUserId();
    }

    /*
     * 分页查询课程 (Student view)
     */
    @GetMapping("/student/page")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Page<CourseDto>> getStudentCoursePage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Integer studentId;
        Object principal = authentication.getPrincipal();
        if (principal instanceof User) {
            studentId = ((User) principal).getUserId();
        } else {
            String username = principal.toString();
            User user = userService.findByUsername(username);
            if (user == null) {
                throw new RuntimeException("无法获取当前登录用户信息");
            }
            studentId = user.getUserId();
        }
        Page<CourseDto> page = courseService.getStudentCoursePage(current, size, keyword, studentId);
        return Result.success(page);
    }

    /*
     * 获取所有课程
     * 管理员可以看到所有课程，教师只能看到自己教授的课程
     */
    @GetMapping
    public Result<List<CourseDto>> getAllCourses() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是管理员
        boolean isAdmin = authorities.stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        
        // 如果是教师，只返回该教师教授的课程
        if (!isAdmin) {
            boolean isTeacher = authorities.stream()
                    .anyMatch(authority -> "ROLE_TEACHER".equals(authority.getAuthority()));
            if (isTeacher) {
                Integer teacherId = getCurrentUserId();
                return Result.success(courseService.getAllCoursesByTeacherId(teacherId));
            }
        }
        
        return Result.success(courseService.getAllCourses());
    }

    /*
     * 根据ID查询课程
     */
    @GetMapping("/{id}")
    public Result<CourseDto> getCourseById(@PathVariable Integer id) {
        CourseDto dto = courseService.getCourseById(id);
        return Result.success(dto);
    }

    /*
     * 添加课程
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> addCourse(@Validated @RequestBody CourseDto dto) {
        try {
            courseService.addCourse(dto);
            return Result.success("添加成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 更新课程
     */
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> updateCourse(@Validated @RequestBody CourseDto dto) {
        try {
            courseService.updateCourse(dto);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 删除课程
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> deleteCourse(@PathVariable Integer id) {
        try {
            courseService.deleteCourse(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
