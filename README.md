# 高考志愿智能推荐与数据分析平台

> Gaokao Volunteer Assistant

## 项目简介

一个面向中国高考考生的志愿填报辅助决策平台。通过**可解释的规则推荐算法**，结合考生位次与院校近三年录取数据，为考生生成「冲、稳、保」院校推荐，并提供院校查询、专业查询、院校对比、志愿方案管理、历年录取趋势可视化、跨年份等效位次换算、CSV 数据导入等能力。

同时，这也是一个完整的 **Java 前后端分离求职项目**，覆盖需求分析、架构设计、数据库设计、推荐算法、用户认证、缓存、数据工程、部署等完整工程链路。

## 当前技术栈

| 层 | 技术 |
| --- | --- |
| 前端 | React · TypeScript · Vite · Ant Design · React Router · Axios · ECharts |
| 后端 | Spring Boot 3 · Java 17 · Spring MVC · Spring Security · MyBatis-Plus · Spring Validation · JWT · Knife4j |
| 数据库 | MySQL 8 |
| 缓存 | Redis（Cache Aside / 穿透 / 击穿 / 雪崩治理） |
| 部署 | Docker · Nginx（规划中） |

## 开发进度

- ✅ **Phase 0**：需求分析、架构、数据库、API、推荐算法设计
- ✅ **Phase 1 / 1.5**：React 前端原型与视觉优化
- ✅ **Phase 2**：Spring Boot + MySQL 基础后端
- ✅ **Phase 3 / 3.1**：可解释推荐算法（冲/稳/保）
- ✅ **Phase 4**：JWT 认证 + 收藏 + 志愿方案
- ✅ **Phase 5**：Redis 缓存与性能优化
- ✅ **Phase 6**：真实数据导入、数据清洗与跨年份等效位次
- ✅ **Phase 7**：专业级推荐、推荐历史持久化、专业收藏
- ⏳ **Phase 8 及以后**：部署等

## 数据说明

1. 仓库中的示例数据**不代表真实填报建议**，仅用于技术学习与演示。
2. `MOCK` 数据为内置演示数据；`data/samples/` 下的 CSV 为 `SAMPLE` 示例数据。
3. `REAL` 数据必须有明确来源（`source_name` / `source_url` / `source_year`），不允许把模拟数据伪装成真实数据。
4. 用户可通过 `data/templates/` 下的 CSV 模板导入自己的合规数据（见 `docs/data-import-design.md`）。
5. 本系统**仅用于技术学习与演示**，推荐结果不构成任何志愿填报建议。

## 数据免责声明

- 所有展示的院校、专业、录取数据均为**模拟/示例数据**；
- 推荐结果基于演示用规则算法，**不构成任何志愿填报建议**，且不提供、不虚构"录取概率"；
- 请考生与家长以各省教育考试院等官方渠道发布的权威信息为准。

## 快速开始

```bash
# 后端（需 MySQL 8 + Redis，本地配置见 backend/src/main/resources/application-local.yml）
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local

# 前端
cd frontend
npm install
npm run dev
```

## 项目结构

```
gaokao-volunteer/
├── frontend/     # React + TypeScript 前端
├── backend/      # Spring Boot 后端
├── sql/          # 建表 + Mock 数据 + Phase 6 迁移脚本
├── data/         # CSV 模板与示例数据
├── docs/         # 项目文档（架构、数据库、推荐算法、认证、缓存、数据导入、等效位次、面试复习）
└── README.md
```
