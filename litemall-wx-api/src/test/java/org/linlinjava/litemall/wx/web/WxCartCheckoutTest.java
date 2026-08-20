package org.linlinjava.litemall.wx;

import org.junit.Before;
import org.junit.Test;
import org.linlinjava.litemall.core.system.SystemConfig;
import org.linlinjava.litemall.db.domain.*;
import org.linlinjava.litemall.db.service.*;
import org.linlinjava.litemall.wx.web.WxCartController;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.linlinjava.litemall.wx.CartFixture.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * 结算费用试算与优惠券自动最优测试（TASK-CART-002）。
 * <p>
 * 覆盖验收标准 AC-CART-001.md 的 AC-5（结算费用试算）与 AC-6（优惠券自动最优）。
 * <p>
 * 运费规则通过 {@link SystemConfig#setConfigs(Map)} 注入：基础运费 8 元、满 88 免运费
 * （与生产默认值一致，SystemInistService 初始化值）。
 * 注：不使用 Runner（PowerMock 1.6.6 在 JDK 9+ 不兼容），改用手动初始化 mock。
 */
public class WxCartCheckoutTest {

    @Mock
    private LitemallCartService cartService;
    @Mock
    private LitemallGoodsService goodsService;
    @Mock
    private LitemallGoodsProductService productService;
    @Mock
    private LitemallAddressService addressService;
    @Mock
    private LitemallGrouponRulesService grouponRulesService;
    @Mock
    private LitemallCouponService couponService;
    @Mock
    private LitemallCouponUserService couponUserService;
    @Mock
    private CouponVerifyService couponVerifyService;

    @InjectMocks
    private WxCartController controller;

    @Before
    public void setUp() {
        // 手动初始化 @Mock / @InjectMocks，规避 PowerMock Runner 在 JDK 9+ 的类加载冲突
        MockitoAnnotations.initMocks(this);
        Map<String, String> config = new HashMap<>();
        config.put(SystemConfig.LITEMALL_EXPRESS_FREIGHT_VALUE, "8");
        config.put(SystemConfig.LITEMALL_EXPRESS_FREIGHT_MIN, "88");
        SystemConfig.setConfigs(config);
    }

    // ─────────────────── 辅助 ───────────────────

    @SuppressWarnings("unchecked")
    private Map<String, Object> resp(Object result) {
        return (Map<String, Object>) result;
    }

    private int errno(Object result) {
        return (Integer) resp(result).get("errno");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> checkoutData(Integer cartId, Integer addressId,
                                             Integer couponId, Integer userCouponId,
                                             Integer grouponRulesId) {
        Object result = controller.checkout(UID, cartId, addressId, couponId, userCouponId, grouponRulesId);
        assertEquals(0, errno(result));
        return (Map<String, Object>) resp(result).get("data");
    }

    /** 断言金额相等（忽略 scale） */
    private static void assertAmount(String what, Object actual, String expected) {
        assertTrue(what + " 期望 " + expected + " 实际 " + actual,
                ((BigDecimal) actual).compareTo(new BigDecimal(expected)) == 0);
    }

    private void stubCheckedCart(LitemallCart... carts) {
        when(cartService.queryByUidAndChecked(UID)).thenReturn(new ArrayList<>(Arrays.asList(carts)));
    }

    private void stubNoCoupons() {
        when(couponUserService.queryAll(UID)).thenReturn(Collections.<LitemallCouponUser>emptyList());
    }

    private LitemallCart cartOf(BigDecimal price, int number) {
        LitemallCart cart = new LitemallCart();
        cart.setId(CART_ID);
        cart.setUserId(UID);
        cart.setGoodsId(GOODS_ON_SALE);
        cart.setProductId(SKU_100);
        cart.setPrice(price);
        cart.setNumber((short) number);
        cart.setChecked(true);
        return cart;
    }

    // ═══════════════════ AC-5 结算费用试算 ═══════════════════

    /** TC-043｜AC-5｜未登录返回 501 */
    @Test
    public void checkout_unlogin_returns501() {
        assertEquals(501, errno(controller.checkout(null, null, null, null, null, null)));
    }

    /** TC-044｜AC-5｜勾选满 88 元：免运费，应付=商品价 */
    @Test
    public void checkout_over88_freeFreight() {
        stubCheckedCart(cartItem3()); // 100 × 3 = 300
        stubNoCoupons();

        Map<String, Object> data = checkoutData(null, null, null, null, null);

        assertAmount("商品总价", data.get("goodsTotalPrice"), "300");
        assertAmount("满88免运费", data.get("freightPrice"), "0");
        assertAmount("订单总价", data.get("orderTotalPrice"), "300");
        assertAmount("实际应付", data.get("actualPrice"), "300");
    }

    /** TC-045｜AC-5｜恰好 88 元（边界）：免运费 */
    @Test
    public void checkout_exactly88_freeFreight() {
        stubCheckedCart(cartOf(new BigDecimal("44.00"), 2)); // 44 × 2 = 88
        stubNoCoupons();

        Map<String, Object> data = checkoutData(null, null, null, null, null);

        assertAmount("恰好88元免运费", data.get("freightPrice"), "0");
        assertAmount("订单总价", data.get("orderTotalPrice"), "88");
    }

    /** TC-046｜AC-5｜不满 88 元：收取基础运费 8 元 */
    @Test
    public void checkout_under88_freight8() {
        stubCheckedCart(cartOf(new BigDecimal("50.00"), 1)); // 50 元
        stubNoCoupons();

        Map<String, Object> data = checkoutData(null, null, null, null, null);

        assertAmount("商品总价", data.get("goodsTotalPrice"), "50");
        assertAmount("不满88收8元运费", data.get("freightPrice"), "8");
        assertAmount("订单总价", data.get("orderTotalPrice"), "58");
        assertAmount("实际应付", data.get("actualPrice"), "58");
    }

    /** TC-047｜AC-5｜优惠后金额下限为 0（不出现负数） */
    @Test
    public void checkout_couponOverTotal_floorZero() {
        stubCheckedCart(cartOf(new BigDecimal("5.00"), 1)); // 5 元 + 8 运费 = 13
        LitemallCoupon coupon15 = coupon(940003, "满20减15元券", "15.00", "20.00");
        when(couponUserService.queryAll(UID)).thenReturn(new ArrayList<>(
                Collections.singletonList(couponUser(941003, 940003))));
        // 唯一可用券减 15 元（模拟校验通过）
        when(couponVerifyService.checkCoupon(eq(UID), eq(940003), eq(941003),
                anyObject(), anyObject())).thenReturn(coupon15);

        Map<String, Object> data = checkoutData(null, null, 0, null, null); // couponId=0 自动选券

        assertAmount("订单总价下限为0", data.get("orderTotalPrice"), "0");
        assertAmount("实际应付下限为0", data.get("actualPrice"), "0");
        assertAmount("券优惠15元", data.get("couponPrice"), "15");
    }

    /** TC-048｜AC-5｜团购价试算：匹配规则按（单价−团购优惠）×数量计价 */
    @Test
    public void checkout_grouponRuleMatched_appliesGrouponPrice() {
        stubCheckedCart(cartItem3()); // 100 × 3
        stubNoCoupons();
        when(grouponRulesService.findById(GROUPON_RULES)).thenReturn(grouponRule20()); // 每件减 20

        Map<String, Object> data = checkoutData(null, null, null, null, GROUPON_RULES);

        assertAmount("团购价计价 (100-20)×3", data.get("goodsTotalPrice"), "240");
        assertAmount("团购优惠额", data.get("grouponPrice"), "20");
        assertAmount("满88免运费", data.get("freightPrice"), "0");
        assertAmount("订单总价", data.get("orderTotalPrice"), "240");
    }

    /** TC-049｜AC-5｜已知缺陷 D-02：规则商品不匹配时按原价计价，但 grouponPrice 仍返回规则优惠额 */
    @Test
    public void checkout_grouponGoodsMismatch_noDiscountButGrouponPriceExposed() {
        stubCheckedCart(cartItem3()); // 商品 910001
        stubNoCoupons();
        LitemallGrouponRules rule = grouponRule20();
        rule.setGoodsId(GOODS_LOW_PRICE); // 规则属商品 910003，与购物车商品不匹配
        when(grouponRulesService.findById(GROUPON_RULES)).thenReturn(rule);

        Map<String, Object> data = checkoutData(null, null, null, null, GROUPON_RULES);

        assertAmount("不匹配时按原价计价", data.get("goodsTotalPrice"), "300");
        // 缺陷 D-02：金额未优惠但响应仍透出 grouponPrice=20，误导前端展示
        assertAmount("缺陷D-02：grouponPrice 仍返回规则优惠额", data.get("grouponPrice"), "20");
    }

    /** TC-050｜AC-5｜指定 cartId：仅对该购物车项试算 */
    @Test
    public void checkout_cartIdSpecified_singleItem() {
        when(cartService.findById(UID, CART_ID)).thenReturn(cartItem3()); // 100 × 3
        stubNoCoupons();

        Map<String, Object> data = checkoutData(CART_ID, null, null, null, null);

        assertEquals(CART_ID, data.get("cartId"));
        assertAmount("仅单条购物车项计价", data.get("goodsTotalPrice"), "300");
        verify(cartService, never()).queryByUidAndChecked(anyInt());
    }

    /** TC-051｜AC-5｜cartId 无效（不存在/越权）返回 402 */
    @Test
    public void checkout_cartIdInvalid_returns402() {
        when(cartService.findById(UID, CART_ID)).thenReturn(null);
        assertEquals(402, errno(controller.checkout(UID, CART_ID, null, null, null, null)));
    }

    /** TC-052｜AC-5｜指定地址：返回该地址 */
    @Test
    public void checkout_addressSpecified() {
        stubCheckedCart(cartItem3());
        stubNoCoupons();
        when(addressService.query(UID, ADDRESS_OTHER)).thenReturn(otherAddress());

        Map<String, Object> data = checkoutData(null, ADDRESS_OTHER, null, null, null);

        assertEquals(ADDRESS_OTHER, data.get("addressId"));
        LitemallAddress address = (LitemallAddress) data.get("checkedAddress");
        assertEquals(Integer.valueOf(ADDRESS_OTHER), address.getId());
    }

    /** TC-053｜AC-5｜未指定地址：回退默认地址 */
    @Test
    public void checkout_addressFallbackDefault() {
        stubCheckedCart(cartItem3());
        stubNoCoupons();
        when(addressService.findDefault(UID)).thenReturn(defaultAddress());

        Map<String, Object> data = checkoutData(null, null, null, null, null);

        assertEquals(ADDRESS_DEFAULT, data.get("addressId"));
        LitemallAddress address = (LitemallAddress) data.get("checkedAddress");
        assertEquals(Integer.valueOf(ADDRESS_DEFAULT), address.getId());
    }

    /** TC-054｜AC-5｜无任何地址：返回空地址 id=0（前端提示添加地址） */
    @Test
    public void checkout_noAddress_emptyAddressId0() {
        stubCheckedCart(cartItem3());
        stubNoCoupons();
        when(addressService.findDefault(UID)).thenReturn(null);

        Map<String, Object> data = checkoutData(null, null, null, null, null);

        assertEquals(0, data.get("addressId"));
        LitemallAddress address = (LitemallAddress) data.get("checkedAddress");
        assertEquals(0, address.getId().intValue());
    }

    // ═══════════════════ AC-6 优惠券自动最优 ═══════════════════

    /** 预置两张可用券：满100减10（940001/941001）、满100减30（940002/941002） */
    private void stubTwoAvailableCoupons() {
        stubCheckedCart(cartItem3()); // 300 元，满足两张券门槛
        when(couponUserService.queryAll(UID)).thenReturn(new ArrayList<>(Arrays.asList(
                couponUser(COUPON_USER_10, COUPON_10),
                couponUser(COUPON_USER_30, COUPON_30))));
        when(couponVerifyService.checkCoupon(eq(UID), eq(COUPON_10), eq(COUPON_USER_10),
                anyObject(), anyObject())).thenReturn(coupon10());
        when(couponVerifyService.checkCoupon(eq(UID), eq(COUPON_30), eq(COUPON_USER_30),
                anyObject(), anyObject())).thenReturn(coupon30());
    }

    /** TC-055｜AC-6｜couponId=0 自动选券：选中 discount 最大的券 */
    @Test
    public void checkout_autoSelect_picksBestCoupon() {
        stubTwoAvailableCoupons();

        Map<String, Object> data = checkoutData(null, null, 0, null, null);

        assertEquals("默认选中优惠最大的券", COUPON_30, data.get("couponId"));
        assertEquals(COUPON_USER_30, data.get("userCouponId"));
        assertAmount("券优惠30元", data.get("couponPrice"), "30");
        assertAmount("订单总价 300-30", data.get("orderTotalPrice"), "270");
        assertEquals("可用券数量", 2, data.get("availableCouponLength"));
    }

    /** TC-056｜AC-6｜couponId=-1 明确不用券 */
    @Test
    public void checkout_couponMinus1_noCoupon() {
        stubTwoAvailableCoupons();

        Map<String, Object> data = checkoutData(null, null, -1, null, null);

        assertEquals(-1, data.get("couponId"));
        assertEquals(-1, data.get("userCouponId"));
        assertAmount("不使用优惠券", data.get("couponPrice"), "0");
        assertAmount("订单总价 300", data.get("orderTotalPrice"), "300");
        assertEquals("可用券数量仍返回", 2, data.get("availableCouponLength"));
    }

    /** TC-057｜AC-6｜指定券不可用：自动回退最优券 */
    @Test
    public void checkout_specifiedCouponInvalid_fallbackBest() {
        stubTwoAvailableCoupons();
        // 用户指定券 940001，但校验不通过（返回 null）
        when(couponVerifyService.checkCoupon(eq(UID), eq(COUPON_10), eq(COUPON_USER_10),
                anyObject(), anyObject())).thenReturn(null);

        Map<String, Object> data = checkoutData(null, null, COUPON_10, COUPON_USER_10, null);

        assertEquals("回退为系统推荐券", COUPON_30, data.get("couponId"));
        assertAmount("回退券优惠30元", data.get("couponPrice"), "30");
        assertAmount("订单总价 300-30", data.get("orderTotalPrice"), "270");
    }

    /** TC-058｜AC-6｜指定券可用：使用用户指定的券 */
    @Test
    public void checkout_specifiedCouponUsable_usesIt() {
        stubTwoAvailableCoupons();

        Map<String, Object> data = checkoutData(null, null, COUPON_10, COUPON_USER_10, null);

        assertEquals("使用用户指定的券", COUPON_10, data.get("couponId"));
        assertAmount("指定券优惠10元", data.get("couponPrice"), "10");
        assertAmount("订单总价 300-10", data.get("orderTotalPrice"), "290");
    }

    /** TC-059｜AC-6｜可用券数量仅统计校验通过的券 */
    @Test
    public void checkout_availableCouponLength_countsUsableOnly() {
        stubTwoAvailableCoupons();
        // 其中券 940001 校验不通过
        when(couponVerifyService.checkCoupon(eq(UID), eq(COUPON_10), eq(COUPON_USER_10),
                anyObject(), anyObject())).thenReturn(null);

        Map<String, Object> data = checkoutData(null, null, -1, null, null);

        assertEquals("仅1张可用", 1, data.get("availableCouponLength"));
    }

    /** TC-060｜AC-5/6｜优惠券与运费组合：商品 50 元 + 运费 8 元 - 券 10 元 = 48 元 */
    @Test
    public void checkout_couponPlusFreight_combined() {
        stubCheckedCart(cartOf(new BigDecimal("50.00"), 1)); // 50 元 < 88 → 运费 8
        when(couponUserService.queryAll(UID)).thenReturn(new ArrayList<>(
                Collections.singletonList(couponUser(COUPON_USER_10, COUPON_10))));
        when(couponVerifyService.checkCoupon(eq(UID), eq(COUPON_10), eq(COUPON_USER_10),
                anyObject(), anyObject())).thenReturn(coupon10());

        Map<String, Object> data = checkoutData(null, null, 0, null, null);

        assertAmount("运费8元", data.get("freightPrice"), "8");
        assertAmount("券减10元", data.get("couponPrice"), "10");
        assertAmount("订单总价 50+8-10", data.get("orderTotalPrice"), "48");
    }
}
