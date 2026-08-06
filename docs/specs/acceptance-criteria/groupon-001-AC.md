# 验收标准：团购（Groupon）

> 关联：`PRD-groupon-001.md`、`story-map/groupon-story-map.md`。
> 每条 AC 含：唯一 ID、来源需求（REQ-x）、Given/When/Then、优先级、可测性标注（QA 复核可测 = ✅）。

---

## AC-01 后台创建团购规则（REQ-1, Must）
- **Given** 运营已登录后台且目标商品存在
- **When** 提交团购规则（goodsId, discount, discountMember, expireTime 均非空）
- **Then** 规则创建成功，`status=RULE_STATUS_ON`，并注册过期定时任务
- **可测性**：✅ 直接调用 `/admin/groupon/create` 校验返回与 DB 状态。

## AC-02 后台拒绝重复商品规则（REQ-1, Must）
- **Given** 某商品已存在生效团购规则
- **When** 再次以同一 goodsId 创建规则
- **Then** 返回 `GROUPON_GOODS_EXISTED`（"团购商品已经存在"），不写入
- **可测性**：✅ 重复调用 create 校验错误码。

## AC-03 后台编辑仅允许上线中规则（REQ-2, Must）
- **Given** 一条状态非 `RULE_STATUS_ON` 的规则
- **When** 调用 `/admin/groupon/update`
- **Then** 返回 `GROUPON_GOODS_OFFLINE`（"团购已经下线"）
- **可测性**：✅ 先下线再 update 校验。

## AC-04 后台查询与删除规则（REQ-2, Must）
- **Given** 存在若干团购规则
- **When** 调用 `/admin/groupon/list`（可按 goodsId 过滤）
- **Then** 返回分页规则列表
- **And When** 调用 `/admin/groupon/delete` 传 id
- **Then** 规则被删除（逻辑删除）
- **可测性**：✅ 标准 CRUD 校验。

## AC-05 后台查看活动记录与参团列表（REQ-3, Should）
- **Given** 存在开团记录及其参团子记录
- **When** 调用 `/admin/groupon/listRecord`
- **Then** 返回每条开团及对应 `subGroupons`、`rules`、`goods`
- **可测性**：✅ 校验返回结构含参团明细。

## AC-06 前台浏览团购规则与商品详情（REQ-4, Must）
- **Given** 存在上线中团购规则
- **When** 调用 `groupon/list` 与商品详情
- **Then** 返回规则列表，商品页展示团购价与 `discountMember`
- **可测性**：✅ 接口返回字段校验。

## AC-07 开团并创建团购活动（REQ-5, Must）
- **Given** 用户已登录且团购规则有效
- **When** 提交订单携带 `grouponRulesId`，不携带 `grouponLinkId`
- **Then** 订单创建成功，写入 groupon 记录 `grouponId=0`（团长），`status=STATUS_ON`
- **可测性**：✅ 下单后查 groupon 表校验 creator 与 grouponId。

## AC-08 参团加入他人团（REQ-6, Must）
- **Given** 存在团长开的团且人数未满
- **When** 另一用户提交订单携带 `grouponRulesId` 与 `grouponLinkId`（团长团 ID）
- **Then** 写入 groupon 记录 `grouponId=团长团ID`，`status=STATUS_ON`
- **可测性**：✅ 查参团记录校验关联。

## AC-09 拦截过期/下线规则下单（REQ-11, Must）
- **Given** 团购规则状态为 `RULE_STATUS_DOWN_EXPIRE` 或 `RULE_STATUS_DOWN_ADMIN`
- **When** 携带该 `grouponRulesId` 下单
- **Then** 分别返回 `GROUPON_EXPIRED` / `GROUPON_OFFLINE`
- **可测性**：✅ 直接置状态后下单校验错误码。

## AC-10 拦截人数已满（REQ-11, Must）
- **Given** 某团当前参团人数 `countGroupon >= discountMember - 1`
- **When** 新用户尝试参团
- **Then** 返回 `GROUPON_FULL`（"团购活动人数已满!"）
- **可测性**：✅ 灌入满员数据后下单校验。

## AC-11 拦截重复参团与参自己团（REQ-11, Must）
- **Given** 用户 A 已参加团 T
- **When** A 再次参团 T
- **Then** 返回 `GROUPON_JOIN`（"团购活动已经参加!"）
- **And Given** 用户 A 是团 T 的团长
- **When** A 尝试参团 T
- **Then** 返回 `GROUPON_JOIN`
- **可测性**：✅ 两次相同请求与团长自参校验。

## AC-12 团购优惠价计算（REQ-7, Must）
- **Given** 团购规则 discount=D，goodsId 命中购物车商品
- **When** 计算订单金额
- **Then** 该商品按 `price - D` 计；团购价写入 `order.grouponPrice`
- **可测性**：✅ 已知购物车构造断言 actualPrice。

## AC-13 成团状态流转（REQ-8, Must）
- **Given** 某团参团人数达到 `discountMember`（含团长）
- **When** 系统判定成团
- **Then** 团长及参团记录 `status` 置为 `STATUS_SUCCEED`
- **可测性**：✅ 注入满员后触发成团逻辑校验状态。

## AC-14 规则过期定时下线（REQ-10, Must）
- **Given** 一条 `RULE_STATUS_ON` 规则，expireTime 已到
- **When** `GrouponRuleExpiredTask` 执行
- **Then** 规则 `status` 置为 `RULE_STATUS_DOWN_EXPIRE`
- **可测性**：✅ 缩短延迟或手动触发任务校验状态。

## AC-15 分享海报/小程序码（REQ-12, Could, v1.1.0）
- **Given** 用户已开团
- **When** 请求分享物料
- **Then** 返回小程序码/海报
- **可测性**：⏳ 本期 v1.1.0，AC 预留。
