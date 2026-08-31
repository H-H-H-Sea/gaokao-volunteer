package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 院校历年录取记录实体。
 */
@Data
@TableName("admission_record")
public class AdmissionRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long universityId;
    private String province;
    private Integer year;
    private String batch;
    private String subjectType;
    private Integer minScore;
    private Integer minRank;
    private Integer avgScore;
    private Integer maxScore;
    private Integer admitCount;
    private String dataSource;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
