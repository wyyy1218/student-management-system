package com.sms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.common.Result;
import com.sms.dto.GradeDTO;
import com.sms.dto.GradeImportResultDTO;
import com.sms.dto.GradeStatisticsDTO;
import com.sms.entity.User;
import com.sms.service.GradeService;
import com.sms.service.UserService;
import com.sms.service.ParentService;
import com.sms.entity.Course;
import com.sms.mapper.CourseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;

/*
 * 成绩管理控制器
 */
@RestController
@RequestMapping("/api/grades")
@CrossOrigin
public class GradeController {

    @Autowired
    private GradeService gradeService;

    @Autowired
    private UserService userService;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private ParentService parentService;

    /*
     * 录入成绩
     * 管理员可以录入任何成绩，教师只能录入自己课程的学生的成绩
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> recordGrade(@RequestBody GradeDTO dto) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
            
            // 检查是否是管理员
            boolean isAdmin = authorities.stream()
                    .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
            
            // 如果是教师，需要验证是否是该教师的课程
            Integer teacherId = null;
            if (!isAdmin) {
                boolean isTeacher = authorities.stream()
                        .anyMatch(authority -> "ROLE_TEACHER".equals(authority.getAuthority()));
                if (isTeacher) {
                    teacherId = getCurrentUserId();
                }
            }
            
            gradeService.recordGrade(dto, teacherId);
            return Result.success("成绩录入成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 批量录入成绩
     * 管理员可以录入任何成绩，教师只能录入自己课程的学生的成绩
     */
    @PostMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> batchRecordGrades(@RequestBody List<GradeDTO> gradeList) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
            
            // 检查是否是管理员
            boolean isAdmin = authorities.stream()
                    .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
            
            // 如果是教师，需要验证是否是该教师的课程
            Integer teacherId = null;
            if (!isAdmin) {
                boolean isTeacher = authorities.stream()
                        .anyMatch(authority -> "ROLE_TEACHER".equals(authority.getAuthority()));
                if (isTeacher) {
                    teacherId = getCurrentUserId();
                }
            }
            
            gradeService.batchRecordGrades(gradeList, teacherId);
            return Result.success("批量录入成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 分页查询成绩
     * 管理员可以查看所有成绩，教师只能查看自己课程的学生的成绩，家长只能查看关联学生的成绩
     */
    @GetMapping("/page")
    public Result<Page<GradeDTO>> getGradePage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer courseId,
            @RequestParam(required = false) Integer studentId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是管理员
        boolean isAdmin = authorities.stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        
        // 检查是否是家长
        boolean isParent = authorities.stream()
                .anyMatch(authority -> "ROLE_PARENT".equals(authority.getAuthority()));
        
        // 如果是家长，只能查看关联学生的成绩
        if (isParent) {
            Integer currentUserId = getCurrentUserId();
            Integer associatedStudentId = parentService.getStudentIdByParentId(currentUserId);
            if (associatedStudentId == null) {
                return Result.error("未找到关联的学生信息");
            }
            // 强制设置为关联的学生ID
            studentId = associatedStudentId;
        }
        
        // 如果是教师，需要限制只能查看自己课程的学生的成绩
        Integer teacherId = null;
        if (!isAdmin && !isParent) {
            boolean isTeacher = authorities.stream()
                    .anyMatch(authority -> "ROLE_TEACHER".equals(authority.getAuthority()));
            if (isTeacher) {
                teacherId = getCurrentUserId();
            }
        }
        
        Page<GradeDTO> page = gradeService.getGradePage(current, size, courseId, studentId, teacherId);
        return Result.success(page);
    }

    /*
     * 根据学生ID查询成绩
     * 学生只能查看自己的成绩，管理员和教师可以查看任何学生的成绩，家长只能查看关联学生的成绩
     */
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public Result<List<GradeDTO>> getGradesByStudentId(@PathVariable Integer studentId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是学生
        boolean isStudent = authorities.stream()
                .anyMatch(authority -> "ROLE_STUDENT".equals(authority.getAuthority()));
        
        if (isStudent) {
            // 学生只能查看自己的成绩
            Integer currentUserId = getCurrentUserId();
            if (!studentId.equals(currentUserId)) {
                return Result.error("无权查看其他学生的成绩");
            }
        }
        
        // 检查是否是家长
        boolean isParent = authorities.stream()
                .anyMatch(authority -> "ROLE_PARENT".equals(authority.getAuthority()));
        
        if (isParent) {
            // 家长只能查看关联学生的成绩
            Integer currentUserId = getCurrentUserId();
            Integer associatedStudentId = parentService.getStudentIdByParentId(currentUserId);
            if (associatedStudentId == null || !studentId.equals(associatedStudentId)) {
                return Result.error("无权查看该学生的成绩");
            }
        }
        // 管理员和教师可以查看任何学生的成绩
        
        return Result.success(gradeService.getGradesByStudentId(studentId));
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
     * 根据课程ID查询成绩
     * 管理员可以查看任何课程的成绩，教师只能查看自己课程的成绩
     */
    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<GradeDTO>> getGradesByCourseId(@PathVariable Integer courseId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是管理员
        boolean isAdmin = authorities.stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        
        // 如果是教师，需要验证该课程是否属于该教师
        if (!isAdmin) {
            boolean isTeacher = authorities.stream()
                    .anyMatch(authority -> "ROLE_TEACHER".equals(authority.getAuthority()));
            if (isTeacher) {
                Integer teacherId = getCurrentUserId();
                // 验证课程是否属于该教师
                Course course = courseMapper.selectById(courseId);
                if (course == null) {
                    return Result.error("课程不存在");
                }
                if (!teacherId.equals(course.getTeacherId())) {
                    return Result.error("无权查看该课程的成绩");
                }
            }
        }
        
        return Result.success(gradeService.getGradesByCourseId(courseId));
    }

    /*
     * 导出Excel模板
     */
    @GetMapping("/template")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ByteArrayResource> downloadTemplate() {
        byte[] data = gradeService.generateGradeTemplate();
        ByteArrayResource resource = new ByteArrayResource(data);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=grade_template.xlsx")
                .contentLength(data.length)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(resource);
    }

    /*
     * Excel 批量导入
     * 管理员可以导入任何课程的成绩，教师只能导入自己课程的成绩
     */
    @PostMapping("/import")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<GradeImportResultDTO> importGrades(@RequestParam Integer courseId,
                                                     @RequestParam("file") MultipartFile file) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是管理员
        boolean isAdmin = authorities.stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        
        // 如果是教师，需要验证该课程是否属于该教师
        Integer teacherId = null;
        if (!isAdmin) {
            boolean isTeacher = authorities.stream()
                    .anyMatch(authority -> "ROLE_TEACHER".equals(authority.getAuthority()));
            if (isTeacher) {
                teacherId = getCurrentUserId();
            }
        }
        
        return Result.success(gradeService.importGrades(courseId, file, teacherId));
    }

    /*
     * 成绩统计
     * 管理员可以查看所有成绩统计，教师只能查看自己课程的学生的成绩统计
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<GradeStatisticsDTO> getGradeStatistics(@RequestParam(required = false) Integer courseId,
                                                         @RequestParam(required = false) Integer studentId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是管理员
        boolean isAdmin = authorities.stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        
        // 如果是教师，需要限制只能查看自己课程的学生的成绩统计
        Integer teacherId = null;
        if (!isAdmin) {
            boolean isTeacher = authorities.stream()
                    .anyMatch(authority -> "ROLE_TEACHER".equals(authority.getAuthority()));
            if (isTeacher) {
                teacherId = getCurrentUserId();
            }
        }
        
        return Result.success(gradeService.getGradeStatistics(courseId, studentId, teacherId));
    }
}

