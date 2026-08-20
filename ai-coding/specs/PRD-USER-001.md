## 元信息（meta）

```yaml
id: PRD-USER-001
title: PRD：用户中心（地址/收藏/足迹/反馈）
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - story-map/USM-USER-001.md
  - AC-USER-001.md
  - task-specs/user/TASK-USER-001.yaml
last_updated: 2026-08-20
```

# PRD：用户中心（地址/收藏/足迹/反馈）

> **RACI**：PM/PO = A/R（① 业务需求与验收语义拍板，不可委托）；SME / Tech Lead / QA = C；安全/红队、Reviewer = I。
> **Gate 1**：本 PRD 需 `status=baseline` 且经 PM 签 Gate 1、QA 复核验收可测，方可进入 Design。
> 正文结构依据 `doc/sdie/spec/prd.template.md`。

## 1. 背景与目标（Business Goal）

- **GOAL-1**（SMART）：收货地址管理零差错——默认地址全时唯一（并发设默认不出现双默认）、越权访问他人地址/足迹 100% 拦截。
- **GOAL-2**（SMART）：个人资产可自助管理——收藏（商品/专题）一键切换、足迹可查可删、意见反馈直达运营后台。
- **GOAL-3**（SMART）：个人主页订单状态一屏掌握——待付款/待发货/待收货/待评价四角标实时准确，作为用户回访的导航中枢。

## 2. 范围（Scope）

- in_scope:
  - 收货地址：列表（分页）、详情（归属校验）、新增/更新二合一（默认地址唯一性 resetDefault）、删除（归属校验）
  - 收藏：列表（商品/专题两类、分页、排序白名单）、收藏/取消收藏幂等切换
  - 足迹：列表（分页、商品信息实时关联）、删除（双重归属校验）
  - 意见反馈：提交（内容/类型/联系方式校验、图片可选）
  - 个人主页：订单状态统计（待付款/待发货/待收货/待评价）
- out_of_scope:
  - 行政区划数据维护（region 表只读）
  - 反馈处理与回复流程（属管理平台特性）
  - 多默认地址/地址分组
  - 反馈频控与内容审核

## 3. 用户与角色（Actors）

- 主要角色：买家
- 次要角色：运营人员（在管理后台查看与处理反馈，status 流转）
- off-stage：安全审计（越权防护是本特性红线）

## 4. 行为影响（Impacts）

| IMP-x | Actor（来自 §3） | 当前行为 | 目标行为（Impact） | 关联 Goal（§1 编号） |
|---|---|---|---|---|
| IMP-1 | 买家 | 每次下单重复填写地址 | 地址簿一次维护处处复用，默认地址自动带出 | GOAL-1 |
| IMP-2 | 买家 | 想再看的商品找不回 | 收藏一键切换、足迹自动留痕可回访 | GOAL-2 |
| IMP-3 | 买家 | 投诉无门或流失沉默 | 意见反馈直达运营后台，形成闭环 | GOAL-2 |
| IMP-4 | 买家 | 个人主页信息零散 | 四类订单角标一屏导航回访 | GOAL-3 |
| IMP-5 | off-stage：安全审计 | — | 地址/足迹按 userId 归属校验，越权 100% 拦截 | GOAL-1 |

### 4.1 Goal→Impact 校验矩阵（Gate 1 双向 trace 用）

| Goal \ Actor | 买家 | 运营人员 | 安全审计 |
|---|---|---|---|
| GOAL-1 | IMP-1 | — | IMP-5 |
| GOAL-2 | IMP-2, IMP-3 | IMP-3 | — |
| GOAL-3 | IMP-4 | — | — |

## 5. 用户故事地图摘要

- 见 `story-map/USM-USER-001.md`

## 6. 验收标准集

- 见 `AC-USER-001.md`

## 7. 非目标与假设（Non-goals / Assumptions）

- 非目标：不做地址导入导出、不做收藏夹分组、不做足迹批量删除。
- 假设：
  - 地址表逻辑删除；删除的地址不影响历史订单快照。
  - 收藏切换接口不返回切换后状态（前端自行维护或重拉列表），属现状契约。
  - 反馈提交即置 status=1（待后台处理），无自动回复。
  - 已知现状：收藏列表中关联商品/专题已删除时存在空指针风险，Design 阶段需容错处理。

## 8. 优先级（MoSCoW + KANO 双维标注）

| 功能条目 (ID) | KANO 类型 | MoSCoW 等级 | 判断理由 | 所属版本 | 对应 Impact |
|---|---|---|---|---|---|
| REQ-1 地址列表/详情（归属校验防越权） | Basic | Must | 下单依赖+安全红线 | MVP (v1.0.0) | IMP-1, IMP-5 |
| REQ-2 地址新增/更新（默认地址唯一） | Basic | Must | 地址簿核心 | MVP (v1.0.0) | IMP-1 |
| REQ-3 地址删除（归属校验） | Basic | Must | 地址簿核心 | MVP (v1.0.0) | IMP-1 |
| REQ-4 收藏列表（商品/专题） | Basic | Must | 回访基础 | MVP (v1.0.0) | IMP-2 |
| REQ-5 收藏切换（幂等） | Basic | Must | 一键收藏/取消 | MVP (v1.0.0) | IMP-2 |
| REQ-6 足迹列表/删除 | Performance | Should | 回访辅助 | MVP (v1.0.0) | IMP-2 |
| REQ-7 意见反馈提交 | Basic | Should | 用户之声入口 | MVP (v1.0.0) | IMP-3 |
| REQ-8 个人主页订单统计 | Performance | Must | 个人中心导航中枢 | MVP (v1.0.0) | IMP-4 |
| REQ-9 足迹批量删除 | Indifferent | Won't | 低频诉求 | deferred | — |

---

## 版本历史

| 版本 | 日期 | 变更摘要 | 关联 ADR |
|------|------|----------|----------|
| 0.1.0 | 2026-08-20 | 初始 draft：基于 WxAddress/WxCollect/WxFootprint/WxFeedback/WxUser Controller 现状梳理需求清单 | — |
