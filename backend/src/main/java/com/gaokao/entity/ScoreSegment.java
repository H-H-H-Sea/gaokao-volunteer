package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 一分一段表实体（用于分数 ↔ 位次换算）。
 */
@Data
@TableName("score_segment")
public class ScoreSegment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String province;
    private Integer year;
    private String subjectType;
    private Integer score;
    private Integer count;
    private Integer cumulativeCount;

    /** rank 为 MySQL 保留字，需反引号 */
    @TableField("`rank`")
    private Integer rank;
    private String dataSource;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
