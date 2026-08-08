---
id: DOC-SPECS-INDEX-001
title: Spec 阶段产出物包索引（团购功能）
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - PRD-groupon-001.md
  - story-map/groupon-story-map.md
  - acceptance-criteria/groupon-001-AC.md
  - task-specs/groupon-001-task.yaml
last_updated: 2026-08-06
---

# Spec 阶段产出物包（团购功能）

本目录是 SDIE **Spec 阶段**针对 litemall「团购（Groupon）功能」的完整产出物包，依据
`docs/spec/SDIE-Spec-Guide.md` §4 与 `docs/spec/README.md` 落地。

## 四类产出物与落位

| 产出物 | 文件 | RACI（A） | status |
|--------|------|-----------|--------|
| PRD（产品需求文档） | `PRD-groupon-001.md` | PM/PO（①） | baseline |
| 用户故事地图 | `story-map/groupon-story-map.md` | PM/PO | draft（已完成内容） |
| 验收标准集 `acceptance_criteria` | `acceptance-criteria/groupon-001-AC.md` | PM/PO（①） | draft（已完成内容） |
| 结构化任务规格 `TASK-*.yaml` | `task-specs/groupon-001-task.yaml` | PM/PO（Gate 1） | draft（已按 TASK-template.yaml 单文档结构产出，含 why/what/out 草稿 + agent_hint） |

## 状态与 Gate 1

- PRD 已置 `status: baseline`；故事地图、验收标准、任务规格内容均已补齐，待 PM 在 Gate 1 签批基线化。
- **Gate 1 准入前需完成**（依据 `SDIE-Spec-Guide.md` §1 检查清单）：
  1. 四类产物齐备且挂 frontmatter 七字段 ✅
  2. `AGENTS.md` 最新（本仓库尚缺，需补全）
  3. 验收可测（QA 作为 C 复核 `acceptance-criteria/groupon-001-AC.md`）
  4. 优先级已冻结（PRD §7 双维标注）
  5. 基线化完成（四份文件置 `baseline`）—— PRD 已 baseline，其余待 PM 签批

> 不可委托红线（①）：业务需求与验收语义拍板由 PM/SME 完成，Agent 仅补草稿。
> 本包为 AI 协作生成草稿，最终定稿与 Gate 1 签批须由产品负责人执行。
