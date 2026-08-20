## 元信息（meta）

```yaml
id: AC-ORDER-001
title: 验收标准集：订单与售后
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - PRD-ORDER-001.md
  - task-specs/order/TASK-ORDER-001.yaml
last_updated: 2026-08-20
```

# 验收标准集（acceptance_criteria）：订单与售后

> **红线（不可委托 ①）**：逐条由 PM/PO 撰写（R），SME 审语义（C）、QA 审可测性（C）。
> 写法：BDD / Gherkin。订单状态：101 未付 / 102 用户取消 / 103 超期取消 / 201 已付 / 202 退款中 / 203 已退款 / 301 已发货 / 401 用户收货 / 402 系统收货。
> 售后类型：0 未收货退款 / 1 不退货退款 / 2 退货退款；售后状态：1 申请中 / 2 审核通过 / 3 退款成功 / 4 审核拒绝 / 5 用户取消。

```gherkin
# ── AC-1 下单成功链路｜IMP-1｜REQ-1 ─────────────────
Feature: 订单提交
  Scenario: 勾选集下单成功
    Given 登录用户 U 勾选 2 个在售 SKU（库存充足）、地址 A 属于 U、优惠券 C 满足门槛
    When  U 调用 POST /wx/order/submit（cartId=0, addressId=A, couponId=C）
    Then  生成订单（orderStatus=101）及订单商品明细
    And   库存按购买数量扣减，优惠券 C 置为已用
    And   已购购物车项被清空
    And   订单注册 30 分钟未付超时任务
    And   金额满足：orderTotalPrice=max(0, goodsPrice+freightPrice−couponPrice)，actualPrice=orderTotalPrice−integralPrice

  Scenario: 校验失败整体回滚
    Given 勾选集中某 SKU 剩余库存 1，购买数量 2
    When  U 提交订单
    Then  返回错误，订单未创建，库存/优惠券/购物车均无变化（原子性）

  Scenario: 地址或购物车非法
    Given addressId 不属于 U，或勾选集为空
    When  U 提交订单
    Then  返回 401/402 参数类错误

# ── AC-2 团购下单｜IMP-1｜REQ-1 ─────────────────
  Scenario: 团购价下单
    Given 团购规则 R（SKU S 单价 100、优惠 20、未过期未下线）
    When  U 提交订单并指定 grouponRulesId=R
    Then  S 按 80 元/件计入 goodsPrice，订单记录 grouponPrice=20
    And   生成团购参与记录（状态未支付），开团人 grouponId=0

# ── AC-3 0 元订单｜IMP-1｜REQ-3 ─────────────────
  Scenario: 全额优惠后免支付
    Given 订单应付 actualPrice=0.00
    When  订单提交完成
    Then  订单直接进入 orderStatus=201（已付款），无需调起支付

# ── AC-4 微信支付｜IMP-6｜REQ-2 ─────────────────
Feature: 微信支付
  Scenario: 预支付成功
    Given 订单 O 处于 101 且用户已绑定 openid
    When  U 调用 POST /wx/order/prepay（orderId=O）
    Then  返回 errno=0 与微信支付参数（JSAPI）
    And   H5 场景调用 /wx/order/h5pay 返回 MWEB 支付跳转参数

  Scenario: 状态不符拦截
    Given 订单 O 已是 201（已付款）
    When  U 再次调用 prepay
    Then  返回 errno=725（订单状态不支持支付）

# ── AC-5 支付回调幂等｜IMP-6｜REQ-2 ─────────────────
  Scenario: 回调成功且幂等
    Given 订单 O 处于 101，微信回调携带 returnCode/resultCode 成功且金额一致
    When  微信回调 POST /wx/order/pay-notify
    Then  订单置 201，移除超时取消任务，团购记录置进行中
    When  微信重复发送同一回调
    Then  订单仍为 201，不重复处理（幂等）

  Scenario: 金额不一致拒绝
    Given 回调金额 ≠ 订单应付金额
    When  微信回调
    Then  订单状态不变，回调处理失败

# ── AC-6 用户取消订单｜IMP-3｜REQ-4 ─────────────────
  Scenario: 未付款取消
    Given 订单 O 处于 101
    When  U 调用 POST /wx/order/cancel（orderId=O）
    Then  订单置 102，库存按明细恢复，已核销优惠券返还为可用

  Scenario: 已付款订单不可取消
    Given 订单 O 处于 201
    When  U 调用 cancel
    Then  返回错误，订单状态不变

# ── AC-7 确认收货｜IMP-2｜REQ-6 ─────────────────
  Scenario: 确认收货
    Given 订单 O 处于 301（已发货）
    When  U 调用 POST /wx/order/confirm（orderId=O）
    Then  订单置 401，记录 confirmTime

# ── AC-8 订单删除｜IMP-2｜REQ-7 ─────────────────
  Scenario: 仅终态可删
    Given 订单 O 处于 102/103/203/401/402 之一
    When  U 调用 POST /wx/order/delete
    Then  订单及关联售后记录逻辑删除，列表不再展示
    Given 订单 O 处于 101/201/301 等非终态
    When  U 调用 delete
    Then  返回错误

# ── AC-9 订单评价｜IMP-2, IMP-4｜REQ-8 ─────────────────
Feature: 订单评价
  Scenario: 窗口内评价成功
    Given 订单 O 处于 401/402 且 confirmTime 距今 ≤ 7 天，订单商品 comment=0
    When  U 提交评价（star 0~5、内容、可选图片）
    Then  评价入库并展示于商品详情评论区

  Scenario: 已评价拦截
    Given 订单商品 comment ≠ 0
    When  U 再次提交评价
    Then  返回 errno=726

  Scenario: 超期拦截
    Given confirmTime 距今 > 7 天（每日任务已将其置 comment=-1）
    When  U 提交评价
    Then  返回 errno=727

# ── AC-10 订单列表与可执行操作｜IMP-2｜REQ-5 ─────────────────
  Scenario: 状态决定可执行操作
    When  U 查询订单列表/详情
    Then  每单返回 handleOption：
      | 订单状态 | 可执行操作 |
      | 101 | 取消、支付 |
      | 102/103/203 | 删除 |
      | 201 | 申请退款 |
      | 301 | 确认收货 |
      | 401/402 | 删除、评价、再次购买、申请售后 |

# ── AC-11 超时自动化｜IMP-3, IMP-4｜REQ-9, REQ-10, REQ-11 ─────────────────
Feature: 订单超时自动化
  Scenario: 30 分钟未付自动取消
    Given 订单 O 处于 101 且 30 分钟（可配置）未支付
    When  超时任务触发
    Then  订单置 103，库存恢复、优惠券返还

  Scenario: 服务重启任务不丢
    Given 下单后服务重启
    When  启动完成
    Then  启动补偿重建未支付订单的超时任务，到期仍执行取消

  Scenario: 7 天自动确认收货
    Given 订单 O 处于 301 且 shipTime 早于当前时间 7 天
    When  每日定时任务（默认 3 点）执行
    Then  订单置 402

  Scenario: 7 天评价窗口关闭
    Given 订单 O 处于 401/402 且 confirmTime 早于 7 天前
    When  每日定时任务（默认 4 点）执行
    Then  订单商品评价标记置为过期（-1），不可再评价

# ── AC-12 退款与售后｜IMP-5, IMP-7｜REQ-12, REQ-13 ─────────────────
Feature: 退款与售后
  Scenario: 未发货申请退款
    Given 订单 O 处于 201
    When  U 调用 POST /wx/order/refund（orderId=O）
    Then  订单置 202（退款申请中），运营邮箱收到通知

  Scenario: 已收货申请售后
    Given 订单 O 处于 401/402，无进行中售后（状态非 2/3）
    When  U 提交售后（type=0/1/2、amount ≤ actualPrice−freightPrice、reason 必填）
    Then  售后单创建为状态 1（申请中），订单 aftersaleStatus 同步
    And   同一订单已存在状态 2/3 的售后时再次申请返回 751

  Scenario: 取消售后
    Given 售后单处于状态 1
    When  U 调用售后取消
    Then  售后单置 5（用户取消）；非状态 1 取消返回 752

  Scenario: 售后进度跟踪
    When  U 查询售后列表/详情
    Then  可见状态流转（1 申请中 → 2 审核通过 → 3 退款成功 / 4 审核拒绝），类型 2（退货退款）退款成功时库存回补
```

## Example Mapping 收口（三 amigos 纪要）

- 黄卡（故事）：作为买家，我能下单必成、全程自助跟踪并自助完成评价与售后。
- 蓝卡（规则）：① 提交原子性；② 回调验签+金额一致+幂等；③ 30min/7d/7d 超时规则；④ 售后金额上限 actualPrice−freightPrice；⑤ 一订单一条有效售后。
- 绿卡（例子）：库存不足回滚、重复回调幂等、726 已评、727 超期、751 重复售后。
- 红卡（问题）：多实例部署时内存超时队列方案；售后无时间限制合理性（USM §7）。
