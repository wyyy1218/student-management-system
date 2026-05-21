package com.sms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sms.entity.Class;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/*
 * 班级Mapper接口
 */
@Mapper
public interface ClassMapper extends BaseMapper<Class> {
    /*
     * 查询去重后的班级列表，每个班级名称只返回一个
     * @return 去重后的班级列表
     */
    @Select("SELECT * FROM classes WHERE class_id IN (SELECT MIN(class_id) FROM classes GROUP BY class_name)")
    List<Class> selectDistinctByName();
}
