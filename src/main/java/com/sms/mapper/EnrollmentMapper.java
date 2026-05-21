package com.sms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sms.entity.Enrollment;
import org.apache.ibatis.annotations.Mapper;

/*
 * 选课Mapper接口
 */
@Mapper
public interface EnrollmentMapper extends BaseMapper<Enrollment> {
}

