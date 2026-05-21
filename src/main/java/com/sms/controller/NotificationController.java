package com.sms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.common.Result;
import com.sms.dto.NotificationDTO;
import com.sms.service.NotificationService;
import com.sms.service.UserService;
import com.sms.entity.User;
import com.sms.util.JwtUtil;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/*
 * 通知管理控制器
 */
@RestController
@RequestMapping("/api/notifications")
@CrossOrigin
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    /*
     * 发送通知
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<?> sendNotification(@Validated @RequestBody NotificationDTO dto, HttpServletRequest request) {
        try {
            // 设置发送人为当前登录用户
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                Integer senderId = jwtUtil.getUserIdFromToken(token);
                dto.setSenderId(senderId);
            }
            
            notificationService.sendNotification(dto);
            return Result.success("通知发送成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 分页查询通知
     */
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<NotificationDTO>> getNotificationPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        Page<NotificationDTO> page = notificationService.getNotificationPage(current, size, keyword);
        return Result.success(page);
    }

    /*
     * 根据ID查询通知
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<NotificationDTO> getNotificationById(@PathVariable Integer id) {
        NotificationDTO dto = notificationService.getNotificationById(id);
        return Result.success(dto);
    }

    /*
     * 删除通知
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> deleteNotification(@PathVariable Integer id) {
        try {
            notificationService.deleteNotification(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 获取我的通知（用于学生和家长）
     */
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('STUDENT', 'PARENT')")
    public Result<Page<NotificationDTO>> getMyNotifications(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            Integer userId = null;
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                userId = jwtUtil.getUserIdFromToken(token);
            } else {
                // 备用方案：从SecurityContext获取
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                Object principal = authentication.getPrincipal();
                if (principal instanceof User) {
                    userId = ((User) principal).getUserId();
                } else {
                    String username = principal.toString();
                    User user = userService.findByUsername(username);
                    if (user != null) {
                        userId = user.getUserId();
                    }
                }
            }
            
            if (userId == null) {
                return Result.error("无法获取用户信息");
            }
            
            Page<NotificationDTO> page = notificationService.getMyNotifications(userId, current, size, keyword);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

