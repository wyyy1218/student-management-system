package com.sms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.dto.ParentDTO;
import com.sms.entity.Parent;
import com.sms.entity.Student;
import com.sms.entity.User;
import com.sms.mapper.ParentMapper;
import com.sms.mapper.StudentMapper;
import com.sms.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/*
 * 家长服务类
 */
@Service
public class ParentService {

    @Autowired
    private ParentMapper parentMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /*
     * 添加家长
     */
    @Transactional
    public boolean addParent(ParentDTO dto) {
        // 检查学生是否存在
        Student student = studentMapper.selectById(dto.getStudentId());
        if (student == null) {
            throw new RuntimeException("学生不存在");
        }

        // 创建用户账户
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode("123456")); // 默认密码
        user.setRole("parent");
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setIsActive(true);
        userMapper.insert(user);

        // 创建家长记录
        Parent parent = new Parent();
        parent.setParentId(user.getUserId());
        parent.setStudentId(dto.getStudentId());
        parent.setRelationship(dto.getRelationship());
        parent.setWorkplace(dto.getWorkplace());
        parentMapper.insert(parent);

        return true;
    }

    /*
     * 更新家长信息
     */
    @Transactional
    public boolean updateParent(ParentDTO dto) {
        Parent parent = parentMapper.selectById(dto.getParentId());
        if (parent == null) {
            throw new RuntimeException("家长不存在");
        }

        // 更新家长信息
        parent.setRelationship(dto.getRelationship());
        parent.setWorkplace(dto.getWorkplace());
        parentMapper.updateById(parent);

        // 更新用户信息
        User user = userMapper.selectById(dto.getParentId());
        if (user != null) {
            user.setEmail(dto.getEmail());
            user.setPhone(dto.getPhone());
            userMapper.updateById(user);
        }

        return true;
    }

    /*
     * 删除家长
     */
    @Transactional
    public boolean deleteParent(Integer parentId) {
        // 删除家长记录（级联删除用户）
        return parentMapper.deleteById(parentId) > 0;
    }

    /*
     * 根据ID查询家长
     */
    public ParentDTO getParentById(Integer parentId) {
        Parent parent = parentMapper.selectById(parentId);
        if (parent == null) {
            return null;
        }

        ParentDTO dto = new ParentDTO();
        BeanUtils.copyProperties(parent, dto);

        // 查询用户信息
        User user = userMapper.selectById(parentId);
        if (user != null) {
            dto.setUsername(user.getUsername());
            dto.setEmail(user.getEmail());
            dto.setPhone(user.getPhone());
        }

        // 查询学生信息
        Student student = studentMapper.selectById(parent.getStudentId());
        if (student != null) {
            dto.setStudentName(student.getName());
            dto.setStudentNumber(student.getStudentNumber());
        }

        return dto;
    }

    /*
     * 根据学生ID查询家长列表
     */
    public List<ParentDTO> getParentsByStudentId(Integer studentId) {
        QueryWrapper<Parent> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", studentId);
        List<Parent> parents = parentMapper.selectList(wrapper);

        return parents.stream().map(parent -> {
            ParentDTO dto = new ParentDTO();
            BeanUtils.copyProperties(parent, dto);

            // 查询用户信息
            User user = userMapper.selectById(parent.getParentId());
            if (user != null) {
                dto.setUsername(user.getUsername());
                dto.setEmail(user.getEmail());
                dto.setPhone(user.getPhone());
            }

            // 查询学生信息
            Student student = studentMapper.selectById(parent.getStudentId());
            if (student != null) {
                dto.setStudentName(student.getName());
                dto.setStudentNumber(student.getStudentNumber());
            }

            return dto;
        }).collect(Collectors.toList());
    }

    /*
     * 分页查询家长
     */
    public Page<ParentDTO> getParentPage(Integer current, Integer size, String keyword) {
        Page<Parent> page = new Page<>(current, size);
        QueryWrapper<Parent> wrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            // 需要通过关联查询，这里简化处理
            wrapper.orderByDesc("created_time");
        } else {
            wrapper.orderByDesc("created_time");
        }
        
        Page<Parent> parentPage = parentMapper.selectPage(page, wrapper);
        
        Page<ParentDTO> dtoPage = new Page<>(current, size, parentPage.getTotal());
        List<ParentDTO> dtoList = parentPage.getRecords().stream().map(parent -> {
            ParentDTO dto = new ParentDTO();
            BeanUtils.copyProperties(parent, dto);

            // 查询用户信息
            User user = userMapper.selectById(parent.getParentId());
            if (user != null) {
                dto.setUsername(user.getUsername());
                dto.setEmail(user.getEmail());
                dto.setPhone(user.getPhone());
            }

            // 查询学生信息
            Student student = studentMapper.selectById(parent.getStudentId());
            if (student != null) {
                dto.setStudentName(student.getName());
                dto.setStudentNumber(student.getStudentNumber());
            }

            return dto;
        }).collect(Collectors.toList());
        
        dtoPage.setRecords(dtoList);
        return dtoPage;
    }

    /*
     * 根据家长ID获取关联的学生ID
     * 用于权限验证和数据范围限制
     */
    public Integer getStudentIdByParentId(Integer parentId) {
        Parent parent = parentMapper.selectById(parentId);
        if (parent == null) {
            return null;
        }
        return parent.getStudentId();
    }
}

