package com.sms.controller;

import com.sms.common.Result;
import com.sms.entity.Class;
import com.sms.entity.User;
import com.sms.service.ClassService;
import com.sms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/*
 * 班级管理控制器
 */
@RestController
@RequestMapping("/api/classes")
@CrossOrigin
public class ClassController {

    @Autowired
    private ClassService classService;

    @Autowired
    private UserService userService;

    /*
     * 获取所有班级
     * 管理员可以看到所有班级，教师只能看到自己担任班主任的班级
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<Class>> getAllClasses() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        
        // 检查是否是管理员
        boolean isAdmin = authorities.stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        
        if (isAdmin) {
            // 管理员可以看到所有班级
            List<Class> distinctClasses = classService.getAll().stream().distinct().collect(Collectors.toList());
            return Result.success(distinctClasses);
        } else {
            // 教师只能看到自己担任班主任的班级
            Integer currentUserId = getCurrentUserId();
            List<Class> classes = classService.getClassesByHeadTeacherId(currentUserId);
            return Result.success(classes);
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
     * 根据ID查询班级
     */
    @GetMapping("/{id}")
    public Result<Class> getClassById(@PathVariable Integer id) {
        return Result.success(classService.getById(id));
    }

    /*
     * 添加班级
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> addClass(@RequestBody Class clazz) {
        try {
            classService.save(clazz);
            return Result.success("添加成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 更新班级
     */
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> updateClass(@RequestBody Class clazz) {
        try {
            classService.update(clazz);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 删除班级
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> deleteClass(@PathVariable Integer id) {
        try {
            classService.delete(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

