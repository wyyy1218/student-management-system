package com.sms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.dto.RewardPunishmentDTO;
import com.sms.entity.RewardPunishment;
import com.sms.entity.Student;
import com.sms.entity.User;
import com.sms.mapper.RewardPunishmentMapper;
import com.sms.mapper.StudentMapper;
import com.sms.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/*
 * 奖励处分服务类
 */
@Service
public class RewardPunishmentService {

    @Autowired
    private RewardPunishmentMapper rewardPunishmentMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private UserMapper userMapper;

    /*
     * 添加奖励处分记录
     */
    @Transactional
    public boolean addRewardPunishment(RewardPunishmentDTO dto) {
        RewardPunishment rp = new RewardPunishment();
        BeanUtils.copyProperties(dto, rp);
        return rewardPunishmentMapper.insert(rp) > 0;
    }

    /*
     * 更新奖励处分记录
     */
    @Transactional
    public boolean updateRewardPunishment(RewardPunishmentDTO dto) {
        RewardPunishment rp = new RewardPunishment();
        BeanUtils.copyProperties(dto, rp);
        return rewardPunishmentMapper.updateById(rp) > 0;
    }

    /*
     * 删除奖励处分记录
     */
    @Transactional
    public boolean deleteRewardPunishment(Integer rpId) {
        return rewardPunishmentMapper.deleteById(rpId) > 0;
    }

    /*
     * 分页查询奖励处分
     */
    public Page<RewardPunishmentDTO> getRewardPunishmentPage(Integer current, Integer size, Integer studentId, String type) {
        QueryWrapper<RewardPunishment> wrapper = new QueryWrapper<>();
        
        if (studentId != null) {
            wrapper.eq("student_id", studentId);
        }
        
        if (type != null && !type.isEmpty()) {
            wrapper.eq("type", type);
        }
        
        wrapper.orderByDesc("issue_date", "created_time");
        
        // 先查询所有符合条件的记录，然后去重
        List<RewardPunishment> allRecords = rewardPunishmentMapper.selectList(wrapper);
        
        // 去重：基于(student_id, type, title, issue_date)组合去重，保留最新的记录
        Map<String, RewardPunishmentDTO> uniqueMap = new LinkedHashMap<>();
        for (RewardPunishment rp : allRecords) {
            // 生成唯一键：student_id + type + title + issue_date
            String uniqueKey = rp.getStudentId() + "|" + rp.getType() + "|" + rp.getTitle() + "|" + rp.getIssueDate();
            
            // 如果该组合还没有记录，或者当前记录更新，则添加/更新
            if (!uniqueMap.containsKey(uniqueKey)) {
                RewardPunishmentDTO dto = new RewardPunishmentDTO();
                BeanUtils.copyProperties(rp, dto);
                
                Student student = studentMapper.selectById(rp.getStudentId());
                if (student != null) {
                    dto.setStudentNumber(student.getStudentNumber());
                    dto.setStudentName(student.getName());
                }
                
                User issuer = userMapper.selectById(rp.getIssuedBy());
                if (issuer != null) {
                    dto.setIssuedByName(issuer.getUsername());
                }
                
                uniqueMap.put(uniqueKey, dto);
            }
        }
        
        // 转换为列表并按issue_date降序排列
        List<RewardPunishmentDTO> allDtoList = new ArrayList<>(uniqueMap.values());
        allDtoList.sort((a, b) -> {
            if (a.getIssueDate() != null && b.getIssueDate() != null) {
                int dateCompare = b.getIssueDate().compareTo(a.getIssueDate());
                if (dateCompare != 0) {
                    return dateCompare;
                }
            }
            return 0;
        });
        
        // 手动分页
        long totalCount = allDtoList.size();
        int start = (int) ((current - 1) * size);
        int end = Math.min(start + size, allDtoList.size());
        List<RewardPunishmentDTO> dtoList = start < allDtoList.size() 
                ? allDtoList.subList(start, end) 
                : new ArrayList<>();
        
        Page<RewardPunishmentDTO> dtoPage = new Page<>(current, size, totalCount);
        dtoPage.setRecords(dtoList);
        return dtoPage;
    }

    /*
     * 根据ID查询奖励处分
     */
    public RewardPunishmentDTO getRewardPunishmentById(Integer rpId) {
        RewardPunishment rp = rewardPunishmentMapper.selectById(rpId);
        if (rp == null) {
            return null;
        }
        
        RewardPunishmentDTO dto = new RewardPunishmentDTO();
        BeanUtils.copyProperties(rp, dto);
        
        Student student = studentMapper.selectById(rp.getStudentId());
        if (student != null) {
            dto.setStudentNumber(student.getStudentNumber());
            dto.setStudentName(student.getName());
        }
        
        User issuer = userMapper.selectById(rp.getIssuedBy());
        if (issuer != null) {
            dto.setIssuedByName(issuer.getUsername());
        }
        
        return dto;
    }
}

