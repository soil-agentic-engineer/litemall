## 元信息（meta）

```yaml
id: USM-CATALOG-001
title: 用户故事地图：商品目录与搜索
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - ../PRD-CATALOG-001.md
last_updated: 2026-08-20
```

# 用户故事地图：商品目录与搜索

> 方法论：User Story Mapping（Jeff Patton）。RACI：PM/PO = A；Dev = R；SME / Tech Lead = C。
> 每条 story 须 trace 至 PRD-CATALOG-001 §4 的 Impact（IMP-x）。

## 1. 用户画像（Personas / 角色）

| 角色 | 一句话描述 | 核心诉求 |
|---|---|---|
| 目标明确型买家 | 带着具体商品需求来的用户 | 搜索直达、快进快出 |
| 闲逛型买家 | 无明确需求的浏览用户 | 首页种草、专题/品牌导购 |
| 未登录浏览者 | 尚未登录的访客 | 免登录逛全站（个人数据除外） |
| 运营人员 | 配置运营位的后台用户 | 配置即生效、缓存可控 |

## 2. 主干（Backbone，左→右时序）

| 活动 ID | activity（主干活动） | step（用户任务，关键步骤） |
|---|---|---|
| ACT-CATALOG-1 | 逛首页 | 看 banner/频道/新品热卖/团购/楼层 |
| ACT-CATALOG-2 | 找商品 | 分类导航 / 关键词搜索 / 品牌专区 / 专题导购 |
| ACT-CATALOG-3 | 筛选比较 | 多条件筛选 / 排序 / 二级分类聚合 |
| ACT-CATALOG-4 | 看商品详情 | 看 SKU 规格 / 看评论 / 看团购与参数 |
| ACT-CATALOG-5 | 留下痕迹 | 足迹自动记录 / 发表评论 |
| ACT-CATALOG-6 | 求助答疑 | 查常见问题 |

## 3. 任务（Tasks）：每个活动下的关键步骤

- **ACT-CATALOG-1 · 逛首页**
  - `TASK-CATALOG-1.1` 首页聚合加载（缓存）
  - `TASK-CATALOG-1.2` 商城介绍
- **ACT-CATALOG-2 · 找商品**
  - `TASK-CATALOG-2.1` 分类导航（L1/L2）
  - `TASK-CATALOG-2.2` 关键词搜索（默认/热门/历史/联想）
  - `TASK-CATALOG-2.3` 品牌专区
  - `TASK-CATALOG-2.4` 专题导购
- **ACT-CATALOG-3 · 筛选比较**
  - `TASK-CATALOG-3.1` 商品列表筛选与排序
- **ACT-CATALOG-4 · 看商品详情**
  - `TASK-CATALOG-4.1` 商品详情聚合（SKU/规格/参数/品牌/团购）
  - `TASK-CATALOG-4.2` 评论浏览与发布
- **ACT-CATALOG-5 · 留下痕迹**
  - `TASK-CATALOG-5.1` 足迹异步记录
- **ACT-CATALOG-6 · 求助答疑**
  - `TASK-CATALOG-6.1` 帮助中心（常见问题检索）

## 4. 细节（Details）：用户故事（Stories）与纵向优先级

| story ID | story（卡片正面短语） | priority | backbone 挂接 | impact（PRD §4） | 主任务 |
|---|---|---|---|---|---|
| STORY-CATALOG-1.1.1 | 首页一屏看全商城 | P0 | 逛首页 / 首页聚合加载 | IMP-1, IMP-4 | TASK-CATALOG-1.1 |
| STORY-CATALOG-1.1.2 | 首页秒开（缓存） | P1 | 逛首页 / 首页聚合加载 | IMP-4 | TASK-CATALOG-1.1 |
| STORY-CATALOG-2.1.1 | 分类树逐步下钻 | P0 | 找商品 / 分类导航 | IMP-1 | TASK-CATALOG-2.1 |
| STORY-CATALOG-2.2.1 | 搜索词即输即联 | P0 | 找商品 / 关键词搜索 | IMP-1, IMP-3 | TASK-CATALOG-2.2 |
| STORY-CATALOG-2.2.2 | 历史词热门词直达 | P1 | 找商品 / 关键词搜索 | IMP-3 | TASK-CATALOG-2.2 |
| STORY-CATALOG-2.3.1 | 品牌专区逛大牌 | P2 | 找商品 / 品牌专区 | IMP-1 | TASK-CATALOG-2.3 |
| STORY-CATALOG-2.4.1 | 专题种草清单 | P2 | 找商品 / 专题导购 | IMP-1 | TASK-CATALOG-2.4 |
| STORY-CATALOG-3.1.1 | 多条件筛选+排序 | P0 | 筛选比较 / 商品列表筛选与排序 | IMP-1 | TASK-CATALOG-3.1 |
| STORY-CATALOG-3.1.2 | 二级分类再聚焦 | P1 | 筛选比较 / 商品列表筛选与排序 | IMP-1 | TASK-CATALOG-3.1 |
| STORY-CATALOG-4.1.1 | SKU 规格价量齐全 | P0 | 看商品详情 / 商品详情聚合 | IMP-2 | TASK-CATALOG-4.1 |
| STORY-CATALOG-4.1.2 | 详情页看团购价 | P1 | 看商品详情 / 商品详情聚合 | IMP-2 | TASK-CATALOG-4.1 |
| STORY-CATALOG-4.2.1 | 评论帮我做决定 | P0 | 看商品详情 / 评论浏览与发布 | IMP-2 | TASK-CATALOG-4.2 |
| STORY-CATALOG-4.2.2 | 晒图评论优先看 | P1 | 看商品详情 / 评论浏览与发布 | IMP-2 | TASK-CATALOG-4.2 |
| STORY-CATALOG-4.2.3 | 我也能发表评论 | P2 | 看商品详情 / 评论浏览与发布 | IMP-2 | TASK-CATALOG-4.2 |
| STORY-CATALOG-5.1.1 | 逛过的自动记足迹 | P1 | 留下痕迹 / 足迹异步记录 | IMP-2 | TASK-CATALOG-5.1 |
| STORY-CATALOG-6.1.1 | 常见问题自助查 | P2 | 求助答疑 / 查常见问题 | IMP-2 | TASK-CATALOG-6.1 |

**卡片背面详情（全量）**

> 按 `doc/sdie/spec/user-story-map.template.md` 卡片背面模板（who/what/why + 主任务/跨任务关联 + 验收标准）逐条记录；验收标准与 `AC-CATALOG-001.md` 对应。

```
STORY-CATALOG-1.1.1 首页一屏看全商城
角色（who）：闲逛型买家
想要（what）：一屏看到商城全部重点板块
以便（why / 价值）：不迷路，快速进入感兴趣的分区
主任务：TASK-CATALOG-1.1｜跨任务关联：—
验收标准：
- 给定 商城配置齐备，当 调用 /wx/home/index，则 一次返回 9 板块（banner/频道/券位/新品/热卖/品牌/专题/团购/楼层）（AC-1）

STORY-CATALOG-1.1.2 首页秒开（缓存）
角色（who）：买家
想要（what）：首页二次打开秒出
以便（why / 价值）：不因加载慢而流失
主任务：TASK-CATALOG-1.1｜跨任务关联：—
验收标准：
- 给定 首页已被访问（缓存加载），当 再次访问，则 直接命中缓存；调 cache（key=litemall_cache）可清除（AC-1）

STORY-CATALOG-2.1.1 分类树逐步下钻
角色（who）：目标明确型买家
想要（what）：按分类逐级下钻找商品
以便（why / 价值）：不依赖搜索也能精确找货
主任务：TASK-CATALOG-2.1｜跨任务关联：TASK-CATALOG-3.1（分类进入列表）
验收标准：
- 给定 一级分类 L1 含二级 [A,B]，当 查询 category（id=L1），则 返回 current（默认 A）/parent/brother（AC-2）

STORY-CATALOG-2.2.1 搜索词即输即联
角色（who）：目标明确型买家
想要（what）：输入部分关键词即出联想
以便（why / 价值）：少打字快触达
主任务：TASK-CATALOG-2.2｜跨任务关联：TASK-CATALOG-3.1（关键词进入列表）
验收标准：
- 给定 输入"米"，当 调用 helper，则 返回以"米"开头的联想词数组（AC-5）

STORY-CATALOG-2.2.2 历史词热门词直达
角色（who）：回头买家
想要（what）：搜索页直接点历史词/热门词
以便（why / 价值）：越搜越快
主任务：TASK-CATALOG-2.2｜跨任务关联：—
验收标准：
- 给定 登录用户有历史记录，当 打开搜索页，则 返回默认词+热门词+历史词；未登录历史为空；clearhistory 清空（AC-4/AC-6）

STORY-CATALOG-2.3.1 品牌专区逛大牌
角色（who）：品牌偏好买家
想要（what）：按品牌浏览与查看品牌详情
以便（why / 价值）：认牌购买有入口
主任务：TASK-CATALOG-2.3｜跨任务关联：—
验收标准：
- 给定 品牌存在，当 调用 brand/list（分页）与 detail（id），则 返回品牌列表与详情；不存在返回 402（AC-11）

STORY-CATALOG-2.4.1 专题种草清单
角色（who）：闲逛型买家
想要（what）：看专题清单与专题内商品
以便（why / 价值）：内容化导购帮我选
主任务：TASK-CATALOG-2.4｜跨任务关联：—
验收标准：
- 给定 专题存在且关联商品，当 调用 topic/detail，则 返回专题+关联商品+收藏状态；related 返回 4 条相关专题（AC-11）

STORY-CATALOG-3.1.1 多条件筛选+排序
角色（who）：比较型买家
想要（what）：分类/品牌/关键词/新品/热卖组合筛选并排序
以便（why / 价值）：快速缩小选择范围
主任务：TASK-CATALOG-3.1｜跨任务关联：—
验收标准：
- 给定 各条件组合，当 调用 goods/list，则 仅返回在售且未删除的匹配商品；排序白名单外拒绝（AC-3）

STORY-CATALOG-3.1.2 二级分类再聚焦
角色（who）：比较型买家
想要（what）：筛选结果内按二级分类再聚焦
以便（why / 价值）：二次过滤不重来
主任务：TASK-CATALOG-3.1｜跨任务关联：—
验收标准：
- 给定 筛选结果涉及多个二级分类，当 返回列表，则 同时返回 filterCategoryList 供二次筛选（AC-3）

STORY-CATALOG-4.1.1 SKU 规格价量齐全
角色（who）：买家
想要（what）：详情页看到所选规格组合的实时价格与库存
以便（why / 价值）：不用加购/下单才知道有没有货、多少钱
主任务：TASK-CATALOG-4.1｜跨任务关联：TASK-CART-1.1（详情页是加购入口）
验收标准：
- 给定 商品含"颜色×规格"两组规格与对应 SKU，当 打开详情页，则 返回规格分组与 SKU 列表（价格/库存/图片）；下架商品详情仍可访问（AC-7）

STORY-CATALOG-4.1.2 详情页看团购价
角色（who）：团购买家
想要（what）：详情页看到该商品的团购活动
以便（why / 价值）：优惠信息先看见
主任务：TASK-CATALOG-4.1｜跨任务关联：TASK-PROMO-3.1（团购规则来源）
验收标准：
- 给定 商品有团购规则，当 打开详情页，则 groupon 仅返回上线中（status=0）规则（AC-7）

STORY-CATALOG-4.2.1 评论帮我做决定
角色（who）：决策谨慎买家
想要（what）：看到商品评论总数与内容
以便（why / 价值）：他人经验辅助决策
主任务：TASK-CATALOG-4.2｜跨任务关联：TASK-ORDER-4.1（订单评价写入同一数据）
验收标准：
- 给定 商品有评论，当 调用 count/list，则 返回 allCount/hasPicCount 与分页评论（含用户昵称头像）（AC-9）

STORY-CATALOG-4.2.2 晒图评论优先看
角色（who）：决策谨慎买家
想要（what）：优先看带图评价
以便（why / 价值）：实物更可信
主任务：TASK-CATALOG-4.2｜跨任务关联：—
验收标准：
- 给定 评价含图/无图各若干，当 list（showType=1），则 仅返回有图评论（AC-9）

STORY-CATALOG-4.2.3 我也能发表评论
角色（who）：买家
想要（what）：对商品/专题发表评价
以便（why / 价值）：分享体验参与社区
主任务：TASK-CATALOG-4.2｜跨任务关联：—
验收标准：
- 给定 登录且 content 非空、star 0~5、type 0/1，当 调用 post，则 评论入库；非法输入 401/402（AC-10）

STORY-CATALOG-5.1.1 逛过的自动记足迹
角色（who）：买家
想要（what）：浏览过的商品自动留痕
以便（why / 价值）：回头再看不用重新找
主任务：TASK-CATALOG-5.1｜跨任务关联：TASK-USER-3.1（足迹列表消费方）
验收标准：
- 给定 登录用户打开商品详情，当 详情返回，则 足迹异步写入（不阻塞响应）（AC-8）

STORY-CATALOG-6.1.1 常见问题自助查
角色（who）：买家
想要（what）：常见问题关键词检索
以便（why / 价值）：小问题自助解决，不求客服
主任务：TASK-CATALOG-6.1｜跨任务关联：—
验收标准：
- 给定 帮助中心有问题库，当 调用 /wx/issue/list（question 可选模糊、分页），则 返回匹配问题列表（AC-12）
```

## 5. 发布切片（Release slices）

### 5.1 Release 1 / MVP 切片（walking skeleton）

| 故事 ID | 故事标题 | 跨任务关联（其他任务） | 验收标准要点（卡片背面） |
|---|---|---|---|
| STORY-CATALOG-1.1.1 | 首页一屏看全商城 | — | 9 板块一次返回（banner/频道/券位/新品/热卖/品牌/专题/团购/楼层） |
| STORY-CATALOG-2.1.1 | 分类树逐步下钻 | — | L1/L2 导航，当前/父级/同级类目正确 |
| STORY-CATALOG-2.2.1 | 搜索词即输即联 | — | helper 联想返回关键词数组 |
| STORY-CATALOG-3.1.1 | 多条件筛选+排序 | — | 五条件可组合，排序白名单校验，仅展示在售 |
| STORY-CATALOG-4.1.1 | SKU 规格价量齐全 | TASK-CATALOG-5.1 | 聚合返回+规格分组+SKU 实时价量 |
| STORY-CATALOG-4.2.1 | 评论帮我做决定 | — | count（总/有图）+list（有图筛选） |

**切片说明**：覆盖"进店→找货→筛选→决策"最短逛买路径（GOAL-1/GOAL-2 主链路）。

### 5.2 Release 2 切片（增强项）

| 故事 ID | 故事标题 | 跨任务关联（其他任务） | 验收标准要点（卡片背面） |
|---|---|---|---|
| STORY-CATALOG-1.1.2 | 首页秒开（缓存） | — | 二次访问命中缓存；可按 key 清除 |
| STORY-CATALOG-2.2.2 | 历史词热门词直达 | — | 登录返回历史词，未登录为空；可清空 |
| STORY-CATALOG-2.3.1 | 品牌专区逛大牌 | — | 品牌分页列表+详情 |
| STORY-CATALOG-2.4.1 | 专题种草清单 | — | 专题详情含关联商品+收藏状态+相关专题 4 条 |
| STORY-CATALOG-3.1.2 | 二级分类再聚焦 | — | 列表返回 filterCategoryList 供二次筛选 |
| STORY-CATALOG-4.1.2 | 详情页看团购价 | — | 仅返回上线中（status=0）团购规则 |
| STORY-CATALOG-4.2.2 | 晒图评论优先看 | — | showType=1 仅含有图评论 |
| STORY-CATALOG-4.2.3 | 我也能发表评论 | — | star 0~5、type 0/1 校验 |
| STORY-CATALOG-5.1.1 | 逛过的自动记足迹 | — | 登录态异步写入足迹表 |
| STORY-CATALOG-1.2.1 | 商城介绍 | — | 名称/地址/电话/QQ/经纬度 |
| STORY-CATALOG-6.1.1 | 常见问题自助查 | — | question 模糊检索，size 分页 |

**切片说明**：补全效率（缓存/历史）、导购面（品牌/专题）与内容互动（发布/足迹）。

### 5.3 后续 / 待定切片

| 故事 ID | 故事标题 | 跨任务关联 | 备注 |
|---|---|---|---|
| — | 个性化推荐 | — | deferred（REQ-14，Won't） |

### 5.4 砍枝记录（跨切片日志）

- 暂无。

### 5.5 关联与依赖（ID 视图）

| 故事 ID | 主任务 | 跨任务关联（其他支持的任务） |
|---|---|---|
| STORY-CATALOG-4.1.1 | TASK-CATALOG-4.1 | TASK-CART-1.1（详情页是加购入口） |
| STORY-CATALOG-4.1.2 | TASK-CATALOG-4.1 | TASK-PROMO-3.1（团购规则展示） |
| STORY-CATALOG-4.2.1 | TASK-CATALOG-4.2 | TASK-ORDER-4.1（订单评价写入同一评论数据） |
| STORY-CATALOG-5.1.1 | TASK-CATALOG-5.1 | — |

**依赖关系（跨项约束）**

| 依赖方（Depender） | 被依赖方（Dependee） | 依赖类型 | 说明 |
|---|---|---|---|
| STORY-CATALOG-4.1.1 | STORY-CART-1.1.1 | 顺序前置 | 加购所需 goodsId/productId 来自详情 SKU |
| STORY-CATALOG-4.2.1 | STORY-ORDER-4.1.1 | 增强依赖 | 评论列表数据含订单评价内容 |
| STORY-CATALOG-4.1.2 | STORY-PROMO-3.1.1 | 增强依赖 | 详情团购信息依赖团购规则上线 |

## 6. 暂不做（Out-of-scope / deferred）

- `deferred`: [个性化推荐, 全文检索引擎, 评论点赞, 比价]

## 7. 待澄清问题（Open Questions）

- 首页缓存无自动失效机制（依赖手动清除），运营变更生效延迟是否可接受？（PM + 运营，Gate 1 前）
- 通用评论发布无购买资格校验（现状），是否收紧？（PM + SME，Gate 1 前）

---

## 版本历史

| 版本 | 日期 | 变更摘要 | 关联 ADR |
|------|------|----------|----------|
| 0.1.0 | 2026-08-20 | 初始 draft：四层结构 + 五活动主干 + MVP/R2 切片 + 依赖声明 | — |
| 0.1.1 | 2026-08-20 | MINOR：§4 故事表补 story ID 列；卡片背面详情全量化（16 条）；新增 ACT-CATALOG-6 求助答疑活动（常见问题故事自"评论"任务重挂 TASK-CATALOG-6.1） | — |
