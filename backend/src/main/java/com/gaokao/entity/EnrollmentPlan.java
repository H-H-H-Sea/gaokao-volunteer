package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 招生计划实体。
 */
@Data
@TableName("enrollment_plan")
public class EnrollmentPlan {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long universityId;
    private Long universityMajorId;
    private String province;
    private Integer year;
    private String batch;
    private String subjectType;
    private Integer planCount;
    private String dataSource;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
