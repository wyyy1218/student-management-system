package com.sms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.common.Result;
import com.sms.dto.LeaveApplicationDTO;
import com.sms.service.LeaveApplicationService;
import com.sms.service.ParentService;
import com.sms.service.UserService;
import com.sms.entity.User;
import com.sms.util.JwtUtil;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Collection;

/*
 * 请假申请控制器
 */
@RestController
@RequestMapping("/api/leave-applications")
@CrossOrigin
public class LeaveApplicationController {

    @Autowired
    private LeaveApplicationService leaveApplicationService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ParentService parentService;

    @Autowired
    private UserService userService;

    /*
     * 提交请假申请
     */
    @PostMapping
    public Result<?> submitLeaveApplication(@Validated @RequestBody LeaveApplicationDTO dto) {
        try {
            leaveApplicationService.submitLeaveApplication(dto);
            return Result.success("请假申请提交成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 审批请假申请
     */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> approveLeaveApplication(
            @PathVariable Integer id,
            @RequestParam String status,
            HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization").substring(7);
            Integer approvedBy = jwtUtil.getUserIdFromToken(token);
            leaveApplicationService.approveLeaveApplication(id, approvedBy, status);
            return Result.success("审批成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 分页查询请假申请
     */
    @GetMapping("/page")
    public Result<Page<LeaveApplicationDTO>> getLeaveApplicationPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer studentId,
            @RequestParam(required = false) String status) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        // 检查是否是家长
        boolean isParent = authorities.stream()
                .anyMatch(authority -> "ROLE_PARENT".equals(authority.getAuthority()));

        if (isParent) {
            Integer currentUserId = getCurrentUserId();
            Integer associatedStudentId = parentService.getStudentIdByParentId(currentUserId);
            if (associatedStudentId == null) {
                return Result.error("未找到关联的学生信息");
            }
            // 家长只能查看关联学生的请假记录
            if (studentId == null) {
                studentId = associatedStudentId;
            } else if (!studentId.equals(associatedStudentId)) {
                return Result.error("无权查看其他学生的请假信息");
            }
        }

        Page<LeaveApplicationDTO> page = leaveApplicationService.getLeaveApplicationPage(current, size, studentId, status);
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
     * 根据ID查询请假申请
     */
    @GetMapping("/{id}")
    public Result<LeaveApplicationDTO> getLeaveApplicationById(@PathVariable Integer id) {
        LeaveApplicationDTO dto = leaveApplicationService.getLeaveApplicationById(id);
        return Result.success(dto);
    }
}

