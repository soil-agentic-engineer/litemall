## 元信息（meta）

```yaml
id: PRD-CATALOG-001
title: PRD：商品目录与搜索
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - story-map/USM-CATALOG-001.md
  - AC-CATALOG-001.md
  - task-specs/catalog/TASK-CATALOG-001.yaml
last_updated: 2026-08-20
```

# PRD：商品目录与搜索

> **RACI**：PM/PO = A/R（① 业务需求与验收语义拍板，不可委托）；SME / Tech Lead / QA = C；安全/红队、Reviewer = I。
> **Gate 1**：本 PRD 需 `status=baseline` 且经 PM 签 Gate 1、QA 复核验收可测，方可进入 Design。
> 正文结构依据 `doc/sdie/spec/prd.template.md`。

## 1. 背景与目标（Business Goal）

- **GOAL-1**（SMART）：用户 ≤ 3 步定位目标商品——首页频道/分类筛选/关键词搜索（含联想）/品牌/专题五入口全覆盖，搜索到商品详情点击 ≤ 2 次。
- **GOAL-2**（SMART）：商品详情决策信息完整度 100%——SKU 价格与库存、规格体系、商品参数、品牌、评论（含晒图统计）、团购信息、常见问题一页呈现，加购决策无需跳出。
- **GOAL-3**（SMART）：首页接口 P95 响应 ≤ 500ms——9 大板块并发聚合加载 + 结果缓存。

## 2. 范围（Scope）

- in_scope:
  - 首页聚合（banner 轮播、分类频道、优惠券位、新品首发、人气推荐、品牌制造商、专题精选、团购专区、分类楼层商品）+ 首页缓存与缓存清除 + 商城介绍
  - 分类的类目导航（L1/L2、当前/父级/同级类目）
  - 商品列表多条件筛选（分类/品牌/关键词/新品/热卖）+ 排序（白名单）+ 二级分类聚合筛选（filterCategoryList）
  - 搜索页（默认关键词、热门关键词、个人搜索历史、关键词联想、清空历史）、搜索历史自动记录
  - 商品详情聚合（商品信息、SKU 货品列表、规格分组、商品参数、品牌、上线中团购规则、评论统计与前 2 条、常见问题 4 条、收藏状态、分享配置）
  - 商品详情足迹异步记录
  - 评论：统计（总数/有图数）、列表（有图筛选）、发布（商品/专题两类，星级 0~5）
  - 品牌列表/详情；专题列表/详情（关联商品+收藏状态）/相关专题；帮助中心（常见问题检索）
- out_of_scope:
  - 全文检索引擎接入（当前为关键词 LIKE 匹配）
  - 评论审核流（管理端删除之外的内容治理）
  - 个性化推荐算法
  - 管理端的楼层/广告/关键词配置操作（属管理平台特性）

## 3. 用户与角色（Actors）

- 主要角色：买家（含未登录浏览者——可逛全站，仅收藏/历史等个人数据需登录）
- 次要角色：运营人员（配置广告位、楼层分类、热门关键词、新品/热卖标记）
- off-stage：无

## 4. 行为影响（Impacts）

| IMP-x | Actor（来自 §3） | 当前行为 | 目标行为（Impact） | 关联 Goal（§1 编号） |
|---|---|---|---|---|
| IMP-1 | 买家 | 只能逐页翻找商品 | 五入口直达：首页频道、分类筛选、关键词搜索+联想、品牌、专题 | GOAL-1 |
| IMP-2 | 买家 | 详情页信息不全需反复咨询 | SKU/规格/参数/评论/团购一页看全，看完即买 | GOAL-2 |
| IMP-3 | 买家 | 每次搜索重新输入关键词 | 历史词+热门词+输入联想，越搜越快 | GOAL-1 |
| IMP-4 | 买家 | 首页加载慢导致流失 | 板块并发聚合+缓存，秒开 | GOAL-3 |
| IMP-5 | 运营人员 | 运营位调整依赖开发 | 广告/楼层/关键词后台配置即全站生效 | GOAL-1, GOAL-3 |

### 4.1 Goal→Impact 校验矩阵（Gate 1 双向 trace 用）

| Goal \ Actor | 买家 | 运营人员 |
|---|---|---|
| GOAL-1 | IMP-1, IMP-3 | IMP-5 |
| GOAL-2 | IMP-2 | — |
| GOAL-3 | IMP-4 | IMP-5 |

## 5. 用户故事地图摘要

- 见 `story-map/USM-CATALOG-001.md`

## 6. 验收标准集

- 见 `AC-CATALOG-001.md`

## 7. 非目标与假设（Non-goals / Assumptions）

- 非目标：不做比价、不做浏览历史推荐、不做评论点赞。
- 假设：
  - 商品列表仅展示在售（is_on_sale=1）且未删除商品；商品详情不校验在售状态（下架商品详情仍可访问，库存以 SKU number 透出，下单时强校验）。
  - 首页各板块数量由系统配置控制（新品/热卖/品牌/专题条数、团购前 5、楼层分类数）。
  - 首页缓存由缓存管理器承载，运营变更后可通过缓存清除接口（key=litemall_cache）刷新；缓存未失效期间首页数据可能滞后。
  - 已知现状：通用评论发布接口（type=0 商品/1 专题）不校验购买资格；订单评价的资格校验（726/727）属 ORDER 特性。

## 8. 优先级（MoSCoW + KANO 双维标注）

| 功能条目 (ID) | KANO 类型 | MoSCoW 等级 | 判断理由 | 所属版本 | 对应 Impact |
|---|---|---|---|---|---|
| REQ-1 首页聚合（9 板块并发+缓存） | Performance | Must | 商城门面与流量分发核心 | MVP (v1.0.0) | IMP-1, IMP-4 |
| REQ-2 分类类目导航（L1/L2） | Basic | Must | 找货主干 | MVP (v1.0.0) | IMP-1 |
| REQ-3 商品列表多条件筛选+排序白名单 | Basic | Must | 找货主干 | MVP (v1.0.0) | IMP-1 |
| REQ-4 搜索页（默认/热门/历史/联想/清空） | Performance | Must | 找货效率引擎 | MVP (v1.0.0) | IMP-1, IMP-3 |
| REQ-5 搜索历史自动记录（登录态） | Performance | Should | 个性化基础 | MVP (v1.0.0) | IMP-3 |
| REQ-6 商品详情聚合（SKU/规格/参数/评论/团购） | Basic | Must | 转化决策页硬底线 | MVP (v1.0.0) | IMP-2 |
| REQ-7 详情足迹异步记录 | Performance | Should | 个人足迹数据源 | MVP (v1.0.0) | IMP-2 |
| REQ-8 评论统计与列表（有图筛选） | Performance | Must | 决策参考核心 | MVP (v1.0.0) | IMP-2 |
| REQ-9 评论发布（星级校验） | Performance | Should | 内容生态入口 | MVP (v1.0.0) | IMP-2 |
| REQ-10 品牌列表/详情 | Basic | Should | 品牌导购入口 | MVP (v1.0.0) | IMP-1 |
| REQ-11 专题列表/详情/相关专题 | Performance | Should | 内容化导购 | MVP (v1.0.0) | IMP-1 |
| REQ-12 帮助中心（常见问题检索） | Basic | Should | 自助答疑降客服量 | MVP (v1.0.0) | IMP-2 |
| REQ-13 商城介绍（名称/地址/联系方式/坐标） | Basic | Could | 门店信息展示 | v1.1.0 | IMP-1 |
| REQ-14 个性化推荐 | Excitement | Won't | 无算法基建，deferred | deferred | — |

---

## 版本历史

| 版本 | 日期 | 变更摘要 | 关联 ADR |
|------|------|----------|----------|
| 0.1.0 | 2026-08-20 | 初始 draft：基于 wx-api 商品域 9 个 Controller 现状梳理首页聚合/搜索/详情/评论需求清单 | — |
