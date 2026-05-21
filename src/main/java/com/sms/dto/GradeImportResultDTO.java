package com.sms.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/*
 * Excel 成绩导入结果对象，统计成功、失败数量及错误明细。
 */
@Data
public class GradeImportResultDTO {

    /*
     * 解析的有效数据行数量
     */
    private Integer totalRows = 0;

    /*
     * 导入成功数量
     */
    private Integer successCount = 0;

    /*
     * 导入失败数量
     */
    private Integer failCount = 0;

    /*
     * 错误明细
     */
    private List<GradeImportErrorDTO> errors = new ArrayList<>();
}













