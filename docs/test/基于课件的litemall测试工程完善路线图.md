# 基于《AI Native 测试转型》课件，完善 litemall 测试工程的路线图（v2，已对齐课件基线的 workshop 分支）

> 更新说明：上一版假设仓库"零资产"，但当前分支已切到 `workshop/product-discovery`（HEAD `36e66a4`，正是课件实验基线）。课件的分层测试脚手架与资产**已全部在本仓库 `Tests/` 下**。本文据此重写为"如何把这套教学切片打磨成生产级、并扩展覆盖面"。
> 配套：docs/test/AI-Native测试转型课程整体分析.md、docs/test/capability-gap-课件页码对照.md
> 运行环境已确认可用：`git / java 21 / mvn / node 22 / npm` 均在 PATH。

---

## 1. 现状：课件参考环境已经在仓库里

分支：`workshop/product-discovery` @ `36e66a4`。`Tests/` 是一个**完整且可运行**的商品发现（product-discovery）测试切片，覆盖贯穿案例「首页 → 商品列表 → 商品详情 → 规格/库存 → 相关推荐」。

`Tests/test-index.yml` 定义了 4 个**已实现层** + 1 个**能力缺口**：

| 层（命令） | 资产文件 | 能证明 | 边界（README "事实边界"） |
|---|---|---|---|
| `browse-backend-ut` | `Tests/backend/.../unit/WxProductBrowsingUnitTest.java`（8 个用例） | Controller 在受控依赖（Mockito）下的聚合与分支 | 不证明真实数据库过滤 |
| `browse-contract` | `Tests/backend/.../contract/ProductBrowsingContractTest.java`（3 个用例）+ `contracts/product-browsing-api.contract.json` | 前端路径 / Controller mapping / HTTP method / 部分 required query | 非完整运行时 schema 证据 |
| `browse-frontend-it` | `Tests/frontend/tests/it/mobile-product-browsing-api.it.test.ts`（6 个用例，request-spy） | API client 的 path/method/query 构造 | 不证明服务端行为 / 页面呈现 |
| `browse-e2e` | `Tests/e2e/tests/product-browsing-flow.spec.ts`（2 个用例，Playwright + 受控 harness） | 受控浏览器里的 wiring（首页→详情→相关推荐→列表筛选） | 非部署态 litemall / 真实依赖 |
| `backend-api`（**GAP**） | 未实现 | —— | `current_gaps` 明确：`backend-api command is not implemented` |

入口脚本 `Tests/scripts/run-layered-tests.sh` 已正确实现：未知层直接报错退出（防 invented command），`preflight` 校验工具与关键文件存在，`browse-fast` 跑 UT+Contract+FE-IT（不含浏览器）。

---

## 2. 已登记的 4 个 gap（`test-index.yml` 的 `current_gaps`）

1. **规格/库存 UI 状态无专属可执行测试** —— 业务路径里「specification-and-stock」节点在 FE-IT / E2E 都未覆盖（规格切换、零库存展示）。
2. **相关推荐显示了但没点击进入新详情页** —— E2E 只断言 `related-goods` 含「手冲壶」，未点击跳转（课件"挑战路线"）。
3. **related 接口缺专属 required-id 断言** —— 契约测试目前只有 AC03 的 required id 断言，AC04（related）没有。
4. **`backend-api` 命令未实现** —— 即课件的 Capability Gap：Backend UT 用 Mock 证明协作，但**真实数据库过滤（如 AC03 的聚合、AC02 的 querySelective 筛选）未被证明**。

此外 README"事实边界"还点出一个 **planned change**：「相关推荐排除当前商品」是课程预留的 Valid Red 挑战项——实现排除逻辑 + 一条从红变绿的测试即可交付。

---

## 3. 完善路线（按"关闭 gap → 补能力 → 治理 → 扩展"四步）

### 阶段 0 — 先让现有 4 层在 CI 真正跑起来（治理短板，最高杠杆）
- 当前 `.github/workflows/main.yml` 只跑 `mvn verify`（不含 `Tests/`）；内部 `.workflow/*` 仍是 `-Dmaven.test.skip=true`。**这 4 层没有被任何流水线门禁**。
- 新增一个 workflow job：执行 `./Tests/scripts/run-layered-tests.sh browse-fast`，并定期跑 `browse-e2e`。任一未知层 / invented command 直接 fail（脚本已天然支持）。
- 产出：把"证据文化"落到门禁（对应 U7 质量治理）。

### 阶段 1 — 关闭 G1/G2/G3（三个小 gap，纯加测试，低风险）
- **G1（规格/库存）**：在 `frontend/tests/it/` 加 spec/stock 的 request-spy 用例；在 `e2e/tests/` 加"切换规格、零库存按钮禁用"的 Playwright 用例（用现有 `getByTestId` 风格）。
- **G2（点击相关推荐）**：扩展 `product-browsing-flow.spec.ts` 用例 1——点击「手冲壶」后断言新详情 `product-name=手冲壶`、`product-price` 等，把"挑战路线"变为绿色证据。
- **G3（related required id）**：在 `ProductBrowsingContractTest` 仿照 `mallBrowseAc03Contract001` 补 `mallBrowseAc04Contract001`，断言 AC04 的 `related` 接口 `@NotNull Integer id`。

### 阶段 2 — 决策并推进 `backend-api` 能力（核心 Capability Gap，G4）
- 这是唯一需要"造能力"的 gap。两种落地：
  - **方案 a（推荐，贴近课程命题）**：新增一个真实集成/Service 层 `Tests/backend` 下用 Testcontainers + litemall schema（或 H2 + 初始化 SQL）起测试库，跑 `WxGoodsController.detail` / `goodsService.querySelective` 的**真过滤**，注册命令 `browse-backend-api` 进 `run-layered-tests.sh` 与 `test-index.yml`，把"Backend UT 不证明 DB 过滤"的边界堵上。
  - **方案 b（诚实保留）**：若暂不投入，按课件态度显式在 `test-index.yml` 标 `backend-api: status: planned/blocked`，进平台 backlog，**绝不写 `run-layered-tests.sh backend-api` 然后 assume PASS**（即 anti-pattern invented command）。
- 无论 a/b，都要在 Evidence Summary 里如实记录"AC03 真实 DB 过滤 = 由 backend-api 层覆盖 / 或当前 Gap"。

### 阶段 3 — 把 planned change 做成 Valid Red（课件 U6 招牌实践）
- 实现"相关推荐排除当前商品"的服务端逻辑，并在 backend-ut / e2e 加一条**先红后绿**的测试，作为教学挑战路线交付。这正是课件反复强调的"Valid Red 比假绿更有价值"。

### 阶段 4 — 加固现有资产（质量，对应 U1/U7）
- **契约测试脆弱性**：`ProductBrowsingContractTest` 是对源码做字符串 grep，重构易误伤。可补"运行时 responseFields 存在性"断言，或长期迁移到 Pact 类契约框架。
- **Evidence 产物化**：当前只有 `test-index.yml`（索引），缺每次运行的 Run Record / Evidence Summary。可给 `run-layered-tests.sh` 加 `--report`，按 `MALL-<CHAIN>-AC<NN>-<LAYER>-<NNN>` 输出每条 AC 的层级证据矩阵（哪层绿、哪层 Gap）。
- **强断言审计**：Backend UT 目前断言较实（errno/data/verify never），保持；Frontend IT 仅校验请求构造，属该层设计边界，不要越层断言服务端行为。

### 阶段 5 — 从"教学切片"扩展到全量功能（真正"完善工程实现"）
- 课件只覆盖 product-discovery。真实 litemall 还有 购物车 / 下单 / 优惠券 / 用户 / 支付 / 收藏 等。
- 复用同一套框架（`test-index.yml` + `run-layered-tests.sh` + 四层模板），为每个核心 feature 复制"Intent → Layer Decision → 4 层测试"的流程，逐步把 `tests/` 从单切片变成**多 feature 的矩阵**。
- 优先级建议：先 `cart-checkout`（金额/库存一致性最易出 bug），再 `coupon`（规则复杂），再 `order/user`。

---

## 4. 建议的"第一周"可执行清单

1. **加 CI 门禁**：新增 workflow 跑 `browse-fast`，让现有 4 层有人看门（阶段 0）。
2. **G3 最快**：在 `ProductBrowsingContractTest` 加 AC04 required-id 断言（半天）。
3. **G2 其次**：扩展 E2E 用例 1 点击相关推荐进新详情（半天~1 天）。
4. **G1**：补规格/库存的 FE-IT + E2E 用例（1 天）。
5. **G4 决策**：你拍板 a（造 backend-api 集成层）还是 b（诚实保留为 Gap）。

---

## 5. 需要你拍板的几件事

- **G4 选 a 还是 b？** 是否要我新建 `backend-api` 真实集成测试层（Testcontainers/H2）并注册命令？还是先把缺口诚实挂起？
- **是否先跑一遍 `browse-fast` 验证现状为绿？** 环境已就绪（java21/mvn/node22/npm 都在），我可以实际执行并给出证据报告。
- **要不要我直接动手 G3（AC04 契约断言）和 G2（E2E 点击相关推荐）？** 这两个是低风险纯增量，可立即开始。
- **是否要扩展到 cart-checkout 等新 feature？** 这会把工作从"打磨切片"升级为"建全量测试工程"。
