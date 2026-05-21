package com.sms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.common.Result;
import com.sms.dto.LeaveApplicationDTO;
import com.sms.service.LeaveApplicationService;
import com.sms.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/*
 * 请假申请控制器
 */
@RestController
@RequestMapping("/leave-applications")
@CrossOrigin
public class LeaveApplicationController {

    @Autowired
    private LeaveApplicationService leaveApplicationService;

    @Autowired
    private JwtUtil jwtUtil;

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
        Page<LeaveApplicationDTO> page = leaveApplicationService.getLeaveApplicationPage(current, size, studentId, status);
        return Result.success(page);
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

