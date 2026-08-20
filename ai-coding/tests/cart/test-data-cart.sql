-- ============================================================
-- litemall 购物车特性（TASK-CART-001/002）数据库测试数据集
-- ============================================================
-- 用途：
--   1. 支持数据库集成测试与端到端验收（AC-CART-001.md 全部场景）；
--   2. 与单元测试夹具 CartFixture.java 同 ID 段保持一致，便于双向追溯。
--
-- ID 段约定（避开生产 litemall_data.sql 的既有 ID）：
--   用户     900001            (生产 user id 1~2)
--   商品     910001(在售)/910002(下架)/910003(在售低价5元)
--   货品 SKU 920001(100元库存5)/920002(50元库存5带图)/920003(下架商品SKU)/920004(5元库存10)
--   购物车   930001(SKU920001×3勾选)/930002(下架商品SKU×1未勾选)
--   优惠券   940001(满100减10)/940002(满100减30)
--   券用户   941001(持940001)/941002(持940002)
--   团购规则 950001(商品910001每件减20，2人成团)
--   地址     960001(默认)/960002(非默认)
--
-- 加载顺序：在 litemall_data.sql 之后执行本脚本。
-- 清理：见文末"清理"小节，可重复运行。
-- ============================================================

-- ── 用户 ─────────────────────────────────────────────
INSERT INTO litemall_user(id, username, password, gender, user_level, nickname, mobile, status, add_time, update_time, deleted)
VALUES (900001, 'cart_test_user', '$2a$10$placeholder', 1, 0, '购物车测试用户', '13800138000', 0, NOW(), NOW(), 0);

-- ── 商品 ─────────────────────────────────────────────
-- 910001：在售、零售价 100 元
INSERT INTO litemall_goods(id, goods_sn, name, category_id, brand_id, is_on_sale, pic_url, counter_price, retail_price, brief, is_new, is_hot, unit, add_time, update_time, deleted)
VALUES (910001, 'TEST-GOODS-A', '购物车测试商品A', 0, 0, 1, 'goods-a.png', 120.00, 100.00, '加购校验测试', 1, 1, '件', NOW(), NOW(), 0);

-- 910002：下架商品（is_on_sale=0）
INSERT INTO litemall_goods(id, goods_sn, name, category_id, brand_id, is_on_sale, pic_url, counter_price, retail_price, brief, is_new, is_hot, unit, add_time, update_time, deleted)
VALUES (910002, 'TEST-GOODS-B', '购物车测试商品B(下架)', 0, 0, 0, 'goods-b.png', 100.00, 80.00, '下架校验', 0, 0, '件', NOW(), NOW(), 0);

-- 910003：在售低价商品，5 元（用于金额下限 0 场景）
INSERT INTO litemall_goods(id, goods_sn, name, category_id, brand_id, is_on_sale, pic_url, counter_price, retail_price, brief, is_new, is_hot, unit, add_time, update_time, deleted)
VALUES (910003, 'TEST-GOODS-C', '购物车测试商品C(低价)', 0, 0, 1, 'goods-c.png', 10.00, 5.00, '金额下限测试', 0, 0, '件', NOW(), NOW(), 0);

-- ── 货品 SKU ─────────────────────────────────────────
-- 920001：属商品 910001，价 100，库存 5，无货品图
INSERT INTO litemall_goods_product(id, goods_id, specifications, price, number, url, add_time, update_time, deleted)
VALUES (920001, 910001, '["标准"]', 100.00, 5, NULL, NOW(), NOW(), 0);

-- 920002：属商品 910001，价 50，库存 5，带货品图
INSERT INTO litemall_goods_product(id, goods_id, specifications, price, number, url, add_time, update_time, deleted)
VALUES (920002, 910001, '["加量"]', 50.00, 5, 'sku-50.png', NOW(), NOW(), 0);

-- 920003：属商品 910002（下架商品）
INSERT INTO litemall_goods_product(id, goods_id, specifications, price, number, url, add_time, update_time, deleted)
VALUES (920003, 910002, '["标准"]', 80.00, 5, NULL, NOW(), NOW(), 0);

-- 920004：属商品 910003，价 5，库存 10
INSERT INTO litemall_goods_product(id, goods_id, specifications, price, number, url, add_time, update_time, deleted)
VALUES (920004, 910003, '["标准"]', 5.00, 10, NULL, NOW(), NOW(), 0);

-- ── 购物车初始数据 ───────────────────────────────────
-- 930001：用户已有 SKU 920001 共 3 件，已勾选
INSERT INTO litemall_cart(id, user_id, goods_id, goods_sn, goods_name, product_id, price, number, specifications, checked, pic_url, add_time, update_time, deleted)
VALUES (930001, 900001, 910001, 'TEST-GOODS-A', '购物车测试商品A', 920001, 100.00, 3, '["标准"]', 1, 'goods-a.png', NOW(), NOW(), 0);

-- 930002：下架商品的购物车项，1 件，未勾选（用于失效清理测试）
INSERT INTO litemall_cart(id, user_id, goods_id, goods_sn, goods_name, product_id, price, number, specifications, checked, pic_url, add_time, update_time, deleted)
VALUES (930002, 900001, 910002, 'TEST-GOODS-B', '购物车测试商品B(下架)', 920003, 80.00, 1, '["标准"]', 0, 'goods-b.png', NOW(), NOW(), 0);

-- ── 优惠券 ───────────────────────────────────────────
-- 940001：满 100 减 10（type=0 通用领取、goods_type=0 全场、time_type=0 相对有效期 30 天）
INSERT INTO litemall_coupon(id, name, `desc`, tag, total, discount, min, `limit`, type, status, goods_type, goods_value, code, time_type, days, start_time, end_time, add_time, update_time, deleted)
VALUES (940001, '满100减10元券', '满100元可用', '测试', 0, 10.00, 100.00, 1, 0, 0, 0, '[]', NULL, 0, 30, NULL, NULL, NOW(), NOW(), 0);

-- 940002：满 100 减 30
INSERT INTO litemall_coupon(id, name, `desc`, tag, total, discount, min, `limit`, type, status, goods_type, goods_value, code, time_type, days, start_time, end_time, add_time, update_time, deleted)
VALUES (940002, '满100减30元券', '满100元可用', '测试', 0, 30.00, 100.00, 1, 0, 0, 0, '[]', NULL, 0, 30, NULL, NULL, NOW(), NOW(), 0);

-- ── 券用户记录 ───────────────────────────────────────
-- 941001：用户 900001 持有券 940001，状态 0（可用）
INSERT INTO litemall_coupon_user(id, user_id, coupon_id, status, used_time, start_time, end_time, order_id, add_time, update_time, deleted)
VALUES (941001, 900001, 940001, 0, NULL, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), NULL, NOW(), NOW(), 0);

-- 941002：用户 900001 持有券 940002
INSERT INTO litemall_coupon_user(id, user_id, coupon_id, status, used_time, start_time, end_time, order_id, add_time, update_time, deleted)
VALUES (941002, 900001, 940002, 0, NULL, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), NULL, NOW(), NOW(), 0);

-- ── 团购规则 ──────────────────────────────────────────
-- 950001：商品 910001 每件优惠 20 元、2 人成团、状态 0（上线中）
INSERT INTO litemall_groupon_rules(id, goods_id, goods_name, pic_url, discount, discount_member, expire_time, status, add_time, update_time, deleted)
VALUES (950001, 910001, '购物车测试商品A', 'goods-a.png', 20, 2, DATE_ADD(NOW(), INTERVAL 7 DAY), 0, NOW(), NOW(), 0);

-- ── 收货地址 ──────────────────────────────────────────
-- 960001：用户 900001 的默认地址
INSERT INTO litemall_address(id, name, user_id, province, city, county, address_detail, area_code, postal_code, tel, is_default, add_time, update_time, deleted)
VALUES (960001, '测试收货人', 900001, '北京市', '北京市', '海淀区', '中关村大街1号', '110108', '100080', '13800138000', 1, NOW(), NOW(), 0);

-- 960002：非默认地址
INSERT INTO litemall_address(id, name, user_id, province, city, county, address_detail, area_code, postal_code, tel, is_default, add_time, update_time, deleted)
VALUES (960002, '测试收货人2', 900001, '上海市', '上海市', '浦东新区', '世纪大道1号', '310115', '200120', '13900139000', 0, NOW(), NOW(), 0);

-- ============================================================
-- 清理（重复运行前执行，回滚到加载前状态）
-- ============================================================
-- DELETE FROM litemall_cart       WHERE user_id = 900001;
-- DELETE FROM litemall_coupon_user WHERE user_id = 900001;
-- DELETE FROM litemall_coupon      WHERE id BETWEEN 940001 AND 940002;
-- DELETE FROM litemall_groupon_rules WHERE id = 950001;
-- DELETE FROM litemall_address     WHERE user_id = 900001;
-- DELETE FROM litemall_goods_product WHERE goods_id BETWEEN 910001 AND 910003;
-- DELETE FROM litemall_goods      WHERE id BETWEEN 910001 AND 910003;
-- DELETE FROM litemall_user       WHERE id = 900001;
