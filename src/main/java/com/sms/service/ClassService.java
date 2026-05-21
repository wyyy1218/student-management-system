package com.sms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sms.entity.Class;
import com.sms.mapper.ClassMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/*
 * 班级服务类
 */
@Service
public class ClassService {

    @Autowired
    private ClassMapper classMapper;

    public Class getById(Integer classId) {
        return classMapper.selectById(classId);
    }

    public List<Class> getAll() {
        return classMapper.selectDistinctByName();
    }

    /*
     * 根据班主任ID获取班级列表
     */
    public List<Class> getClassesByHeadTeacherId(Integer headTeacherId) {
        QueryWrapper<Class> wrapper = new QueryWrapper<>();
        wrapper.eq("head_teacher_id", headTeacherId);
        return classMapper.selectList(wrapper);
    }

    public boolean save(Class clazz) {
        return classMapper.insert(clazz) > 0;
    }

    public boolean update(Class clazz) {
        return classMapper.updateById(clazz) > 0;
    }

    public boolean delete(Integer classId) {
        return classMapper.deleteById(classId) > 0;
    }
}

