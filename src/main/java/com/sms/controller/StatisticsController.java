package com.sms.controller;

import com.sms.common.Result;
import com.sms.dto.AttendanceStatisticsDTO;
import com.sms.dto.StatisticsDTO;
import com.sms.entity.User;
import com.sms.service.StatisticsService;
import com.sms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Collection;
import java.time.LocalDate;

/*
 * 统计报表控制器
 */
@RestController
@RequestMapping("/api/statistics")
@CrossOrigin
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private UserService userService;

    /*
     * 获取总体统计
     * 管理员可以看到所有数据，教师只能看到自己相关的数据
     */
    @GetMapping("/overall")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<StatisticsDTO> getOverallStatistics() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是管理员
        boolean isAdmin = authorities.stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        
        if (isAdmin) {
            // 管理员可以看到所有数据
            return Result.success(statisticsService.getOverallStatistics());
        } else {
            // 教师只能看到自己相关的数据
            Integer currentUserId = getCurrentUserId();
            return Result.success(statisticsService.getTeacherStatistics(currentUserId));
        }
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
     * 按学生统计考勤
     */
    @GetMapping("/attendance/student")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<AttendanceStatisticsDTO> getAttendanceStatisticsByStudent(
            @RequestParam(required = false) Integer studentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getAttendanceStatisticsByStudent(studentId, startDate, endDate));
    }
    
    /*
     * 按课程统计考勤
     */
    @GetMapping("/attendance/course")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<AttendanceStatisticsDTO> getAttendanceStatisticsByCourse(
            @RequestParam(required = false) Integer courseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getAttendanceStatisticsByCourse(courseId, startDate, endDate));
    }
    
    /*
     * 按日期统计考勤（用于折线图）
     */
    @GetMapping("/attendance/date")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<AttendanceStatisticsDTO> getAttendanceStatisticsByDate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getAttendanceStatisticsByDate(startDate, endDate));
    }
    
    /*
     * 导出考勤统计Excel
     */
    @GetMapping("/attendance/export")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public void exportAttendanceStatistics(
            @RequestParam(required = false) Integer studentId,
            @RequestParam(required = false) Integer courseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, defaultValue = "student") String type,
            HttpServletResponse response) {
        statisticsService.exportAttendanceStatistics(studentId, courseId, startDate, endDate, type, response);
    }
}

