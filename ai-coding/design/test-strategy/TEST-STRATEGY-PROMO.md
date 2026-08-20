## 元信息（meta）

```yaml
id: TEST-STRATEGY-PROMO
title: 营销推广（PROMO）测试策略与门禁阈值草案
status: draft
phase: Design
owner: qa-promo
related_docs:
  - ai-coding/specs/task-specs/promo/README.md
  - ai-coding/specs/AC-PROMO-001.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-ALL.md
last_updated: 2026-08-20
```

# 营销推广（PROMO）测试策略与门禁阈值草案

> **作者**：QA（C，草案）；**阈值最终设定**：Tech Lead + QA 共定（不可委托 ③）。

## 测试分级占比（草案）

- 单元测试(unit): 65% | 集成(integration): 25% | 端到端(e2e): 10%
- 团购成团/过期退款、券核销与 ORDER 联动，集成占比上浮。

## 门禁阈值草案（待共定后写入 Harness）

- 覆盖率(coverage): ≥ 80%
- 变异分(mutation / PITest): ≥ 60%
- 安全: 0 高危 (0 high)

## 测试数据方案

| 实体 | ID 段 | 用途 |
|---|---|---|
| 优惠券 | 940001~940020 | 满减/折扣/各类门槛（与 CART 940xxx 共用） |
| 兑换码 | 943001~943010 | 兑换码核销 |
| 团购规则 | 950001~950010 | 开团/成团规则（与 CART 950001 共用） |
| 团购记录 | 951001~951020 | 参团/成团/过期 |

- 与 CART 结算试算、ORDER 下单核销共用 940xxx/950xxx 段，确保券与团购价在试算与下单两端一致。

## 关键测试关注点（按 TASK）

- **TASK-PROMO-001 券领取/校验/过期治理**：领取限频、可用性校验（与 CART AC-6 对齐）、过期标记 1 小时延迟对账（待澄清项，预埋锁定）。
- **TASK-PROMO-002 兑换码兑换**：兑换码单次性、无效码拒绝（v1.1.0）。
- **TASK-PROMO-003 团购**：开团/参团/成团减库存、过期自动退款、多团参与策略（待澄清项，预埋锁定现状）、分享链路。

## 共定记录

- [ ] Tech Lead 已确认阈值
- [ ] QA 已确认阈值
- 最终阈值见 Harness 配置（落位 `scripts/` 与 `Jenkinsfile`，由 Dev+TL 维护 ⑩）
