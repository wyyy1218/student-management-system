package com.sms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.common.Result;
import com.sms.dto.ParentDTO;
import com.sms.service.ParentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 * 家长管理控制器
 */
@RestController
@RequestMapping("/parents")
@CrossOrigin
public class ParentController {

    @Autowired
    private ParentService parentService;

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
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<ParentDTO> getParentById(@PathVariable Integer id) {
        ParentDTO dto = parentService.getParentById(id);
        return Result.success(dto);
    }

    /*
     * 根据学生ID查询家长列表
     */
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public Result<List<ParentDTO>> getParentsByStudentId(@PathVariable Integer studentId) {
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

