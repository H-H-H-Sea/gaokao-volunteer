package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 一分一段表（用于跨年份等效位次换算）。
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
    /** 该分数对应位次 */
    private Integer scoreRank;
    /** 同分人数 */
    private Integer sameScoreCount;
    /** 累计人数（分数 >= 该分数的人数） */
    private Integer cumulativeCount;
    private String dataSource;
    private String sourceName;
    private String sourceUrl;
    private Integer sourceYear;
    private String importBatch;
    private LocalDateTime importedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
