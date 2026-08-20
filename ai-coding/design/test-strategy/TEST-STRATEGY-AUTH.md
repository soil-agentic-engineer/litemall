## 元信息（meta）

```yaml
id: TEST-STRATEGY-AUTH
title: 用户认证与账户（AUTH）测试策略与门禁阈值草案
status: draft
phase: Design
owner: qa-auth
related_docs:
  - ai-coding/specs/task-specs/auth/README.md
  - ai-coding/specs/AC-AUTH-001.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-ALL.md
last_updated: 2026-08-20
```

# 用户认证与账户（AUTH）测试策略与门禁阈值草案

> **作者**：QA（C，草案）；**阈值最终设定**：Tech Lead + QA 共定（不可委托 ③）。

## 测试分级占比（草案）

- 单元测试(unit): 70% | 集成(integration): 20% | 端到端(e2e): 10%
- AUTH 是越权防护（⑤）的信任根，JWT 生成/校验、验证码、密码重置需重点单测（占 unit 大头），并配 1 条 e2e 验证登录态贯穿后续链路。

## 门禁阈值草案（待共定后写入 Harness）

- 覆盖率(coverage): ≥ 80%
- 变异分(mutation / PITest): ≥ 60%
- 安全: 0 高危 (0 high)，且越权用例（未登录/伪造 token/token 过期）须 100% 通过

## 测试数据方案

| 实体 | ID 段 | 用途 |
|---|---|---|
| 用户 | 900001~900010 | 正常/匿名/换绑占用等场景 |
| 验证码记录 | 970001~970002 | 有效/过期验证码 |

- 验证码、密码重置令牌走影子库，禁止触发真实短信/邮件。
- 换绑手机号"恰好 1 人占用"缺陷（待澄清项）需预埋用例锁定现状行为。

## 关键测试关注点（按 TASK）

- **TASK-AUTH-001 微信登录与登录态**：静默注册幂等（同 openid 多次登录不新建用户）、JWT 签发与过期校验、未登录访问受保护接口返回 501、伪造/篡改 token 拒绝。
- **TASK-AUTH-002 注册与匿名升级**：匿名账号升级为注册账号的字段迁移、重复注册冲突处理。
- **TASK-AUTH-003 验证码/密码重置/资料安全**：验证码频率限制与过期、密码重置令牌单次性、资料修改越权防护。

## 共定记录

- [ ] Tech Lead 已确认阈值
- [ ] QA 已确认阈值
- 最终阈值见 Harness 配置（落位 `scripts/` 与 `Jenkinsfile`，由 Dev+TL 维护 ⑩）
