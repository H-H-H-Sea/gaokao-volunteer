package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 推荐历史。
 */
@Data
@TableName("recommendation_history")
public class RecommendationHistory {

    public static final String TYPE_UNIVERSITY = "UNIVERSITY";
    public static final String TYPE_MAJOR = "MAJOR";

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String recommendationType;
    private String province;
    private Integer year;
    private String subjectType;
    private Integer candidateScore;
    private Integer candidateRank;
    /** 请求快照（JSON） */
    private String requestSnapshot;
    /** 结果快照（JSON） */
    private String resultSnapshot;
    private LocalDateTime createdAt;
}
