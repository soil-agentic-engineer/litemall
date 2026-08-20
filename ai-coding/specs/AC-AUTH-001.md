## 元信息（meta）

```yaml
id: AC-AUTH-001
title: 验收标准集：用户认证与账户
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - PRD-AUTH-001.md
  - task-specs/auth/TASK-AUTH-001.yaml
last_updated: 2026-08-20
```

# 验收标准集（acceptance_criteria）：用户认证与账户

> **红线（不可委托 ①）**：逐条由 PM/PO 撰写（R），SME 审语义（C）、QA 审可测性（C）。
> 写法：BDD / Given-When-Then / Gherkin。依据 `doc/sdie/spec/acceptance-criteria.template.md`。
> 所有 AC 基于现有接口契约：统一响应 `{errno, errmsg, data}`，登录态请求头 `X-Litemall-Token`。

## AC 清单（Gherkin）

```gherkin
# ── AC-1 微信首次登录（静默注册）｜IMP-1｜REQ-1 ─────────────────
Feature: 微信登录
  Scenario: 全新 openid 首次登录自动注册
    Given 微信开放平台对合法 code 返回全新的 openid 与 sessionKey
    When  客户端以该 code 调用 POST /wx/auth/login_by_weixin
    Then  系统创建用户（username=openid、userLevel=0、status=0）
    And   通过注册优惠券流程为该用户发放优惠券
    And   返回 errno=0 且 data 含 token（有效期 2 小时）与 userInfo

  Scenario: 微信接口异常时明确报错
    Given code 无效或微信接口网络异常
    When  客户端调用 POST /wx/auth/login_by_weixin
    Then  返回 errno=-1（错误），且不创建任何用户记录

# ── AC-2 微信重复登录（会话续期）｜IMP-1｜REQ-2 ─────────────────
  Scenario: 老用户重复登录
    Given openid 对应的用户已存在
    When  客户端以新 code 调用 login_by_weixin
    Then  系统更新该用户的 sessionKey、lastLoginTime、lastLoginIp
    And   返回 errno=0 且 data 含新 token

# ── AC-3 账号密码登录｜IMP-1｜REQ-3 ─────────────────
Feature: 账号密码登录
  Scenario: 登录成功
    Given 用户 U 已注册且密码为 P（BCrypt 存储）
    When  U 以正确账号密码调用 POST /wx/auth/login
    Then  返回 errno=0 且 data 含 token 与 userInfo（nickName=username）
    And   更新 lastLoginTime/lastLoginIp

  Scenario: 账号不存在或密码错误
    Given 用户名 X 不存在，或用户 U 输入错误密码
    When  调用 POST /wx/auth/login
    Then  返回 errno=700，errmsg 为"账号不存在"或"账号密码不对"

# ── AC-4 注册校验链｜IMP-2｜REQ-4 ─────────────────
Feature: 账号注册
  Scenario: 各非法输入被对应错误码拦截
    Given 注册接口 POST /wx/auth/register
    When  username 已被注册
    Then  返回 errno=704"用户名已注册"
    When  mobile 已被注册
    Then  返回 errno=705"手机号已注册"
    When  mobile 不符合手机号格式
    Then  返回 errno=707"手机号格式不正确"
    When  code 与缓存验证码不匹配或已过期
    Then  返回 errno=703"验证码错误"
    When  任一必填项为空
    Then  返回 errno=401"参数不对"

  Scenario: 注册成功
    Given 用户名/手机号均未占用且验证码正确
    When  提交注册
    Then  密码以 BCrypt 加密存储，发放注册优惠券，返回 token

# ── AC-5 匿名账号升级｜IMP-2｜REQ-5 ─────────────────
  Scenario: 匿名账号升级为正式账号
    Given 微信匿名用户（username=password=openid）已产生购物车数据
    When  该用户以 wxCode + 用户名/密码/手机号/短信验证码调用注册接口
    Then  升级后 userId 不变，购物车/订单/收藏全部保留
    And   返回 errno=0 与新 token

  Scenario: openid 已绑定正式账号时拒绝重复绑定
    Given openid 对应用户的 username 或 password 不等于 openid
    When  再次以该 wxCode 注册
    Then  返回 errno=709"openid已绑定账号"

# ── AC-6 短信验证码｜IMP-5｜REQ-6 ─────────────────
Feature: 短信验证码
  Scenario: 1 分钟频控
    Given 手机号 M 在 1 分钟内已成功请求过验证码
    When  再次请求 POST /wx/auth/regCaptcha（mobile=M）
    Then  返回 errno=702"验证码未超时1分钟，不能发送"

  Scenario: 短信服务未配置
    Given 系统未配置短信通道
    When  请求验证码
    Then  返回 errno=701"小程序后台验证码服务不支持"

  Scenario: 验证码为 6 位数字且 1 分钟内有效
    When  首次请求验证码成功
    Then  缓存中存在 6 位数字验证码，60 秒内校验有效，过期后校验返回 703

# ── AC-7 密码重置｜IMP-3｜REQ-7 ─────────────────
Feature: 密码重置
  Scenario: 自助重置成功
    Given 手机号 M 已注册且验证码正确
    When  调用 POST /wx/auth/reset（新密码+M+code）
    Then  新密码 BCrypt 加密后更新，返回 errno=0
    And   不返回 token（重置后须重新登录）

  Scenario: 手机号未注册
    Given 手机号 M 未注册
    When  调用 reset
    Then  返回 errno=706"手机号未注册"

# ── AC-8 换绑手机号｜IMP-3｜REQ-8 ─────────────────
  Scenario: 换绑成功
    Given 登录用户提供正确当前密码与新手机号的正确验证码
    When  调用 POST /wx/auth/resetPhone
    Then  user.mobile 更新为新手机号，返回 errno=0

  Scenario: 新手机号被多人占用时拦截
    Given 新手机号已被 2 个以上账号注册
    When  调用 resetPhone
    Then  返回 errno=705"手机号已注册"
    # 备注：现状"恰好1人占用"不拦截，属已知缺陷，见 PRD §7，待 PM 拍板

# ── AC-9 个人资料修改｜IMP-1｜REQ-10 ─────────────────
  Scenario: 修改资料
    Given 用户已登录
    When  调用 POST /wx/auth/profile 传入 avatar/gender/nickname 任一子集
    Then  仅更新传入的字段（空值跳过不覆盖），返回 errno=0

# ── AC-10 登录态与未登录拦截｜IMP-1｜REQ-11 ─────────────────
Feature: 登录态
  Scenario: token 有效
    Given 请求携带 2 小时内签发的 X-Litemall-Token
    When  调用需登录接口（如 GET /wx/auth/info）
    Then  返回 errno=0 与该用户 nickName/avatar/gender/mobile

  Scenario: token 缺失/过期
    Given 请求未携带 token 或 token 已过期
    When  调用需登录接口
    Then  返回 errno=501"请登录"
```

## Example Mapping 收口（三 amigos 纪要）

- 黄卡（故事）：作为微信用户，我能零门槛登录并在日后无损升级为正式账号。
- 蓝卡（规则）：① 验证码 1 分钟频控；② 用户名/手机号唯一；③ 匿名判别 username=password=openid；④ 密码 BCrypt。
- 绿卡（例子）：702 频控、709 重复绑定、501 未登录、BCrypt 比对失败 700。
- 红卡（问题）：换绑手机号单人占用不拦截是否本期修复（见 USM §7）。
