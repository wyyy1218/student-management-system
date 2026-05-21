package com.sms.dto;

import com.sms.entity.Course;
import lombok.Data;
import lombok.EqualsAndHashCode;

/*
 * 课程扩展数据传输对象，在基础课程实体之上补充教师与选课信息。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CourseDto extends Course {
    /*
     * 授课教师姓名
     */
    private String teacherName;

    /*
     * 当前课程已选人数（状态为“在读”的选课记录数）
     */
    private Integer enrolledCount;

    /*
     * 当前登录学生是否已选该课程
     */
    private boolean enrolled;

    /*
     * 是否已满员（enrolledCount >= capacity）
     */
    private boolean full;
}
 