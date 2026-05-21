package com.sms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.dto.AttendanceDTO;
import com.sms.entity.Attendance;
import com.sms.entity.Student;
import com.sms.mapper.AttendanceMapper;
import com.sms.mapper.StudentMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/*
 * 考勤服务类
 */
@Service
public class AttendanceService {

    @Autowired
    private AttendanceMapper attendanceMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private CourseService courseService;

    /*
     * 记录考勤
     */
    @Transactional
    public boolean recordAttendance(AttendanceDTO dto) {
        Attendance attendance = new Attendance();
        BeanUtils.copyProperties(dto, attendance);
        
        // 检查是否已有记录
        QueryWrapper<Attendance> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", dto.getStudentId());
        wrapper.eq("course_id", dto.getCourseId());
        wrapper.eq("attendance_date", dto.getAttendanceDate());
        Attendance exist = attendanceMapper.selectOne(wrapper);
        
        if (exist != null) {
            attendance.setAttendanceId(exist.getAttendanceId());
            return attendanceMapper.updateById(attendance) > 0;
        } else {
            return attendanceMapper.insert(attendance) > 0;
        }
    }

    /*
     * 批量记录考勤
     */
    @Transactional
    public boolean batchRecordAttendance(List<AttendanceDTO> attendanceList) {
        // 去重处理：根据学生ID、课程ID和日期去重
        Map<String, AttendanceDTO> uniqueMap = new HashMap<>();
        for (AttendanceDTO dto : attendanceList) {
            String key = dto.getStudentId() + "_" + dto.getCourseId() + "_" + dto.getAttendanceDate();
            // 如果已存在，保留最新的（后处理的会覆盖前面的）
            uniqueMap.put(key, dto);
        }
        
        // 处理去重后的记录
        for (AttendanceDTO dto : uniqueMap.values()) {
            recordAttendance(dto);
        }
        return true;
    }

    /*
     * 分页查询考勤（去重处理）
     */
    public Page<AttendanceDTO> getAttendancePage(Integer current, Integer size, Integer courseId, Integer studentId, LocalDate date) {
        // 先查询所有符合条件的记录（不分页）
        QueryWrapper<Attendance> queryWrapper = new QueryWrapper<>();
        
        if (courseId != null) {
            queryWrapper.eq("course_id", courseId);
        }
        
        if (studentId != null) {
            queryWrapper.eq("student_id", studentId);
        }
        
        if (date != null) {
            queryWrapper.eq("attendance_date", date);
        }
        
        queryWrapper.orderByDesc("attendance_date", "attendance_id");
        List<Attendance> allAttendances = attendanceMapper.selectList(queryWrapper);
        
        // 使用LinkedHashMap保持插入顺序，同时去重
        // Key: studentId_courseId_date, Value: Attendance (保留attendanceId最大的)
        Map<String, Attendance> uniqueMap = new LinkedHashMap<>();
        
        for (Attendance attendance : allAttendances) {
            // 跳过无效记录
            if (attendance.getStudentId() == null || 
                attendance.getCourseId() == null || 
                attendance.getAttendanceDate() == null) {
                continue;
            }
            
            // 生成唯一键：学生ID_课程ID_日期
            String key = attendance.getStudentId() + "_" + 
                         attendance.getCourseId() + "_" + 
                         attendance.getAttendanceDate().toString();
            
            Attendance existing = uniqueMap.get(key);
            
            if (existing == null) {
                // 第一次遇到这个key，直接添加
                uniqueMap.put(key, attendance);
            } else {
                // 已存在，比较attendanceId，保留ID更大的（更新的）记录
                Integer currentId = attendance.getAttendanceId();
                Integer existingId = existing.getAttendanceId();
                
                if (currentId != null) {
                    if (existingId == null || currentId > existingId) {
                        uniqueMap.put(key, attendance);
                    }
                }
            }
        }
        
        // 转换为DTO列表，使用Set确保最终结果没有重复
        Map<String, AttendanceDTO> finalDtoMap = new LinkedHashMap<>();
        
        for (Attendance attendance : uniqueMap.values()) {
            String key = attendance.getStudentId() + "_" + 
                        attendance.getCourseId() + "_" + 
                        attendance.getAttendanceDate().toString();
            
            // 如果finalDtoMap中已存在相同的key，跳过（理论上不应该发生，但双重保险）
            if (finalDtoMap.containsKey(key)) {
                AttendanceDTO existingDto = finalDtoMap.get(key);
                if (attendance.getAttendanceId() != null && 
                    existingDto.getAttendanceId() != null &&
                    attendance.getAttendanceId() > existingDto.getAttendanceId()) {
                    // 如果当前记录的ID更大，替换
                } else {
                    continue; // 跳过重复的
                }
            }
            
            AttendanceDTO dto = new AttendanceDTO();
            BeanUtils.copyProperties(attendance, dto);
            
            Student student = studentMapper.selectById(attendance.getStudentId());
            if (student != null) {
                dto.setStudentNumber(student.getStudentNumber());
                dto.setStudentName(student.getName());
            }
            
            com.sms.dto.CourseDto course = courseService.getCourseById(attendance.getCourseId());
            if (course != null) {
                dto.setCourseName(course.getCourseName());
            }
            
            finalDtoMap.put(key, dto);
        }
        
        // 转换为列表并排序
        List<AttendanceDTO> allDtoList = new ArrayList<>(finalDtoMap.values());
        allDtoList.sort((a, b) -> {
            // 先按日期降序排序
            if (a.getAttendanceDate() != null && b.getAttendanceDate() != null) {
                int dateCompare = b.getAttendanceDate().compareTo(a.getAttendanceDate());
                if (dateCompare != 0) {
                    return dateCompare;
                }
            }
            // 如果日期相同，按attendanceId降序排序
            if (a.getAttendanceId() != null && b.getAttendanceId() != null) {
                return b.getAttendanceId().compareTo(a.getAttendanceId());
            }
            return 0;
        });
        
        // 最终去重检查：使用Set确保绝对没有重复
        Set<String> seenKeys = new LinkedHashSet<>();
        List<AttendanceDTO> finalList = new ArrayList<>();
        
        for (AttendanceDTO dto : allDtoList) {
            if (dto.getStudentId() == null || dto.getCourseId() == null || dto.getAttendanceDate() == null) {
                continue;
            }
            
            String finalKey = dto.getStudentId() + "_" + 
                            dto.getCourseId() + "_" + 
                            dto.getAttendanceDate().toString();
            
            if (!seenKeys.contains(finalKey)) {
                seenKeys.add(finalKey);
                finalList.add(dto);
            }
        }
        
        // 计算分页
        int total = finalList.size();
        int start = (current - 1) * size;
        int end = Math.min(start + size, total);
        
        List<AttendanceDTO> pageList = start < total ? finalList.subList(start, end) : new ArrayList<>();
        
        Page<AttendanceDTO> dtoPage = new Page<>(current, size, total);
        dtoPage.setRecords(pageList);
        return dtoPage;
    }

    /*
     * 获取考勤表（按课程和日期）
     */
    public List<AttendanceDTO> getAttendanceSheet(Integer courseId, LocalDate date) {
        QueryWrapper<Attendance> wrapper = new QueryWrapper<>();
        wrapper.eq("course_id", courseId);
        wrapper.eq("attendance_date", date);
        List<Attendance> attendances = attendanceMapper.selectList(wrapper);
        
        return attendances.stream().map(attendance -> {
            AttendanceDTO dto = new AttendanceDTO();
            BeanUtils.copyProperties(attendance, dto);
            
            Student student = studentMapper.selectById(attendance.getStudentId());
            if (student != null) {
                dto.setStudentNumber(student.getStudentNumber());
                dto.setStudentName(student.getName());
            }
            
            com.sms.dto.CourseDto course = courseService.getCourseById(attendance.getCourseId());
            if (course != null) {
                dto.setCourseName(course.getCourseName());
            }
            
            return dto;
        }).collect(Collectors.toList());
    }
}

