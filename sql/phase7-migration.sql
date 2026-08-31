-- ============================================================
-- Phase 7 数据库迁移（增量）
-- 新增：recommendation_history（推荐历史）、major_favorite（专业收藏）
-- ============================================================

USE gaokao_volunteer;

-- ------------------------------------------------------------
-- 推荐历史表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS recommendation_history (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id             BIGINT      NOT NULL                COMMENT '用户 ID',
    recommendation_type VARCHAR(20) NOT NULL                COMMENT '推荐类型：UNIVERSITY/MAJOR',
    province            VARCHAR(50) DEFAULT NULL            COMMENT '省份',
    year                INT         DEFAULT NULL            COMMENT '年份',
    subject_type        VARCHAR(20) DEFAULT NULL            COMMENT '科类',
    candidate_score     INT         DEFAULT NULL            COMMENT '考生分数',
    candidate_rank      INT         DEFAULT NULL            COMMENT '考生位次',
    request_snapshot    TEXT                                COMMENT '请求快照（JSON）',
    result_snapshot     TEXT                                COMMENT '结果快照（JSON）',
    created_at          DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '推荐历史表';

-- ------------------------------------------------------------
-- 专业收藏表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS major_favorite (
    id            BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id       BIGINT   NOT NULL                COMMENT '用户 ID',
    university_id BIGINT   NOT NULL                COMMENT '院校 ID',
    major_id      BIGINT   NOT NULL                COMMENT '专业 ID',
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_uni_major (user_id, university_id, major_id),
    KEY idx_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '专业收藏表';
