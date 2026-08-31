package com.gaokao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 志愿方案创建/更新请求。
 */
@Data
public class VolunteerPlanDTO {

    @NotBlank(message = "方案名称不能为空")
    @Size(max = 100, message = "方案名称不能超过 100 字")
    private String name;

    private String province;
    private Integer year;
    private String subjectType;
    private Integer candidateScore;
    private Integer candidateRank;
}
