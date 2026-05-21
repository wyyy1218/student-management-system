package com.sms.dto;

import lombok.Data;

/*
 * Excel 成绩导入错误信息，描述出错行及原因用于提示用户。
 */
@Data
public class GradeImportErrorDTO {
    /*
     * Excel 中的行号（包含表头）
     */
    private Integer rowNumber;

    /*
     * 导入的学号
     */
    private String studentNumber;

    /*
     * 错误原因
     */
    private String message;
}













