package com.sms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.common.Result;
import com.sms.dto.AttendanceDTO;
import com.sms.service.AttendanceService;
import com.sms.entity.User;
import com.sms.service.UserService;
import com.sms.service.ParentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

/*
 * 考勤管理控制器
 */
@RestController
@RequestMapping("/api/attendance")
@CrossOrigin
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private UserService userService;

    @Autowired
    private ParentService parentService;

    /*
     * 记录考勤
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> recordAttendance(@RequestBody AttendanceDTO dto) {
        try {
            attendanceService.recordAttendance(dto);
            return Result.success("考勤记录成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 批量记录考勤
     */
    @PostMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> batchRecordAttendance(@RequestBody List<AttendanceDTO> attendanceList) {
        try {
            attendanceService.batchRecordAttendance(attendanceList);
            return Result.success("批量记录成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 分页查询考勤
     */
    @GetMapping("/page")
    public Result<Page<AttendanceDTO>> getAttendancePage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer courseId,
            @RequestParam(required = false) Integer studentId,
            @RequestParam(required = false) String date) {
        LocalDate attendanceDate = date != null ? LocalDate.parse(date) : null;

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        boolean isStudent = authorities.stream()
                .anyMatch(authority -> "ROLE_STUDENT".equals(authority.getAuthority()));

        if (isStudent) {
            Integer currentUserId = getCurrentUserId();
            // 学生只能查看自己的考勤
            if (studentId == null) {
                studentId = currentUserId;
            } else if (!studentId.equals(currentUserId)) {
                return Result.error("无权查看其他学生的考勤信息");
            }
        }

        // 检查是否是家长
        boolean isParent = authorities.stream()
                .anyMatch(authority -> "ROLE_PARENT".equals(authority.getAuthority()));

        if (isParent) {
            Integer currentUserId = getCurrentUserId();
            Integer associatedStudentId = parentService.getStudentIdByParentId(currentUserId);
            if (associatedStudentId == null) {
                return Result.error("未找到关联的学生信息");
            }
            // 家长只能查看关联学生的考勤
            if (studentId == null) {
                studentId = associatedStudentId;
            } else if (!studentId.equals(associatedStudentId)) {
                return Result.error("无权查看其他学生的考勤信息");
            }
        }

        Page<AttendanceDTO> page = attendanceService.getAttendancePage(current, size, courseId, studentId, attendanceDate);
        return Result.success(page);
    }

    /*
     * 获取考勤表
     */
    @GetMapping("/sheet")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<AttendanceDTO>> getAttendanceSheet(
            @RequestParam Integer courseId,
            @RequestParam String date) {
        LocalDate attendanceDate = LocalDate.parse(date);
        return Result.success(attendanceService.getAttendanceSheet(courseId, attendanceDate));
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
}

