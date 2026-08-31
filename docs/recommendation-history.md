# 推荐历史设计文档

> 状态：Phase 7 已实现

---

## 1. 设计目标

用户登录后可以保存自己的推荐记录（院校推荐 / 专业推荐），后续可回看、删除。

## 2. 为什么用 JSON snapshot

- 推荐结果依赖算法配置、数据版本、考生输入，会随时间变化；
- 用 `request_snapshot` + `result_snapshot`（JSON）把「当时」的输入与输出原样存下来，保证**可回溯、可复现**；
- 不保存 JWT、密码等敏感信息。

## 3. snapshot 与实时数据的区别

- snapshot：推荐「当时」的静态快照，不随数据/算法变化；
- 实时数据：重新查询数据库/重新计算得到的最新结果；
- 历史记录存 snapshot，是为了还原「用户当时看到了什么」。

## 4. 数据模型

```
recommendation_history(
  id, user_id, recommendation_type(UNIVERSITY/MAJOR),
  province, year, subject_type, candidate_score, candidate_rank,
  request_snapshot(JSON), result_snapshot(JSON), created_at
)
```

## 5. 归属与安全

- 所有操作通过 `SecurityUtils.getCurrentUserId()` 获取当前用户；
- 查询/详情/删除都校验 `history.user_id == currentUserId`；
- 用户只能操作自己的历史记录。

## 6. 未登录

- 未登录仍可正常推荐（推荐接口公开）；
- 但保存历史（POST）需要登录，未登录不保存。
