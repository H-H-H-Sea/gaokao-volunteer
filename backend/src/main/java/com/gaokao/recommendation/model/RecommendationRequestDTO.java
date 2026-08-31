package com.gaokao.recommendation.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 推荐请求参数。
 */
@Data
public class RecommendationRequestDTO {

    @NotBlank(message = "省份不能为空")
    private String province;

    @NotNull(message = "年份不能为空")
    private Integer year;

    @NotBlank(message = "科类不能为空")
    private String subjectType;

    /** 高考分数（可选，仅作参考展示） */
    private Integer score;

    /** 考生位次（越小越优秀） */
    @NotNull(message = "位次不能为空")
    @Min(value = 1, message = "位次最小为 1")
    private Integer rank;

    /** 地区偏好（可空） */
    private List<String> preferredRegions;

    /** 专业偏好（可空） */
    private List<String> preferredMajors;

    /** 院校层次偏好（可空） */
    private List<String> preferredUniversityTypes;
}
