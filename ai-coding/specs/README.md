# Spec 阶段产出物索引（litemall 小商城用户端）

> 依据：`doc/sdie/spec/` 四类模板（PRD / User Story Map / acceptance_criteria / task-spec）。
> RACI：PM/PO = A/R（业务需求与验收语义拍板，不可委托①）；SME/Tech Lead/QA = C。
> 状态机：`draft → review → baseline → change → superseded`；`baseline` + approval 非空 = 过 Gate 1，方可进入 Design。
> 本文档集基于 litemall-wx-api 现有代码反向梳理业务行为，作为 SDIE 方法论实践基线。

## 特性划分（Feature 列表）

| FEATURE | 特性 | PRD | 故事地图 | 验收标准 | Task Specs | 核心内容 |
|---|---|---|---|---|---|---|
| AUTH | 用户认证与账户 | PRD-AUTH-001 | USM-AUTH-001 | AC-AUTH-001 | task-specs/auth/（3 个 TASK） | 微信登录静默注册、注册/匿名升级、验证码、密码重置、登录态 JWT |
| CATALOG | 商品目录与搜索 | PRD-CATALOG-001 | USM-CATALOG-001 | AC-CATALOG-001 | task-specs/catalog/（4 个 TASK） | 首页聚合缓存、分类/搜索/联想、商品详情 SKU 规格聚合、评论 |
| CART | 购物车 | PRD-CART-001 | USM-CART-001 | AC-CART-001 | task-specs/cart/（2 个 TASK） | 加购/立即购买、库存校验、失效清理、结算试算+最优券 |
| ORDER | 订单与售后 | PRD-ORDER-001 | USM-ORDER-001 | AC-ORDER-001 | task-specs/order/（4 个 TASK） | 下单支付、11 态状态机、30min/7d/7d 超时自动化、评价、退款售后 |
| PROMO | 营销推广 | PRD-PROMO-001 | USM-PROMO-001 | AC-PROMO-001 | task-specs/promo/（3 个 TASK） | 优惠券领取/校验/过期治理、团购开参团/成团/过期退款/分享 |
| USER | 用户中心 | PRD-USER-001 | USM-USER-001 | AC-USER-001 | task-specs/user/（2 个 TASK） | 地址（默认唯一/越权防护）、收藏、足迹、反馈、个人主页 |

## 目录结构

```
ai-coding/specs/
├── README.md                       ← 本索引
├── PRD-<FEATURE>-001.md            ← 6 份产品需求文档
├── AC-<FEATURE>-001.md             ← 6 份验收标准集（BDD/Gherkin）
├── story-map/
│   └── USM-<FEATURE>-001.md        ← 6 份用户故事地图
└── task-specs/
    ├── auth/    TASK-AUTH-001..003.yaml + README.md
    ├── catalog/ TASK-CATALOG-001..004.yaml + README.md
    ├── cart/    TASK-CART-001..002.yaml + README.md
    ├── order/   TASK-ORDER-001..004.yaml + README.md
    ├── promo/   TASK-PROMO-001..003.yaml + README.md
    └── user/    TASK-USER-001..002.yaml + README.md
```

## 汇总统计

- 特性 6 个；TASK 规格 18 个（MVP 15 个、v1.1.0 3 个）；AC 合计 56 条。
- 全部文档 status=draft（0.1.0），待 PM/SME/QA 评审后走 `review → baseline` 并补 Gate 1 签批（approval 占位待填）。

## 跨特性依赖（关键链路）

```
AUTH（登录态）→ CATALOG（浏览/足迹）→ CART（加购/试算）→ ORDER（下单/支付）
                                                    ↘ PROMO（券/团购，试算与下单消费）
USER（地址：下单依赖；收藏/足迹：浏览回访）
```

## Gate 1 前待澄清事项汇总

见各 task-specs/<feature>/README.md「待澄清」小节，共 11 项（换绑手机号单人占用缺陷、订单内存队列多实例、首页缓存手动失效、评论发布无购买校验、反馈无频控等）。
