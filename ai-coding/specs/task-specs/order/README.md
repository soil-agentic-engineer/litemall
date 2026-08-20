# ORDER 特性 Task Spec 索引

> Feature：订单与售后（PRD-ORDER-001 / AC-ORDER-001 / USM-ORDER-001）
> 状态机：draft → review → baseline；`baseline` + approval 非空 = 过 Gate 1。

| TASK ID | 标题 | status | 覆盖 REQ | 覆盖 AC | 优先级（KANO/MoSCoW） | 目标版本 |
|---|---|---|---|---|---|---|
| TASK-ORDER-001 | 订单提交与微信支付 | draft | REQ-1, REQ-2, REQ-3 | AC-1~AC-5 | Basic / Must | MVP (v1.0.0) |
| TASK-ORDER-002 | 订单生命周期管理 | draft | REQ-4~REQ-8 | AC-6~AC-10 | Basic / Must | MVP (v1.0.0) |
| TASK-ORDER-003 | 订单超时自动化 | draft | REQ-9, REQ-10, REQ-11 | AC-11 | Performance / Must | MVP (v1.0.0) |
| TASK-ORDER-004 | 退款申请与售后自助 | draft | REQ-12, REQ-13 | AC-12 | Performance / Should | v1.1.0 |

**AC 覆盖核对**：AC-1~AC-12 全部被引用（无孤儿 AC）。

## 待澄清（阻断 baseline 的事项）

1. 未付取消内存延迟队列的多实例部署方案（USM-ORDER-001 §7）。
2. 售后无时间限制（收货后任意时刻可申请）是否合理（USM-ORDER-001 §7）。
