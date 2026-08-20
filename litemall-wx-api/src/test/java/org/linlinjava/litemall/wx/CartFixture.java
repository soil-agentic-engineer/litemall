package org.linlinjava.litemall.wx;

import org.linlinjava.litemall.db.domain.*;

import java.math.BigDecimal;

/**
 * 购物车特性测试夹具工厂（TASK-CART-001 / TASK-CART-002）。
 * <p>
 * ID 段与 ai-coding/tests/cart/test-data-cart.sql 中的数据库测试数据完全一致，
 * 保证单元测试夹具与集成测试数据集双向可追溯：
 * - 用户 900001
 * - 商品 910001(在售)/910002(下架)/910003(在售低价)
 * - 货品 SKU 920001(价100库存5)/920002(价50库存5带图)/920003(下架商品SKU)/920004(价5库存10)
 * - 购物车 930001(用户已有 SKU 920001 共3件)
 * - 优惠券 940001(满100减10)/940002(满100减30)；券用户 941001/941002
 * - 团购规则 950001(商品910001优惠20元)；地址 960001(默认)/960002
 */
public final class CartFixture {

    public static final int UID = 900001;
    public static final int OTHER_UID = 900002;

    public static final int GOODS_ON_SALE = 910001;
    public static final int GOODS_OFF_SALE = 910002;
    public static final int GOODS_LOW_PRICE = 910003;

    public static final int SKU_100 = 920001;
    public static final int SKU_50 = 920002;
    public static final int SKU_80_OFF = 920003;
    public static final int SKU_5 = 920004;

    public static final int CART_ID = 930001;
    public static final int CART_ID_OFFSALE = 930002;

    public static final int COUPON_10 = 940001;
    public static final int COUPON_30 = 940002;
    public static final int COUPON_USER_10 = 941001;
    public static final int COUPON_USER_30 = 941002;

    public static final int GROUPON_RULES = 950001;
    public static final int ADDRESS_DEFAULT = 960001;
    public static final int ADDRESS_OTHER = 960002;

    private CartFixture() {
    }

    /** 在售商品（id=910001） */
    public static LitemallGoods goodsOnSale() {
        LitemallGoods goods = new LitemallGoods();
        goods.setId(GOODS_ON_SALE);
        goods.setGoodsSn("TEST-GOODS-A");
        goods.setName("购物车测试商品A");
        goods.setPicUrl("goods-a.png");
        goods.setIsOnSale(true);
        goods.setRetailPrice(new BigDecimal("100.00"));
        return goods;
    }

    /** 下架商品（id=910002） */
    public static LitemallGoods goodsOffSale() {
        LitemallGoods goods = new LitemallGoods();
        goods.setId(GOODS_OFF_SALE);
        goods.setGoodsSn("TEST-GOODS-B");
        goods.setName("购物车测试商品B(下架)");
        goods.setPicUrl("goods-b.png");
        goods.setIsOnSale(false);
        return goods;
    }

    /** 在售低价商品（id=910003，用于金额下限 0 场景） */
    public static LitemallGoods goodsLowPrice() {
        LitemallGoods goods = new LitemallGoods();
        goods.setId(GOODS_LOW_PRICE);
        goods.setGoodsSn("TEST-GOODS-C");
        goods.setName("购物车测试商品C(低价)");
        goods.setPicUrl("goods-c.png");
        goods.setIsOnSale(true);
        goods.setRetailPrice(new BigDecimal("5.00"));
        return goods;
    }

    /** SKU：价 100、库存 5、无货品图（id=920001，属商品 910001） */
    public static LitemallGoodsProduct product100() {
        LitemallGoodsProduct product = new LitemallGoodsProduct();
        product.setId(SKU_100);
        product.setGoodsId(GOODS_ON_SALE);
        product.setPrice(new BigDecimal("100.00"));
        product.setNumber(5);
        product.setUrl(null);
        product.setSpecifications(new String[]{"标准"});
        return product;
    }

    /** SKU：价 50、库存 5、带货品图（id=920002，属商品 910001） */
    public static LitemallGoodsProduct product50() {
        LitemallGoodsProduct product = new LitemallGoodsProduct();
        product.setId(SKU_50);
        product.setGoodsId(GOODS_ON_SALE);
        product.setPrice(new BigDecimal("50.00"));
        product.setNumber(5);
        product.setUrl("sku-50.png");
        product.setSpecifications(new String[]{"加量"});
        return product;
    }

    /** SKU：属下架商品（id=920003） */
    public static LitemallGoodsProduct product80Off() {
        LitemallGoodsProduct product = new LitemallGoodsProduct();
        product.setId(SKU_80_OFF);
        product.setGoodsId(GOODS_OFF_SALE);
        product.setPrice(new BigDecimal("80.00"));
        product.setNumber(5);
        product.setUrl(null);
        product.setSpecifications(new String[]{"标准"});
        return product;
    }

    /** SKU：价 5、库存 10（id=920004，属商品 910003） */
    public static LitemallGoodsProduct product5() {
        LitemallGoodsProduct product = new LitemallGoodsProduct();
        product.setId(SKU_5);
        product.setGoodsId(GOODS_LOW_PRICE);
        product.setPrice(new BigDecimal("5.00"));
        product.setNumber(10);
        product.setUrl(null);
        product.setSpecifications(new String[]{"标准"});
        return product;
    }

    /** 用户已存在的购物车项：SKU 920001 共 3 件、勾选（id=930001） */
    public static LitemallCart cartItem3() {
        LitemallCart cart = new LitemallCart();
        cart.setId(CART_ID);
        cart.setUserId(UID);
        cart.setGoodsId(GOODS_ON_SALE);
        cart.setGoodsSn("TEST-GOODS-A");
        cart.setGoodsName("购物车测试商品A");
        cart.setProductId(SKU_100);
        cart.setPrice(new BigDecimal("100.00"));
        cart.setNumber((short) 3);
        cart.setSpecifications(new String[]{"标准"});
        cart.setChecked(true);
        cart.setPicUrl("goods-a.png");
        cart.setDeleted(false);
        return cart;
    }

    /** 下架商品的购物车项（id=930002，用于失效清理场景） */
    public static LitemallCart cartItemOffSale() {
        LitemallCart cart = new LitemallCart();
        cart.setId(CART_ID_OFFSALE);
        cart.setUserId(UID);
        cart.setGoodsId(GOODS_OFF_SALE);
        cart.setGoodsSn("TEST-GOODS-B");
        cart.setGoodsName("购物车测试商品B(下架)");
        cart.setProductId(SKU_80_OFF);
        cart.setPrice(new BigDecimal("80.00"));
        cart.setNumber((short) 1);
        cart.setSpecifications(new String[]{"标准"});
        cart.setChecked(false);
        cart.setPicUrl("goods-b.png");
        cart.setDeleted(false);
        return cart;
    }

    /** 优惠券：满 100 减 10（id=940001） */
    public static LitemallCoupon coupon10() {
        return coupon(COUPON_10, "满100减10元券", "10.00", "100.00");
    }

    /** 优惠券：满 100 减 30（id=940002） */
    public static LitemallCoupon coupon30() {
        return coupon(COUPON_30, "满100减30元券", "30.00", "100.00");
    }

    public static LitemallCoupon coupon(int id, String name, String discount, String min) {
        LitemallCoupon coupon = new LitemallCoupon();
        coupon.setId(id);
        coupon.setName(name);
        coupon.setDiscount(new BigDecimal(discount));
        coupon.setMin(new BigDecimal(min));
        coupon.setLimit((short) 1);
        coupon.setType((short) 0);
        coupon.setStatus((short) 0);
        coupon.setGoodsType((short) 0);
        coupon.setDeleted(false);
        return coupon;
    }

    /** 券用户记录（id=couponUserId，持券 couponId） */
    public static LitemallCouponUser couponUser(int couponUserId, int couponId) {
        LitemallCouponUser couponUser = new LitemallCouponUser();
        couponUser.setId(couponUserId);
        couponUser.setUserId(UID);
        couponUser.setCouponId(couponId);
        couponUser.setStatus((short) 0);
        couponUser.setDeleted(false);
        return couponUser;
    }

    /** 团购规则：商品 910001 每件优惠 20 元、2 人成团（id=950001） */
    public static LitemallGrouponRules grouponRule20() {
        LitemallGrouponRules rules = new LitemallGrouponRules();
        rules.setId(GROUPON_RULES);
        rules.setGoodsId(GOODS_ON_SALE);
        rules.setGoodsName("购物车测试商品A");
        rules.setDiscount(new BigDecimal("20"));
        rules.setDiscountMember(2);
        return rules;
    }

    /** 默认收货地址（id=960001，用户 900001） */
    public static LitemallAddress defaultAddress() {
        LitemallAddress address = new LitemallAddress();
        address.setId(ADDRESS_DEFAULT);
        address.setUserId(UID);
        address.setName("测试收货人");
        address.setTel("13800138000");
        address.setIsDefault(true);
        return address;
    }

    /** 非默认收货地址（id=960002） */
    public static LitemallAddress otherAddress() {
        LitemallAddress address = new LitemallAddress();
        address.setId(ADDRESS_OTHER);
        address.setUserId(UID);
        address.setName("测试收货人2");
        address.setTel("13900139000");
        address.setIsDefault(false);
        return address;
    }

    /** 构造加购/改量请求体 */
    public static LitemallCart addRequest(int goodsId, int productId, int number) {
        LitemallCart cart = new LitemallCart();
        cart.setGoodsId(goodsId);
        cart.setProductId(productId);
        cart.setNumber((short) number);
        return cart;
    }

    /** 构造改量请求体（带购物车项 id） */
    public static LitemallCart updateRequest(int cartId, int goodsId, int productId, int number) {
        LitemallCart cart = addRequest(goodsId, productId, number);
        cart.setId(cartId);
        return cart;
    }
}
