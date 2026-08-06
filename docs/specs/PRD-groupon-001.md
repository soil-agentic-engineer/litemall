---
id: PRD-groupon-001
title: PRD：团购（Groupon）
status: baseline
phase: Spec
owner: PM/PO
related_docs:
  - story-map/groupon-story-map.md
  - acceptance-criteria/groupon-001-AC.md
  - task-specs/groupon-001-task.yaml
last_updated: 2026-08-06
---

# PRD：团购（Groupon）

> **RACI**：PM/PO = A/R（① 业务需求与验收语义拍板，不可委托）；SME / Tech Lead / QA = C；安全/红队、Reviewer = I。
> **Gate 1**：本 PRD 已 `status=baseline`，经 PM 签 Gate 1、QA 复核验收可测，方可进入 Design（§6）。
> 正文结构依据 `SDIE-Spec-Guide.md` §6.1；方法论标注见 §8.2。

## 1. 背景与目标（Business Goal）
   - 目标：在商城中引入"拼团"营销玩法，提升商品转化率与客单传播。具体可量化目标：
     - 团购商品下单转化较普通商品提升 ≥ 15%（上线后 30 日内观测）；
     - 单团成团率 ≥ 60%（团购人数达标 / 开团总数）。
   - 业务价值：通过"开团—分享—参团—成团"的社交裂变链路，降低获客成本，复用现有订单/支付/库存体系。

## 2. 范围（Scope）
   - in_scope:
     - 后台：团购规则（GrouponRules）的增、删、改、查与过期/下线管理；
     - 后台：团购活动记录（开团/参团）的查询；
     - 前台（小程序）：团购规则浏览、团购商品详情、开团、参团、我的团购、团购详情与参团列表；
     - 下单流程：团购优惠价计算、团购活动表项创建、成团状态流转。
   - out_of_scope（PM 在 Gate 1 标注，防范围蔓延）：
     - 拼团失败自动退款（依赖订单退款体系，本期不实现，成团失败仅保留订单待 payment 状态）；
     - 团购优惠券叠加的精细风控；
     - 团长佣金/分销体系；
     - 多商品组合团。

## 3. 用户与角色（Actors）
   - 主要角色：商城买家（小程序用户，可开团/参团）；
   - 次要角色：运营/管理员（后台维护团购规则与查看记录）；
   - off-stage：支付网关、库存服务、定时任务调度（GrouponRuleExpiredTask）。

## 4. 用户故事地图摘要（链接 story-map 文档）
   - 见 `story-map/groupon-story-map.md`

## 5. 验收标准集（嵌入 acceptance_criteria）
   - 见 `acceptance-criteria/groupon-001-AC.md`
   - 关键规则摘要：
     - 团购规则状态：`RULE_STATUS_ON`(上线) / `RULE_STATUS_DOWN_ADMIN`(管理员下线) / `RULE_STATUS_DOWN_EXPIRE`(过期)；
     - 团购活动状态：`STATUS_NONE`(初始) / `STATUS_ON`(开团未支付) / `STATUS_SUCCEED`(成团) / `STATUS_FAIL`(失败)；
     - 成团判定：参团人数达到 `discountMember`（含团长）即标记 `STATUS_SUCCEED`；
     - 下单约束：团购已过期/已下线 → 拒绝；人数已满 → 拒绝；已参加同一团 → 拒绝；参加自己开的团 → 拒绝；
     - 价格：团购价 = `货品价 - 团购折扣(discount)`，仅对 `goodsId` 命中的团购规格生效。

## 6. 非目标与假设（Non-goals / Assumptions）
   - 非目标：拼团失败自动退款、团长佣金、组合团（见 §2 out_of_scope）。
   - 假设：
     - 团购折扣 `discount` 为单件立减金额（BigDecimal），由运营在后台设定；
     - `discountMember` 表示成团所需总人数（含团长）；
     - 团购规则与商品一一对应（同一商品仅允许一条生效规则，后台 `countByGoodsId > 0` 即拒绝重复创建）；
     - 规则过期由定时任务 `GrouponRuleExpiredTask` 在 `expireTime` 到点后置为 `RULE_STATUS_DOWN_EXPIRE`。

## 7. 优先级（MoSCoW + KANO 双维标注）

> 方法论文献：MoSCoW — Dai Clegg (1994) / DSDM；KANO — Noriaki Kano (1984)。操作细节见 `SDIE-Spec-Guide.md` §5.x 与 §8。

**① MoSCoW（交付承诺分级）**：`Must` 必做 / `Should` 尽力 / `Could` 有容量再做 / `Won't` 本期不做。
**② KANO（用户满意度分级）**：`Basic` / `Performance` / `Excitement` / `Indifferent` / `Reverse`。

**③ 双维标注（功能需求清单）**

| 功能条目 (ID) | KANO 类型 | MoSCoW 等级 | 判断理由 | 所属版本 |
|---|---|---|---|---|
| REQ-1 后台创建团购规则（商品/折扣/人数/过期） | Basic | Must | 无规则则团购功能不存在 | MVP (v1.0.0) |
| REQ-2 后台查询/编辑/删除/下线团购规则 | Basic | Must | 运营基础管理能力 | MVP (v1.0.0) |
| REQ-3 后台查看团购活动记录与参团列表 | Performance | Should | 运营复盘需要 | MVP (v1.0.0) |
| REQ-4 前台浏览团购规则与团购商品详情 | Basic | Must | 用户触达团购的入口 | MVP (v1.0.0) |
| REQ-5 前台开团（创建团购活动） | Basic | Must | 拼团起点 | MVP (v1.0.0) |
| REQ-6 前台参团（加入他人团） | Basic | Must | 拼团核心闭环 | MVP (v1.0.0) |
| REQ-7 下单时团购优惠价计算 | Basic | Must | 团购价值体现 | MVP (v1.0.0) |
| REQ-8 成团状态流转（SUCCEED/FAIL） | Basic | Must | 团购成败判定 | MVP (v1.0.0) |
| REQ-9 "我的团购"与团购详情页 | Performance | Must | 用户感知拼团进度 | MVP (v1.0.0) |
| REQ-10 团购规则过期定时任务 | Basic | Must | 过期规则需自动下线，否则可继续下单 | MVP (v1.0.0) |
| REQ-11 参团人数已满/已参团/参自己团的拦截 | Basic | Must | 业务防重与防刷底线 | MVP (v1.0.0) |
| REQ-12 团购分享海报/小程序码（QCode） | Excitement | Could | 提升传播，但缺失不影响成团 | v1.1.0 |

> `所属版本` 与 User Story Map 的 `release` 横线对齐：`MVP=v1.0.0`、后续迭代=`v1.1.0`。

**④ 红线（不可委托 ①）**：优先级定级属业务语义拍板，归 PM/SME；Agent 仅可"建议"标签，不能"定级签字"。Gate 1 前冻结。

## 8. 附：关键业务规则（源自现有实现，供 Design 参考）
   - 下单提交（`WxOrderService.submit`）：传入 `grouponRulesId`/`grouponLinkId`；校验规则存在/未过期/未下线；参团时校验人数未满、未重复参加、非自己开的团。
   - 团购价计算：仅当 `grouponRules.goodsId == cart.goodsId` 时，单件按 `price - discount` 计。
   - 成团：`grouponService.countGroupon(grouponLinkId) >= discountMember - 1`（除团长外参团人数）触发成团标记。
   - 后台创建：同一商品重复创建被拒（`GROUPON_GOODS_EXISTED`）；创建成功后注册过期定时任务。
