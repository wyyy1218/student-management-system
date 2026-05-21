package com.sms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.common.Result;
import com.sms.dto.RewardPunishmentDTO;
import com.sms.entity.User;
import com.sms.service.RewardPunishmentService;
import com.sms.service.UserService;
import com.sms.service.ParentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/*
 * 奖励处分管理控制器
 */
@RestController
@RequestMapping("/api/reward-punishments")
@CrossOrigin
public class RewardPunishmentController {

    @Autowired
    private RewardPunishmentService rewardPunishmentService;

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
     * 分页查询奖励处分
     */
    @GetMapping("/page")
    public Result<Page<RewardPunishmentDTO>> getRewardPunishmentPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer studentId,
            @RequestParam(required = false) String type) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isStudent = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_STUDENT".equals(authority.getAuthority()));
        if (isStudent) {
            studentId = getCurrentStudentId();
        }
        
        // 检查是否是家长
        boolean isParent = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_PARENT".equals(authority.getAuthority()));
        if (isParent) {
            Integer currentUserId = getCurrentUserId();
            Integer associatedStudentId = parentService.getStudentIdByParentId(currentUserId);
            if (associatedStudentId == null) {
                return Result.error("未找到关联的学生信息");
            }
            // 家长只能查看关联学生的奖励处分记录
            if (studentId == null) {
                studentId = associatedStudentId;
            } else if (!studentId.equals(associatedStudentId)) {
                return Result.error("无权查看其他学生的奖励处分信息");
            }
        }
        
        Page<RewardPunishmentDTO> page = rewardPunishmentService.getRewardPunishmentPage(current, size, studentId, type);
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
     * 根据ID查询奖励处分
     */
    @GetMapping("/{id}")
    public Result<RewardPunishmentDTO> getRewardPunishmentById(@PathVariable Integer id) {
        RewardPunishmentDTO dto = rewardPunishmentService.getRewardPunishmentById(id);
        return Result.success(dto);
    }

    /*
     * 添加奖励处分记录
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> addRewardPunishment(@Validated @RequestBody RewardPunishmentDTO dto) {
        try {
            rewardPunishmentService.addRewardPunishment(dto);
            return Result.success("添加成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 更新奖励处分记录
     */
    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> updateRewardPunishment(@Validated @RequestBody RewardPunishmentDTO dto) {
        try {
            rewardPunishmentService.updateRewardPunishment(dto);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 删除奖励处分记录
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> deleteRewardPunishment(@PathVariable Integer id) {
        try {
            rewardPunishmentService.deleteRewardPunishment(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

