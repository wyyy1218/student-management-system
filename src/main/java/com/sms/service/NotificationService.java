package com.sms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.dto.NotificationDTO;
import com.sms.entity.Notification;
import com.sms.entity.Student;
import com.sms.entity.User;
import com.sms.mapper.NotificationMapper;
import com.sms.mapper.StudentMapper;
import com.sms.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/*
 * 通知服务类
 */
@Service
public class NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StudentMapper studentMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /*
     * 创建并发送通知
     */
    @Transactional
    public boolean sendNotification(NotificationDTO dto) {
        Notification notification = new Notification();
        BeanUtils.copyProperties(dto, notification);
        notification.setSendTime(LocalDateTime.now());

        // 将targetIds列表转换为JSON字符串
        if (dto.getTargetIds() != null && !dto.getTargetIds().isEmpty()) {
            try {
                notification.setTargetIds(objectMapper.writeValueAsString(dto.getTargetIds()));
            } catch (Exception e) {
                throw new RuntimeException("目标ID列表格式错误");
            }
        } else {
            notification.setTargetIds("[]");
        }

        // 计算接收人数
        int targetCount = calculateTargetCount(dto.getTargetType(), dto.getTargetIds());
        notificationMapper.insert(notification);

        // 模拟发送通知（原型阶段）
        // 在实际环境中，这里可以调用邮件服务、短信服务等
        simulateSendNotification(notification, targetCount);

        return true;
    }

    /*
     * 计算接收对象数量
     */
    private int calculateTargetCount(String targetType, List<Integer> targetIds) {
        if (targetType == null) {
            return 0;
        }

        switch (targetType) {
            case "全体":
                // 计算所有学生和家长的总数
                long studentCount = studentMapper.selectCount(null);
                QueryWrapper<User> parentWrapper = new QueryWrapper<>();
                parentWrapper.eq("role", "parent");
                long parentCount = userMapper.selectCount(parentWrapper);
                return (int) (studentCount + parentCount);

            case "班级":
                if (targetIds == null || targetIds.isEmpty()) {
                    return 0;
                }
                int total = 0;
                for (Integer classId : targetIds) {
                    QueryWrapper<Student> wrapper = new QueryWrapper<>();
                    wrapper.eq("class_id", classId);
                    total += studentMapper.selectCount(wrapper);
                }
                return total;

            case "学生":
                return targetIds != null ? targetIds.size() : 0;

            case "家长":
                return targetIds != null ? targetIds.size() : 0;

            default:
                return 0;
        }
    }

    /*
     * 模拟发送通知
     */
    private void simulateSendNotification(Notification notification, int targetCount) {
        // 原型阶段：模拟发送，实际可以集成邮件、短信服务
        System.out.println("=== 通知发送模拟 ===");
        System.out.println("标题: " + notification.getTitle());
        System.out.println("内容: " + notification.getContent());
        System.out.println("接收对象类型: " + notification.getTargetType());
        System.out.println("接收人数: " + targetCount);
        System.out.println("发送时间: " + notification.getSendTime());
        System.out.println("发送状态: 成功");
        System.out.println("==================");
    }

    /*
     * 根据ID查询通知
     */
    public NotificationDTO getNotificationById(Integer notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null) {
            return null;
        }

        NotificationDTO dto = new NotificationDTO();
        BeanUtils.copyProperties(notification, dto);

        // 查询发送人信息
        if (notification.getSenderId() != null) {
            User sender = userMapper.selectById(notification.getSenderId());
            if (sender != null) {
                dto.setSenderName(sender.getUsername());
            }
        }

        // 解析targetIds
        if (notification.getTargetIds() != null && !notification.getTargetIds().isEmpty()) {
            try {
                dto.setTargetIds(objectMapper.readValue(notification.getTargetIds(), 
                    new TypeReference<List<Integer>>() {}));
            } catch (Exception e) {
                dto.setTargetIds(new ArrayList<>());
            }
        }

        // 计算接收人数
        dto.setTargetCount(calculateTargetCount(dto.getTargetType(), dto.getTargetIds()));

        return dto;
    }

    /*
     * 分页查询通知
     */
    public Page<NotificationDTO> getNotificationPage(Integer current, Integer size, String keyword) {
        Page<Notification> page = new Page<>(current, size);
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("title", keyword)
                    .or().like("content", keyword));
        }
        
        wrapper.orderByDesc("send_time");
        Page<Notification> notificationPage = notificationMapper.selectPage(page, wrapper);
        
        Page<NotificationDTO> dtoPage = new Page<>(current, size, notificationPage.getTotal());
        List<NotificationDTO> dtoList = notificationPage.getRecords().stream().map(notification -> {
            NotificationDTO dto = new NotificationDTO();
            BeanUtils.copyProperties(notification, dto);

            // 查询发送人信息
            if (notification.getSenderId() != null) {
                User sender = userMapper.selectById(notification.getSenderId());
                if (sender != null) {
                    dto.setSenderName(sender.getUsername());
                }
            }

            // 解析targetIds
            if (notification.getTargetIds() != null && !notification.getTargetIds().isEmpty()) {
                try {
                    dto.setTargetIds(objectMapper.readValue(notification.getTargetIds(), 
                        new TypeReference<List<Integer>>() {}));
                } catch (Exception e) {
                    dto.setTargetIds(new ArrayList<>());
                }
            }

            // 计算接收人数
            dto.setTargetCount(calculateTargetCount(dto.getTargetType(), dto.getTargetIds()));

            return dto;
        }).collect(Collectors.toList());
        
        dtoPage.setRecords(dtoList);
        return dtoPage;
    }

    /*
     * 删除通知
     */
    @Transactional
    public boolean deleteNotification(Integer notificationId) {
        return notificationMapper.deleteById(notificationId) > 0;
    }

    /*
     * 获取用户接收到的通知（用于学生和家长）
     */
    public Page<NotificationDTO> getMyNotifications(Integer userId, Integer current, Integer size, String keyword) {
        // 先查询所有通知，然后在内存中过滤
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("title", keyword)
                    .or().like("content", keyword));
        }
        
        wrapper.orderByDesc("send_time");
        List<Notification> allNotifications = notificationMapper.selectList(wrapper);
        
        // 过滤出真正发送给该用户的通知
        List<NotificationDTO> filteredList = allNotifications.stream()
                .filter(notification -> isNotificationForUser(notification, userId))
                .map(notification -> {
                    NotificationDTO dto = new NotificationDTO();
                    BeanUtils.copyProperties(notification, dto);
                    
                    if (notification.getSenderId() != null) {
                        User sender = userMapper.selectById(notification.getSenderId());
                        if (sender != null) {
                            dto.setSenderName(sender.getUsername());
                        }
                    }
                    
                    if (notification.getTargetIds() != null && !notification.getTargetIds().isEmpty()) {
                        try {
                            dto.setTargetIds(objectMapper.readValue(notification.getTargetIds(), 
                                new TypeReference<List<Integer>>() {}));
                        } catch (Exception e) {
                            dto.setTargetIds(new ArrayList<>());
                        }
                    }
                    
                    dto.setTargetCount(calculateTargetCount(dto.getTargetType(), dto.getTargetIds()));
                    return dto;
                })
                .collect(Collectors.toList());
        
        // 手动分页
        int total = filteredList.size();
        int start = (current - 1) * size;
        int end = Math.min(start + size, total);
        List<NotificationDTO> pageList = start < total ? filteredList.subList(start, end) : new ArrayList<>();
        
        Page<NotificationDTO> dtoPage = new Page<>(current, size, total);
        dtoPage.setRecords(pageList);
        return dtoPage;
    }
    
    /*
     * 判断通知是否发送给指定用户
     */
    private boolean isNotificationForUser(Notification notification, Integer userId) {
        if (notification.getTargetType() == null) {
            return false;
        }
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        
        switch (notification.getTargetType()) {
            case "全体":
                return "student".equals(user.getRole()) || "parent".equals(user.getRole());
                
            case "学生":
                if (!"student".equals(user.getRole())) {
                    return false;
                }
                if (notification.getTargetIds() == null || notification.getTargetIds().isEmpty()) {
                    return false;
                }
                try {
                    List<Integer> targetIds = objectMapper.readValue(notification.getTargetIds(), 
                        new TypeReference<List<Integer>>() {});
                    return targetIds != null && targetIds.contains(userId);
                } catch (Exception e) {
                    return false;
                }
                
            case "家长":
                if (!"parent".equals(user.getRole())) {
                    return false;
                }
                if (notification.getTargetIds() == null || notification.getTargetIds().isEmpty()) {
                    return false;
                }
                try {
                    List<Integer> targetIds = objectMapper.readValue(notification.getTargetIds(), 
                        new TypeReference<List<Integer>>() {});
                    return targetIds != null && targetIds.contains(userId);
                } catch (Exception e) {
                    return false;
                }
                
            case "班级":
                if (!"student".equals(user.getRole())) {
                    return false;
                }
                Student student = studentMapper.selectById(userId);
                if (student == null || student.getClassId() == null) {
                    return false;
                }
                if (notification.getTargetIds() == null || notification.getTargetIds().isEmpty()) {
                    return false;
                }
                try {
                    List<Integer> targetIds = objectMapper.readValue(notification.getTargetIds(), 
                        new TypeReference<List<Integer>>() {});
                    return targetIds != null && targetIds.contains(student.getClassId());
                } catch (Exception e) {
                    return false;
                }
                
            default:
                return false;
        }
    }
}

