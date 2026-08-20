## 元信息（meta）

```yaml
id: USM-CART-001
title: 用户故事地图：购物车
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - ../PRD-CART-001.md
last_updated: 2026-08-20
```

# 用户故事地图：购物车

> 方法论：User Story Mapping（Jeff Patton）。RACI：PM/PO = A；Dev = R；SME / Tech Lead = C。
> 每条 story 须 trace 至 PRD-CART-001 §4 的 Impact（IMP-x）。

## 1. 用户画像（Personas / 角色）

| 角色 | 一句话描述 | 核心诉求 |
|---|---|---|
| 买家 | 已登录的购物用户 | 放心囤货、批量结算、金额透明 |
| 未登录浏览者 | 尚未登录的用户 | 看到购物车入口且不报错（角标为 0） |
| 运营人员 | 管理商品在售状态与库存 | 下架/删品的动作不影响用户正常结算 |

## 2. 主干（Backbone，左→右时序）

| 活动 ID | activity（主干活动） | step（用户任务，关键步骤） |
|---|---|---|
| ACT-CART-1 | 把商品放入购物车 | 加购 / 立即购买 |
| ACT-CART-2 | 整理购物车 | 修改数量 / 勾选 / 删除 / 自动清理失效项 |
| ACT-CART-3 | 去结算 | 费用试算 / 选券（自动最优） |

## 3. 任务（Tasks）：每个活动下的关键步骤

- **ACT-CART-1 · 把商品放入购物车**
  - `TASK-CART-1.1` 加入购物车（累加）
  - `TASK-CART-1.2` 立即购买（覆盖）
- **ACT-CART-2 · 整理购物车**
  - `TASK-CART-2.1` 修改数量
  - `TASK-CART-2.2` 勾选与删除（批量）
  - `TASK-CART-2.3` 失效商品自动清理
- **ACT-CART-3 · 去结算**
  - `TASK-CART-3.1` 结算费用试算（含团购价）
  - `TASK-CART-3.2` 优惠券自动最优

## 4. 细节（Details）：用户故事（Stories）与纵向优先级

| story ID | story（卡片正面短语） | priority | backbone 挂接 | impact（PRD §4） | 主任务 |
|---|---|---|---|---|---|
| STORY-CART-1.1.1 | 加购即校验库存 | P0 | 放入购物车 / 加购 | IMP-1 | TASK-CART-1.1 |
| STORY-CART-1.1.2 | 角标实时件数 | P1 | 放入购物车 / 加购 | IMP-1 | TASK-CART-1.1 |
| STORY-CART-1.2.1 | 立即购买直达结算 | P0 | 放入购物车 / 立即购买 | IMP-1 | TASK-CART-1.2 |
| STORY-CART-2.1.1 | 改量即时校验 | P0 | 整理购物车 / 修改数量 | IMP-1 | TASK-CART-2.1 |
| STORY-CART-2.2.1 | 批量勾选结算 | P1 | 整理购物车 / 勾选 | IMP-2 | TASK-CART-2.2 |
| STORY-CART-2.2.2 | 批量删除 | P1 | 整理购物车 / 删除 | IMP-3 | TASK-CART-2.2 |
| STORY-CART-2.3.1 | 失效商品自动清理 | P1 | 整理购物车 / 自动清理 | IMP-3 | TASK-CART-2.3 |
| STORY-CART-3.1.1 | 费用逐项透明 | P0 | 去结算 / 费用试算 | IMP-2 | TASK-CART-3.1 |
| STORY-CART-3.1.2 | 团购价自动试算 | P1 | 去结算 / 费用试算 | IMP-2 | TASK-CART-3.1 |
| STORY-CART-3.2.1 | 最优券自动推荐 | P2 | 去结算 / 选券 | IMP-2 | TASK-CART-3.2 |

**卡片背面详情（全量）**

> 按 `doc/sdie/spec/user-story-map.template.md` 卡片背面模板（who/what/why + 主任务/跨任务关联 + 验收标准）逐条记录；验收标准与 `AC-CART-001.md` 对应。

```
STORY-CART-1.1.1 加购即校验库存
角色（who）：买家
想要（what）：加入购物车时知道库存够不够
以便（why / 价值）：避免下单时才发现失败，浪费决策成本
主任务：TASK-CART-1.1｜跨任务关联：—
验收标准：
- 给定 SKU 库存 5、购物车已有 3 件，当 加购 3 件，则 返回 711"库存不足"
- 给定 SKU 库存 5、购物车已有 3 件，当 加购 2 件，则 成功且购物车该 SKU 为 5 件（快照：名称/图片/价格/规格写入）（AC-1）

STORY-CART-1.1.2 角标实时件数
角色（who）：买家
想要（what）：任意页面看到购物车实时总件数
以便（why / 价值）：随时知道车里囤了多少
主任务：TASK-CART-1.1｜跨任务关联：—
验收标准：
- 给定 未登录，当 调用 goodscount，则 返回 0（不报 501）；已登录返回各 SKU 数量之和（AC-8）

STORY-CART-1.2.1 立即购买直达结算
角色（who）：目标明确的买家
想要（what）：看中就买，跳过购物车整理
以便（why / 价值）：缩短决策到下单路径
主任务：TASK-CART-1.2｜跨任务关联：TASK-CART-3.1（返回的 cartId 供 checkout）
验收标准：
- 给定 购物车已有该 SKU 1 件，当 fastadd（number=1），则 数量覆盖为 1（不累加）并返回该购物车项 id（AC-2）

STORY-CART-2.1.1 改量即时校验
角色（who）：买家
想要（what）：修改购买数量时即时校验库存
以便（why / 价值）：数量始终真实可买
主任务：TASK-CART-2.1｜跨任务关联：—
验收标准：
- 给定 购物车项归属当前用户且 SKU 信息一致，当 改量为 3，则 更新成功；归属/SKU 不一致返回 402，超库存拒绝（AC-3）

STORY-CART-2.2.1 批量勾选结算
角色（who）：多商品买家
想要（what）：一次勾选/取消多个 SKU 参与结算
以便（why / 价值）：多商品结算高效
主任务：TASK-CART-2.2｜跨任务关联：TASK-CART-3.1（勾选集决定试算范围）
验收标准：
- 给定 购物车含 S1/S2，当 checked（productIds=[S1,S2], isChecked=0），则 两项取消勾选并返回最新购物车数据（AC-4）

STORY-CART-2.2.2 批量删除
角色（who）：买家
想要（what）：批量移除不要的商品
以便（why / 价值）：购物车保持清爽
主任务：TASK-CART-2.2｜跨任务关联：—
验收标准：
- 给定 购物车含 S1，当 delete（productIds=[S1]），则 S1 移除并返回最新购物车数据（AC-4）

STORY-CART-2.3.1 失效商品自动清理
角色（who）：买家
想要（what）：下架/删除的商品自动移出购物车
以便（why / 价值）：正常商品结算不被阻塞
主任务：TASK-CART-2.3｜跨任务关联：—
验收标准：
- 给定 购物车中商品 G 已下架/删除，当 调用 index，则 G 对应项被移除（AC-7）

STORY-CART-3.1.1 费用逐项透明
角色（who）：买家
想要（what）：结算前看到逐项费用明细
以便（why / 价值）：应付金额=所见金额，付款不踩坑
主任务：TASK-CART-3.1｜跨任务关联：TASK-ORDER-1.1（金额口径与下单一致）
验收标准：
- 给定 勾选商品 100 元，当 checkout，则 freightPrice=0、total=100；50 元时 freightPrice=8、total=58；优惠后下限 0（AC-5）

STORY-CART-3.1.2 团购价自动试算
角色（who）：团购买家
想要（what）：结算页按团购价试算
以便（why / 价值）：优惠先看见再下单
主任务：TASK-CART-3.1｜跨任务关联：TASK-PROMO-3.1（团购规则来源）
验收标准：
- 给定 SKU 单价 100、团购优惠 20，当 checkout 指定 grouponRulesId，则 按 80 元/件计价并返回 grouponPrice（AC-5）

STORY-CART-3.2.1 最优券自动推荐
角色（who）：持券买家
想要（what）：系统自动帮我选最划算的券
以便（why / 价值）：不用逐张比对规则
主任务：TASK-CART-3.2｜跨任务关联：TASK-PROMO-2.2（可用性校验依赖）
验收标准：
- 给定 持有减 10 与减 30 两张可用券、商品 120 元，当 checkout（couponId=0），则 默认选中减 30 券；指定券不可用时自动回退（AC-6）
```

## 5. 发布切片（Release slices）

### 5.1 Release 1 / MVP 切片（walking skeleton）

| 故事 ID | 故事标题 | 跨任务关联（其他任务） | 验收标准要点（卡片背面） |
|---|---|---|---|
| STORY-CART-1.1.1 | 加购即校验库存 | — | 校验链 401/710/711，累加语义 |
| STORY-CART-1.1.2 | 角标实时件数 | — | 未登录返回 0，已登录返回总件数 |
| STORY-CART-1.2.1 | 立即购买直达结算 | — | 覆盖语义，返回 cartId |
| STORY-CART-2.1.1 | 改量即时校验 | — | 归属+一致性+库存校验 |
| STORY-CART-2.2.1 | 批量勾选结算 | — | productIds 数组，返回最新购物车 |
| STORY-CART-2.3.1 | 失效商品自动清理 | — | index 时下架/删除项直接移除 |
| STORY-CART-3.1.1 | 费用逐项透明 | — | 运费满 88 免 8，金额下限 0 |

**切片说明**：覆盖"加购→整理→结算"最小闭环（GOAL-1/GOAL-2/GOAL-3 主路径）。

### 5.2 Release 2 切片（增强项）

| 故事 ID | 故事标题 | 跨任务关联（其他任务） | 验收标准要点（卡片背面） |
|---|---|---|---|
| STORY-CART-2.2.2 | 批量删除 | — | productIds 批量，返回最新购物车 |
| STORY-CART-3.1.2 | 团购价自动试算 | — | 指定 grouponRulesId 时按 (单价-团购优惠)×数量 |
| STORY-CART-3.2.1 | 最优券自动推荐 | — | 可用券中 discount 最大者为默认，指定券不可用自动回退 |

**切片说明**：补全营销联动（团购/优惠券）与批量操作体验。

### 5.3 后续 / 待定切片

| 故事 ID | 故事标题 | 跨任务关联 | 备注 |
|---|---|---|---|
| — | 购物车种类/件数上限 | — | 待运营策略明确后立项 |

### 5.4 砍枝记录（跨切片日志）

- 暂无。

### 5.5 关联与依赖（ID 视图）

| 故事 ID | 主任务 | 跨任务关联（其他支持的任务） |
|---|---|---|
| STORY-CART-3.1.1 | TASK-CART-3.1 | TASK-CART-2.2（勾选集决定试算范围） |
| STORY-CART-3.2.1 | TASK-CART-3.2 | TASK-CART-3.1 |

**依赖关系（跨项约束）**

| 依赖方（Depender） | 被依赖方（Dependee） | 依赖类型 | 说明 |
|---|---|---|---|
| STORY-CART-3.1.1 | STORY-CART-2.2.1 | 顺序前置 | 试算基于勾选状态 |
| STORY-CART-3.1.2 | STORY-CART-1.2.1 | 顺序前置 | 团购试算依赖立即购买入口传参 |
| STORY-CART-3.2.1 | PROMO 特性优惠券域 | 外部阻塞 | 最优券依赖优惠券校验服务 |

## 6. 暂不做（Out-of-scope / deferred）

- `deferred`: [购物车分享, 凑单提示, 限购]

## 7. 待澄清问题（Open Questions）

- 修改数量库存不足复用 710 错误码（与加购 711 不一致）是否本期统一？（Dev + QA，Gate 1 前）

---

## 版本历史

| 版本 | 日期 | 变更摘要 | 关联 ADR |
|------|------|----------|----------|
| 0.1.0 | 2026-08-20 | 初始 draft：四层结构 + MVP/R2 切片 + 依赖声明 | — |
| 0.1.1 | 2026-08-20 | MINOR：§4 故事表补 story ID 列；卡片背面详情全量化（10 条）；角标故事补入 R1 切片 | — |
