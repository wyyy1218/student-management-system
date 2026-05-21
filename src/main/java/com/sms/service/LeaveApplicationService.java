package com.sms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.dto.LeaveApplicationDTO;
import com.sms.entity.LeaveApplication;
import com.sms.entity.Student;
import com.sms.entity.User;
import com.sms.mapper.LeaveApplicationMapper;
import com.sms.mapper.StudentMapper;
import com.sms.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/*
 * 请假申请服务类
 */
@Service
public class LeaveApplicationService {

    @Autowired
    private LeaveApplicationMapper leaveApplicationMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private UserMapper userMapper;

    /*
     * 提交请假申请
     */
    @Transactional
    public boolean submitLeaveApplication(LeaveApplicationDTO dto) {
        LeaveApplication leave = new LeaveApplication();
        BeanUtils.copyProperties(dto, leave);
        leave.setStatus("待审批");
        return leaveApplicationMapper.insert(leave) > 0;
    }

    /*
     * 审批请假申请
     */
    @Transactional
    public boolean approveLeaveApplication(Integer leaveId, Integer approvedBy, String status) {
        LeaveApplication leave = leaveApplicationMapper.selectById(leaveId);
        if (leave == null) {
            throw new RuntimeException("请假申请不存在");
        }
        
        if (!"待审批".equals(leave.getStatus())) {
            throw new RuntimeException("该请假申请已处理");
        }
        
        leave.setStatus(status);
        leave.setApprovedBy(approvedBy);
        leave.setApprovedTime(LocalDateTime.now());
        return leaveApplicationMapper.updateById(leave) > 0;
    }

    /*
     * 分页查询请假申请
     */
    public Page<LeaveApplicationDTO> getLeaveApplicationPage(Integer current, Integer size, Integer studentId, String status) {
        Page<LeaveApplication> page = new Page<>(current, size);
        QueryWrapper<LeaveApplication> wrapper = new QueryWrapper<>();
        
        if (studentId != null) {
            wrapper.eq("student_id", studentId);
        }
        
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("created_time");
        Page<LeaveApplication> leavePage = leaveApplicationMapper.selectPage(page, wrapper);
        
        Page<LeaveApplicationDTO> dtoPage = new Page<>(current, size, leavePage.getTotal());
        List<LeaveApplicationDTO> dtoList = leavePage.getRecords().stream().map(leave -> {
            LeaveApplicationDTO dto = new LeaveApplicationDTO();
            BeanUtils.copyProperties(leave, dto);
            
            Student student = studentMapper.selectById(leave.getStudentId());
            if (student != null) {
                dto.setStudentNumber(student.getStudentNumber());
                dto.setStudentName(student.getName());
            }
            
            if (leave.getApprovedBy() != null) {
                User approver = userMapper.selectById(leave.getApprovedBy());
                if (approver != null) {
                    dto.setApprovedByName(approver.getUsername());
                }
            }
            
            return dto;
        }).collect(Collectors.toList());
        
        dtoPage.setRecords(dtoList);
        return dtoPage;
    }

    /*
     * 根据ID查询请假申请
     */
    public LeaveApplicationDTO getLeaveApplicationById(Integer leaveId) {
        LeaveApplication leave = leaveApplicationMapper.selectById(leaveId);
        if (leave == null) {
            return null;
        }
        
        LeaveApplicationDTO dto = new LeaveApplicationDTO();
        BeanUtils.copyProperties(leave, dto);
        
        Student student = studentMapper.selectById(leave.getStudentId());
        if (student != null) {
            dto.setStudentNumber(student.getStudentNumber());
            dto.setStudentName(student.getName());
        }
        
        if (leave.getApprovedBy() != null) {
            User approver = userMapper.selectById(leave.getApprovedBy());
            if (approver != null) {
                dto.setApprovedByName(approver.getUsername());
            }
        }
        
        return dto;
    }
}

