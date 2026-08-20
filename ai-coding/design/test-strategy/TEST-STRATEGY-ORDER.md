## 元信息（meta）

```yaml
id: TEST-STRATEGY-ORDER
title: 订单与售后（ORDER）测试策略与门禁阈值草案
status: draft
phase: Design
owner: qa-order
related_docs:
  - ai-coding/specs/task-specs/order/README.md
  - ai-coding/specs/AC-ORDER-001.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-ALL.md
last_updated: 2026-08-20
```

# 订单与售后（ORDER）测试策略与门禁阈值草案

> **作者**：QA（C，草案）；**阈值最终设定**：Tech Lead + QA 共定（不可委托 ③）。

## 测试分级占比（草案）

- 单元测试(unit): 60% | 集成(integration): 30% | 端到端(e2e): 10%
- ORDER 含 11 态状态机、30min/7d/7d 超时、退款等跨服务协作，集成占比上浮。

## 门禁阈值草案（待共定后写入 Harness）

- 覆盖率(coverage): ≥ 80%
- 变异分(mutation / PITest): ≥ 60%
- 安全: 0 高危 (0 high)

## 测试数据方案

| 实体 | ID 段 | 用途 |
|---|---|---|
| 订单 | 990001~990050 | 各状态机节点 |
| 支付回调 | 991001~991010 | 成功/失败/重复回调 |
| 售后单 | 992001~992010 | 退款申请 |

- 与 CART（930xxx）、USER 地址（960xxx）、PROMO 券（940xxx）共用 ID 段，联合集成。
- 超卖、并发下单需在 Implement 前预埋并发用例。

## 关键测试关注点（按 TASK）

- **TASK-ORDER-001 提交与支付**：下单库存扣减、支付回调幂等、与 CART 结算金额一致、未登录 501。
- **TASK-ORDER-002 生命周期**：11 态状态机合法跃迁 + 非法跃迁拒绝、越权查看他人订单。
- **TASK-ORDER-003 超时自动化**：30min 未支付自动取消（待澄清项：内存延迟队列多实例部署，需预埋多实例场景）、7d 自动收货、7d 自动确认。
- **TASK-ORDER-004 退款售后**：退款申请与库存/券回滚、售后无时间限制（待澄清项，预埋锁定现状）。

## 共定记录

- [ ] Tech Lead 已确认阈值
- [ ] QA 已确认阈值
- 最终阈值见 Harness 配置（落位 `scripts/` 与 `Jenkinsfile`，由 Dev+TL 维护 ⑩）
