# 购物车特性测试工程（TASK-CART-001 / TASK-CART-002）

> 依据：`ai-coding/specs/task-specs/cart/TASK-CART-001.yaml` / `TASK-CART-002.yaml`
> 验收标准：`ai-coding/specs/AC-CART-001.md`（AC-1 ~ AC-8）
> 状态：✅ 全部 60 个测试用例通过（JDK 21 + Mockito 2.23.4）

## 1. 工程结构

```
litemall-wx-api/src/test/
├── java/org/linlinjava/litemall/wx/
│   ├── CartFixture.java                       ← 测试夹具工厂（与 SQL 数据同 ID 段）
│   └── web/
│       ├── WxCartControllerTest.java           ← TASK-CART-001 测试（42 用例）
│       └── WxCartCheckoutTest.java            ← TASK-CART-002 测试（18 用例）
└── resources/
    └── mockito-extensions/
        └── org.mockito.plugins.MockMaker      ← 强制 ByteBuddy（防 PowerMock SPI 覆盖）

ai-coding/tests/cart/
└── test-data-cart.sql                          ← 数据库测试数据集
```

## 2. 测试范围与 AC 覆盖矩阵

### TASK-CART-001 购物车核心操作（42 用例）

| AC | 用例数 | 关键场景 |
|---|---|---|
| AC-1 加入购物车 | 15 | 未登录 501、参数 401、下架 710、库存不足 711、快照写入、SKU 图优先、累加语义、缺陷 D-01/D-04 |
| AC-2 立即购买 | 5 | 未登录、下架、新 SKU 成功、覆盖语义、超库存 |
| AC-3 修改数量 | 9 | 未登录、不存在 402、goodsId/productId 不一致 402、下架 710、超库存 710（缺陷 D-03）、SKU 删除、成功、更新失败 505 |
| AC-4 勾选与删除 | 7 | 未登录、参数缺失、批量勾选返回最新数据、空数组、批量删除 |
| AC-7 失效清理 | 4 | 未登录、下架清理、已删除清理、汇总数据正确 |
| AC-8 角标件数 | 2 | 未登录返回 0、已登录返回总件数 |

### TASK-CART-002 结算费用试算与优惠券（18 用例）

| AC | 用例数 | 关键场景 |
|---|---|---|
| AC-5 费用试算 | 12 | 满 88 免运费、恰好 88 边界、不满 88 收 8 元、金额下限 0、团购价计价、缺陷 D-02、cartId 指定/无效、地址指定/默认/无地址 |
| AC-6 优惠券最优 | 6 | 自动选最优券、couponId=-1 不用券、指定券不可用回退、指定券可用、可用券数量、券+运费组合 |

## 3. 测试数据 ID 段约定

| 实体 | ID 段 | 用途 |
|---|---|---|
| 用户 | 900001 | 测试用户（避开生产 user 1~2） |
| 商品 | 910001~910003 | 在售/下架/低价 |
| SKU | 920001~920004 | 100元×5/50元×5带图/下架商品/5元×10 |
| 购物车 | 930001~930002 | 在售项×3勾选/下架项×1 |
| 优惠券 | 940001~940002 | 满100减10/满100减30 |
| 券用户 | 941001~941002 | 持券记录 |
| 团购规则 | 950001 | 商品910001每件减20 |
| 地址 | 960001~960002 | 默认/非默认 |

**夹具与 SQL 数据双向追溯**：`CartFixture.java` 中的常量与 `test-data-cart.sql` 中的 INSERT 语句 ID 完全一致，单元测试与数据库集成测试可共用同一份业务语义。

## 4. 已发现并固化的代码缺陷

测试中标注了 4 个已知缺陷（与 PRD §7 假设、AC 反面示例对齐），均以 `@Test(expected=...)` 或显式断言固化现状行为，便于后续修复时回归：

| 缺陷 ID | 描述 | 测试用例 | 现状行为 | 期望行为 |
|---|---|---|---|---|
| D-01 | 加购时购物车已有项但 SKU 已删除 | `add_existSku_skuDeleted_npe_defectD01` | NPE（500） | 返回 711 库存不足 |
| D-02 | 团购规则商品不匹配时金额未优惠但 grouponPrice 仍透出 | `checkout_grouponGoodsMismatch_noDiscountButGrouponPriceExposed` | grouponPrice=20 误导前端 | grouponPrice=0 |
| D-03 | 修改数量库存不足复用 710 错误码（与加购 711 不一致） | `update_exceedStock_returns710_currentBehavior` | 返回 710 | 统一为 711 |
| D-04 | 请求体 number 缺失时先于参数校验发生 NPE | `add_numberMissing_npe_defectD04` | NPE | 返回 401 |

## 5. 测试基础设施变更

为支持 JDK 21 运行，对项目 pom 做了以下调整（仅影响测试范围，不影响生产代码）：

1. **父 pom**：移除 PowerMock 1.6.6（依赖 cglib 2.x，与 JDK 9+ 模块系统不兼容），mockito-core 升级到 2.23.4（使用 ByteBuddy，与 JDK 21 兼容）。
2. **wx-api pom**：补 maven-surefire-plugin 配置 `--add-opens` 开放 java.lang 反射权限。
3. **测试资源**：`mockito-extensions/org.mockito.plugins.MockMaker` 指定 `ByteBuddyMockMaker`，防止 classpath 残留的 PowerMock SPI 覆盖。
4. **覆盖率工具链（JaCoCo，2026-08-21 接入）**：
   - 父 pom `<properties>` 显式指定 `jacoco.version=0.8.12`（Spring Boot 2.1.5 管理的旧版不支持 JDK 21）。
   - 父 pom 接入 `jacoco-maven-plugin`：`prepare-agent`（绑 initialize）+ `report`（绑 test）已**默认启用**；`check` 门禁默认**关闭**，待 Tech Lead + QA 共定阈值后开启（对应 TEST-STRATEGY-ALL §3 / §7）。
   - wx-api pom 的 surefire `<argLine>` 改为以 `@{argLine}` 开头并入 JaCoCo agent —— 否则写死的 argLine 会覆盖 jacoco 注入的 `-javaagent`，导致 `jacoco.exec` 不生成（已踩坑修复）。
5. **变异测试（PITest 1.25.9，已接入 CART）**：
   - 父 pom 接入 `pitest-maven` 插件（pitest.version=1.25.9），不绑定 execution，由
     `mvn -pl litemall-wx-api -Ppitest org.pitest:pitest-maven:mutationCoverage` 显式触发，
     只变异 `org.linlinjava.litemall.wx.web.WxCartController` + 对应 `*Test`。
   - **关键踩坑**：
     - PITest 会读取并原样使用 surefire 的 `argLine`，但无法解析 surefire 专属占位符 `@{argLine}`（JaCoCo agent），
       会把它当成文件路径导致 `NoSuchFileException: {argLine}`。故在 wx-api pom 新增 `pitest` profile，
       激活时把 surefire argLine 改为纯 `--add-opens`（PITest 自带覆盖率统计，不需要 JaCoCo agent）。
     - 用 **标准 Maven 3.9.9**（非 mvnd 包装）执行，规避 mvnd 注入的 `--enable-native-access=ALL-UNNAMED`
       导致 PITest minion `MINION_DIED` 的根因。
   - **CART 变异测试结果（2026-08-21）**：变异分 **81%**（151 变异 / 杀 123），行覆盖率 96%，测试强度 88%，
     超过草案阈值（变异分≥60%）。HTML 报告：`litemall-wx-api/target/pit-reports/`。

## 6. 运行方式

```bash
# ① 后端单元测试（默认跳过测试，需显式开启）
mvn -pl litemall-wx-api test -Dmaven.test.skip=false -Dtest=WxCartControllerTest,WxCartCheckoutTest

# ② 后端变异测试（PITest 1.25.9，需标准 Maven，见 §5 踩坑）
#    注意：必须用标准 Apache Maven（非 mvnd 包装），并激活 -Ppitest profile
"D:/Programs/apache-maven-3.9.9/bin/mvn.cmd" -pl litemall-wx-api -Ppitest org.pitest:pitest-maven:mutationCoverage

# ③ 数据库集成测试（需先加载 test-data-cart.sql）
mysql -u<user> -p<pwd> litemall < ai-coding/tests/cart/test-data-cart.sql

# ④ 前端组件单测（6 例，依赖 jest + @vue/vue2-jest，见 §9）
cd litemall-vue && npm run test:unit

# ⑤ 端到端测试（Playwright，需先起 wx-api + litemall-vue，见 §10）
cd ai-coding/tests/cart/e2e && npx playwright test
```

## 7. 测试结果（2026-08-21）

```
后端单元测试：
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0 - in WxCartCheckoutTest
[INFO] Tests run: 42, Failures: 0, Errors: 0, Skipped: 0 - in WxCartControllerTest
[INFO] Tests run: 60, Failures: 0, Errors: 0, Skipped: 0

后端变异测试（PITest 1.25.9）：
>> Mutation Score: 81% (151 mutations, 123 killed)
>> Line Coverage: 96% (235/246)   Test Strength: 88%
>> 超过草案阈值（变异分 ≥ 60%）

前端组件单测（jest）：
PASS test/tabbar-cart.spec.js
Tests: 6 passed, 6 total
```

## 8. 覆盖率报告（JaCoCo）

- 执行 `test` 命令后，JaCoCo 自动生成：
  - 执行数据：`litemall-wx-api/target/jacoco.exec`
  - HTML 报告：`litemall-wx-api/target/site/jacoco/index.html`（可直接浏览器打开）
- 当前 CART 单测（60 例）覆盖的是 `org.linlinjava.litemall.wx.web.*` 的购物车相关类。
- 门禁 `jacoco-check`（≥ 80%）默认关闭，待 Gate 2 共定后于 `verify` 相位启用。

## 9. 前端组件单测（litemall-vue）

> 对应 TEST-STRATEGY-CART §3 前端单测：购物车勾选 / 金额计算 / 全选 / 删除。

**工程接入（2026-08-21）**（litemall-vue 原为完全无测试框架，从零搭建）：

- 依赖（`devDependencies`）：`jest@29`、`@vue/test-utils@1`、`@vue/vue2-jest@29`、`babel-jest@29`、`jest-environment-jsdom@29`、`sass@1`、`@babel/core@7`、`babel-core@npm:@babel/core`（桥包，覆盖顶层残留的 babel-core@6.26.3，否则 preset-env 报 `loaded with 6.26.3`）。
- `jest.config.js`：环境 jsdom；`.vue` → `@vue/vue2-jest`，`.js` → `babel-jest`；`@` 别名指向 `src`；`vant` 模块映射到 `test/mocks/vant.js`（避免加载 vant 样式，并提供 `install` 模拟 `Vue.use(Vant)` 全局注册）。
- `babel.config.js`：新增 `NODE_ENV==='test'` 分支，仅用 `@babel/preset-env`，跳过 vant 的 `babel-plugin-import`（会引入 css）。
- `package.json` 新增脚本：`"test:unit": "jest"`。
- 测试文件：`test/tabbar-cart.spec.js`（6 例，覆盖 `init`/`getAllList`/`getCheckedList`/`setCheckAll`/`toggle`/`cartSubmit`）。

**关键踩坑**：

- `vue-jest@3` 不支持 Vue 2.7（模板编译 `reading 'name'`），须用 `@vue/vue2-jest@29`（jest@29 对应分支；`vue-jest@4` 要求 `babel-jest < 27`，peer 冲突装不上）。
- 组件用 `[Card.name]: Card` 形式局部注册，且模板依赖全局 `van-*` 标签（原 `main.js` 的 `Vue.use(Vant)`）。mock 须同时提供 `name` 属性与 `install` 方法。
- `checkouttype` 是 webpack `DefinePlugin` 注入的全局构建变量，测试环境需 `global.checkouttype = '1'`。

## 10. 端到端测试（Playwright，e2e）

> 对应 TEST-STRATEGY-CART §3 ④·验证 / 跨端用户旅程。
> **设计原则**：e2e 只验证"前端操作驱动的链路 + 关键可见结果"（如跳转、列表可见、角标），
> AC-1~8 的金额/errno/快照等精确断言由后端单测（WxCartControllerTest / WxCartCheckoutTest）负责，不重复塞进浏览器。

- 工程位置：`ai-coding/tests/cart/e2e/`（独立 Playwright 工程，不污染主仓库依赖）。
- 用例（4 spec / 6 用例，覆盖 AC-1/4/7/8 旅程）：
  - `specs/cart-add.spec.js`（AC-1）：商品详情页点"加入购物车" → 成功 toast → 进购物车页可见。
  - `specs/cart-checkout.spec.js`（AC-4）：进入购物车页看到已购商品；全选后结算按钮可点并跳 `/order/checkout`。
  - `specs/cart-cleanup.spec.js`（AC-7）：购物车页展示在售项、隐藏下架项（AC-7 清理在链路结果上可见）。
  - `specs/cart-badge.spec.js`（AC-8）：未登录访问 `/order` 被拦截跳登录页；未登录 tabbar 购物车角标不显示件数。
- 运行前置：
  1. `litemall-wx-api` 启动（:8080），库内含测试数据（用户 900001，购物车 930001/930002，见 `test-data-cart.sql`）。
  2. `litemall-vue` 启动（:8085，devServer proxy `/wx` → :8080）。
  3. 登录态通过 `E2E_TOKEN` / `E2E_USER_ID`（默认 900001）注入，`beforeEach` 预置到 `localStorage`；测试商品 `E2E_GOODS_ID`（默认 910001）。
- 运行命令：`cd ai-coding/tests/cart/e2e && npm install && npx playwright install chromium && npx playwright test`
- 配置：`playwright.config.js`（`baseURL` 默认 `http://localhost:8085`，可用 `E2E_BASE_URL` 覆盖；默认 chromium 单项目）。
- 现状：spec 已通过 `playwright test --list` 语法校验（6 用例均被识别）；**尚未在真实起服环境中跑过**（需上述前置），属可执行骨架，待接入 CI 起服执行。

## 11. AC-5/AC-6 后端测试现状（TASK-CART-002）

- **Mockito 单测已充分覆盖**：`WxCartCheckoutTest.java`（18 例，TC-043~TC-060），用 `@Mock` 手动初始化（规避 PowerMock Runner 在 JDK 9+ 不兼容），
  覆盖 AC-5（满 88 免运/恰好 88 边界/不满收 8 元/金额下限 0/团购计价/缺陷 D-02/cartId 与地址各种态）与 AC-6（自动选最优券/couponId=-1 不用券/指定券可用回退/可用券数量/券+运费组合）。
- **缺口：真 DB 集成测试（Testcontainers）仍缺**。按 TEST-STRATEGY-ALL §7，后端覆盖率统计要求含集成测试（Testcontainers 真 DB），Mockito 单测不计。
  当前 AC-5/6 仅有 mock 层，需后续补 Testcontainers 集成测试才算"集成覆盖完成"（待 Gate 共定 / 授权后实施）。


