package com.sms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.dto.LoginRequest;
import com.sms.dto.LoginResponse;
import com.sms.dto.UserDTO;
import com.sms.entity.User;
import com.sms.mapper.UserMapper;
import com.sms.util.JwtUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/*
 * 用户服务类
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /*
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", request.getUsername());
        wrapper.eq("is_active", true);
        User user = userMapper.selectOne(wrapper);

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole(), user.getUserId());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUsername(user.getUsername());
        response.setRole(user.getRole());
        response.setUserId(user.getUserId());

        return response;
    }

    /*
     * 根据用户名查找用户
     */
    public User findByUsername(String username) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        return userMapper.selectOne(wrapper);
    }

    /*
     * 添加用户
     */
    @Transactional
    public boolean addUser(UserDTO dto) {
        // 检查用户名唯一性
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", dto.getUsername());
        User exist = userMapper.selectOne(wrapper);
        if (exist != null) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        BeanUtils.copyProperties(dto, user);
        // 如果提供了密码，则加密；否则使用默认密码
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        } else {
            user.setPassword(passwordEncoder.encode("123456")); // 默认密码
        }
        if (user.getIsActive() == null) {
            user.setIsActive(true);
        }
        return userMapper.insert(user) > 0;
    }

    /*
     * 更新用户信息
     */
    @Transactional
    public boolean updateUser(UserDTO dto) {
        User user = userMapper.selectById(dto.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 更新用户信息
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole());
        user.setIsActive(dto.getIsActive());

        // 如果提供了新密码，则更新密码
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        return userMapper.updateById(user) > 0;
    }

    /*
     * 删除用户
     */
    @Transactional
    public boolean deleteUser(Integer userId) {
        return userMapper.deleteById(userId) > 0;
    }

    /*
     * 根据ID查询用户
     */
    public UserDTO getUserById(Integer userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(user, dto);
        dto.setPassword(null); // 不返回密码
        return dto;
    }

    /*
     * 分页查询用户
     */
    public Page<UserDTO> getUserPage(Integer current, Integer size, String keyword, String role) {
        Page<User> page = new Page<>(current, size);
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("username", keyword)
                    .or().like("email", keyword)
                    .or().like("phone", keyword));
        }
        
        if (role != null && !role.isEmpty()) {
            wrapper.eq("role", role);
        }
        
        wrapper.orderByDesc("created_time");
        Page<User> userPage = userMapper.selectPage(page, wrapper);
        
        Page<UserDTO> dtoPage = new Page<>(current, size, userPage.getTotal());
        List<UserDTO> dtoList = userPage.getRecords().stream().map(user -> {
            UserDTO dto = new UserDTO();
            BeanUtils.copyProperties(user, dto);
            dto.setPassword(null); // 不返回密码
            return dto;
        }).collect(Collectors.toList());
        
        dtoPage.setRecords(dtoList);
        return dtoPage;
    }

    /*
     * 获取全部教师列表（仅返回基础信息）
     */
    public List<UserDTO> getTeachers() {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("role", "teacher");
        wrapper.eq("is_active", true);
        List<User> teachers = userMapper.selectList(wrapper);
        return teachers.stream().map(user -> {
            UserDTO dto = new UserDTO();
            BeanUtils.copyProperties(user, dto);
            dto.setPassword(null);
            return dto;
        }).collect(Collectors.toList());
    }
}

