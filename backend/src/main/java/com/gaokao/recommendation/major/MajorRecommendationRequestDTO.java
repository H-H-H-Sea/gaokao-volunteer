package com.gaokao.recommendation.major;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 专业推荐请求参数。
 */
@Data
public class MajorRecommendationRequestDTO {

    @NotBlank(message = "省份不能为空")
    private String province;

    @NotNull(message = "年份不能为空")
    private Integer year;

    @NotBlank(message = "科类不能为空")
    private String subjectType;

    private Integer score;

    @NotNull(message = "位次不能为空")
    @Min(value = 1, message = "位次最小为 1")
    private Integer rank;

    private List<String> preferredRegions;
    private List<String> preferredMajors;
    private List<String> preferredUniversityTypes;

    /** 可选：限定在指定院校范围内推荐专业 */
    private List<Long> targetUniversityIds;
}
