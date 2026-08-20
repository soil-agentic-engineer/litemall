## 元信息（meta）

```yaml
id: TEST-STRATEGY-CATALOG
title: 商品目录与搜索（CATALOG）测试策略与门禁阈值草案
status: draft
phase: Design
owner: qa-catalog
related_docs:
  - ai-coding/specs/task-specs/catalog/README.md
  - ai-coding/specs/AC-CATALOG-001.md
  - ai-coding/design/test-strategy/TEST-STRATEGY-ALL.md
last_updated: 2026-08-20
```

# 商品目录与搜索（CATALOG）测试策略与门禁阈值草案

> **作者**：QA（C，草案）；**阈值最终设定**：Tech Lead + QA 共定（不可委托 ③）。

## 测试分级占比（草案）

- 单元测试(unit): 65% | 集成(integration): 25% | 端到端(e2e): 10%
- 首页聚合缓存（TASK-CATALOG-001）、分类/搜索（TASK-CATALOG-002）偏集成与缓存行为验证，集成占比上浮。

## 门禁阈值草案（待共定后写入 Harness）

- 覆盖率(coverage): ≥ 80%
- 变异分(mutation / PITest): ≥ 60%
- 安全: 0 高危 (0 high)

## 测试数据方案

| 实体 | ID 段 | 用途 |
|---|---|---|
| 商品 | 910001~910020 | 在售/下架/低价/多分类 |
| 分类 | 980001~980010 | 一级/二级分类 |
| 品牌 | 981001~981010 | 品牌聚合 |
| 评论 | 982001~982010 | 有/无购买校验场景 |

## 关键测试关注点（按 TASK）

- **TASK-CATALOG-001 首页聚合与缓存**：缓存命中/失效语义、运营变更延迟（待澄清项：仅手动清除是否接受）、空数据兜底。
- **TASK-CATALOG-002 分类/搜索/联想**：搜索关键词边界、空结果、联想词、筛选组合。
- **TASK-CATALOG-003 详情聚合与足迹**：SKU 规格聚合完整性、足迹写入（依赖 AUTH 登录态）。
- **TASK-CATALOG-004 评论/品牌/专题/帮助**：评论发布无购买资格校验（待澄清项，需预埋用例锁定现状）；品牌/专题聚合。

## 共定记录

- [ ] Tech Lead 已确认阈值
- [ ] QA 已确认阈值
- 最终阈值见 Harness 配置（落位 `scripts/` 与 `Jenkinsfile`，由 Dev+TL 维护 ⑩）
