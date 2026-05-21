package com.sms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.common.Result;
import com.sms.dto.UserDTO;
import com.sms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    /*
     * 分页查询用户
     */
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<UserDTO>> getUserPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role) {
        Page<UserDTO> page = userService.getUserPage(current, size, keyword, role);
        return Result.success(page);
    }

    /*
     * 获取教师列表（提供班主任分配等下拉数据）
     */
    @GetMapping("/teachers")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<UserDTO>> getTeacherList() {
        return Result.success(userService.getTeachers());
    }

    /*
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<UserDTO> getUserById(@PathVariable Integer id) {
        UserDTO dto = userService.getUserById(id);
        return Result.success(dto);
    }

    /*
     * 添加用户
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> addUser(@Validated @RequestBody UserDTO dto) {
        try {
            userService.addUser(dto);
            return Result.success("添加成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 更新用户信息
     */
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> updateUser(@Validated @RequestBody UserDTO dto) {
        try {
            userService.updateUser(dto);
            return Result.success("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /*
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> deleteUser(@PathVariable Integer id) {
        try {
            userService.deleteUser(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

