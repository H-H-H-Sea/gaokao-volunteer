-- ============================================================
-- 高考志愿智能推荐与数据分析平台 - 数据库表结构
-- 数据库：gaokao_volunteer
-- 说明：所有表含 data_source 字段标记数据来源（MOCK / REAL）
-- ============================================================

CREATE DATABASE IF NOT EXISTS gaokao_volunteer
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gaokao_volunteer;

-- ------------------------------------------------------------
-- 院校表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS university (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    code         VARCHAR(20)  NOT NULL                COMMENT '院校代码',
    name         VARCHAR(100) NOT NULL                COMMENT '院校名称',
    english_name VARCHAR(200) DEFAULT NULL            COMMENT '英文名',
    province     VARCHAR(50)  DEFAULT NULL            COMMENT '所在省份',
    city         VARCHAR(50)  DEFAULT NULL            COMMENT '所在城市',
    level        VARCHAR(50)  DEFAULT NULL            COMMENT '层次：985/211/双一流/普通本科',
    type         VARCHAR(50)  DEFAULT NULL            COMMENT '类型：综合/理工/财经等',
    nature       VARCHAR(20)  DEFAULT NULL            COMMENT '办学性质：公办/民办',
    website      VARCHAR(255) DEFAULT NULL            COMMENT '官网',
    description  TEXT                                 COMMENT '简介',
    tags         VARCHAR(255) DEFAULT NULL            COMMENT '标签，逗号分隔',
    data_source  VARCHAR(20)  NOT NULL DEFAULT 'MOCK' COMMENT '数据来源：MOCK/REAL',
    created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除：0 未删除 1 已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code),
    KEY idx_name (name),
    KEY idx_province_level_type (province, level, type)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '院校表';

-- ------------------------------------------------------------
-- 专业表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS major (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    code        VARCHAR(20)  NOT NULL                COMMENT '专业代码',
    name        VARCHAR(100) NOT NULL                COMMENT '专业名称',
    category    VARCHAR(50)  DEFAULT NULL            COMMENT '学科门类',
    level       VARCHAR(50)  DEFAULT NULL            COMMENT '专业类/专业',
    description TEXT                                 COMMENT '专业简介',
    data_source VARCHAR(20)  NOT NULL DEFAULT 'MOCK' COMMENT '数据来源：MOCK/REAL',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code),
    KEY idx_name (name),
    KEY idx_category (category)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '专业表';

-- ------------------------------------------------------------
-- 院校历年录取记录表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS admission_record (
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    university_id BIGINT      NOT NULL                COMMENT '院校 ID',
    province      VARCHAR(50) DEFAULT NULL            COMMENT '招生省份',
    year          INT         NOT NULL                COMMENT '年份',
    batch         VARCHAR(20) DEFAULT NULL            COMMENT '批次：本科批/提前批',
    subject_type  VARCHAR(20) DEFAULT NULL            COMMENT '科类：物理类/历史类/理科/文科',
    min_score     INT         DEFAULT NULL            COMMENT '最低录取分',
    min_rank      INT         DEFAULT NULL            COMMENT '最低录取位次',
    avg_score     INT         DEFAULT NULL            COMMENT '平均分',
    max_score     INT         DEFAULT NULL            COMMENT '最高分',
    admit_count   INT         DEFAULT NULL            COMMENT '录取人数',
    data_source   VARCHAR(20) NOT NULL DEFAULT 'MOCK' COMMENT '数据来源：MOCK/REAL',
    created_at    DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at    DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted       TINYINT     NOT NULL DEFAULT 0      COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_uni_prov_year_batch_subject (university_id, province, year, batch, subject_type),
    KEY idx_uni_prov_year (university_id, province, year)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '院校历年录取记录表';

-- ------------------------------------------------------------
-- 招生计划表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS enrollment_plan (
    id                  BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    university_id       BIGINT      NOT NULL                COMMENT '院校 ID',
    university_major_id BIGINT      DEFAULT NULL            COMMENT '院校-专业关联 ID（可空）',
    province            VARCHAR(50) DEFAULT NULL            COMMENT '招生省份',
    year                INT         NOT NULL                COMMENT '年份',
    batch               VARCHAR(20) DEFAULT NULL            COMMENT '批次',
    subject_type        VARCHAR(20) DEFAULT NULL            COMMENT '科类',
    plan_count          INT         DEFAULT NULL            COMMENT '计划招生人数',
    data_source         VARCHAR(20) NOT NULL DEFAULT 'MOCK' COMMENT '数据来源：MOCK/REAL',
    created_at          DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at          DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted             TINYINT     NOT NULL DEFAULT 0      COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_uni_prov_year (university_id, province, year)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '招生计划表';

-- ------------------------------------------------------------
-- 一分一段表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS score_segment (
    id               BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    province         VARCHAR(50) DEFAULT NULL            COMMENT '省份',
    year             INT         NOT NULL                COMMENT '年份',
    subject_type     VARCHAR(20) DEFAULT NULL            COMMENT '科类',
    score            INT         NOT NULL                COMMENT '分数',
    count            INT         DEFAULT NULL            COMMENT '本段人数',
    cumulative_count INT         DEFAULT NULL            COMMENT '累计人数',
    `rank`           INT         DEFAULT NULL            COMMENT '该分数对应位次',
    data_source      VARCHAR(20) NOT NULL DEFAULT 'MOCK' COMMENT '数据来源：MOCK/REAL',
    created_at       DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at       DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted          TINYINT     NOT NULL DEFAULT 0      COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_prov_year_subject_score (province, year, subject_type, score),
    KEY idx_prov_year_subject (province, year, subject_type)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '一分一段表';

-- ------------------------------------------------------------
-- 用户表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL                COMMENT '用户名',
    password    VARCHAR(100) NOT NULL                COMMENT 'BCrypt 密码哈希',
    nickname    VARCHAR(50)  DEFAULT NULL            COMMENT '昵称',
    phone       VARCHAR(20)  DEFAULT NULL            COMMENT '手机号',
    email       VARCHAR(100) DEFAULT NULL            COMMENT '邮箱',
    avatar      VARCHAR(255) DEFAULT NULL            COMMENT '头像',
    status      VARCHAR(20)  NOT NULL DEFAULT 'NORMAL' COMMENT '状态：NORMAL/DISABLED',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- ------------------------------------------------------------
-- 院校收藏表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS university_favorite (
    id            BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id       BIGINT   NOT NULL                COMMENT '用户 ID',
    university_id BIGINT   NOT NULL                COMMENT '院校 ID',
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_university (user_id, university_id),
    KEY idx_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '院校收藏表';

-- ------------------------------------------------------------
-- 志愿方案表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS volunteer_plan (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id         BIGINT       NOT NULL                COMMENT '用户 ID',
    name            VARCHAR(100) NOT NULL                COMMENT '方案名称',
    province        VARCHAR(50)  DEFAULT NULL            COMMENT '省份',
    year            INT          DEFAULT NULL            COMMENT '年份',
    subject_type    VARCHAR(20)  DEFAULT NULL            COMMENT '科类',
    candidate_score INT          DEFAULT NULL            COMMENT '考生分数',
    candidate_rank  INT          DEFAULT NULL            COMMENT '考生位次',
    created_at      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '志愿方案表';

-- ------------------------------------------------------------
-- 志愿项表
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS volunteer_item (
    id                   BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    plan_id              BIGINT        NOT NULL                COMMENT '方案 ID',
    university_id        BIGINT        NOT NULL                COMMENT '院校 ID',
    major_id             BIGINT        DEFAULT NULL            COMMENT '专业 ID（可空）',
    risk_level           VARCHAR(20)   NOT NULL                COMMENT '冲稳保：RUSH/STABLE/SAFE',
    sort_order           INT           NOT NULL DEFAULT 0      COMMENT '排序号',
    recommendation_score INT           DEFAULT NULL            COMMENT '推荐分快照',
    reason               VARCHAR(1000) DEFAULT NULL            COMMENT '推荐理由快照',
    remark               VARCHAR(500)  DEFAULT NULL            COMMENT '用户备注',
    created_at           DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at           DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted              TINYINT       NOT NULL DEFAULT 0      COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_plan (plan_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '志愿项表';
