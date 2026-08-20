## 元信息（meta）

```yaml
id: PRD-ORDER-001
title: PRD：订单与售后
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - story-map/USM-ORDER-001.md
  - AC-ORDER-001.md
  - task-specs/order/TASK-ORDER-001.yaml
last_updated: 2026-08-20
```

# PRD：订单与售后

> **RACI**：PM/PO = A/R（① 业务需求与验收语义拍板，不可委托）；SME / Tech Lead / QA = C；安全/红队、Reviewer = I。
> **Gate 1**：本 PRD 需 `status=baseline` 且经 PM 签 Gate 1、QA 复核验收可测，方可进入 Design。
> 正文结构依据 `doc/sdie/spec/prd.template.md`。

## 1. 背景与目标（Business Goal）

- **GOAL-1**（SMART）：订单提交成功率 ≥ 99%——库存/地址/优惠券/团购校验全部前置到提交时原子校验，失败即整体回滚（不留半个订单）。
- **GOAL-2**（SMART）：订单全生命周期状态可自助操作——11 种订单状态下用户可执行操作（取消/支付/退款/确认收货/删除/评价/售后）100% 由系统明确放行或拦截，无歧义操作。
- **GOAL-3**（SMART）：订单流转自动化率 100%——30 分钟未付自动取消并回收库存与优惠券、发货后 7 天自动确认收货、收货后 7 天评价窗口到期自动关闭，零人工干预。
- **GOAL-4**（SMART）：已收货订单支持全自助售后申请与进度跟踪，售后申请提交成功率 ≥ 99%。

## 2. 范围（Scope）

- in_scope:
  - 订单提交（购物车勾选集或单条、地址归属校验、优惠券核销、团购规则与团购价计算、库存原子扣减、清空已购购物车项）
  - 微信支付（小程序 JSAPI 预支付 / H5 MWEB 支付，支付回调验签+金额一致+幂等）
  - 0 元订单直接进入已付款状态
  - 用户取消订单（恢复库存、返还优惠券）
  - 退款申请（已付款未发货 → 退款中，邮件通知）
  - 订单列表/详情（含各状态可执行操作映射 handleOption）
  - 用户确认收货
  - 订单删除（终态逻辑删除，含关联售后记录）
  - 订单评价（收货后 7 天窗口内，星级 0~5，商品维度评价，已评/过期拦截）
  - 超时自动化任务（30 分钟未付取消 / 7 天自动收货 / 7 天评价窗口关闭）
  - 售后（申请/取消/进度跟踪；管理端审核与退款）
- out_of_scope:
  - 货到付款（现状仅微信支付）
  - 积分抵扣（integralPrice 固定 0，字段预留）
  - 发货物流（属管理端职责，本特性仅消费 301 已发货状态）
  - 发票
  - 部分退款/多次售后（一订单同时仅一条有效售后）

## 3. 用户与角色（Actors）

- 主要角色：买家
- 次要角色：管理端运营人员（发货、售后审核 recept/reject/refund、取消订单 104）
- off-stage：微信支付（统一下单/回调/退款接口）、邮件服务（退款通知）

## 4. 行为影响（Impacts）

| IMP-x | Actor（来自 §3） | 当前行为 | 目标行为（Impact） | 关联 Goal（§1 编号） |
|---|---|---|---|---|
| IMP-1 | 买家 | 提交订单后才发现库存/优惠券问题 | 提交时原子校验，失败整体回滚并明确报错 | GOAL-1 |
| IMP-2 | 买家 | 订单状态看不懂、能点什么靠猜 | 每个状态返回明确可执行操作集合，按钮即所见 | GOAL-2 |
| IMP-3 | 买家 | 忘付款订单长期占用库存 | 30 分钟未付自动取消，库存与优惠券自动回收 | GOAL-3 |
| IMP-4 | 买家 | 忘确认收货、错过评价 | 7 天自动确认收货，7 天评价窗口到期自动关闭 | GOAL-3 |
| IMP-5 | 买家 | 售后需联系客服人工登记 | 已收货订单全自助申请/取消售后并跟踪进度 | GOAL-4 |
| IMP-6 | off-stage：微信支付 | — | 回调验签+金额一致+幂等，重复通知不产生重复入账 | GOAL-1 |
| IMP-7 | 管理端运营人员 | 退款靠线下沟通 | 退款申请触发邮件通知，售后在管理端三步流转 | GOAL-4 |

### 4.1 Goal→Impact 校验矩阵（Gate 1 双向 trace 用）

| Goal \ Actor | 买家 | 管理端运营人员 | 微信支付 | 邮件服务 |
|---|---|---|---|---|
| GOAL-1 | IMP-1 | — | IMP-6 | — |
| GOAL-2 | IMP-2 | — | — | — |
| GOAL-3 | IMP-3, IMP-4 | — | — | — |
| GOAL-4 | IMP-5 | IMP-7 | — | — |

## 5. 用户故事地图摘要

- 见 `story-map/USM-ORDER-001.md`

## 6. 验收标准集

- 见 `AC-ORDER-001.md`

## 7. 非目标与假设（Non-goals / Assumptions）

- 非目标：不做合并支付、不做订单备注、不做多包裹拆单。
- 假设：
  - 30 分钟/7 天/7 天阈值均为系统配置（`litemall_order_unpaid/unconfirm/comment`），本 PRD 以默认值表述。
  - 未付取消任务为单机内存延迟队列（OrderUnpaidTask + 启动补偿），重启不丢任务；多实例部署的适配留待 Design 评估。
  - 售后金额上限 = actualPrice − freightPrice；售后无时间限制（收货后任意时刻可申请），由管理端审核把关。
  - 已知现状：退款申请（201→202）后至管理端处理期间订单无用户操作。

## 8. 优先级（MoSCoW + KANO 双维标注）

| 功能条目 (ID) | KANO 类型 | MoSCoW 等级 | 判断理由 | 所属版本 | 对应 Impact |
|---|---|---|---|---|---|
| REQ-1 订单提交（原子校验+金额计算+清车+券核销） | Basic | Must | 交易闭环硬底线 | MVP (v1.0.0) | IMP-1 |
| REQ-2 微信支付（JSAPI/H5 预支付+回调幂等） | Basic | Must | 唯一支付通道 | MVP (v1.0.0) | IMP-1, IMP-6 |
| REQ-3 0 元订单免支付直接已付款 | Performance | Must | 全额券场景必要 | MVP (v1.0.0) | IMP-1 |
| REQ-4 用户取消订单（恢复库存+返还券） | Basic | Must | 库存周转必需 | MVP (v1.0.0) | IMP-3 |
| REQ-5 订单列表/详情+可执行操作映射 | Basic | Must | 订单自助管理基础 | MVP (v1.0.0) | IMP-2 |
| REQ-6 确认收货（301→401） | Basic | Must | 售后与评价前置 | MVP (v1.0.0) | IMP-2 |
| REQ-7 订单删除（终态逻辑删） | Basic | Must | 隐私与列表整洁 | MVP (v1.0.0) | IMP-2 |
| REQ-8 订单评价（7 天窗口、星级、已评/过期拦截） | Performance | Must | 内容生态与决策支撑 | MVP (v1.0.0) | IMP-2, IMP-4 |
| REQ-9 30 分钟未付自动取消 | Performance | Must | 库存自动回收 | MVP (v1.0.0) | IMP-3 |
| REQ-10 7 天自动确认收货 | Performance | Should | 减少忘收货挂单 | MVP (v1.0.0) | IMP-4 |
| REQ-11 7 天评价窗口自动关闭 | Performance | Should | 内容时效性 | MVP (v1.0.0) | IMP-4 |
| REQ-12 退款申请（201→202+邮件通知） | Performance | Should | 未发货退款自助化 | v1.1.0 | IMP-5, IMP-7 |
| REQ-13 售后申请/取消/进度跟踪 | Performance | Should | 已收货售后自助化 | v1.1.0 | IMP-5 |
| REQ-14 合并支付 | Indifferent | Won't | 现状无诉求 | deferred | — |

---

## 版本历史

| 版本 | 日期 | 变更摘要 | 关联 ADR |
|------|------|----------|----------|
| 0.1.0 | 2026-08-20 | 初始 draft：基于 WxOrderService/WxAftersaleController 现状梳理状态机、超时规则与需求清单 | — |
