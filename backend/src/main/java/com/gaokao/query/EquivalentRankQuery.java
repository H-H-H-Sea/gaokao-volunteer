package com.gaokao.query;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 等效位次换算请求参数。
 */
@Data
public class EquivalentRankQuery {

    @NotBlank(message = "省份不能为空")
    private String province;

    @NotBlank(message = "科类不能为空")
    private String subjectType;

    @NotNull(message = "来源年份不能为空")
    private Integer sourceYear;

    @NotNull(message = "原始位次不能为空")
    @Min(value = 1, message = "位次最小为 1")
    private Integer sourceRank;

    @NotNull(message = "目标年份不能为空")
    private Integer targetYear;
}
