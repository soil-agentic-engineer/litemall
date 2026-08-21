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
  - ai-coding/design/acceptance-criteria.template.md   # 验收层级来源（Spec）
  - ai-coding/design/acceptance-result.template.md     # 验收结果判定（Evaluation，Gate 4）
  - ai-coding/design/test-strategy/TEST-STRATEGY-AUTH.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-CATALOG.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-CART.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-ORDER.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-PROMO.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-USER.md
last_updated: 2026-08-21
```

# litemall 小商城用户端 总测试策略与门禁阈值草案

> **作者**：QA（C，草案）；**阈值最终设定**：Tech Lead + QA 共定（不可委托 ③）。
> 本草案是 Gate 2 的咨询输入，最终值写入 Harness（`scripts/validate-*.sh`）与 `Jenkinsfile`。
> **组织原则**：测试层级（level）为脊、架构端（layer：前端 / 后端 / 跨端）为列——采用「层级 × 端」矩阵，
> **不拆成「前端/后端」两份文档**。理由：e2e 与验收本质跨端，拆文档会让这两层成孤儿层且破坏 SDIE「单 feature 单制品」约定。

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

## 2. 测试层级（Test Levels）与分级占比（草案，统一）

> 测试层级按集成范围划分：单元 / 集成 / 系统(端到端) / 验收。
> 单元·集成·系统采用金字塔占比分布；验收为跨阶段层级（语义在 Spec、执行在 Gate 3、签收在 Gate 4），不重复写用例、不计入金字塔条数。

全特性统一采用以下分级占比，各分册按自身风险在 ±10% 内微调并在分册内说明：

| 测试层级 | 占比（草案） | 适用端 | 说明 / 落点 |
|----------|-------------|--------|-------------|
| 单元测试(unit / component) | 70% | 前端 + 后端 | 前端：组件 / RTL（Jest / Vitest），mock 依赖；后端：服务方法（JUnit / pytest），mock 依赖；亚秒级、确定性、不触网/库；TDD 红-绿-重构 |
| 集成测试(integration) | 20% | 后端为主（前端为辅） | 后端：DB/JPA、缓存、MQ、外部 HTTP（WireMock / Testcontainers）、CDC 契约（Pact）；前端：多组件+状态+MSW mock 网络（RTL + MSW），验用户交互 |
| 系统测试(system / e2e) | 10% | 跨端 | 仅覆盖核心旅程（如 搜索→加购→结算），Playwright / Cypress 穿越前后端 |
| 验收测试(acceptance) | —（跨阶段） | 跨端 | 可执行形态＝`acceptance_criteria` 的 AC-N 经 `behavior-checklist.yaml` 的 `maps_to` 转自动化行为/端到端测试（前端行为 + 后端行为共同满足），Gate 3 随 CI 执行须 100% 通过；人类签收＝Gate 4 由 QA(⑧) 发布放行 + PM(C) 业务价值确认，并以 `coverage_of_ac` 度量验收覆盖 |

说明：
- CART 已实测工程以单元测试为主（60 例），集成/端到端为后续补齐项，符合过渡现状。
- ORDER / PROMO 含状态机、超时队列、团购成团等跨服务协作，集成占比可上浮至 30%，相应压缩单元占比。

## 3. 门禁阈值草案（待共定后写入 Harness）

统一门禁阈值（草案值，标注"待 Tech Lead+QA 共定"）：

- 覆盖率(coverage): ≥ 80%
  - 前端：Istanbul / v8，**e2e 不计入行覆盖**（走真实浏览器，只验走通）
  - 后端：JaCoCo / Cobertura，**含集成（Testcontainers 真 DB 才算数）**
- 变异分(mutation / PITest): ≥ 60%   ← ④·验证 核心证据，非仅覆盖率
  - 后端：PITest（Java 成熟）
  - 前端：单测变异工具可选（成熟工具有限），可暂以"子集"评估
- 安全: 0 高危 (0 high)
  - 前端：依赖审计 + SAST
  - 后端：SAST + DAST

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

## 6. 非功能测试类型（可选）

> 以下质量属性测试类型**默认可选**，按模块风险（risk-matrix）与业务关键度启用；
> 启用项须在本策略显式勾选，并写入对应门禁/基线，避免"悄悄漏测"。

- [ ] **性能 / 负载 / 压力**：启用时定义基线（P95 延迟、吞吐、并发上限）与压测场景；risk=high 建议启用
- [ ] **可靠性 / 混沌 / 容错**：启用时定义混沌演练（节点失效、网络分区）与恢复验收（对齐 Gate 4 回滚预案）
- [ ] **兼容性 / 跨浏览器 / 跨端**：启用时定义矩阵（OS / 浏览器 / 分辨率）；偏前端
- [ ] **易用性 / 可访问性（a11y）**：启用时定义核查清单（如 WCAG 基线）；偏前端
- [ ] **安全测试（作为类型）**：除门禁"0 高危"外，启用时列对抗演练红卡场景（提示注入 / 越权 / 越界读 secrets），详见 `security-design.template.md`（⑤）

## 7. 测试覆盖与质量打分（草案）

> 覆盖与打分遵循「分层门禁 + 看板」，不把质量压成单一总分。覆盖率仅证明"代码被执行"，
> 不证明"测试有效"——以**变异分(PITest)**作核心有效性证据（呼应 ④·验证 红线）。

### 覆盖率阶梯（按层取指标）
| 测试层级 | 前端工具 / 度量 | 后端工具 / 度量 | 度量重点 |
|----------|----------------|----------------|----------|
| 单元 | v8 / Istanbul | JaCoCo / Cobertura | 语句 C0 + 分支 C1（关键逻辑 ≥ C1） |
| 集成 | RTL + MSW | Testcontainers 真 DB | 协作路径分支覆盖 |
| 系统 / E2E | 不计入行覆盖（走真实浏览器） | 不计入行覆盖 | 走通即可，不追覆盖率 |
| 验收 | `coverage_of_ac`（应 = 1.0） | 同左 | 每条 AC-N 是否被 behavior 覆盖 |

### 质量打分四层（独立门禁 · AND 组合，非加权求和）
> **方案 B · 分层独立门禁**：四层各自独立评分、各自独立门禁；放行条件是**全部通过（AND）**，不是加权合成一个总分。
> 量纲不可加（变异分% / 覆盖率% / `coverage_of_ac` 比率 / DORA 频率 彼此不可通约），单分无物理意义且会掩盖弱层（"高分低质"陷阱——如一半 AC 未覆盖却被高分稀释）。
> 各层门禁分属不同 Gate、不同问责人（变异分 / 覆盖率 / 安全 → Gate 3；`coverage_of_ac` → Gate 4；DORA 仅看板趋势），合并成单分会抹掉"硬门槛 vs 趋势参考"的差别，违背 ④·验证 红线（证据不得自报自批）。

| 维度 | 指标 | 阈值（草案） | 门禁 |
|------|------|--------------|------|
| 结构有效 | 变异分(mutation / PITest) | ≥ 60% | Gate 3 ④·验证 核心 |
| 结构完整 | 覆盖率(coverage) | ≥ 80% | Gate 3 |
| 验收覆盖 | `coverage_of_ac` | = 1.0（建议由 per-AC `result` 派生，禁手填） | Gate 4 |
| 安全 | 高危数 | 0 高危 | Gate 3 / 4 ⑤ |
| 效率 | DORA 四指标（部署频率 / 前置时间 / 变更失败率 / MTTR） | 对标 elite | 看板趋势 |

> **单分定位（非权威沟通物）**：若对外汇报需要单一数字，仅可将四层门禁结果做加权展示（如 变异分 40% + `coverage_of_ac` 30% + 安全 20% + DORA 10%），
> 但**该单分仅为沟通摘要，不得作为放行输入**；放行只看各层门禁全过（AND），且须先过 Gate 3 自动化门禁（Lint0 / 测试 100% / 安全 0 / Case Delta 干净）。

## 8. 共定记录

- [x] Tech Lead 已确认阈值（含非功能启用项）
- [x] QA 已确认阈值（含非功能启用项）
- 最终阈值见 Harness 配置（落位 `scripts/` 与 `Jenkinsfile`，由 Dev+TL 维护 ⑩）
