## 元信息（meta）

```yaml
id: AC-USER-001
title: 验收标准集：用户中心（地址/收藏/足迹/反馈）
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - PRD-USER-001.md
  - task-specs/user/TASK-USER-001.yaml
last_updated: 2026-08-20
```

# 验收标准集（acceptance_criteria）：用户中心（地址/收藏/足迹/反馈）

> **红线（不可委托 ①）**：逐条由 PM/PO 撰写（R），SME 审语义（C）、QA 审可测性（C）。
> 写法：BDD / Gherkin。安全红线：一切个人数据按 userId 归属校验（IMP-5）。

```gherkin
# ── AC-1 地址查询与越权防护｜IMP-1, IMP-5｜REQ-1 ─────────────────
Feature: 收货地址
  Scenario: 地址列表与详情
    Given 用户 U 有 3 个地址
    When  U 调用 GET /wx/address/list（分页）与 GET /wx/address/detail（id）
    Then  列表返回 U 的全部地址（分页结构）；详情返回该地址完整实体

  Scenario: 越权访问他人地址被拦截
    Given 地址 A 属于用户甲
    When  用户乙调用 /wx/address/detail（id=A）
    Then  返回 errno=402（userId+id 联合查询不命中）

# ── AC-2 地址新增/更新与默认唯一｜IMP-1｜REQ-2 ─────────────────
  Scenario: 新增地址
    Given 登录用户 U 传入合法地址（name/tel 手机号格式/province/city/county/areaCode/addressDetail/isDefault 均非空）
    When  U 调用 POST /wx/address/save（id 为空）
    Then  创建地址且归属 U（前端注入的 id 被强制置空），返回地址 id

  Scenario: 设默认地址保持唯一
    Given U 已有默认地址 A
    When  U 将地址 B 保存为默认（isDefault=true）
    Then  A 的默认标志被重置，B 成为唯一默认地址

  Scenario: 更新他人地址被拦截
    Given 地址 A 属于用户甲
    When  用户乙携带 A 的 id 调用 save
    Then  返回 errno=402

  Scenario: 校验失败
    Given tel 非手机号格式或任一必填字段为空
    When  调用 save
    Then  返回 errno=401

# ── AC-3 地址删除｜IMP-1｜REQ-3 ─────────────────
  Scenario: 删除自己的地址
    Given 地址 A 属于 U
    When  U 调用 POST /wx/address/delete（id=A）
    Then  地址逻辑删除，列表不再展示
  Scenario: 删除他人地址被拦截
    Given 地址 A 属于用户甲
    When  用户乙调用 delete（id=A）
    Then  返回 errno=402

# ── AC-4 收藏列表｜IMP-2｜REQ-4 ─────────────────
Feature: 收藏
  Scenario: 商品收藏列表
    When  调用 GET /wx/collect/list（type=0, page/limit/sort/order）
    Then  返回收藏商品（name/brief/picUrl/retailPrice）分页列表
    And   sort 仅允许白名单（默认 add_time），order 仅 asc/desc
  Scenario: 专题收藏列表
    When  调用 /wx/collect/list（type=1）
    Then  返回收藏专题（title/price/picUrl）

# ── AC-5 收藏切换幂等｜IMP-2｜REQ-5 ─────────────────
  Scenario: 收藏与取消
    Given 用户 U 未收藏商品 G
    When  U 调用 POST /wx/collect/addordelete（type=0, valueId=G）
    Then  生成收藏记录，返回 errno=0
    When  U 再次调用同一请求
    Then  收藏记录被删除（取消收藏），返回 errno=0（同一接口幂等切换）

# ── AC-6 足迹列表与删除｜IMP-2, IMP-5｜REQ-6 ─────────────────
Feature: 足迹
  Scenario: 足迹列表
    Given U 有浏览足迹
    When  调用 GET /wx/footprint/list（page/limit）
    Then  返回足迹列表（goodsId/addTime/商品实时信息 name/brief/picUrl/retailPrice）
  Scenario: 删除自己的足迹
    When  U 调用 POST /wx/footprint/delete（id）
    Then  足迹删除，返回 errno=0
  Scenario: 删除他人足迹被拦截
    Given 足迹 F 属于用户甲
    When  用户乙调用 delete（id=F）
    Then  返回 errno=402（双重归属校验）

# ── AC-7 意见反馈提交｜IMP-3｜REQ-7 ─────────────────
  Scenario: 提交成功
    Given 登录用户 U 传入 content 非空、feedType 非空、mobile 为合法手机号、可选图片数组
    When  U 调用 POST /wx/feedback/submit
    Then  反馈入库（服务端填充 userId/username、status=1），返回 errno=0
    And   hasPicture 为空/false 时 picUrls 强制置空数组
  Scenario: 校验失败
    Given content/feedType 为空或 mobile 格式非法
    When  调用 submit
    Then  返回 errno=401

# ── AC-8 个人主页订单统计｜IMP-4｜REQ-8 ─────────────────
  Scenario: 四类角标准确
    Given U 有 1 单待付款、1 单已付款未发货、1 单已发货、1 单已收货且含 2 件未评价商品
    When  U 调用 GET /wx/user/index
    Then  返回 order.unpaid=1、unship=1、unrecv=1、uncomment=2（待评价按商品件数累计）
    And   仅统计未删除订单
```

## Example Mapping 收口（三 amigos 纪要）

- 黄卡（故事）：作为买家，我的地址/收藏/足迹由我独享独管。
- 蓝卡（规则）：① 一切查询带 userId 归属；② 默认地址先重置再写入；③ 收藏切换幂等；④ 反馈服务端填充身份。
- 绿卡（例子）：越权 402、双默认被重置、二次收藏即取消。
- 红卡（问题）：收藏关联对象已删除的容错；反馈频控（USM-USER §7）。
