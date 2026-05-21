package com.sms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.dto.ClassInfoDTO;
import com.sms.dto.StudentCourseDTO;
import com.sms.dto.StudentDTO;
import com.sms.dto.StudentDetailDTO;
import com.sms.dto.StudentSimpleDTO;
import com.sms.entity.*;
import com.sms.mapper.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/*
 * 学生服务类
 */
@Service
public class StudentService {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private ClassService classService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /*
     * 添加学生
     */
    @Transactional
    public boolean addStudent(StudentDTO dto) {
        // 检查学号唯一性
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("student_number", dto.getStudentNumber());
        Student exist = studentMapper.selectOne(wrapper);
        if (exist != null) {
            throw new RuntimeException("学号已存在");
        }

        Integer studentId = dto.getStudentId();
        if (studentId == null) {
            // 优先复用与学号同名的学生账号，否则自动创建
            QueryWrapper<User> userWrapper = new QueryWrapper<>();
            userWrapper.eq("username", dto.getStudentNumber());
            User existingUser = userMapper.selectOne(userWrapper);
            if (existingUser != null) {
                if (!"student".equalsIgnoreCase(existingUser.getRole())) {
                    throw new RuntimeException("同名用户已存在且角色不是学生，请先在用户管理中处理该账号");
                }
                Student boundStudent = studentMapper.selectById(existingUser.getUserId());
                if (boundStudent != null) {
                    throw new RuntimeException("该学生账号已绑定学生信息，请勿重复添加");
                }
                studentId = existingUser.getUserId();
            } else {
                User newUser = new User();
                newUser.setUsername(dto.getStudentNumber());
                newUser.setPassword(passwordEncoder.encode("123456"));
                newUser.setRole("student");
                newUser.setIsActive(true);
                userMapper.insert(newUser);
                studentId = newUser.getUserId();
            }
        } else {
            User user = userMapper.selectById(studentId);
            if (user == null) {
                throw new RuntimeException("指定的学生用户不存在，请先创建对应账号");
            }
            if (!"student".equalsIgnoreCase(user.getRole())) {
                throw new RuntimeException("指定账号不是学生角色，无法关联学生信息");
            }
            Student boundStudent = studentMapper.selectById(studentId);
            if (boundStudent != null) {
                throw new RuntimeException("该账号已绑定学生信息，请勿重复添加");
            }
        }

        Student student = new Student();
        BeanUtils.copyProperties(dto, student);
        student.setStudentId(studentId);
        return studentMapper.insert(student) > 0;
    }

    /*
     * 更新学生信息
     */
    @Transactional
    public boolean updateStudent(StudentDTO dto) {
        Student student = new Student();
        BeanUtils.copyProperties(dto, student);
        return studentMapper.updateById(student) > 0;
    }

    /*
     * 删除学生
     */
    @Transactional
    public boolean deleteStudent(Integer studentId) {
        return studentMapper.deleteById(studentId) > 0;
    }

    /*
     * 根据ID查询学生
     */
    public StudentDTO getStudentById(Integer studentId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            return null;
        }
        return convertToDto(student);
    }

    /*
     * 分页查询学生
     * @param headTeacherId 班主任ID，如果提供则只查询该班主任班级的学生
     */
    public Page<StudentDTO> getStudentPage(Integer current, Integer size, String keyword, Integer classId, Integer headTeacherId) {
        Page<Student> page = new Page<>(current, size);
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("student_number", keyword)
                    .or().like("name", keyword));
        }
        
        if (classId != null) {
            wrapper.eq("class_id", classId);
        }
        
        // 如果指定了班主任ID，只查询该班主任班级的学生
        if (headTeacherId != null) {
            List<com.sms.entity.Class> classes = classService.getClassesByHeadTeacherId(headTeacherId);
            List<Integer> classIds = classes.stream()
                    .map(com.sms.entity.Class::getClassId)
                    .collect(Collectors.toList());
            
            if (classIds.isEmpty()) {
                // 如果该教师没有担任班主任的班级，返回空结果
                Page<StudentDTO> emptyPage = new Page<>(current, size, 0);
                return emptyPage;
            }
            
            // 如果已经指定了classId，需要确保该classId在班主任的班级列表中
            if (classId != null && !classIds.contains(classId)) {
                Page<StudentDTO> emptyPage = new Page<>(current, size, 0);
                return emptyPage;
            }
            
            // 如果没有指定classId，则过滤为班主任的班级
            if (classId == null) {
                wrapper.in("class_id", classIds);
            }
        }
        
        wrapper.orderByDesc("created_time");
        Page<Student> studentPage = studentMapper.selectPage(page, wrapper);
        
        Page<StudentDTO> dtoPage = new Page<>(current, size, studentPage.getTotal());
        List<StudentDTO> dtoList = studentPage.getRecords().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        
        dtoPage.setRecords(dtoList);
        return dtoPage;
    }

    /*
     * 根据班级ID查询学生列表
     */
    public List<StudentDTO> getStudentsByClassId(Integer classId) {
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("class_id", classId);
        List<Student> students = studentMapper.selectList(wrapper);
        
        return students.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /*
     * 学生下拉选项
     */
    public List<StudentSimpleDTO> getStudentOptions() {
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.select("student_id", "student_number", "name");
        wrapper.orderByAsc("student_number");
        List<Student> students = studentMapper.selectList(wrapper);
        return students.stream().map(student -> {
            StudentSimpleDTO dto = new StudentSimpleDTO();
            dto.setStudentId(student.getStudentId());
            dto.setStudentNumber(student.getStudentNumber());
            dto.setName(student.getName());
            return dto;
        }).collect(Collectors.toList());
    }

    /*
     * 获取学生详情
     */
    public StudentDetailDTO getStudentDetail(Integer studentId) {
        StudentDTO basicInfo = getStudentById(studentId);
        if (basicInfo == null) {
            return null;
        }

        StudentDetailDTO detailDTO = new StudentDetailDTO();
        detailDTO.setBasicInfo(basicInfo);

        // 班级信息
        detailDTO.setClassInfo(buildClassInfo(basicInfo.getClassId()));

        // 选课信息
        QueryWrapper<Enrollment> wrapper = new QueryWrapper<>();
        wrapper.eq("student_id", studentId);
        List<Enrollment> enrollments = enrollmentMapper.selectList(wrapper);

        List<StudentCourseDTO> courseDTOList = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            StudentCourseDTO courseDTO = new StudentCourseDTO();
            courseDTO.setEnrollmentId(enrollment.getEnrollmentId());
            courseDTO.setEnrollmentDate(enrollment.getEnrollmentDate());
            courseDTO.setStatus(enrollment.getStatus());

            Course course = courseMapper.selectById(enrollment.getCourseId());
            if (course != null) {
                courseDTO.setCourseId(course.getCourseId());
                courseDTO.setCourseCode(course.getCourseCode());
                courseDTO.setCourseName(course.getCourseName());
                courseDTO.setCredit(course.getCredit());

                if (course.getTeacherId() != null) {
                    User teacher = userMapper.selectById(course.getTeacherId());
                    if (teacher != null) {
                        courseDTO.setTeacherName(teacher.getUsername());
                    }
                }
            }

            // 查询最新成绩
            QueryWrapper<Grade> gradeWrapper = new QueryWrapper<>();
            gradeWrapper.eq("enrollment_id", enrollment.getEnrollmentId());
            gradeWrapper.orderByDesc("grade_date", "created_time");
            gradeWrapper.last("LIMIT 1");
            Grade latestGrade = gradeMapper.selectOne(gradeWrapper);
            if (latestGrade != null) {
                courseDTO.setExamScore(latestGrade.getExamScore());
                courseDTO.setUsualScore(latestGrade.getUsualScore());
                courseDTO.setTotalScore(latestGrade.getTotalScore());
                courseDTO.setGradeDate(latestGrade.getGradeDate());
            }

            courseDTOList.add(courseDTO);
        }
        detailDTO.setCourseEnrollments(courseDTOList);

        return detailDTO;
    }

    /*
     * 导出学生信息
     */
    public void exportStudents(String keyword, Integer classId, HttpServletResponse response) {
        List<StudentDTO> students = listStudents(keyword, classId);
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("学生信息");
            String[] headers = {"学号", "姓名", "性别", "年龄", "班级", "班主任", "监护人联系方式", "家庭住址"};

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            for (int i = 0; i < students.size(); i++) {
                StudentDTO dto = students.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(dto.getStudentNumber());
                row.createCell(1).setCellValue(dto.getName());
                row.createCell(2).setCellValue(dto.getGender());
                row.createCell(3).setCellValue(dto.getAge() == null ? "" : dto.getAge().toString());
                row.createCell(4).setCellValue(dto.getClassName() == null ? "" : dto.getClassName());
                row.createCell(5).setCellValue(dto.getHeadTeacherName() == null ? "" : dto.getHeadTeacherName());
                row.createCell(6).setCellValue(dto.getGuardianContact() == null ? "" : dto.getGuardianContact());
                row.createCell(7).setCellValue(dto.getHomeAddress() == null ? "" : dto.getHomeAddress());
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            String fileName = URLEncoder.encode("学生信息.xlsx", StandardCharsets.UTF_8.name());
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
            workbook.write(response.getOutputStream());
        } catch (IOException e) {
            throw new RuntimeException("导出学生信息失败", e);
        }
    }

    /*
     * 构建班级信息
     */
    private ClassInfoDTO buildClassInfo(Integer classId) {
        if (classId == null) {
            return null;
        }
        com.sms.entity.Class clazz = classService.getById(classId);
        if (clazz == null) {
            return null;
        }
        ClassInfoDTO classInfo = new ClassInfoDTO();
        classInfo.setClassId(clazz.getClassId());
        classInfo.setClassName(clazz.getClassName());
        classInfo.setGrade(clazz.getGrade());

        if (clazz.getHeadTeacherId() != null) {
            User headTeacher = userMapper.selectById(clazz.getHeadTeacherId());
            if (headTeacher != null) {
                classInfo.setHeadTeacherName(headTeacher.getUsername());
                classInfo.setHeadTeacherContact(headTeacher.getPhone());
            }
        }
        return classInfo;
    }

    /*
     * 查询全部学生列表（用于导出）
     */
    private List<StudentDTO> listStudents(String keyword, Integer classId) {
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("student_number", keyword)
                    .or().like("name", keyword));
        }
        if (classId != null) {
            wrapper.eq("class_id", classId);
        }
        wrapper.orderByAsc("student_number");
        List<Student> students = studentMapper.selectList(wrapper);
        return students.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /*
     * 实体转换
     */
    private StudentDTO convertToDto(Student student) {
            StudentDTO dto = new StudentDTO();
            BeanUtils.copyProperties(student, dto);
        if (student.getClassId() != null) {
            com.sms.entity.Class clazz = classService.getById(student.getClassId());
            if (clazz != null) {
                dto.setClassName(clazz.getClassName());
                if (clazz.getHeadTeacherId() != null) {
                    User headTeacher = userMapper.selectById(clazz.getHeadTeacherId());
                    if (headTeacher != null) {
                        dto.setHeadTeacherName(headTeacher.getUsername());
                    }
                }
            }
        }
            return dto;
    }
}

