package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 志愿方案实体。
 */
@Data
@TableName("volunteer_plan")
public class VolunteerPlan {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String name;
    private String province;
    private Integer year;
    private String subjectType;
    private Integer candidateScore;
    private Integer candidateRank;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
