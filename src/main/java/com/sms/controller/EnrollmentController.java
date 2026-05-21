package com.sms.controller;

import com.sms.common.Result;
import com.sms.entity.Enrollment;
import com.sms.entity.User;
import com.sms.service.EnrollmentService;
import com.sms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 * 选课管理控制器
 */
@RestController
@RequestMapping("/api/enrollments")
@CrossOrigin
public class EnrollmentController {

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private UserService userService;

    private Integer getCurrentStudentId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (principal instanceof User) {
            return ((User) principal).getUserId();
        }
        String username = principal.toString();
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("无法获取当前学生信息");
        }
        return user.getUserId();
    }

    /*
     * 学生选课 (for Student)
     */
    @PostMapping("/student/enroll/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<?> enrollCourse(@PathVariable Integer courseId) {
        try {
            Integer studentId = getCurrentStudentId();
            enrollmentService.enrollCourse(studentId, courseId);
            return Result.success("选课成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 学生退课 (for Student)
     */
    @PostMapping("/student/withdraw/{courseId}")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<?> withdrawCourse(@PathVariable Integer courseId) {
        try {
            Integer studentId = getCurrentStudentId();
            enrollmentService.withdrawCourse(studentId, courseId);
            return Result.success("退课成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 管理员或教师为学生选课
     */
    @PostMapping("/admin/enroll")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> adminEnrollCourse(@RequestParam Integer studentId, @RequestParam Integer courseId) {
        try {
            enrollmentService.enrollCourse(studentId, courseId);
            return Result.success("选课成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 管理员或教师为学生退课
     */
    @PostMapping("/admin/withdraw")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> adminWithdrawCourse(@RequestParam Integer studentId, @RequestParam Integer courseId) {
        try {
            enrollmentService.withdrawCourse(studentId, courseId);
            return Result.success("退课成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 批量选课
     */
    @PostMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> batchEnroll(@RequestParam Integer courseId, @RequestBody List<Integer> studentIds) {
        try {
            enrollmentService.batchEnroll(courseId, studentIds);
            return Result.success("批量选课成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 根据课程ID查询选课学生
     */
    @GetMapping("/course/{courseId}")
    public Result<List<Enrollment>> getEnrollmentsByCourseId(@PathVariable Integer courseId) {
        return Result.success(enrollmentService.getEnrollmentsByCourseId(courseId));
    }

    /*
     * 根据学生ID查询选课
     */
    @GetMapping("/student/{studentId}")
    public Result<List<Enrollment>> getEnrollmentsByStudentId(@PathVariable Integer studentId) {
        return Result.success(enrollmentService.getEnrollmentsByStudentId(studentId));
    }
}
