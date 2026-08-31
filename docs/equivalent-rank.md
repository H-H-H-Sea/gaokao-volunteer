# 跨年份等效位次设计文档

> 状态：Phase 6 已实现

---

## 1. 为什么不能直接比较跨年份分数

- 高考**分数**受当年试卷难度、评分尺度影响，不同年份不可直接比较；
- 2023 年的 600 分和 2024 年的 600 分含金量不同，直接比较会失真。

## 2. 为什么优先使用位次

- **位次**反映考生在全省考生中的相对位置，跨年份相对可比；
- 但位次本身也受**考生总数**影响：同一百分位，在总人数 30 万和 50 万的年份，绝对位次不同。

## 3. percentile 思路

- 把位次归一化为**累计比例**：`percentile = 位次 / 该年总人数`；
- 该比例跨年份稳定，是等效换算的桥梁。

## 4. score_segment 的作用

- `score_segment`（一分一段表）记录每个分数段的累计人数；
- 其中**最大的 cumulative_count 即该年该科类的总考生数**；
- 同时可用于「分数 ↔ 位次」互查。

## 5. 等效位次计算方式

```
totalSource = max(cumulative_count in 来源年份)
totalTarget = max(cumulative_count in 目标年份)

sourcePercentile = 原始位次 / totalSource
equivalentRank   = round(sourcePercentile * totalTarget)
targetPercentile = equivalentRank / totalTarget
```

示例：来源年份总人数 110000、位次 9200，目标年份总人数 115000：

```
percentile = 9200 / 110000 ≈ 8.36%
equivalentRank = 8.36% × 115000 ≈ 9618
```

返回 `EquivalentRankResult`，包含 sourceYear、targetYear、originalRank、equivalentRank、originalPercentile、targetPercentile、confidence、dataSource、note。

## 6. 数据缺失如何降级

- 来源年份或目标年份缺少 `score_segment`：**不伪造**，`equivalentRank = 原始位次`，`confidence = LOW`，`note` 说明「XX 年一分一段数据缺失，本次采用原始位次进行近似比较」。
- 推荐算法 V2 预处理中，等效位次换算失败时同样降级为原始位次。

## 7. 当前算法局限

- percentile 近似依赖「考生位次分布跨年稳定」的假设，极端年份分布漂移时会引入误差；
- 未做分数段级别的精细映射（仅用累计比例线性映射）；
- 一分一段数据本身需真实、完整，否则只能降级；
- 专业级推荐（基于 `major_admission_record`）尚未接入推荐算法。
