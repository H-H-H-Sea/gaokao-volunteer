package com.gaokao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 专业级历史录取记录。
 */
@Data
@TableName("major_admission_record")
public class MajorAdmissionRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long universityId;
    private Long majorId;
    private String province;
    private Integer year;
    private String subjectType;
    private Integer minScore;
    private Integer minRank;
    private Integer enrollmentCount;
    private String dataSource;
    private String sourceName;
    private String importBatch;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
