package com.sms.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/*
 * 成绩统计传输对象，汇总成绩分布、通过率以及原始记录列表。
 */
@Data
public class GradeStatisticsDTO {
    private Long totalCount;
    private BigDecimal averageScore;
    private BigDecimal highestScore;
    private BigDecimal lowestScore;
    private Long passCount;
    private Long excellentCount;
    private BigDecimal passRate;
    private BigDecimal excellentRate;
    private List<Map<String, Object>> scoreDistribution;
    private List<GradeDTO> records;
}













