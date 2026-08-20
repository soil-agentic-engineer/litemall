## 元信息（meta）

```yaml
id: TEST-STRATEGY-CART
title: 购物车（CART）测试策略与门禁阈值草案
status: draft
phase: Design
owner: qa-cart
related_docs:
  - ai-coding/specs/task-specs/cart/README.md
  - ai-coding/specs/AC-CART-001.md
  - ai-coding/tests/cart/README.md
  - ai-coding/tests/cart/test-data-cart.sql
  - ai-coding/design/test-strategy/TEST-STRATEGY-ALL.md
last_updated: 2026-08-20
```

# 购物车（CART）测试策略与门禁阈值草案

> **作者**：QA（C，草案）；**阈值最终设定**：Tech Lead + QA 共定（不可委托 ③）。
> 本分册以已落地的实测工程（`ai-coding/tests/cart/README.md`）作为范例证据。

## 测试分级占比（草案）

- 单元测试(unit): 70% | 集成(integration): 20% | 端到端(e2e): 10%
- 现状：已落地 60 个单元测试（42 + 18），集成/e2e 为后续补齐项。

## 门禁阈值草案（待共定后写入 Harness）

- 覆盖率(coverage): ≥ 80%
- 变异分(mutation / PITest): ≥ 60%
- 安全: 0 高危 (0 high)，未登录访问写接口须返回 501

## 测试数据方案（实测）

参照 `ai-coding/tests/cart/README.md` §3，ID 段约定：

| 实体 | ID 段 | 用途 |
|---|---|---|
| 用户 | 900001 | 测试用户（避开生产 user 1~2） |
| 商品 | 910001~910003 | 在售/下架/低价 |
| SKU | 920001~920004 | 100元×5 / 50元×5带图 / 下架商品 / 5元×10 |
| 购物车 | 930001~930002 | 在售项×3勾选 / 下架项×1 |
| 优惠券 | 940001~940002 | 满100减10 / 满100减30 |
| 券用户 | 941001~941002 | 持券记录 |
| 团购规则 | 950001 | 商品910001每件减20 |
| 地址 | 960001~960002 | 默认/非默认 |

夹具（`CartFixture.java`）与 `test-data-cart.sql` 的 INSERT ID 完全一致，单元/集成测试共用同一业务语义。

## 实测结果（2026-08-20）

- 60/60 通过（JDK 21 + Mockito 2.23.4，移除 PowerMock）。
- AC 覆盖：AC-1~AC-8 全覆盖（见 `ai-coding/tests/cart/README.md` §2 矩阵）。

## 已固化缺陷（回归锁定）

| 缺陷 | 现状行为 | 期望行为 | 用例 |
|---|---|---|---|
| D-01 | 加购已有项但 SKU 已删除 → NPE(500) | 返回 711 | `add_existSku_skuDeleted_npe_defectD01` |
| D-02 | 团购规则不匹配仍透出 grouponPrice=20 | grouponPrice=0 | `checkout_grouponGoodsMismatch_...` |
| D-03 | 修改数量超库存复用 710（与加购 711 不一致） | 统一 711 | `update_exceedStock_returns710_...` |
| D-04 | 请求体 number 缺失先 NPE 再达参数校验 | 返回 401 | `add_numberMissing_npe_defectD04` |

## 关键测试关注点（按 TASK）

- **TASK-CART-001 核心操作**：加购/立即购买/改数量/勾选删除/失效清理/角标件数；未登录 501、下架 710、库存不足 711/710、快照写入、SKU 图优先、累加/覆盖语义。
- **TASK-CART-002 试算与最优券**：满 88 免运费边界、团购价计价、cartId/地址指定、优惠券自动最优与回退。

## 共定记录

- [ ] Tech Lead 已确认阈值
- [ ] QA 已确认阈值
- 最终阈值见 Harness 配置（落位 `scripts/` 与 `Jenkinsfile`，由 Dev+TL 维护 ⑩）
