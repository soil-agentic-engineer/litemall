# CATALOG 特性 Task Spec 索引

> Feature：商品目录与搜索（PRD-CATALOG-001 / AC-CATALOG-001 / USM-CATALOG-001）
> 状态机：draft → review → baseline；`baseline` + approval 非空 = 过 Gate 1。

| TASK ID | 标题 | status | 覆盖 REQ | 覆盖 AC | 优先级（KANO/MoSCoW） | 目标版本 |
|---|---|---|---|---|---|---|
| TASK-CATALOG-001 | 首页聚合与缓存 | draft | REQ-1, REQ-13 | AC-1 | Performance / Must | MVP (v1.0.0) |
| TASK-CATALOG-002 | 分类导航、商品列表筛选与搜索 | draft | REQ-2~REQ-5 | AC-2~AC-6 | Basic / Must | MVP (v1.0.0) |
| TASK-CATALOG-003 | 商品详情聚合与足迹 | draft | REQ-6, REQ-7 | AC-7, AC-8 | Basic / Must | MVP (v1.0.0) |
| TASK-CATALOG-004 | 评论、品牌、专题与帮助中心 | draft | REQ-8~REQ-12 | AC-9~AC-12 | Performance / Should | MVP (v1.0.0) |

**AC 覆盖核对**：AC-1~AC-12 全部被引用（无孤儿 AC）。

## 待澄清（阻断 baseline 的事项）

1. 首页缓存仅手动清除，运营变更生效延迟是否接受（USM-CATALOG-001 §7）。
2. 通用评论发布无购买资格校验是否收紧（USM-CATALOG-001 §7）。
