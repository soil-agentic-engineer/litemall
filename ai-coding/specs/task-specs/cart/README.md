# CART 特性 Task Spec 索引

> Feature：购物车（PRD-CART-001 / AC-CART-001 / USM-CART-001）
> 状态机：draft → review → baseline；`baseline` + approval 非空 = 过 Gate 1。

| TASK ID | 标题 | status | 覆盖 REQ | 覆盖 AC | 优先级（KANO/MoSCoW） | 目标版本 |
|---|---|---|---|---|---|---|
| TASK-CART-001 | 购物车核心操作 | draft | REQ-1~5, REQ-8~10 | AC-1, AC-2, AC-3, AC-4, AC-7, AC-8 | Basic / Must | MVP (v1.0.0) |
| TASK-CART-002 | 结算费用试算与优惠券自动最优 | draft | REQ-6, REQ-7 | AC-5, AC-6 | Performance / Must | MVP (v1.0.0) |

**AC 覆盖核对**：AC-1~AC-8 全部被引用（无孤儿 AC）。

## 待澄清（阻断 baseline 的事项）

1. 修改数量库存不足错误码（710）与加购（711）不一致是否统一（USM-CART-001 §7）。
