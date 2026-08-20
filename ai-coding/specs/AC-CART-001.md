## 元信息（meta）

```yaml
id: AC-CART-001
title: 验收标准集：购物车
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - PRD-CART-001.md
  - task-specs/cart/TASK-CART-001.yaml
last_updated: 2026-08-20
```

# 验收标准集（acceptance_criteria）：购物车

> **红线（不可委托 ①）**：逐条由 PM/PO 撰写（R），SME 审语义（C）、QA 审可测性（C）。
> 写法：BDD / Gherkin。金额规则：基础运费 8 元、满 88 元免运费（系统配置可调）。

```gherkin
# ── AC-1 加入购物车（累加）｜IMP-1｜REQ-1 ─────────────────
Feature: 加入购物车
  Scenario: 正常加购（SKU 快照写入）
    Given 登录用户 U，商品 G 在售、SKU S 单价 100 元、库存 10
    When  U 调用 POST /wx/cart/add（goodsId=G, productId=S, number=2）
    Then  返回 errno=0，购物车新增/累加 S 至 2 件
    And   购物车项写入快照：goodsName、picUrl（SKU 图优先，空则商品主图）、price=100、specifications、checked=true

  Scenario: 参数非法
    When  number ≤ 0 或必填字段缺失
    Then  返回 errno=401"参数不对"

  Scenario: 商品已下架
    Given 商品 G 的 isOnSale=false（或已删除）
    When  U 加购 G
    Then  返回 errno=710"商品已下架"

  Scenario: 库存不足
    Given SKU S 库存 5，购物车已有 3 件 S
    When  U 加购 3 件 S
    Then  返回 errno=711"库存不足"

# ── AC-2 立即购买（覆盖式）｜IMP-1｜REQ-2 ─────────────────
  Scenario: 立即购买覆盖数量并返回 cartId
    Given 购物车已有 SKU S 1 件
    When  U 调用 POST /wx/cart/fastadd（S, number=1）
    Then  购物车中 S 数量覆盖为 1（不累加）
    And   返回 errno=0 与该购物车项 id，供 checkout 的 cartId 使用

# ── AC-3 修改数量｜IMP-1｜REQ-3 ─────────────────
Feature: 修改数量
  Scenario: 正常修改
    Given 购物车项 C 属于 U 且商品在售
    When  U 调用 POST /wx/cart/update（C 的 id/goodsId/productId，number=3）
    Then  C.number 更新为 3，返回 errno=0

  Scenario: 归属或 SKU 不一致被拦截
    Given 请求的 goodsId/productId 与购物车项 C 记录不一致，或 C 不存在/不属于 U
    When  U 调用 update
    Then  返回 errno=402"参数值不对"

  Scenario: 数量超过库存
    Given SKU 库存 2
    When  U 将数量改为 5
    Then  返回错误"库存不足"（现状码 710，见 PRD §7 假设）

# ── AC-4 批量勾选与删除｜IMP-2, IMP-3｜REQ-4, REQ-5 ─────────────────
Feature: 勾选与删除
  Scenario: 批量勾选
    When  U 调用 POST /wx/cart/checked（productIds=[S1,S2], isChecked=0）
    Then  S1、S2 取消勾选，返回 errno=0 与最新购物车完整数据（含 cartTotal）

  Scenario: 批量删除
    When  U 调用 POST /wx/cart/delete（productIds=[S1]）
    Then  S1 从购物车移除，返回最新购物车数据

# ── AC-5 结算费用试算｜IMP-2｜REQ-6 ─────────────────
Feature: 结算试算
  Scenario: 满 88 免运费
    Given 勾选商品合计 100 元
    When  U 调用 GET /wx/cart/checkout
    Then  freightPrice=0，orderTotalPrice=100−couponPrice，actualPrice=orderTotalPrice

  Scenario: 不满 88 收基础运费
    Given 勾选商品合计 50 元且不使用优惠券
    When  U 调用 checkout
    Then  freightPrice=8，orderTotalPrice=58，actualPrice=58

  Scenario: 优惠后金额下限为 0
    Given 勾选商品合计 10 元，使用满 20 减 15 券（假设可用）
    When  U 调用 checkout
    Then  orderTotalPrice=0（不出现负数）

  Scenario: 团购价试算
    Given 勾选 SKU S 单价 100 元、团购规则优惠 20 元，checkout 指定 grouponRulesId
    When  U 调用 checkout（grouponRulesId=R）
    Then  S 按 (100−20)×数量 计价，data 含 grouponPrice 优惠额

# ── AC-6 优惠券自动最优｜IMP-2｜REQ-7 ─────────────────
  Scenario: 自动选择最优券
    Given U 持有可用券 A（满 100 减 10）与券 B（满 100 减 30），勾选商品合计 120 元
    When  U 调用 checkout（couponId=0 自动选券）
    Then  默认选中券 B，couponPrice=30

  Scenario: 指定券不可用时自动回退
    Given U 指定券 A，但当前商品不满足券 A 门槛
    When  U 调用 checkout（couponId=A）
    Then  系统回退为推荐可用券（或无券），不报错

# ── AC-7 失效商品自动清理｜IMP-3, IMP-4｜REQ-8 ─────────────────
  Scenario: 打开购物车即清理
    Given U 购物车中商品 G 已下架/删除
    When  U 调用 GET /wx/cart/index
    Then  G 对应购物车项被移除，返回的 cartList 不含 G，其余商品正常展示

# ── AC-8 购物车角标｜IMP-1｜REQ-9 ─────────────────
  Scenario: 未登录角标为 0
    Given 请求未携带有效 token
    When  调用 GET /wx/cart/goodscount
    Then  返回 errno=0，数值 0（不返回 501）

  Scenario: 已登录返回总件数
    Given U 购物车有 2 个 SKU 各 3 件
    When  U 调用 goodscount
    Then  返回 6
```

## Example Mapping 收口（三 amigos 纪要）

- 黄卡（故事）：作为买家，我能放心把商品放进购物车并在结算前看到精确应付金额。
- 蓝卡（规则）：① 加购累加、立即购买覆盖；② 满 88 免 8 元运费；③ 金额下限 0；④ 最优券=可用券中 discount 最大。
- 绿卡（例子）：711 库存不足、金额下限 0、自动选券 B。
- 红卡（问题）：改量库存错误码 710/711 不一致（见 USM §7）。
