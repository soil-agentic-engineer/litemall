## 元信息（meta）

```yaml
id: TEST-STRATEGY-USER
title: 用户中心（USER）测试策略与门禁阈值草案
status: draft
phase: Design
owner: qa-user
related_docs:
  - ai-coding/specs/task-specs/user/README.md
  - ai-coding/specs/AC-USER-001.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-ALL.md
last_updated: 2026-08-20
```

# 用户中心（USER）测试策略与门禁阈值草案

> **作者**：QA（C，草案）；**阈值最终设定**：Tech Lead + QA 共定（不可委托 ③）。

## 测试分级占比（草案）

- 单元测试(unit): 70% | 集成(integration): 20% | 端到端(e2e): 10%
- 地址默认唯一与越权防护重点单测；地址被 ORDER 依赖，需 1 条 e2e 串联。

## 门禁阈值草案（待共定后写入 Harness）

- 覆盖率(coverage): ≥ 80%
- 变异分(mutation / PITest): ≥ 60%
- 安全: 0 高危 (0 high)，地址越权访问（访问他人地址）须 100% 拒绝

## 测试数据方案

| 实体 | ID 段 | 用途 |
|---|---|---|
| 用户 | 900011~900020 | 多用户越权场景（与 AUTH 900xxx 共用段） |
| 地址 | 960001~960020 | 默认/非默认/他人地址（与 CART 960xxx 共用） |
| 收藏 | 962001~962010 | 收藏项 |
| 足迹 | 963001~963010 | 足迹项 |

- 与 ORDER（下单依赖地址 960xxx）、CATALOG（足迹写入）共用段。

## 关键测试关注点（按 TASK）

- **TASK-USER-001 地址管理**：默认地址唯一性（设新默认自动取消旧默认）、越权访问/修改他人地址（⑤ 红线）、增删改查边界。
- **TASK-USER-002 收藏/足迹/反馈/主页**：关联对象已删除容错（待澄清项，预埋锁定现状）、反馈无频控防刷量（待澄清项，预埋锁定现状）、个人主页聚合。

## 共定记录

- [ ] Tech Lead 已确认阈值
- [ ] QA 已确认阈值
- 最终阈值见 Harness 配置（落位 `scripts/` 与 `Jenkinsfile`，由 Dev+TL 维护 ⑩）
