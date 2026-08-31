package com.gaokao.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 志愿项更新请求（字段均可空，非空才更新）。
 */
@Data
public class VolunteerItemUpdateDTO {

    private Long majorId;

    @Pattern(regexp = "RUSH|STABLE|SAFE", message = "冲稳保取值非法")
    private String riskLevel;

    private Integer sortOrder;

    private Integer recommendationScore;

    @Size(max = 1000, message = "推荐理由过长")
    private String reason;

    @Size(max = 500, message = "备注过长")
    private String remark;
}
