# USER 特性 Task Spec 索引

> Feature：用户中心（PRD-USER-001 / AC-USER-001 / USM-USER-001）
> 状态机：draft → review → baseline；`baseline` + approval 非空 = 过 Gate 1。

| TASK ID | 标题 | status | 覆盖 REQ | 覆盖 AC | 优先级（KANO/MoSCoW） | 目标版本 |
|---|---|---|---|---|---|---|
| TASK-USER-001 | 收货地址管理（含越权防护与默认唯一） | draft | REQ-1, REQ-2, REQ-3 | AC-1, AC-2, AC-3 | Basic / Must | MVP (v1.0.0) |
| TASK-USER-002 | 收藏/足迹/反馈/个人主页 | draft | REQ-4~REQ-8 | AC-4~AC-8 | Basic / Must | MVP (v1.0.0) |

**AC 覆盖核对**：AC-1~AC-8 全部被引用（无孤儿 AC）。

## 待澄清（阻断 baseline 的事项）

1. 收藏/足迹关联对象已删除时的容错方案（USM-USER-001 §7）。
2. 反馈无频控是否会被刷量（USM-USER-001 §7）。
