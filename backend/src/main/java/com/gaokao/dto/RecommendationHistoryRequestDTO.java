package com.gaokao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 推荐历史保存请求。
 */
@Data
public class RecommendationHistoryRequestDTO {

    @NotBlank(message = "推荐类型不能为空")
    @Pattern(regexp = "UNIVERSITY|MAJOR", message = "推荐类型非法")
    private String recommendationType;

    private String province;
    private Integer year;
    private String subjectType;
    private Integer candidateScore;
    private Integer candidateRank;

    /** 请求快照（JSON 字符串） */
    @NotBlank(message = "请求快照不能为空")
    private String requestSnapshot;

    /** 结果快照（JSON 字符串） */
    @NotBlank(message = "结果快照不能为空")
    private String resultSnapshot;
}
