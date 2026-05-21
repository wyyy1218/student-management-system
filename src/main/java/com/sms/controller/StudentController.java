package com.sms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.common.Result;
import com.sms.dto.StudentDTO;
import com.sms.dto.StudentDetailDTO;
import com.sms.dto.StudentSimpleDTO;
import com.sms.entity.User;
import com.sms.service.StudentService;
import com.sms.service.UserService;
import com.sms.service.ParentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Collection;
import java.util.List;

/*
 * 学生管理控制器
 */
@RestController
@RequestMapping("/api/students")
@CrossOrigin
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private UserService userService;

    @Autowired
    private ParentService parentService;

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
     * 分页查询学生
     * 管理员可以看到所有学生，教师只能看到自己担任班主任的班级的学生
     */
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<StudentDTO>> getStudentPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer classId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是管理员
        boolean isAdmin = authorities.stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        
        Integer headTeacherId = null;
        // 如果是教师，只查询自己担任班主任的班级的学生
        if (!isAdmin) {
            Integer currentUserId = getCurrentUserId();
            headTeacherId = currentUserId;
        }
        
        Page<StudentDTO> page = studentService.getStudentPage(current, size, keyword, classId, headTeacherId);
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
     * 根据ID查询学生
     */
    @GetMapping("/{id}")
    public Result<StudentDTO> getStudentById(@PathVariable Integer id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是家长
        boolean isParent = authorities.stream()
                .anyMatch(authority -> "ROLE_PARENT".equals(authority.getAuthority()));
        
        if (isParent) {
            // 家长只能查看关联的学生
            Integer currentUserId = getCurrentUserId();
            Integer associatedStudentId = parentService.getStudentIdByParentId(currentUserId);
            if (associatedStudentId == null || !id.equals(associatedStudentId)) {
                return Result.error("无权查看该学生信息");
            }
        }
        
        StudentDTO dto = studentService.getStudentById(id);
        return Result.success(dto);
    }

    /*
     * 学生详情
     */
    @GetMapping("/{id}/detail")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public Result<StudentDetailDTO> getStudentDetail(@PathVariable Integer id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        boolean isStudent = authorities.stream()
                .anyMatch(authority -> "ROLE_STUDENT".equals(authority.getAuthority()));
        if (isStudent) {
            Integer currentId = getCurrentStudentId();
            if (!id.equals(currentId)) {
                return Result.error("不允许访问");
            }
        }
        
        // 检查是否是家长
        boolean isParent = authorities.stream()
                .anyMatch(authority -> "ROLE_PARENT".equals(authority.getAuthority()));
        if (isParent) {
            // 家长只能查看关联的学生
            Integer currentUserId = getCurrentUserId();
            Integer associatedStudentId = parentService.getStudentIdByParentId(currentUserId);
            if (associatedStudentId == null || !id.equals(associatedStudentId)) {
                return Result.error("无权查看该学生信息");
            }
        }
        
        StudentDetailDTO detailDTO = studentService.getStudentDetail(id);
        if (detailDTO == null) {
            return Result.error("学生不存在");
        }
        return Result.success(detailDTO);
    }

    /*
     * 添加学生
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> addStudent(@Validated @RequestBody StudentDTO dto) {
        try {
            studentService.addStudent(dto);
            return Result.success("添加成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 更新学生信息
     */
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> updateStudent(@Validated @RequestBody StudentDTO dto) {
        try {
            studentService.updateStudent(dto);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 删除学生
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> deleteStudent(@PathVariable Integer id) {
        try {
            studentService.deleteStudent(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 根据班级ID查询学生列表
     */
    @GetMapping("/class/{classId}")
    public Result<?> getStudentsByClassId(@PathVariable Integer classId) {
        return Result.success(studentService.getStudentsByClassId(classId));
    }

    /*
     * 学生下拉选项
     */
    @GetMapping("/options")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<StudentSimpleDTO>> getStudentOptions() {
        return Result.success(studentService.getStudentOptions());
    }

    /*
     * 导出学生信息
     */
    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public void exportStudents(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Integer classId,
                               HttpServletResponse response) {
        studentService.exportStudents(keyword, classId, response);
    }

    /*
     * 家长查看关联学生信息
     */
    @GetMapping("/my-student")
    @PreAuthorize("hasRole('PARENT')")
    public Result<StudentDTO> getMyStudent() {
        Integer currentUserId = getCurrentUserId();
        Integer studentId = parentService.getStudentIdByParentId(currentUserId);
        if (studentId == null) {
            return Result.error("未找到关联的学生信息");
        }
        StudentDTO dto = studentService.getStudentById(studentId);
        return Result.success(dto);
    }
}

