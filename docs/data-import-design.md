# 数据导入设计文档

> 状态：Phase 6 已实现

---

## 1. CSV 格式

导入数据以 CSV 文本提供（Demo 通过接口直接传 CSV 内容，便于复现，而非文件上传）。

| 数据类型 | CSV 模板 | 唯一键 |
| --- | --- | --- |
| 院校 | `data/templates/universities-template.csv` | `code` |
| 专业 | `data/templates/majors-template.csv` | `code` |
| 历史录取 | `data/templates/admission-records-template.csv` | `(university_id, province, year, batch, subject_type)` |
| 招生计划 | `data/templates/enrollment-plans-template.csv` | `(university_id, province, year, batch, subject_type)` |
| 一分一段 | `data/templates/score-segments-template.csv` | `(province, year, subject_type, score)` |
| 专业级录取 | `data/samples/major-admission-records-sample.csv` | `(university_id, major_id, province, year, subject_type)` |

## 2. 数据来源

- 所有数据通过 `data_source` 标记来源：`MOCK` / `REAL` / `SAMPLE`。
- 导入时可携带 `source_name`、`source_url`、`source_year`。
- **不允许把模拟数据伪装成真实数据**；来源缺失时不标记为 `REAL`。
- 仓库示例数据（`data/samples/`）明确为 `SAMPLE`，仅用于演示。

## 3. 导入流程

```
创建批次(PENDING→RUNNING) → 解析 CSV → 逐行校验 → 合法行 UPSERT → 异常行记录错误
→ 统计成功/失败 → 更新批次状态(SUCCESS/PARTIAL_SUCCESS/FAILED)
```

## 4. 数据校验

逐行校验，异常行不阻塞整批：

- province 不能为空
- year 合理（2000~2030）
- score 范围合理（0~750）
- 位次必须为正
- 招生人数/累计人数不能为负

## 5. 幂等

- 每个数据类型都有**唯一键**（见第 1 节）。
- 导入使用 `INSERT ... ON DUPLICATE KEY UPDATE`，唯一键冲突时更新而非插入，**重复导入不产生重复记录**。
- 为什么幂等：真实数据会分批次、分来源多次更新，只有幂等才能安全重跑导入、修正数据而不产生脏数据。

## 6. 批次与错误记录

- `data_import_batch`：记录每次导入的批次号、数据类型、来源、总行数、成功/失败数、状态。
- `data_import_error`：记录异常行的行号、原始数据、错误码、错误信息，保证**可追溯**。

## 7. REAL / MOCK 区分

- `MOCK`：内置演示数据。
- `SAMPLE`：仓库示例 CSV 数据，仅用于演示导入流程。
- `REAL`：由用户导入、有明确来源的合规数据。
