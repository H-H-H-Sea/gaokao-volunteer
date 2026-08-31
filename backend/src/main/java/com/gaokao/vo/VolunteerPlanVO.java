package com.gaokao.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 志愿方案视图对象（含志愿项）。
 */
@Data
public class VolunteerPlanVO {

    private Long id;
    private String name;
    private String province;
    private Integer year;
    private String subjectType;
    private Integer candidateScore;
    private Integer candidateRank;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<VolunteerItemVO> items;
}
