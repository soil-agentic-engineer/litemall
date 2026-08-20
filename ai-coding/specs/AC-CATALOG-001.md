## 元信息（meta）

```yaml
id: AC-CATALOG-001
title: 验收标准集：商品目录与搜索
status: draft
phase: Spec
owner: PM/PO
related_docs:
  - PRD-CATALOG-001.md
  - task-specs/catalog/TASK-CATALOG-001.yaml
last_updated: 2026-08-20
```

# 验收标准集（acceptance_criteria）：商品目录与搜索

> **红线（不可委托 ①）**：逐条由 PM/PO 撰写（R），SME 审语义（C）、QA 审可测性（C）。
> 写法：BDD / Gherkin。分页约定：page 默认 1、limit 默认 10（帮助中心参数名为 size）。

```gherkin
# ── AC-1 首页聚合｜IMP-1, IMP-4｜REQ-1 ─────────────────
Feature: 首页
  Scenario: 九板块一次返回
    When  调用 GET /wx/home/index
    Then  返回 errno=0，data 含：banner（轮播广告）、channel（分类频道）、couponList（登录=可用券前 3 / 未登录=可领券前 3）、newGoodsList、hotGoodsList、brandList、topicList、grouponList（前 5）、floorGoodsList（一级分类楼层及商品）
    And   各板块条数符合系统配置上限

  Scenario: 缓存命中与清除
    Given 首页已被访问过（缓存已加载）
    When  再次调用 /wx/home/index
    Then  直接返回缓存数据
    When  调用 GET /wx/home/cache（key=litemall_cache）
    Then  缓存清除，下次访问重新聚合

# ── AC-2 分类导航｜IMP-1｜REQ-2 ─────────────────
Feature: 分类导航
  Scenario: 一级分类进入
    Given 一级分类 L1 含二级分类 [A, B]
    When  调用 GET /wx/goods/category（id=L1）
    Then  返回 currentCategory（默认 A）、parentCategory（L1 自身）、brotherCategory（L1 的二级分类列表）
  Scenario: 二级分类进入
    Given 二级分类 A 属于 L1
    When  调用 category（id=A）
    Then  parentCategory=L1，brotherCategory=L1 下全部二级分类

# ── AC-3 商品列表筛选与排序｜IMP-1｜REQ-3 ─────────────────
Feature: 商品列表
  Scenario: 多条件组合筛选
    Given 分类 C 下有在售商品若干（含新品与非新品）
    When  调用 GET /wx/goods/list（categoryId=C, isNew=true, keyword=K, brandId=B）
    Then  仅返回同时满足全部条件且 is_on_sale=1、未删除的商品
    And   keyword 匹配 name 或 keywords 字段
    And   返回 filterCategoryList（结果涉及的二级分类，供二次筛选）

  Scenario: 排序白名单校验
    When  传入 sort 不在 {add_time, retail_price, name} 或 order 不在 {asc, desc}
    Then  参数校验失败（白名单外拒绝）

  Scenario: 分页
    When  不传 page/limit
    Then  默认 page=1、limit=10，返回 {list, total, page, limit, pages}

# ── AC-4 搜索页｜IMP-3｜REQ-4 ─────────────────
Feature: 搜索页
  Scenario: 登录用户搜索页
    Given 用户 U 已登录且有历史搜索记录
    When  调用 GET /wx/search/index
    Then  返回 defaultKeyword（默认词）、hotKeywordList（热门词）、historyKeywordList（U 的历史词）
  Scenario: 未登录搜索页
    Given 未登录
    When  调用 /wx/search/index
    Then  historyKeywordList 为空数组（不报错）

  Scenario: 清空历史
    Given 用户 U 已登录且有历史记录
    When  调用 POST /wx/search/clearhistory
    Then  历史记录清空，返回 errno=0；未登录调用返回 501

# ── AC-5 关键词联想｜IMP-1, IMP-3｜REQ-4 ─────────────────
  Scenario: 输入联想
    When  调用 GET /wx/search/helper（keyword="米"，page/limit 分页）
    Then  返回系统关键词中以"米"开头的联想词数组

# ── AC-6 搜索历史自动记录｜IMP-3｜REQ-5 ─────────────────
  Scenario: 登录搜索留痕
    Given 用户 U 已登录
    When  U 调用 /wx/goods/list（keyword=K 非空）
    Then  K 写入 U 的搜索历史
  Scenario: 未登录不留痕
    Given 未登录
    When  调用 /wx/goods/list（keyword=K）
    Then  不写历史，接口正常返回

# ── AC-7 商品详情聚合｜IMP-2｜REQ-6 ─────────────────
Feature: 商品详情
  Scenario: 详情完整聚合
    Given 商品 G 在售且配置完整（规格/SKU/参数/品牌/上线中团购规则/评论）
    When  调用 GET /wx/goods/detail（id=G）
    Then  返回 info（含富文本/gallery/counterPrice/retailPrice/shareUrl）、specificationList（按规格名分组）、productList（SKU 含 price/number/specifications/url）、attribute、brand（brandId=0 时为空对象）、groupon（仅 status=0 上线中规则）、comment（count+前 2 条含昵称头像）、issue（前 4 条常见问题）、userHasCollect（登录态）、share（分享图配置）

  Scenario: 下架商品详情仍可访问
    Given 商品 G 已下架（is_on_sale=0）但未删除
    When  调用 detail（id=G）
    Then  仍返回详情（不校验在售，仅过滤已删除），SKU 库存以 number 透出

# ── AC-8 详情足迹与收藏状态｜IMP-2｜REQ-7 ─────────────────
  Scenario: 登录浏览留足迹
    Given 用户 U 已登录
    When  U 打开商品详情
    Then  异步写入足迹表（不阻塞详情响应）
  Scenario: 收藏状态返回
    Given U 已收藏商品 G
    When  U 打开 G 详情
    Then  userHasCollect=1；未收藏/未登录为 0

# ── AC-9 评论统计与列表｜IMP-2｜REQ-8 ─────────────────
Feature: 商品评论
  Scenario: 评论统计
    When  调用 GET /wx/comment/count（type=0, valueId=G）
    Then  返回 allCount（全部）与 hasPicCount（有图）
  Scenario: 评论列表与有图筛选
    When  调用 GET /wx/comment/list（type=0, valueId=G, showType=0/1, 分页）
    Then  showType=0 返回全部评论；showType=1 仅返回有图评论
    And   每条含 addTime/content/adminContent/picList/star/userInfo（昵称头像）

# ── AC-10 评论发布｜IMP-2｜REQ-9 ─────────────────
  Scenario: 发布成功
    Given 用户已登录，评论 content 非空、star 0~5、type=0（商品且存在）/1（专题且存在）
    When  调用 POST /wx/comment/post
    Then  评论入库并返回完整评论对象；hasPicture 为空/false 时图片数组置空
  Scenario: 非法输入拦截
    Given content 为空、star 缺失或超 0~5、type 非 0/1、valueId 对应商品/专题不存在
    When  调用 post
    Then  分别返回 401/402；未登录返回 501

# ── AC-11 品牌与专题｜IMP-1｜REQ-10, REQ-11 ─────────────────
Feature: 品牌与专题
  Scenario: 品牌列表与详情
    When  调用 GET /wx/brand/list（分页/排序）与 /wx/brand/detail（id）
    Then  列表按分页返回品牌；id 不存在时 detail 返回 402
  Scenario: 专题详情
    When  调用 GET /wx/topic/detail（id）
    Then  返回专题信息、关联商品列表、userHasCollect（登录态）
    And   /wx/topic/related（id）返回 4 条相关专题

# ── AC-12 帮助中心｜IMP-2｜REQ-12 ─────────────────
  Scenario: 常见问题检索
    When  调用 GET /wx/issue/list（question 可选模糊检索，page/size 分页）
    Then  返回匹配的常见问题列表
```

## Example Mapping 收口（三 amigos 纪要）

- 黄卡（故事）：作为买家，我能在 3 步内找到商品并在详情页一次看全决策信息。
- 蓝卡（规则）：① 列表仅展示在售；② 详情不过滤在售；③ 排序白名单；④ 评论 star 0~5、type 0/1；⑤ 团购信息仅上线中。
- 绿卡（例子）：showType=1 仅有图、下架详情仍可看、白名单外排序拒绝。
- 红卡（问题）：首页缓存手动清除的运营接受度；通用评论发布无购买校验（USM-CATALOG §7）。
