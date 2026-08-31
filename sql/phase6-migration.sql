-- ============================================================
-- Phase 6 数据库迁移（增量，不破坏 Phase 2~5 已有数据）
-- 说明：score_segment 重命名字段（避免 rank 保留字）+ 新增来源字段；
--       新增 data_import_batch / data_import_error / major_admission_record 表；
--       为 enrollment_plan 补唯一键（幂等导入需要）。
-- ============================================================

USE gaokao_volunteer;

-- ------------------------------------------------------------
-- 1. score_segment 字段重命名 + 来源字段扩展
-- ------------------------------------------------------------
ALTER TABLE score_segment RENAME COLUMN `rank` TO score_rank;
ALTER TABLE score_segment RENAME COLUMN count TO same_score_count;
ALTER TABLE score_segment
    ADD COLUMN source_name VARCHAR(100) DEFAULT NULL COMMENT '来源名称' AFTER data_source,
    ADD COLUMN source_url  VARCHAR(255) DEFAULT NULL COMMENT '来源 URL' AFTER source_name,
    ADD COLUMN source_year INT DEFAULT NULL COMMENT '来源年份' AFTER source_url,
    ADD COLUMN import_batch VARCHAR(50) DEFAULT NULL COMMENT '导入批次号' AFTER source_year,
    ADD COLUMN imported_at DATETIME DEFAULT NULL COMMENT '导入时间' AFTER import_batch;

-- ------------------------------------------------------------
-- 2. enrollment_plan 补唯一键（幂等导入）
-- ------------------------------------------------------------
ALTER TABLE enrollment_plan
    ADD UNIQUE KEY uk_uni_prov_year_batch_subject (university_id, province, year, batch, subject_type);

-- ------------------------------------------------------------
-- 3. 数据导入批次表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS data_import_batch (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    batch_no      VARCHAR(50)  NOT NULL                COMMENT '批次号',
    data_type     VARCHAR(50)  NOT NULL                COMMENT '数据类型：university/major/admission_record/enrollment_plan/score_segment/major_admission_record',
    source_name   VARCHAR(100) DEFAULT NULL            COMMENT '来源名称',
    source_url    VARCHAR(255) DEFAULT NULL            COMMENT '来源 URL',
    source_year   INT          DEFAULT NULL            COMMENT '来源年份',
    total_count   INT          NOT NULL DEFAULT 0      COMMENT '总行数',
    success_count INT          NOT NULL DEFAULT 0      COMMENT '成功行数',
    failed_count  INT          NOT NULL DEFAULT 0      COMMENT '失败行数',
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/RUNNING/SUCCESS/PARTIAL_SUCCESS/FAILED',
    started_at    DATETIME     DEFAULT NULL            COMMENT '开始时间',
    finished_at   DATETIME     DEFAULT NULL            COMMENT '结束时间',
    created_at    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_batch_no (batch_no)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据导入批次表';

-- ------------------------------------------------------------
-- 4. 数据导入错误表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS data_import_error (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    batch_id      BIGINT       NOT NULL                COMMENT '批次 ID',
    `row_number`  INT          DEFAULT NULL            COMMENT '行号',
    raw_data      TEXT                                 COMMENT '原始行数据',
    error_code    VARCHAR(50)  DEFAULT NULL            COMMENT '错误码',
    error_message VARCHAR(500) DEFAULT NULL            COMMENT '错误信息',
    created_at    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_batch (batch_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据导入错误表';

-- ------------------------------------------------------------
-- 5. 专业级历史录取记录表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS major_admission_record (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    university_id    BIGINT       NOT NULL                COMMENT '院校 ID',
    major_id         BIGINT       NOT NULL                COMMENT '专业 ID',
    province         VARCHAR(50)  DEFAULT NULL            COMMENT '招生省份',
    year             INT          NOT NULL                COMMENT '年份',
    subject_type     VARCHAR(20)  DEFAULT NULL            COMMENT '科类',
    min_score        INT          DEFAULT NULL            COMMENT '最低录取分',
    min_rank         INT          DEFAULT NULL            COMMENT '最低录取位次',
    enrollment_count INT          DEFAULT NULL            COMMENT '录取人数',
    data_source      VARCHAR(20)  NOT NULL DEFAULT 'MOCK' COMMENT '数据来源：MOCK/REAL/SAMPLE',
    source_name      VARCHAR(100) DEFAULT NULL            COMMENT '来源名称',
    import_batch     VARCHAR(50)  DEFAULT NULL            COMMENT '导入批次号',
    created_at       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at       DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted          TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_uni_major_prov_year_subject (university_id, major_id, province, year, subject_type),
    KEY idx_uni_major_year (university_id, major_id, year)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '专业级历史录取记录表';
