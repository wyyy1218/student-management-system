package com.sms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sms.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;

/*
 * 考勤Mapper接口
 */
@Mapper
public interface AttendanceMapper extends BaseMapper<Attendance> {
}

