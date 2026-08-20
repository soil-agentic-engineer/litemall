## 元信息（meta）

```yaml
id: TEST-STRATEGY-ALL
title: litemall 小商城用户端 总测试策略与门禁阈值草案
status: draft
phase: Design
owner: qa-lead              # 测试架构师 / QA（C，草案）
related_docs:
  - ai-coding/design/README.md
  - ai-coding/design/test-strategy.template.md
  - ai-coding/specs/README.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-AUTH.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-CATALOG.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-CART.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-ORDER.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-PROMO.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-USER.md
last_updated: 2026-08-20
```

# litemall 小商城用户端 总测试策略与门禁阈值草案

> **作者**：QA（C，草案）；**阈值最终设定**：Tech Lead + QA 共定（不可委托 ③）。
> 本草案是 Gate 2 的咨询输入，最终值写入 Harness（`scripts/validate-*.sh`）与 `Jenkinsfile`。

## 1. 适用范围

覆盖 6 个特性的完整测试策略，作为各特性分册的总纲与统一约束：

| FEATURE | 特性 | TASK 数 | AC 数 | 分册 |
|---|---|---|---|---|
| AUTH | 用户认证与账户 | 3（TASK-AUTH-001~003） | AC-1~10 | TEST-STRATEGY-AUTH |
| CATALOG | 商品目录与搜索 | 4（TASK-CATALOG-001~004） | AC-1~12 | TEST-STRATEGY-CATALOG |
| CART | 购物车 | 2（TASK-CART-001~002） | AC-1~8 | TEST-STRATEGY-CART |
| ORDER | 订单与售后 | 4（TASK-ORDER-001~004） | AC-1~12 | TEST-STRATEGY-ORDER |
| PROMO | 营销推广 | 3（TASK-PROMO-001~003） | AC-1~10 | TEST-STRATEGY-PROMO |
| USER | 用户中心 | 2（TASK-USER-001~002） | AC-1~8 | TEST-STRATEGY-USER |

合计：18 个 TASK、56 条 AC。

## 2. 测试分级占比（草案，统一）

全特性统一采用以下分级占比，各分册按自身风险在 ±10% 内微调并在分册内说明：

- 单元测试(unit): 70% | 集成(integration): 20% | 端到端(e2e): 10%

说明：
- CART 已实测工程以单元测试为主（60 例），集成/端到端为后续补齐项，符合过渡现状。
- ORDER / PROMO 含状态机、超时队列、团购成团等跨服务协作，集成占比可上浮至 30%，相应压缩单元占比。

## 3. 门禁阈值草案（待共定后写入 Harness）

统一门禁阈值（草案值，标注"待 Tech Lead+QA 共定"）：

- 覆盖率(coverage): ≥ 80%
- 变异分(mutation / PITest): ≥ 60%   ← ④·验证 核心证据，非仅覆盖率
- 安全: 0 高危 (0 high)

补充约束：
- 跨特性链路（AUTH→CATALOG→CART→ORDER↘PROMO，USER 地址被下单依赖）涉及的接口，e2e 至少各覆盖 1 条正向 + 1 条越权/异常路径。
- 已固化缺陷（如 CART 的 D-01~D-04）在未修复前允许现状行为存在，但必须有回归用例锁定，且缺陷单状态须在 Harness 中可见。

## 4. 测试数据方案（统一）

- 用影子库 + 工厂方法，禁止生产数据入测试。
- 并发/边界用例（如超卖、30min 未支付自动取消、多实例内存队列）需在 Implement 前预埋。
- ID 段约定参照 CART 实测工程（`ai-coding/tests/cart/README.md` §3）：各特性沿用 `9xxxxx` 高位段，互不重叠，夹具常量与 SQL INSERT 双向追溯。
- 各分册在"测试数据方案"小节给出本特性的实体 ID 段分配。

## 5. 跨特性测试依赖

```
AUTH（登录态/JWT）→ CATALOG（浏览/足迹）→ CART（加购/试算）→ ORDER（下单/支付）
                                                  ↘ PROMO（券/团购，试算与下单消费）
USER（地址：下单依赖；收藏/足迹：浏览回访）
```

- 越权防护（⑤）为跨特性红线：AUTH 负责登录态与 JWT 校验，CART/ORDER/USER 所有写接口必须复用同一鉴权切面，分册各自列出越权用例。
- ORDER 与 PROMO 在"券核销""团购成团减库存"处存在一致性边界，需联合集成测试。

## 6. 共定记录

- [ ] Tech Lead 已确认阈值
- [ ] QA 已确认阈值
- 最终阈值见 Harness 配置（落位 `scripts/` 与 `Jenkinsfile`，由 Dev+TL 维护 ⑩）
