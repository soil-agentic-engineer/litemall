## 元信息（meta）

```yaml
id: PRD-AUTH-001
title: PRD：用户认证与账户
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - story-map/USM-AUTH-001.md
  - AC-AUTH-001.md
  - task-specs/auth/TASK-AUTH-001.yaml
last_updated: 2026-08-20
```

# PRD：用户认证与账户

> **RACI**：PM/PO = A/R（① 业务需求与验收语义拍板，不可委托）；SME / Tech Lead / QA = C；安全/红队、Reviewer = I。
> **Gate 1**：本 PRD 需 `status=baseline` 且经 PM 签 Gate 1、QA 复核验收可测，方可进入 Design。
> 正文结构依据 `doc/sdie/spec/prd.template.md`。

## 1. 背景与目标（Business Goal）

- **GOAL-1**（SMART）：微信用户从打开小程序到可下单的登录耗时 ≤ 30 秒（静默登录，无感知注册），登录环节转化率 ≥ 95%。
- **GOAL-2**（SMART）：匿名微信用户升级为正式账号（用户名+密码+手机号）时，购物车、订单、收藏等历史数据 100% 无损保留（升级前后 userId 不变）。
- **GOAL-3**（SMART）：账号安全事件（撞库、恶意短信轰炸）零发生：密码全部 BCrypt 加密存储，短信验证码 1 分钟内同手机号仅允许 1 条。

## 2. 范围（Scope）

- in_scope:
  - 微信登录（code 换 openid，首次静默注册并发放注册优惠券）
  - 账号密码登录
  - 账号注册（含微信匿名账号升级为正式账号）
  - 短信验证码发送与校验（注册、密码重置、换绑手机）
  - 密码重置（手机号 + 验证码找回）
  - 换绑手机号（密码 + 新手机号验证码）
  - 微信授权手机号绑定（encryptedData 解密）
  - 个人资料维护（头像/昵称/性别）
  - 登录态（JWT token，请求头 `X-Litemall-Token`）
- out_of_scope:
  - token 刷新机制（当前 2 小时过期后需重新登录，本期不做续期）
  - logout 服务端失效（JWT 无黑名单，本期不做）
  - 防短信轰炸的图形验证码/频控升级（当前仅 1 分钟单手机号限频）
  - 非微信渠道的第三方登录（Apple ID、支付宝等）

## 3. 用户与角色（Actors）

- 主要角色：买家（微信小程序用户，含匿名用户与正式账号用户）
- 次要角色：运营人员（通过管理后台配置短信开关、注册优惠券）
- off-stage：微信开放平台（jscode2session 接口）、短信服务商（验证码通道）

## 4. 行为影响（Impacts）

| IMP-x | Actor（来自 §3） | 当前行为 | 目标行为（Impact） | 关联 Goal（§1 编号） |
|---|---|---|---|---|
| IMP-1 | 买家 | 需手动填写账号密码注册后才能浏览下单 | 打开小程序即静默登录，无感知完成注册，直接浏览与下单 | GOAL-1 |
| IMP-2 | 买家 | 以游客身份加购的商品在注册后丢失 | 匿名升级为正式账号后购物车/订单/收藏全量保留 | GOAL-2 |
| IMP-3 | 买家 | 忘记密码后需联系客服人工找回 | 通过手机号+短信验证码自助重置密码 | GOAL-3 |
| IMP-4 | off-stage：微信开放平台 | — | 对合法 code 即时返回 openid/sessionKey，异常时系统明确报错 | GOAL-1 |
| IMP-5 | off-stage：短信服务商 | — | 1 分钟内同手机号仅接受 1 次验证码下发请求 | GOAL-3 |

### 4.1 Goal→Impact 校验矩阵（Gate 1 双向 trace 用）

| Goal \ Actor | 买家 | 运营人员 | 微信开放平台 | 短信服务商 |
|---|---|---|---|---|
| GOAL-1 | IMP-1 | — | IMP-4 | — |
| GOAL-2 | IMP-2 | — | — | — |
| GOAL-3 | IMP-3 | — | — | IMP-5 |

## 5. 用户故事地图摘要

- 见 `story-map/USM-AUTH-001.md`
- 每条 story 需标注其支撑的 Impact（IMP-x，来自 §4）。

## 6. 验收标准集

- 见 `AC-AUTH-001.md`
- 每条 AC 需 trace 至 §4 中至少一个 Impact（IMP-x）。

## 7. 非目标与假设（Non-goals / Assumptions）

- 非目标：不做记住密码、不做多端同时登录踢出、不做账号注销。
- 假设：
  - 微信小程序环境已配置合法 AppID/Secret，`jscode2session` 可用。
  - 短信服务为可插拔配置（未配置时验证码接口返回 701，属预期行为）。
  - 已知现状缺陷（本期明确接受、后续迭代修复，见 AC 备注）：
    - 微信匿名用户 `username=password=openid`（明文），以该约定判别匿名身份；
    - 换绑手机号时新手机号被"恰好 1 人"占用不拦截（仅拦多人占用）；
    - 微信手机号绑定不校验手机号是否已被其他账号占用。

## 8. 优先级（MoSCoW + KANO 双维标注）

| 功能条目 (ID) | KANO 类型 | MoSCoW 等级 | 判断理由 | 所属版本 | 对应 Impact |
|---|---|---|---|---|---|
| REQ-1 微信登录（首次静默注册 + 发注册优惠券） | Basic | Must | 小程序登录硬底线，缺则无法识别用户 | MVP (v1.0.0) | IMP-1 |
| REQ-2 微信重复登录（更新 sessionKey/登录信息） | Basic | Must | 解密微信手机号依赖 sessionKey 新鲜度 | MVP (v1.0.0) | IMP-1 |
| REQ-3 账号密码登录 | Basic | Must | 非微信渠道（轻商城 H5）登录基础 | MVP (v1.0.0) | IMP-1 |
| REQ-4 账号注册（用户名/手机号唯一性校验） | Basic | Must | 正式账号体系入口 | MVP (v1.0.0) | IMP-2 |
| REQ-5 微信匿名账号升级正式账号（709 拦截重复绑定） | Performance | Should | 提升匿名转正式率，数据无损 | MVP (v1.0.0) | IMP-2 |
| REQ-6 短信验证码（1 分钟频控，6 位数字） | Basic | Must | 注册/找回密码的安全前提 | MVP (v1.0.0) | IMP-3, IMP-5 |
| REQ-7 密码重置（手机号+验证码） | Basic | Must | 自助找回，否则客服成本高 | MVP (v1.0.0) | IMP-3 |
| REQ-8 换绑手机号 | Performance | Should | 换机号场景的账号保全 | v1.1.0 | IMP-3 |
| REQ-9 微信授权手机号绑定 | Performance | Should | 免手动输入，提升手机号绑定率 | v1.1.0 | IMP-2 |
| REQ-10 个人资料维护（头像/昵称/性别） | Basic | Must | 账号基础体验 | MVP (v1.0.0) | IMP-1 |
| REQ-11 登录态 JWT（2 小时有效，X-Litemall-Token） | Basic | Must | 全站接口登录态基础设施 | MVP (v1.0.0) | IMP-1 |
| REQ-12 退出登录（客户端清除 token） | Basic | Must | 基础账号操作 | MVP (v1.0.0) | IMP-1 |
| REQ-13 图形验证码防短信轰炸 | Indifferent | Won't | 当前流量下收益低，deferred | deferred | — |

---

## 版本历史

| 版本 | 日期 | 变更摘要 | 关联 ADR |
|------|------|----------|----------|
| 0.1.0 | 2026-08-20 | 初始 draft：基于 litemall-wx-api 现状梳理目标/范围/Impact/需求清单，待 PM/SME 评审 | — |
