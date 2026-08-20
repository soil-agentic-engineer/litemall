## 元信息（meta）

```yaml
id: USM-USER-001
title: 用户故事地图：用户中心（地址/收藏/足迹/反馈）
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - ../PRD-USER-001.md
last_updated: 2026-08-20
```

# 用户故事地图：用户中心（地址/收藏/足迹/反馈）

> 方法论：User Story Mapping（Jeff Patton）。RACI：PM/PO = A；Dev = R；SME / Tech Lead = C。
> 每条 story 须 trace 至 PRD-USER-001 §4 的 Impact（IMP-x）。

## 1. 用户画像（Personas / 角色）

| 角色 | 一句话描述 | 核心诉求 |
|---|---|---|
| 买家 | 有个人资产需要管理的用户 | 地址免重复填写、收藏足迹可回访 |
| 常购用户 | 高频下单用户 | 默认地址自动带出、待办角标清晰 |
| 运营人员 | 处理反馈的后台用户 | 反馈有留痕可跟进 |

## 2. 主干（Backbone，左→右时序）

| 活动 ID | activity（主干活动） | step（用户任务，关键步骤） |
|---|---|---|
| ACT-USER-1 | 管理收货地址 | 新增/编辑 / 设默认 / 删除 |
| ACT-USER-2 | 管理收藏 | 收藏商品/专题 / 取消收藏 / 查看收藏列表 |
| ACT-USER-3 | 回看足迹 | 浏览足迹 / 删除足迹 |
| ACT-USER-4 | 提意见 | 填写反馈提交 |
| ACT-USER-5 | 看个人主页 | 订单待办角标导航 |

## 3. 任务（Tasks）：每个活动下的关键步骤

- **ACT-USER-1 · 管理收货地址**
  - `TASK-USER-1.1` 地址新增/更新（默认唯一）
  - `TASK-USER-1.2` 地址查询/删除（归属校验）
- **ACT-USER-2 · 管理收藏**
  - `TASK-USER-2.1` 收藏切换
  - `TASK-USER-2.2` 收藏列表
- **ACT-USER-3 · 回看足迹**
  - `TASK-USER-3.1` 足迹列表/删除
- **ACT-USER-4 · 提意见**
  - `TASK-USER-4.1` 反馈提交
- **ACT-USER-5 · 看个人主页**
  - `TASK-USER-5.1` 订单状态统计

## 4. 细节（Details）：用户故事（Stories）与纵向优先级

| story ID | story（卡片正面短语） | priority | backbone 挂接 | impact（PRD §4） | 主任务 |
|---|---|---|---|---|---|
| STORY-USER-1.1.1 | 地址一次维护处处复用 | P0 | 管理收货地址 / 新增编辑 | IMP-1 | TASK-USER-1.1 |
| STORY-USER-1.1.2 | 默认地址自动带出 | P0 | 管理收货地址 / 设默认 | IMP-1 | TASK-USER-1.1 |
| STORY-USER-1.2.1 | 他人地址看不了 | P0 | 管理收货地址 / 查询删除 | IMP-5 | TASK-USER-1.2 |
| STORY-USER-2.1.1 | 一键收藏好物 | P0 | 管理收藏 / 收藏切换 | IMP-2 | TASK-USER-2.1 |
| STORY-USER-2.2.1 | 收藏列表随时翻 | P1 | 管理收藏 / 收藏列表 | IMP-2 | TASK-USER-2.2 |
| STORY-USER-3.1.1 | 逛过的好物自动留痕 | P1 | 回看足迹 / 浏览足迹 | IMP-2 | TASK-USER-3.1 |
| STORY-USER-3.1.2 | 足迹可删 | P2 | 回看足迹 / 删除足迹 | IMP-2 | TASK-USER-3.1 |
| STORY-USER-4.1.1 | 意见直达官方 | P1 | 提意见 / 反馈提交 | IMP-3 | TASK-USER-4.1 |
| STORY-USER-5.1.1 | 待办角标一屏导航 | P0 | 看个人主页 / 订单状态统计 | IMP-4 | TASK-USER-5.1 |

**卡片背面详情（全量）**

> 按 `doc/sdie/spec/user-story-map.template.md` 卡片背面模板（who/what/why + 主任务/跨任务关联 + 验收标准）逐条记录；验收标准与 `AC-USER-001.md` 对应。

```
STORY-USER-1.1.1 地址一次维护处处复用
角色（who）：买家
想要（what）：收货地址一次录入、处处复用
以便（why / 价值）：下单不再重复填写
主任务：TASK-USER-1.1｜跨任务关联：TASK-ORDER-1.1（下单消费地址簿）
验收标准：
- 给定 登录用户传入合法地址（必填齐备、tel 手机号格式），当 调用 save（id 空），则 创建地址且归属当前用户（AC-2）

STORY-USER-1.1.2 默认地址自动带出
角色（who）：常购用户
想要（what）：设一个默认地址，下单时自动带出
以便（why / 价值）：高频下单不重复选择
主任务：TASK-USER-1.1｜跨任务关联：—
验收标准：
- 给定 用户已有地址 A（默认）、地址 B，当 将 B 设为默认，则 A 的默认标志被重置，B 为唯一默认地址（AC-2）

STORY-USER-1.2.1 他人地址看不了
角色（who）：买家（安全诉求）
想要（what）：我的地址只有我能看/改/删
以便（why / 价值）：隐私不被越权访问
主任务：TASK-USER-1.2｜跨任务关联：—
验收标准：
- 给定 地址 A 属于用户甲，当 用户乙查询/更新/删除 A，则 一律返回 402（AC-1/2/3）

STORY-USER-2.1.1 一键收藏好物
角色（who）：买家
想要（what）：看到好物一键收藏/取消
以便（why / 价值）：心动商品不迷路
主任务：TASK-USER-2.1｜跨任务关联：TASK-CATALOG-4.1（详情页收藏状态展示）
验收标准：
- 给定 用户未收藏商品 G，当 调用 addordelete（type=0, valueId=G），则 生成收藏记录；再次调用则取消（幂等切换）（AC-5）

STORY-USER-2.2.1 收藏列表随时翻
角色（who）：买家
想要（what）：收藏的商品/专题分页浏览
以便（why / 价值）：回访决策有据
主任务：TASK-USER-2.2｜跨任务关联：—
验收标准：
- 给定 用户有商品与专题收藏，当 调用 list（type=0/1，分页），则 返回对应类型收藏及实时商品信息（AC-4）

STORY-USER-3.1.1 逛过的好物自动留痕
角色（who）：买家
想要（what）：浏览过的商品自动留痕可回看
以便（why / 价值）：回头再考虑不用重新找
主任务：TASK-USER-3.1｜跨任务关联：TASK-CATALOG-5.1（足迹写入源在商品详情）
验收标准：
- 给定 登录用户浏览商品详情，当 详情页加载完成，则 足迹列表出现该商品（实时价格/图片）（AC-6）

STORY-USER-3.1.2 足迹可删
角色（who）：买家
想要（what）：删除不想留的足迹
以便（why / 价值）：足迹列表保持干净
主任务：TASK-USER-3.1｜跨任务关联：—
验收标准：
- 给定 足迹 F 属于当前用户，当 调用 delete（id=F），则 删除成功；他人足迹返回 402（AC-6）

STORY-USER-4.1.1 意见直达官方
角色（who）：买家
想要（what）：提交意见反馈直达运营后台
以便（why / 价值）：诉求有出口，形成处理闭环
主任务：TASK-USER-4.1｜跨任务关联：—
验收标准：
- 给定 登录用户提交合法反馈（content/feedType 非空、mobile 格式合法），当 调用 submit，则 反馈入库（服务端填充 userId/username、status=1）（AC-7）

STORY-USER-5.1.1 待办角标一屏导航
角色（who）：常购用户
想要（what）：个人主页一屏看四类订单待办
以便（why / 价值）：回访购物不遗漏待办
主任务：TASK-USER-5.1｜跨任务关联：TASK-ORDER-3.1（订单状态为统计源）
验收标准：
- 给定 用户有各状态订单，当 调用 /wx/user/index，则 返回 unpaid/unship/unrecv/uncomment 四角标（uncomment 按待评商品件数累计）（AC-8）
```

## 5. 发布切片（Release slices）

### 5.1 Release 1 / MVP 切片（walking skeleton）

| 故事 ID | 故事标题 | 跨任务关联（其他任务） | 验收标准要点（卡片背面） |
|---|---|---|---|
| STORY-USER-1.1.1 | 地址一次维护处处复用 | — | 新增/更新二合一，校验齐备 |
| STORY-USER-1.1.2 | 默认地址自动带出 | — | resetDefault 保证唯一默认 |
| STORY-USER-1.2.1 | 他人地址看不了 | — | userId+id 联合查询，越权 402 |
| STORY-USER-2.1.1 | 一键收藏好物 | — | 幂等切换（有则删无则加） |
| STORY-USER-5.1.1 | 待办角标一屏导航 | — | 四类订单统计准确 |

**切片说明**：覆盖"地址→收藏→个人主页"回访闭环主干（GOAL-1/GOAL-2/GOAL-3 主路径）。

### 5.2 Release 2 切片（增强项）

| 故事 ID | 故事标题 | 跨任务关联（其他任务） | 验收标准要点（卡片背面） |
|---|---|---|---|
| STORY-USER-2.2.1 | 收藏列表随时翻 | — | 商品/专题两类、分页、排序白名单 |
| STORY-USER-3.1.1 | 逛过的好物自动留痕 | TASK-CATALOG-5.1 | 商品信息实时关联 |
| STORY-USER-3.1.2 | 足迹可删 | — | 双重归属校验后删除 |
| STORY-USER-4.1.1 | 意见直达官方 | — | 校验链+服务端填充 userId/username |

**切片说明**：补全资产浏览面与反馈通道。

### 5.3 后续 / 待定切片

| 故事 ID | 故事标题 | 跨任务关联 | 备注 |
|---|---|---|---|
| — | 足迹批量删除 | — | deferred（REQ-9，Won't） |

### 5.4 砍枝记录（跨切片日志）

- 暂无。

### 5.5 关联与依赖（ID 视图）

| 故事 ID | 主任务 | 跨任务关联（其他支持的任务） |
|---|---|---|
| STORY-USER-1.1.1 | TASK-USER-1.1 | TASK-ORDER-1.1（下单消费地址簿） |
| STORY-USER-3.1.1 | TASK-USER-3.1 | TASK-CATALOG-5.1（足迹写入源） |
| STORY-USER-5.1.1 | TASK-USER-5.1 | TASK-ORDER-3.1（订单状态为统计源） |

**依赖关系（跨项约束）**

| 依赖方（Depender） | 被依赖方（Dependee） | 依赖类型 | 说明 |
|---|---|---|---|
| STORY-USER-1.1.1 | STORY-ORDER-1.1.1 | 顺序前置 | 下单地址来自地址簿 |
| STORY-USER-3.1.1 | STORY-CATALOG-5.1.1 | 顺序前置 | 足迹列表数据由详情浏览写入 |
| STORY-USER-5.1.1 | STORY-ORDER-3.1.1 | 增强依赖 | 角标统计依赖订单状态 |

## 6. 暂不做（Out-of-scope / deferred）

- `deferred`: [足迹批量删除, 地址导入导出, 收藏夹分组, 反馈回复通知] 

## 7. 待澄清问题（Open Questions）

- 收藏列表关联对象已删除时的空指针容错方案（Design 阶段确认）。
- 反馈无频控是否会被刷量？（PM + 安全，Gate 1 前）

---

## 版本历史

| 版本 | 日期 | 变更摘要 | 关联 ADR |
|------|------|----------|----------|
| 0.1.0 | 2026-08-20 | 初始 draft：四层结构 + 五活动主干 + MVP/R2 切片 + 依赖声明 | — |
| 0.1.1 | 2026-08-20 | MINOR：§4 故事表补 story ID 列；卡片背面详情由单个示例扩为全量 9 条 | — |
