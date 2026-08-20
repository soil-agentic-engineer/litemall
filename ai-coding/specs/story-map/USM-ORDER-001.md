## 元信息（meta）

```yaml
id: USM-ORDER-001
title: 用户故事地图：订单与售后
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - ../PRD-ORDER-001.md
last_updated: 2026-08-20
```

# 用户故事地图：订单与售后

> 方法论：User Story Mapping（Jeff Patton）。RACI：PM/PO = A；Dev = R；SME / Tech Lead = C。
> 每条 story 须 trace 至 PRD-ORDER-001 §4 的 Impact（IMP-x）。
> 订单状态：101 未付款 / 102 用户取消 / 103 超期取消 / 104 管理员取消 / 201 已付款 / 202 退款申请中 / 203 已退款 / 204 超时团购 / 301 已发货 / 401 用户确认收货 / 402 系统自动确认收货。

## 1. 用户画像（Personas / 角色）

| 角色 | 一句话描述 | 核心诉求 |
|---|---|---|
| 买家 | 完成加购/结算的用户 | 下单必成、状态清晰、收货后可评可退 |
| 管理端运营人员 | 处理发货与售后审核 | 退款申请有通知、售后三步流转清晰 |
| off-stage：微信支付 | 提供统一下单与回调 | 回调幂等、金额一致 |
| off-stage：邮件服务 | 接收退款申请通知 | 及时送达运营邮箱 |

## 2. 主干（Backbone，左→右时序）

| 活动 ID | activity（主干活动） | step（用户任务，关键步骤） |
|---|---|---|
| ACT-ORDER-1 | 提交订单 | 勾选集下单 / 单品立即购买 / 团购下单 |
| ACT-ORDER-2 | 支付订单 | 微信支付 / 0 元单免支付 |
| ACT-ORDER-3 | 跟踪订单 | 查看列表详情 / 取消订单 / 申请退款 / 确认收货 |
| ACT-ORDER-4 | 完成订单 | 评价晒单 / 删除订单 |
| ACT-ORDER-5 | 售后 | 申请售后 / 取消售后 / 跟踪进度 |

## 3. 任务（Tasks）：每个活动下的关键步骤

- **ACT-ORDER-1 · 提交订单**
  - `TASK-ORDER-1.1` 勾选集/单品下单（原子校验+金额）
  - `TASK-ORDER-1.2` 团购下单（团购价）
- **ACT-ORDER-2 · 支付订单**
  - `TASK-ORDER-2.1` 微信支付（JSAPI/H5）
  - `TASK-ORDER-2.2` 0 元单免支付
- **ACT-ORDER-3 · 跟踪订单**
  - `TASK-ORDER-3.1` 订单列表/详情（可执行操作映射）
  - `TASK-ORDER-3.2` 取消订单/申请退款
  - `TASK-ORDER-3.3` 确认收货
- **ACT-ORDER-4 · 完成订单**
  - `TASK-ORDER-4.1` 评价晒单
  - `TASK-ORDER-4.2` 删除订单
- **ACT-ORDER-5 · 售后**
  - `TASK-ORDER-5.1` 售后申请/取消/进度

## 4. 细节（Details）：用户故事（Stories）与纵向优先级

| story ID | story（卡片正面短语） | priority | backbone 挂接 | impact（PRD §4） | 主任务 |
|---|---|---|---|---|---|
| STORY-ORDER-1.1.1 | 勾选商品一键下单 | P0 | 提交订单 / 勾选集下单 | IMP-1 | TASK-ORDER-1.1 |
| STORY-ORDER-1.1.2 | 立即购买直达下单 | P0 | 提交订单 / 单品立即购买 | IMP-1 | TASK-ORDER-1.1 |
| STORY-ORDER-1.2.1 | 团购价下单 | P1 | 提交订单 / 团购下单 | IMP-1 | TASK-ORDER-1.2 |
| STORY-ORDER-2.1.1 | 微信安全支付 | P0 | 支付订单 / 微信支付 | IMP-6 | TASK-ORDER-2.1 |
| STORY-ORDER-2.2.1 | 0 元单直接成功 | P1 | 支付订单 / 0 元单免支付 | IMP-1 | TASK-ORDER-2.2 |
| STORY-ORDER-3.1.1 | 订单状态一目了然 | P0 | 跟踪订单 / 查看列表详情 | IMP-2 | TASK-ORDER-3.1 |
| STORY-ORDER-3.2.1 | 想买不成随时取消 | P0 | 跟踪订单 / 取消订单 | IMP-3 | TASK-ORDER-3.2 |
| STORY-ORDER-3.2.2 | 未发货申请退款 | P2 | 跟踪订单 / 申请退款 | IMP-5 | TASK-ORDER-3.2 |
| STORY-ORDER-3.3.1 | 一键确认收货 | P0 | 跟踪订单 / 确认收货 | IMP-2 | TASK-ORDER-3.3 |
| STORY-ORDER-4.1.1 | 评价晒单 | P1 | 完成订单 / 评价晒单 | IMP-2, IMP-4 | TASK-ORDER-4.1 |
| STORY-ORDER-4.2.1 | 删除终态订单 | P1 | 完成订单 / 删除订单 | IMP-2 | TASK-ORDER-4.2 |
| STORY-ORDER-5.1.1 | 收货后自助售后 | P1 | 售后 / 申请售后 | IMP-5 | TASK-ORDER-5.1 |
| STORY-ORDER-5.1.2 | 售后进度可跟踪 | P1 | 售后 / 跟踪进度 | IMP-5 | TASK-ORDER-5.1 |
| STORY-ORDER-5.1.3 | 反悔取消售后 | P2 | 售后 / 取消售后 | IMP-5 | TASK-ORDER-5.1 |

**卡片背面详情（全量）**

> 按 `doc/sdie/spec/user-story-map.template.md` 卡片背面模板（who/what/why + 主任务/跨任务关联 + 验收标准）逐条记录；验收标准与 `AC-ORDER-001.md` 对应。

```
STORY-ORDER-1.1.1 勾选商品一键下单
角色（who）：买家
想要（what）：把勾选的商品一次性提交成订单
以便（why / 价值）：校验失败的损失不落到我头上（失败整体回滚）
主任务：TASK-ORDER-1.1｜跨任务关联：TASK-CART-3.1（结算试算即下单输入）
验收标准：
- 给定 勾选 2 个在售 SKU 库存充足、地址有效、券满足门槛，当 提交订单，则 生成订单（101）、扣库存、核销券、清空已购购物车项、注册 30 分钟超时任务
- 给定 某 SKU 库存不足，当 提交订单，则 整体回滚，库存/券/购物车无变化（AC-1）

STORY-ORDER-1.1.2 立即购买直达下单
角色（who）：目标明确的买家
想要（what）：立即购买的商品直接下单
以便（why / 价值）：跳过购物车批量整理，最快成交
主任务：TASK-ORDER-1.1｜跨任务关联：TASK-CART-1.2（cartId 来自立即购买）
验收标准：
- 给定 立即购买产生的 cartId，当 submit（cartId=该值），则 仅该商品成单（AC-1）

STORY-ORDER-1.2.1 团购价下单
角色（who）：团购买家
想要（what）：以团购价提交订单并自动开团/参团
以便（why / 价值）：人越多越便宜
主任务：TASK-ORDER-1.2｜跨任务关联：TASK-PROMO-3.2/4.1（团购记录联动）
验收标准：
- 给定 团购规则 R（单价 100 优惠 20），当 submit 指定 grouponRulesId=R，则 按 80 元/件计价、记录 grouponPrice=20、生成团购参与记录（AC-2）

STORY-ORDER-2.1.1 微信安全支付
角色（who）：买家
想要（what）：微信内安全完成付款
以便（why / 价值）：资金安全且有凭证
主任务：TASK-ORDER-2.1｜跨任务关联：TASK-ORDER-1.1（依赖订单 101）
验收标准：
- 给定 订单 101 且用户有 openid，当 prepay/h5pay，则 返回微信支付参数；重复支付（非 101）返回 725；回调验签+金额一致+幂等（AC-4/AC-5）

STORY-ORDER-2.2.1 0 元单直接成功
角色（who）：全额用券买家
想要（what）：应付 0 元时免调起支付直接成功
以便（why / 价值）：不为一分钱不付走支付流程
主任务：TASK-ORDER-2.2｜跨任务关联：—
验收标准：
- 给定 actualPrice=0.00，当 订单提交完成，则 直接置 201（AC-3）

STORY-ORDER-3.1.1 订单状态一目了然
角色（who）：买家
想要（what）：每张订单能干什么一眼看清
以便（why / 价值）：不猜、不错点
主任务：TASK-ORDER-3.1｜跨任务关联：TASK-USER-5.1（个人主页角标统计源）
验收标准：
- 给定 各状态订单，当 查询列表/详情，则 handleOption 按状态返回可执行操作集合（AC-10）

STORY-ORDER-3.2.1 想买不成随时取消
角色（who）：买家
想要（what）：未付款订单随时取消
以便（why / 价值）：改主意零成本，库存/券即时回收
主任务：TASK-ORDER-3.2｜跨任务关联：—
验收标准：
- 给定 订单 101，当 cancel，则 置 102、恢复库存、返还优惠券；201 取消被拦截（AC-6）

STORY-ORDER-3.2.2 未发货申请退款
角色（who）：已付款后悔的买家
想要（what）：未发货订单申请退款
以便（why / 价值）：资金可退回，无需收货再退
主任务：TASK-ORDER-3.2｜跨任务关联：—
验收标准：
- 给定 订单 201，当 refund，则 置 202 且运营邮箱收到通知（AC-12）

STORY-ORDER-3.3.1 一键确认收货
角色（who）：收货买家
想要（what）：到货后一键确认收货
以便（why / 价值）：开启评价与售后资格
主任务：TASK-ORDER-3.3｜跨任务关联：TASK-ORDER-4.1/5.1（评价/售后资格前置）
验收标准：
- 给定 订单 301，当 confirm，则 置 401 并记录 confirmTime（AC-7）

STORY-ORDER-4.1.1 评价晒单
角色（who）：收货买家
想要（what）：收货后 7 天内评价晒单
以便（why / 价值）：分享体验，帮助他人决策
主任务：TASK-ORDER-4.1｜跨任务关联：TASK-CATALOG-4.2（评价展示于商品评论区）
验收标准：
- 给定 订单 401/402 且窗口内，当 提交评价（star 0~5），则 入库并展示；已评 726、超期 727（AC-9）

STORY-ORDER-4.2.1 删除终态订单
角色（who）：买家
想要（what）：删掉已完结的订单
以便（why / 价值）：订单列表保持整洁
主任务：TASK-ORDER-4.2｜跨任务关联：—
验收标准：
- 给定 订单 102/103/203/401/402，当 delete，则 订单及关联售后逻辑删除；非终态被拦截（AC-8）

STORY-ORDER-5.1.1 收货后自助售后
角色（who）：收货后不满意的买家
想要（what）：已收货订单自助申请售后
以便（why / 价值）：退换货不求人
主任务：TASK-ORDER-5.1｜跨任务关联：TASK-ORDER-3.3（售后资格依赖收货）
验收标准：
- 给定 订单 401/402 且无进行中售后，当 提交售后（type/amount/reason），则 售后单置 1；重复申请 751；金额上限 actualPrice−freightPrice（AC-12）

STORY-ORDER-5.1.2 售后进度可跟踪
角色（who）：售后中的买家
想要（what）：售后单进度随时可查
以便（why / 价值）：处理状态透明，不用反复问客服
主任务：TASK-ORDER-5.1｜跨任务关联：—
验收标准：
- 给定 售后单存在，当 查询售后列表/详情，则 可见状态流转（1→2→3/4），类型 2 退款成功回补库存（AC-12）

STORY-ORDER-5.1.3 反悔取消售后
角色（who）：申请后又反悔的买家
想要（what）：撤回申请中的售后
以便（why / 价值）：误操作可挽回
主任务：TASK-ORDER-5.1｜跨任务关联：—
验收标准：
- 给定 售后单状态 1，当 取消，则 置 5；非状态 1 返回 752（AC-12）
```

## 5. 发布切片（Release slices）

### 5.1 Release 1 / MVP 切片（walking skeleton）

| 故事 ID | 故事标题 | 跨任务关联（其他任务） | 验收标准要点（卡片背面） |
|---|---|---|---|
| STORY-ORDER-1.1.1 | 勾选商品一键下单 | — | 原子校验+金额计算+清车+券核销+注册 30 分钟超时任务 |
| STORY-ORDER-2.1.1 | 微信安全支付 | — | prepay 返回支付参数；回调验签+金额一致+幂等 |
| STORY-ORDER-3.1.1 | 订单状态一目了然 | — | 列表/详情含各状态可执行操作集合 |
| STORY-ORDER-3.2.1 | 想买不成随时取消 | — | 101→102，恢复库存+返还优惠券 |
| STORY-ORDER-3.3.1 | 一键确认收货 | — | 301→401，记录 confirmTime |
| STORY-ORDER-4.1.1 | 评价晒单 | — | 401/402 后 7 天内可评，star 0~5 |

**切片说明**：覆盖"下单→支付→收货→评价"最短完整闭环（GOAL-1/GOAL-2 主路径）。

### 5.2 Release 2 切片（增强项）

| 故事 ID | 故事标题 | 跨任务关联（其他任务） | 验收标准要点（卡片背面） |
|---|---|---|---|
| STORY-ORDER-1.1.2 | 立即购买直达下单 | TASK-ORDER-1.1 | cartId 指定单条下单 |
| STORY-ORDER-1.2.1 | 团购价下单 | — | 指定 grouponRulesId，金额按团购价 |
| STORY-ORDER-2.2.1 | 0 元单直接成功 | — | actualPrice=0 直接置 201 |
| STORY-ORDER-4.2.1 | 删除终态订单 | — | 仅 102/103/203/401/402 可删，逻辑删含售后记录 |
| STORY-ORDER-5.1.1 | 收货后自助售后 | — | 401/402 订单申请，金额≤actualPrice−freight |
| STORY-ORDER-5.1.2 | 售后进度可跟踪 | — | 状态流转（1→2→3/4）可查 |
| STORY-ORDER-5.1.3 | 反悔取消售后 | — | 仅状态 1（申请中）可取消 |
| STORY-ORDER-3.2.2 | 未发货申请退款 | — | 201→202，邮件通知运营 |

**切片说明**：补全营销联动（团购）、终态治理与售后自助（GOAL-4）。

### 5.3 后续 / 待定切片

| 故事 ID | 故事标题 | 跨任务关联 | 备注 |
|---|---|---|---|
| — | 合并支付 | — | deferred（REQ-14，Won't） |

### 5.4 砍枝记录（跨切片日志）

- 暂无。

### 5.5 关联与依赖（ID 视图）

| 故事 ID | 主任务 | 跨任务关联（其他支持的任务） |
|---|---|---|
| STORY-ORDER-1.1.1 | TASK-ORDER-1.1 | TASK-CART-3.1（结算试算即下单输入） |
| STORY-ORDER-4.1.1 | TASK-ORDER-4.1 | TASK-ORDER-3.3（收货后才有评价资格） |
| STORY-ORDER-5.1.1 | TASK-ORDER-5.1 | TASK-ORDER-3.3 |

**依赖关系（跨项约束）**

| 依赖方（Depender） | 被依赖方（Dependee） | 依赖类型 | 说明 |
|---|---|---|---|
| STORY-ORDER-1.1.1 | CART 特性结算试算 | 顺序前置 | 下单金额口径与试算一致 |
| STORY-ORDER-1.2.1 | PROMO 特性团购规则 | 外部阻塞 | 团购价依赖规则校验 |
| STORY-ORDER-2.1.1 | STORY-ORDER-1.1.1 | 顺序前置 | 支付依赖订单 101 状态 |
| STORY-ORDER-4.1.1 | STORY-ORDER-3.3.1 | 顺序前置 | 评价资格依赖收货 |
| STORY-ORDER-5.1.1 | STORY-ORDER-3.3.1 | 顺序前置 | 售后资格依赖收货 |

## 6. 暂不做（Out-of-scope / deferred）

- `deferred`: [合并支付, 发票, 部分退款/多次售后, 订单备注]

## 7. 待澄清问题（Open Questions）

- 未付取消任务为单机内存队列，多实例部署方案？（Tech Lead，Design 前澄清）
- 售后无时间限制（收货后任意时刻可申请）是否合理？（PM + SME，Gate 1 前）

---

## 版本历史

| 版本 | 日期 | 变更摘要 | 关联 ADR |
|------|------|----------|----------|
| 0.1.0 | 2026-08-20 | 初始 draft：四层结构 + 状态机引用 + MVP/R2 切片 + 依赖声明 | — |
| 0.1.1 | 2026-08-20 | MINOR：§4 故事表补 story ID 列；卡片背面详情全量化（14 条）；售后故事 ID 重排（取消售后=5.1.3）并补进度跟踪入 R2 切片 | — |
