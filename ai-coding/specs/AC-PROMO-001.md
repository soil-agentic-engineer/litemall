## 元信息（meta）

```yaml
id: AC-PROMO-001
title: 验收标准集：营销推广（优惠券与团购）
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - PRD-PROMO-001.md
  - task-specs/promo/TASK-PROMO-001.yaml
last_updated: 2026-08-20
```

# 验收标准集（acceptance_criteria）：营销推广（优惠券与团购）

> **红线（不可委托 ①）**：逐条由 PM/PO 撰写（R），SME 审语义（C）、QA 审可测性（C）。
> 写法：BDD / Gherkin。券模型：固定优惠额 discount + 门槛 min；分发类型 0 通用/1 注册赠送/2 兑换码；有效期 0 相对天数/1 绝对区间。

```gherkin
# ── AC-1 领取优惠券｜IMP-1｜REQ-1, REQ-2 ─────────────────
Feature: 优惠券领取
  Scenario: 正常领取
    Given 券 C 为通用领取型（type=0）、状态正常（status=0）、总量未超（total=0 不限或已领<total）、用户领用数未超 limit
    When  用户调用 POST /wx/coupon/receive（couponId=C）
    Then  生成用户券（状态 0 可用），券已领数量 +1

  Scenario: 超限/领完拦截
    Given 用户领用数已达 limit（limit>0），或券总量已领完（total>0 且已领=total）
    When  用户调用 receive
    Then  返回 errno=740

  Scenario: 非通用领取型拦截
    Given 券 C 为注册赠送（type=1）或兑换码型（type=2）
    When  用户调用 receive
    Then  返回 errno=741

# ── AC-2 兑换码兑换｜IMP-1｜REQ-3 ─────────────────
  Scenario: 有效码兑换成功
    Given 兑换码 X 对应券 C（type=2）
    When  用户调用 POST /wx/coupon/exchange（code=X）
    Then  生成用户券（状态 0）
  Scenario: 无效码拦截
    Given 兑换码 X 不存在或已失效
    When  用户调用 exchange
    Then  返回 errno=742

# ── AC-3 有效期规则｜IMP-1｜REQ-5 ─────────────────
Feature: 优惠券可用性
  Scenario: 相对有效期（timeType=0）
    Given 用户券领取于 T 日，券 days=7
    When  在 T+7 日内校验
    Then  券未过期（可用）
    When  在 T+7 日后校验
    Then  券不可用（过期）
  Scenario: 绝对有效期（timeType=1）
    Given 券 start/end 区间外
    When  校验
    Then  券不可用

# ── AC-4 使用门槛与限定范围｜IMP-1｜REQ-5 ─────────────────
  Scenario: 门槛校验
    Given 券 min=100，订单商品总价 90
    When  结算校验该券
    Then  券不可用（订单商品总价 < min）
  Scenario: 限定商品范围
    Given 券 goodsType=1（限分类）/2（限指定商品），订单含限定范围外商品
    When  结算校验
    Then  仅限定范围内商品计入门槛判断；券状态非 0 或领用记录不属当前用户时同样不可用

# ── AC-5 过期自动治理｜IMP-4｜REQ-6 ─────────────────
  Scenario: 每小时过期 JOB
    Given 券绝对有效期已过，或用户券相对有效期已过
    When  每小时过期任务执行
    Then  券置 status=1（过期）、用户券置状态 2（过期），且延迟不超过 1 小时

# ── AC-6 开团/参团校验链｜IMP-2｜REQ-7, REQ-8 ─────────────────
Feature: 团购参与
  Scenario: 开团成功
    Given 团购规则 R 上线中（status=0）且未过期
    When  买家以团购价下单并支付成功
    Then  生成团购记录（开团人 grouponId=0，活动状态 1 进行中）
    And   开团者获得小程序码分享图（scene 含 grouponId）

  Scenario: 四类拦截
    Given 规则已过期 → 返回 730；规则被管理员下线 → 返回 731
    Given 团已满员（参团数 ≥ discountMember−1）→ 返回 732
    Given 用户已在该团中或该团为自己所开 → 返回 733

# ── AC-7 成团判定｜IMP-2｜REQ-9 ─────────────────
  Scenario: 人满自动成团
    Given 团 T（成团人数 3）已有开团人 + 1 名参团者支付
    When  第 2 名参团者支付成功
    Then  团 T 全部参与记录与开团记录置 2（成功）

# ── AC-8 规则过期自动失败与退款｜IMP-3, IMP-5｜REQ-10 ─────────────────
  Scenario: 到期未成团
    Given 规则 R 到达 expireTime，仍有状态 0（未支付）或 1（进行中）的团
    When  规则过期任务触发
    Then  规则置 1（过期下线），相关团置 3（失败）
    And   团内订单状态为 201（已付款）的订单置 202（退款申请中）
    And   服务重启后启动补偿仍能执行到期处理

# ── AC-9 分享图｜IMP-2｜REQ-11 ─────────────────
  Scenario: 开团者生成、参团者复用
    Given 开团人支付成功
    When  生成分享图
    Then  分享图存入对象存储并可访问（scene=grouponId）
    When  参团者进入同一团详情
    Then  复用同一分享图 URL

# ── AC-10 我的券与我的团购｜IMP-1, IMP-2｜REQ-4, REQ-12 ─────────────────
  Scenario: 我的优惠券
    When  用户查询我的券列表
    Then  按可用（0）/已用（1）/过期（2）/失效（3）分组返回
  Scenario: 我的团购
    When  用户查询我的团购列表
    Then  返回其开团与参团记录及当前活动状态（0/1/2/3）
```

## Example Mapping 收口（三 amigos 纪要）

- 黄卡（故事）：作为买家，我领的券在结算页一定能用；开的团要么成团要么退款。
- 蓝卡（规则）：① 领取三拦截（740/741/742）；② 可用性六校验（存在/归属/有效期/限定范围/门槛/状态）；③ 参与四拦截（730~733）；④ 成团=参与数 ≥ 人数−1；⑤ 过期团自动退款 202。
- 绿卡（例子）：满 100 用 90 不行、人满 732、过期自动退款。
- 红卡（问题）：多团策略是否收紧；过期标记 1 小时延迟对账口径（USM-PROMO §7）。
