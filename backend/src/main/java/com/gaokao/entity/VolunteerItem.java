package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 志愿项实体（方案中的一条志愿）。
 */
@Data
@TableName("volunteer_item")
public class VolunteerItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long planId;
    private Long universityId;
    private Long majorId;
    /** 冲稳保：RUSH / STABLE / SAFE */
    private String riskLevel;
    private Integer sortOrder;
    /** 推荐快照（可空） */
    private Integer recommendationScore;
    /** 推荐理由快照（可空） */
    private String reason;
    /** 用户备注（可空） */
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
