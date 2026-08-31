package com.gaokao.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 志愿项创建请求。
 */
@Data
public class VolunteerItemDTO {

    @NotNull(message = "院校不能为空")
    private Long universityId;

    private Long majorId;

    @NotNull(message = "冲稳保不能为空")
    @Pattern(regexp = "RUSH|STABLE|SAFE", message = "冲稳保取值非法")
    private String riskLevel;

    /** 推荐快照（可空） */
    private Integer recommendationScore;

    /** 推荐理由快照（可空） */
    @Size(max = 1000, message = "推荐理由过长")
    private String reason;

    /** 用户备注（可空） */
    @Size(max = 500, message = "备注过长")
    private String remark;
}
