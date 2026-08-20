## 元信息（meta）

```yaml
id: USM-AUTH-001
title: 用户故事地图：用户认证与账户
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - ../PRD-AUTH-001.md
last_updated: 2026-08-20
```

# 用户故事地图：用户认证与账户

> 方法论：User Story Mapping（Jeff Patton）。四层结构见 `doc/sdie/spec/user-story-map.template.md`。
> RACI：PM/PO = A；Dev = R（协助梳理）；SME / Tech Lead = C。
> 每条 story 须 trace 至 PRD §4 的 Impact（IMP-x）。

## 1. 用户画像（Personas / 角色）

| 角色 | 一句话描述 | 核心诉求 |
|---|---|---|
| 匿名买家 | 首次打开小程序的微信用户 | 零门槛直接逛、直接买 |
| 正式账号买家 | 已完成注册（用户名+密码+手机号）的用户 | 账号安全、找回密码、多端登录 |
| off-stage：微信开放平台 | 提供 jscode2session 身份服务 | code 即时换取 openid/sessionKey |
| off-stage：短信服务商 | 提供验证码下发通道 | 按需下发、不滥用 |

## 2. 主干（Backbone，左→右时序）

| 活动 ID | activity（主干活动） | step（用户任务，关键步骤） |
|---|---|---|
| ACT-AUTH-1 | 进入商城（登录） | 微信授权登录 / 老用户自动登录 |
| ACT-AUTH-2 | 建立正式账号 | 手机号注册 / 匿名账号升级 / 账号密码登录 |
| ACT-AUTH-3 | 守护账号安全 | 获取验证码 / 重置密码 / 换绑手机号 |
| ACT-AUTH-4 | 维护个人资料 | 修改头像昵称 / 退出登录 |

## 3. 任务（Tasks）：每个活动下的关键步骤

- **ACT-AUTH-1 · 进入商城（登录）**
  - `TASK-AUTH-1.1` 微信授权登录（首次）
  - `TASK-AUTH-1.2` 重复登录会话续期
- **ACT-AUTH-2 · 建立正式账号**
  - `TASK-AUTH-2.1` 手机号+验证码注册
  - `TASK-AUTH-2.2` 微信匿名账号升级为正式账号
  - `TASK-AUTH-2.3` 账号密码登录
- **ACT-AUTH-3 · 守护账号安全**
  - `TASK-AUTH-3.1` 获取短信验证码
  - `TASK-AUTH-3.2` 忘记密码自助重置
  - `TASK-AUTH-3.3` 换绑手机号
- **ACT-AUTH-4 · 维护个人资料**
  - `TASK-AUTH-4.1` 修改个人资料
  - `TASK-AUTH-4.2` 退出登录

## 4. 细节（Details）：用户故事（Stories）与纵向优先级

| story ID | story（卡片正面短语） | priority | backbone 挂接（activity/step） | impact（PRD §4） | 主任务 |
|---|---|---|---|---|---|
| STORY-AUTH-1.1.1 | 首次微信登录静默注册 | P0 | 进入商城 / 微信授权登录 | IMP-1 | TASK-AUTH-1.1 |
| STORY-AUTH-1.1.2 | 注册即发优惠券 | P1 | 进入商城 / 微信授权登录 | IMP-1 | TASK-AUTH-1.1 |
| STORY-AUTH-1.2.1 | 老用户自动登录 | P0 | 进入商城 / 重复登录会话续期 | IMP-1 | TASK-AUTH-1.2 |
| STORY-AUTH-2.1.1 | 手机号注册正式账号 | P0 | 建立正式账号 / 手机号+验证码注册 | IMP-2 | TASK-AUTH-2.1 |
| STORY-AUTH-2.2.1 | 匿名账号升级（数据无损） | P1 | 建立正式账号 / 匿名账号升级 | IMP-2 | TASK-AUTH-2.2 |
| STORY-AUTH-2.3.1 | 账号密码登录 | P0 | 建立正式账号 / 账号密码登录 | IMP-1 | TASK-AUTH-2.3 |
| STORY-AUTH-3.1.1 | 收短信验证码 | P0 | 守护账号安全 / 获取短信验证码 | IMP-5 | TASK-AUTH-3.1 |
| STORY-AUTH-3.2.1 | 忘记密码自助重置 | P0 | 守护账号安全 / 忘记密码自助重置 | IMP-3 | TASK-AUTH-3.2 |
| STORY-AUTH-3.3.1 | 换绑手机号 | P2 | 守护账号安全 / 换绑手机号 | IMP-3 | TASK-AUTH-3.3 |
| STORY-AUTH-3.3.2 | 微信授权绑定手机号 | P2 | 守护账号安全 / 换绑手机号 | IMP-2 | TASK-AUTH-3.3 |
| STORY-AUTH-4.1.1 | 修改头像/昵称/性别 | P1 | 维护个人资料 / 修改个人资料 | IMP-1 | TASK-AUTH-4.1 |
| STORY-AUTH-4.2.1 | 退出登录 | P1 | 维护个人资料 / 退出登录 | IMP-1 | TASK-AUTH-4.2 |

**卡片背面详情（全量）**

> 按 `doc/sdie/spec/user-story-map.template.md` 卡片背面模板（who/what/why + 主任务/跨任务关联 + 验收标准）逐条记录；验收标准与 `AC-AUTH-001.md` 对应。

```
STORY-AUTH-1.1.1 首次微信登录静默注册
角色（who）：匿名买家
想要（what）：打开小程序即完成登录
以便（why / 价值）：零注册门槛直接浏览与下单
主任务：TASK-AUTH-1.1｜跨任务关联：TASK-AUTH-2.2（匿名升级依赖此账号）
验收标准：
- 给定 全新 openid 的合法微信 code，当 调用 login_by_weixin，则 创建用户（username=openid）并发放注册优惠券，返回 2 小时 JWT token（AC-1）

STORY-AUTH-1.1.2 注册即发优惠券
角色（who）：匿名买家
想要（what）：注册成功即收到欢迎券
以便（why / 价值）：首单有实惠，提升注册转化
主任务：TASK-AUTH-1.1｜跨任务关联：TASK-PROMO-1.1（券资产进入 PROMO 域）
验收标准：
- 给定 全新用户注册成功（静默或正式），当 注册流程完成，则 assignForRegister 发放注册优惠券且可在我的券中查到（AC-1/AC-4）

STORY-AUTH-1.2.1 老用户自动登录
角色（who）：回头客买家
想要（what）：再次打开小程序免登录直接用
以便（why / 价值）：无感续期不中断购物流程
主任务：TASK-AUTH-1.2｜跨任务关联：TASK-AUTH-3.3（sessionKey 新鲜度支撑手机号解密）
验收标准：
- 给定 openid 对应的用户已存在，当 携新 code 调用 login_by_weixin，则 更新 sessionKey/lastLoginTime/lastLoginIp 并返回新 token（AC-2）

STORY-AUTH-2.1.1 手机号注册正式账号
角色（who）：匿名买家
想要（what）：用用户名+密码+手机号注册正式账号
以便（why / 价值）：跨设备保有账号资产
主任务：TASK-AUTH-2.1｜跨任务关联：TASK-AUTH-3.1（注册依赖验证码）
验收标准：
- 给定 用户名/手机号未占用且验证码正确，当 提交注册，则 密码 BCrypt 存储并直接返回 token；任一校验失败返回 704/705/707/703（AC-4）

STORY-AUTH-2.2.1 匿名账号升级（数据无损）
角色（who）：已产生购物数据的匿名买家
想要（what）：匿名账号升级为正式账号
以便（why / 价值）：购物车/订单/收藏无缝保留
主任务：TASK-AUTH-2.2｜跨任务关联：TASK-AUTH-1.1（依赖匿名账号存在）
验收标准：
- 给定 匿名用户（username=password=openid）携带 wxCode 注册，当 升级完成，则 userId 不变且历史数据全保留；openid 已绑定正式账号返回 709（AC-5）

STORY-AUTH-2.3.1 账号密码登录
角色（who）：正式账号买家（H5 端）
想要（what）：用账号密码登录
以便（why / 价值）：非微信渠道也能购物
主任务：TASK-AUTH-2.3｜跨任务关联：—
验收标准：
- 给定 正确账密，当 调用 login，则 返回 token 并更新登录信息；账号不存在或密码错误返回 700（AC-3）

STORY-AUTH-3.1.1 收短信验证码
角色（who）：买家
想要（what）：注册/找回密码时收到验证码
以便（why / 价值）：证明手机号归属，保障账号安全
主任务：TASK-AUTH-3.1｜跨任务关联：TASK-AUTH-2.1/3.2/3.3（三处消费验证码）
验收标准：
- 给定 手机号 1 分钟内已请求过，当 再次请求，则 返回 702；验证码为 6 位数字且 1 分钟内有效（AC-6）

STORY-AUTH-3.2.1 忘记密码自助重置
角色（who）：忘记密码的买家
想要（what）：手机号+验证码自助重置密码
以便（why / 价值）：不依赖客服人工找回
主任务：TASK-AUTH-3.2｜跨任务关联：TASK-AUTH-3.1
验收标准：
- 给定 手机号已注册且验证码正确，当 调用 reset，则 新密码 BCrypt 更新且不返回 token；手机号未注册返回 706（AC-7）

STORY-AUTH-3.3.1 换绑手机号
角色（who）：更换手机号的买家
想要（what）：验证身份后换绑新手机号
以便（why / 价值）：手机号变更不丢账号
主任务：TASK-AUTH-3.3｜跨任务关联：TASK-AUTH-3.1
验收标准：
- 给定 当前密码正确且新号验证码正确，当 调用 resetPhone，则 mobile 更新；新号被多人占用返回 705（AC-8）

STORY-AUTH-3.3.2 微信授权绑定手机号
角色（who）：微信买家
想要（what）：一键授权绑定微信手机号
以便（why / 价值）：免手动输入，提升绑定率
主任务：TASK-AUTH-3.3｜跨任务关联：TASK-AUTH-1.2（依赖 sessionKey 新鲜）
验收标准：
- 给定 登录态且 sessionKey 有效，当 调用 bindPhone（encryptedData+iv），则 解密出的手机号写入 user.mobile（AC-8）

STORY-AUTH-4.1.1 修改头像/昵称/性别
角色（who）：买家
想要（what）：随时修改个人资料
以便（why / 价值）：资料保持最新、个性化展示
主任务：TASK-AUTH-4.1｜跨任务关联：—
验收标准：
- 给定 登录用户，当 传入 avatar/gender/nickname 任一子集，则 仅更新传入字段（空值跳过）（AC-9）

STORY-AUTH-4.2.1 退出登录
角色（who）：共用设备的买家
想要（what）：退出当前设备登录
以便（why / 价值）：保护隐私
主任务：TASK-AUTH-4.2｜跨任务关联：—
验收标准：
- 给定 登录用户，当 调用 logout，则 返回 ok（客户端清除 token；服务端无状态）（AC-10）
```

## 5. 发布切片（Release slices）

### 5.1 Release 1 / MVP 切片（walking skeleton）

| 故事 ID | 故事标题 | 跨任务关联（其他任务） | 验收标准要点（卡片背面） |
|---|---|---|---|
| STORY-AUTH-1.1.1 | 首次微信登录静默注册 | — | 新 openid 静默建号+发券+返回 token |
| STORY-AUTH-1.2.1 | 老用户自动登录 | — | 更新 sessionKey/lastLogin 返回 token |
| STORY-AUTH-2.1.1 | 手机号注册正式账号 | TASK-AUTH-3.1 | 唯一性+验证码校验链全过 |
| STORY-AUTH-2.3.1 | 账号密码登录 | — | BCrypt 比对，成功更新登录信息 |
| STORY-AUTH-3.1.1 | 收短信验证码 | — | 6 位数字，1 分钟频控 702 |
| STORY-AUTH-3.2.1 | 忘记密码自助重置 | TASK-AUTH-3.1 | 验证码通过+手机号已注册 |
| STORY-AUTH-4.1.1 | 修改头像/昵称/性别 | — | 空值跳过不覆盖 |
| STORY-AUTH-4.2.1 | 退出登录 | — | 客户端清除 token，服务端 ok |

**切片说明**：覆盖"进入→注册→守护→资料"完整最小骨架，支持微信生态下单闭环（GOAL-1/GOAL-3）。

### 5.2 Release 2 切片（增强项）

| 故事 ID | 故事标题 | 跨任务关联（其他任务） | 验收标准要点（卡片背面） |
|---|---|---|---|
| STORY-AUTH-1.1.2 | 注册即发优惠券 | — | assignForRegister 发放成功 |
| STORY-AUTH-2.2.1 | 匿名账号升级（数据无损） | TASK-AUTH-1.1 | wxCode 定位匿名号，709 拦截重复绑定 |
| STORY-AUTH-3.3.1 | 换绑手机号 | TASK-AUTH-3.1 | 密码+验证码，705 拦占用 |
| STORY-AUTH-3.3.2 | 微信授权绑定手机号 | — | encryptedData 解密写入 mobile |

**切片说明**：在 MVP 上补全"匿名转正式（GOAL-2）"与手机号体系增强。

### 5.3 后续 / 待定切片

| 故事 ID | 故事标题 | 跨任务关联（其他任务） | 备注 |
|---|---|---|---|
| — | 图形验证码防轰炸 | — | deferred（PRD REQ-13，Won't） |

### 5.4 砍枝记录（跨切片日志）

- 暂无。

### 5.5 关联与依赖（ID 视图）

| 故事 ID | 主任务 | 跨任务关联（其他支持的任务） |
|---|---|---|
| STORY-AUTH-2.1.1 | TASK-AUTH-2.1 | TASK-AUTH-3.1 |
| STORY-AUTH-3.2.1 | TASK-AUTH-3.2 | TASK-AUTH-3.1 |
| STORY-AUTH-3.3.1 | TASK-AUTH-3.3 | TASK-AUTH-3.1 |

**依赖关系（跨项约束）**

| 依赖方（Depender） | 被依赖方（Dependee） | 依赖类型 | 说明 |
|---|---|---|---|
| STORY-AUTH-2.1.1 | STORY-AUTH-3.1.1 | 顺序前置 | 注册依赖验证码发送可用 |
| STORY-AUTH-3.2.1 | STORY-AUTH-3.1.1 | 顺序前置 | 重置密码依赖验证码 |
| STORY-AUTH-2.2.1 | STORY-AUTH-1.1.1 | 顺序前置 | 升级依赖匿名账号已存在 |
| STORY-AUTH-3.3.2 | STORY-AUTH-1.2.1 | 顺序前置 | 微信解密依赖 sessionKey 新鲜 |

## 6. 暂不做（Out-of-scope / deferred）

- `deferred`: [图形验证码防短信轰炸（REQ-13）, token 刷新机制, logout 服务端失效]

## 7. 待澄清问题（Open Questions）

- 换绑手机号"恰好 1 人占用"不拦截的现状缺陷，是否在本期修复？（PM + SME，Gate 1 前）
- 微信手机号绑定是否需增加占用校验？（SME，Gate 1 前）

---

## 版本历史

| 版本 | 日期 | 变更摘要 | 关联 ADR |
|------|------|----------|----------|
| 0.1.0 | 2026-08-20 | 初始 draft：四层结构 + MVP/R2 切片 + 依赖声明 | — |
| 0.1.1 | 2026-08-20 | MINOR：§4 故事表补 story ID 列；卡片背面详情由单个示例扩为全量 12 条 | — |
