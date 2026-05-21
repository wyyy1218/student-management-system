package com.sms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.common.Result;
import com.sms.dto.ParentDTO;
import com.sms.service.ParentService;
import com.sms.service.UserService;
import com.sms.entity.User;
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
 * 家长管理控制器
 */
@RestController
@RequestMapping("/api/parents")
@CrossOrigin
public class ParentController {

    @Autowired
    private ParentService parentService;

    @Autowired
    private UserService userService;

    /*
     * 分页查询家长
     */
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<Page<ParentDTO>> getParentPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        Page<ParentDTO> page = parentService.getParentPage(current, size, keyword);
        return Result.success(page);
    }

    /*
     * 根据ID查询家长
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'PARENT')")
    public Result<ParentDTO> getParentById(@PathVariable Integer id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是家长
        boolean isParent = authorities.stream()
                .anyMatch(authority -> "ROLE_PARENT".equals(authority.getAuthority()));
        
        if (isParent) {
            // 家长只能查看自己的信息
            Integer currentUserId = getCurrentUserId();
            if (!id.equals(currentUserId)) {
                return Result.error("无权查看其他家长信息");
            }
        }
        
        ParentDTO dto = parentService.getParentById(id);
        return Result.success(dto);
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
     * 根据学生ID查询家长列表
     */
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'PARENT')")
    public Result<List<ParentDTO>> getParentsByStudentId(@PathVariable Integer studentId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是家长
        boolean isParent = authorities.stream()
                .anyMatch(authority -> "ROLE_PARENT".equals(authority.getAuthority()));
        
        if (isParent) {
            // 家长只能查看关联学生的家长列表
            Integer currentUserId = getCurrentUserId();
            Integer associatedStudentId = parentService.getStudentIdByParentId(currentUserId);
            if (associatedStudentId == null || !studentId.equals(associatedStudentId)) {
                return Result.error("无权查看该学生的家长信息");
            }
        }
        
        List<ParentDTO> parents = parentService.getParentsByStudentId(studentId);
        return Result.success(parents);
    }

    /*
     * 添加家长
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> addParent(@Validated @RequestBody ParentDTO dto) {
        try {
            parentService.addParent(dto);
            return Result.success("添加成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 更新家长信息
     */
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> updateParent(@Validated @RequestBody ParentDTO dto) {
        try {
            parentService.updateParent(dto);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 删除家长
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> deleteParent(@PathVariable Integer id) {
        try {
            parentService.deleteParent(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

