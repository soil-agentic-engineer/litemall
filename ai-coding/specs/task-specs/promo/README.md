# PROMO 特性 Task Spec 索引

> Feature：营销推广（PRD-PROMO-001 / AC-PROMO-001 / USM-PROMO-001）
> 状态机：draft → review → baseline；`baseline` + approval 非空 = 过 Gate 1。

| TASK ID | 标题 | status | 覆盖 REQ | 覆盖 AC | 优先级（KANO/MoSCoW） | 目标版本 |
|---|---|---|---|---|---|---|
| TASK-PROMO-001 | 优惠券领取、可用性校验与过期治理 | draft | REQ-1, REQ-2, REQ-4~REQ-6 | AC-1, AC-3, AC-4, AC-5, AC-10 | Basic / Must | MVP (v1.0.0) |
| TASK-PROMO-002 | 兑换码兑换优惠券 | draft | REQ-3 | AC-2 | Performance / Should | v1.1.0 |
| TASK-PROMO-003 | 团购（开团/参团/成团/过期退款/分享） | draft | REQ-7~REQ-12 | AC-6~AC-10 | Basic / Must | MVP (v1.0.0) |

**AC 覆盖核对**：AC-1~AC-10 全部被引用（无孤儿 AC）。

## 待澄清（阻断 baseline 的事项）

1. 多团参与策略是否收紧（USM-PROMO-001 §7）。
2. 过期券标记 1 小时延迟的对账口径（USM-PROMO-001 §7）。
