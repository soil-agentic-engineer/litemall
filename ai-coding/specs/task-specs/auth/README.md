# AUTH 特性 Task Spec 索引

> Feature：用户认证与账户（PRD-AUTH-001 / AC-AUTH-001 / USM-AUTH-001）
> 状态机：draft → review → baseline；`baseline` + approval 非空 = 过 Gate 1。

| TASK ID | 标题 | status | 覆盖 REQ | 覆盖 AC | 优先级（KANO/MoSCoW） | 目标版本 |
|---|---|---|---|---|---|---|
| TASK-AUTH-001 | 微信登录与登录态管理 | draft | REQ-1, REQ-2, REQ-11, REQ-12 | AC-1, AC-2, AC-10 | Basic / Must | MVP (v1.0.0) |
| TASK-AUTH-002 | 账号注册与匿名账号升级 | draft | REQ-3, REQ-4, REQ-5 | AC-3, AC-4, AC-5 | Performance / Should | MVP (v1.0.0) |
| TASK-AUTH-003 | 验证码、密码重置与账户资料安全 | draft | REQ-6~REQ-10 | AC-6, AC-7, AC-8, AC-9 | Basic / Must | MVP (v1.0.0) |

**AC 覆盖核对**：AC-1~AC-10 全部被引用（无孤儿 AC）。

## 待澄清（阻断 baseline 的事项）

1. 换绑手机号"恰好 1 人占用"不拦截的现状缺陷是否本期修复（USM-AUTH-001 §7）。
