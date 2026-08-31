package com.gaokao.vo;

import lombok.Data;

/**
 * 志愿项视图对象。
 */
@Data
public class VolunteerItemVO {

    private Long id;
    private Long universityId;
    private String universityName;
    private Long majorId;
    private String majorName;
    private String riskLevel;
    private Integer sortOrder;
    private Integer recommendationScore;
    private String reason;
    private String remark;
}
