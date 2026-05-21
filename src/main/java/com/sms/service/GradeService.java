package com.sms.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sms.dto.GradeDTO;
import com.sms.dto.GradeImportErrorDTO;
import com.sms.dto.GradeImportResultDTO;
import com.sms.dto.GradeStatisticsDTO;
import com.sms.entity.Course;
import com.sms.entity.Enrollment;
import com.sms.entity.Grade;
import com.sms.entity.Student;
import com.sms.mapper.EnrollmentMapper;
import com.sms.mapper.GradeMapper;
import com.sms.mapper.StudentMapper;
import com.sms.mapper.CourseMapper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/*
 * 成绩服务类
 */
@Service
public class GradeService {

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private CourseMapper courseMapper;


    /*
     * 录入成绩
     * @param teacherId 教师ID，如果提供则验证该成绩是否属于该教师的课程
     */
    @Transactional
    public boolean recordGrade(GradeDTO dto, Integer teacherId) {
        // 验证选课记录存在
        Enrollment enrollment = enrollmentMapper.selectById(dto.getEnrollmentId());
        if (enrollment == null) {
            throw new RuntimeException("选课记录不存在");
        }

        // 如果是教师，验证该课程是否属于该教师
        if (teacherId != null) {
            Course course = courseMapper.selectById(enrollment.getCourseId());
            if (course == null) {
                throw new RuntimeException("课程不存在");
            }
            if (!teacherId.equals(course.getTeacherId())) {
                throw new RuntimeException("无权录入该课程的成绩");
            }
        }

        Grade grade = new Grade();
        BeanUtils.copyProperties(dto, grade);
        
        // 计算总评成绩
        if (dto.getExamScore() != null && dto.getUsualScore() != null) {
            BigDecimal total = dto.getExamScore().multiply(new BigDecimal("0.7"))
                    .add(dto.getUsualScore().multiply(new BigDecimal("0.3")));
            grade.setTotalScore(total.setScale(2, RoundingMode.HALF_UP));
        } else if (dto.getExamScore() != null) {
            grade.setTotalScore(dto.getExamScore().multiply(new BigDecimal("0.7")).setScale(2, RoundingMode.HALF_UP));
        } else if (dto.getUsualScore() != null) {
            grade.setTotalScore(dto.getUsualScore().multiply(new BigDecimal("0.3")).setScale(2, RoundingMode.HALF_UP));
        }

        // 检查是否已有成绩记录，获取最新的记录
        QueryWrapper<Grade> wrapper = new QueryWrapper<>();
        wrapper.eq("enrollment_id", dto.getEnrollmentId());
        wrapper.orderByDesc("grade_date", "created_time");
        wrapper.last("LIMIT 1");
        Grade exist = gradeMapper.selectOne(wrapper);
        
        if (exist != null) {
            grade.setGradeId(exist.getGradeId());
            return gradeMapper.updateById(grade) > 0;
        } else {
            return gradeMapper.insert(grade) > 0;
        }
    }

    /*
     * 批量录入成绩
     * @param teacherId 教师ID，如果提供则验证所有成绩是否属于该教师的课程
     */
    @Transactional
    public boolean batchRecordGrades(List<GradeDTO> gradeList, Integer teacherId) {
        for (GradeDTO dto : gradeList) {
            recordGrade(dto, teacherId);
        }
        return true;
    }

    /*
     * 分页查询成绩
     * @param teacherId 教师ID，如果提供则只返回该教师教授的课程的成绩
     */
    public Page<GradeDTO> getGradePage(Integer current, Integer size, Integer courseId, Integer studentId, Integer teacherId) {
        List<GradeDTO> allDtoList = queryLatestGrades(courseId, studentId, teacherId);
        
        // 手动分页
        long totalCount = allDtoList.size();
        int start = (int) ((current - 1) * size);
        int end = Math.min(start + size, allDtoList.size());
        List<GradeDTO> dtoList = start < allDtoList.size() 
                ? allDtoList.subList(start, end) 
                : new ArrayList<>();
        
        Page<GradeDTO> dtoPage = new Page<>(current, size, totalCount);
        dtoPage.setRecords(dtoList);
        return dtoPage;
    }

    /*
     * 根据学生ID查询成绩
     */
    public List<GradeDTO> getGradesByStudentId(Integer studentId) {
        return queryLatestGrades(null, studentId, null);
    }

    /*
     * 根据课程ID查询成绩
     */
    public List<GradeDTO> getGradesByCourseId(Integer courseId) {
        return queryLatestGrades(courseId, null, null);
    }

    /*
     * Excel 模板生成
     */
    public byte[] generateGradeTemplate() {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("批量导入模板");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("studentNumber");
            header.createCell(1).setCellValue("examScore");
            header.createCell(2).setCellValue("usualScore");
            header.createCell(3).setCellValue("gradeDate(yyyy-MM-dd，可选)");

            for (int i = 0; i < 4; i++) {
                sheet.autoSizeColumn(i);
            }

            try (java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream()) {
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
        } catch (Exception e) {
            throw new RuntimeException("生成模板失败", e);
        }
    }

    /*
     * Excel 导入成绩
     * @param teacherId 教师ID，如果提供则验证该课程是否属于该教师
     */
    @Transactional
    public GradeImportResultDTO importGrades(Integer courseId, MultipartFile file, Integer teacherId) {
        if (courseId == null) {
            throw new RuntimeException("请选择课程");
        }
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("请上传Excel文件");
        }

        // 如果是教师，验证该课程是否属于该教师
        if (teacherId != null) {
            Course course = courseMapper.selectById(courseId);
            if (course == null) {
                throw new RuntimeException("课程不存在");
            }
            if (!teacherId.equals(course.getTeacherId())) {
                throw new RuntimeException("无权导入该课程的成绩");
            }
        }

        GradeImportResultDTO result = new GradeImportResultDTO();
        try (java.io.InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null) {
                throw new RuntimeException("Excel 文件为空");
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                result.setTotalRows(result.getTotalRows() + 1);
                try {
                    String studentNumber = getStringCell(row.getCell(0));
                    BigDecimal examScore = getBigDecimal(row.getCell(1));
                    BigDecimal usualScore = getBigDecimal(row.getCell(2));
                    LocalDate gradeDate = getLocalDate(row.getCell(3));

                    if (studentNumber == null || studentNumber.isBlank()) {
                        throw new RuntimeException("学号不能为空");
                    }

                    Student student = studentMapper.selectOne(
                            new QueryWrapper<Student>().eq("student_number", studentNumber)
                    );
                    if (student == null) {
                        throw new RuntimeException("学号不存在");
                    }

                    Enrollment enrollment = enrollmentMapper.selectOne(
                            new QueryWrapper<Enrollment>()
                                    .eq("course_id", courseId)
                                    .eq("student_id", student.getStudentId())
                    );
                    if (enrollment == null) {
                        throw new RuntimeException("该学生未选修此课程");
                    }

                    GradeDTO dto = new GradeDTO();
                    dto.setEnrollmentId(enrollment.getEnrollmentId());
                    dto.setExamScore(examScore);
                    dto.setUsualScore(usualScore);
                    dto.setGradeDate(gradeDate == null ? LocalDate.now() : gradeDate);

                    recordGrade(dto, teacherId);
                    result.setSuccessCount(result.getSuccessCount() + 1);
                } catch (Exception e) {
                    result.setFailCount(result.getFailCount() + 1);
                    GradeImportErrorDTO error = new GradeImportErrorDTO();
                    error.setRowNumber(i + 1);
                    error.setStudentNumber(getStringCell(row.getCell(0)));
                    error.setMessage(e.getMessage());
                    result.getErrors().add(error);
                }
            }

            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("解析 Excel 失败", e);
        }
    }

    /*
     * 成绩统计
     */
    public GradeStatisticsDTO getGradeStatistics(Integer courseId, Integer studentId, Integer teacherId) {
        List<GradeDTO> grades = queryLatestGrades(courseId, studentId, teacherId);
        GradeStatisticsDTO dto = new GradeStatisticsDTO();
        dto.setRecords(grades);

        long total = grades.size();
        dto.setTotalCount(total);
        if (total == 0) {
            dto.setPassCount(0L);
            dto.setExcellentCount(0L);
            dto.setPassRate(BigDecimal.ZERO);
            dto.setExcellentRate(BigDecimal.ZERO);
            dto.setScoreDistribution(buildScoreDistribution(Collections.emptyList()));
            return dto;
        }

        List<BigDecimal> totalScores = grades.stream()
                .map(GradeDTO::getTotalScore)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (!totalScores.isEmpty()) {
            BigDecimal sum = totalScores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            dto.setAverageScore(sum.divide(new BigDecimal(totalScores.size()), 2, RoundingMode.HALF_UP));
            dto.setHighestScore(totalScores.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
            dto.setLowestScore(totalScores.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
        }

        long passCount = grades.stream()
                .filter(g -> g.getTotalScore() != null && g.getTotalScore().compareTo(new BigDecimal("60")) >= 0)
                .count();
        long excellentCount = grades.stream()
                .filter(g -> g.getTotalScore() != null && g.getTotalScore().compareTo(new BigDecimal("90")) >= 0)
                .count();

        dto.setPassCount(passCount);
        dto.setExcellentCount(excellentCount);
        dto.setPassRate(calculateRate(passCount, total));
        dto.setExcellentRate(calculateRate(excellentCount, total));
        dto.setScoreDistribution(buildScoreDistribution(grades));

        return dto;
    }

    /*
     * 统一查询最新成绩记录
     * @param teacherId 教师ID，如果提供则只返回该教师教授的课程的成绩
     */
    private List<GradeDTO> queryLatestGrades(Integer courseId, Integer studentId, Integer teacherId) {
        QueryWrapper<Grade> wrapper = new QueryWrapper<>();

        // 如果需要根据课程、学生或教师过滤，先查询选课记录
        if (courseId != null || studentId != null || teacherId != null) {
            List<Enrollment> enrollments;
            QueryWrapper<Enrollment> eWrapper = new QueryWrapper<>();
            if (courseId != null) {
                eWrapper.eq("course_id", courseId);
            }
            if (studentId != null) {
                eWrapper.eq("student_id", studentId);
            }
            // 如果指定了教师ID，需要查询该教师教授的课程
            if (teacherId != null) {
                QueryWrapper<Course> courseWrapper = new QueryWrapper<>();
                courseWrapper.eq("teacher_id", teacherId);
                List<Course> courses = courseMapper.selectList(courseWrapper);
                if (courses.isEmpty()) {
                    return new ArrayList<>();
                }
                List<Integer> courseIds = courses.stream()
                        .map(Course::getCourseId)
                        .collect(Collectors.toList());
                eWrapper.in("course_id", courseIds);
            }
            enrollments = enrollmentMapper.selectList(eWrapper);
            if (enrollments.isEmpty()) {
                return new ArrayList<>();
            }
        
            List<Integer> enrollmentIds = enrollments.stream()
                    .map(Enrollment::getEnrollmentId)
                    .collect(Collectors.toList());
            wrapper.in("enrollment_id", enrollmentIds);
        }

        wrapper.orderByDesc("grade_date", "created_time");
        List<Grade> allGrades = gradeMapper.selectList(wrapper);
        if (allGrades.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Integer> enrollmentIds = allGrades.stream()
                .map(Grade::getEnrollmentId)
                .collect(Collectors.toSet());
        List<Enrollment> enrollments = enrollmentMapper.selectBatchIds(enrollmentIds);
        if (enrollments.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Integer, Enrollment> enrollmentMap = enrollments.stream()
                .collect(Collectors.toMap(Enrollment::getEnrollmentId, e -> e));

        Set<Integer> studentIds = enrollments.stream()
                .map(Enrollment::getStudentId)
                .collect(Collectors.toSet());
        Map<Integer, Student> studentMap = studentMapper.selectBatchIds(studentIds).stream()
                .collect(Collectors.toMap(Student::getStudentId, s -> s));

        Set<Integer> courseIds = enrollments.stream()
                .map(Enrollment::getCourseId)
                .collect(Collectors.toSet());
        Map<Integer, Course> courseMap = courseMapper.selectBatchIds(courseIds).stream()
                .collect(Collectors.toMap(Course::getCourseId, c -> c));

        Map<Integer, GradeDTO> gradeMap = new LinkedHashMap<>();
        for (Grade grade : allGrades) {
            Integer enrollmentId = grade.getEnrollmentId();
            if (gradeMap.containsKey(enrollmentId)) {
                continue;
            }
                GradeDTO dto = new GradeDTO();
                BeanUtils.copyProperties(grade, dto);
                
            Enrollment enrollment = enrollmentMap.get(enrollmentId);
                if (enrollment != null) {
                    dto.setStudentId(enrollment.getStudentId());
                    dto.setCourseId(enrollment.getCourseId());
                    
                Student student = studentMap.get(enrollment.getStudentId());
                    if (student != null) {
                        dto.setStudentNumber(student.getStudentNumber());
                        dto.setStudentName(student.getName());
                    }
                    
                Course course = courseMap.get(enrollment.getCourseId());
                    if (course != null) {
                        dto.setCourseName(course.getCourseName());
                        dto.setCourseCode(course.getCourseCode());
                        dto.setCredits(course.getCredit());
                    }
                }

                if (dto.getTotalScore() != null) {
                    dto.setGradeLevel(calculateGradeLevel(dto.getTotalScore()));
                }
                
                gradeMap.put(enrollmentId, dto);
            }
        
        List<GradeDTO> allDtoList = new ArrayList<>(gradeMap.values());
        allDtoList.sort((a, b) -> {
            if (a.getGradeDate() != null && b.getGradeDate() != null) {
                return b.getGradeDate().compareTo(a.getGradeDate());
            }
            return 0;
        });
        return allDtoList;
    }

    private BigDecimal calculateRate(long count, long total) {
        if (total == 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(count)
                .multiply(new BigDecimal("100"))
                .divide(new BigDecimal(total), 2, RoundingMode.HALF_UP);
    }

    private List<Map<String, Object>> buildScoreDistribution(List<GradeDTO> grades) {
        List<Map<String, Object>> distribution = new ArrayList<>();
        String[] ranges = {"0-59", "60-69", "70-79", "80-89", "90-100"};
        for (String range : ranges) {
            String[] parts = range.split("-");
            int min = Integer.parseInt(parts[0]);
            int max = Integer.parseInt(parts[1]);
            long count = grades.stream()
                    .map(GradeDTO::getTotalScore)
                    .filter(Objects::nonNull)
                    .filter(score -> {
                        BigDecimal value = score.setScale(0, RoundingMode.DOWN);
                        int v = value.intValue();
                        return v >= min && v <= max;
                    })
                    .count();
            Map<String, Object> item = new HashMap<>();
            item.put("range", range);
            item.put("count", count);
            distribution.add(item);
        }
        return distribution;
    }

    private String calculateGradeLevel(BigDecimal score) {
        if (score == null) {
            return "-";
        }
        BigDecimal s = score.setScale(0, RoundingMode.DOWN);
        int value = s.intValue();
        if (value >= 90) {
            return "A";
        } else if (value >= 80) {
            return "B";
        } else if (value >= 70) {
            return "C";
        } else if (value >= 60) {
            return "D";
        }
        return "E";
    }

    private String getStringCell(Cell cell) {
        if (cell == null) {
            return null;
        }
        CellType type = cell.getCellType();
        switch (type) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                            .toString();
                }
                return BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString();
            case BOOLEAN:
                return Boolean.toString(cell.getBooleanCellValue());
            case FORMULA:
                CellType cachedType = cell.getCachedFormulaResultType();
                if (cachedType == CellType.NUMERIC) {
                    return BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString();
                } else if (cachedType == CellType.STRING) {
                    return cell.getRichStringCellValue().getString().trim();
                } else if (cachedType == CellType.BOOLEAN) {
                    return Boolean.toString(cell.getBooleanCellValue());
                }
                return null;
            default:
                return null;
        }
    }

    private BigDecimal getBigDecimal(Cell cell) {
        if (cell == null) {
            return null;
        }
        try {
            if (cell.getCellType() == CellType.STRING) {
                String str = cell.getStringCellValue();
                if (str == null || str.isBlank()) {
                    return null;
                }
                return new BigDecimal(str.trim());
            }
            double value = cell.getNumericCellValue();
            return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            String str = getStringCell(cell);
            if (str == null || str.isEmpty()) {
                return null;
            }
            return new BigDecimal(str.trim());
        }
    }

    private LocalDate getLocalDate(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue().toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
        }
        String value = getStringCell(cell);
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDate.parse(value.trim());
    }
}

