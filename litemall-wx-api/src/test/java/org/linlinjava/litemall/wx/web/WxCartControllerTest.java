package org.linlinjava.litemall.wx;

import org.junit.Before;
import org.junit.Test;
import org.linlinjava.litemall.db.domain.*;
import org.linlinjava.litemall.db.service.*;
import org.linlinjava.litemall.wx.web.WxCartController;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.linlinjava.litemall.wx.CartFixture.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * 购物车核心操作测试（TASK-CART-001）。
 * <p>
 * 覆盖验收标准 AC-CART-001.md 的 AC-1（加入购物车）、AC-2（立即购买）、
 * AC-3（修改数量）、AC-4（勾选与删除）、AC-7（失效商品自动清理）、AC-8（角标件数）。
 * <p>
 * 策略：直接驱动 Controller 方法，八个 service 依赖全部 mock；
 * 夹具来自 {@link CartFixture}（与 test-data-cart.sql 数据集同 ID 段）。
 * 注：不使用 Runner（PowerMock 1.6.6 在 JDK 9+ 不兼容），改用手动初始化 mock。
 */
public class WxCartControllerTest {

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
    }

    // ─────────────────── 辅助 ───────────────────

    @SuppressWarnings("unchecked")
    private Map<String, Object> resp(Object result) {
        return (Map<String, Object>) result;
    }

    private int errno(Object result) {
        return (Integer) resp(result).get("errno");
    }

    private String errmsg(Object result) {
        return (String) resp(result).get("errmsg");
    }

    /**
     * 取响应 data 字段。注意：对于 {@code index/checked/delete}，data 是 Map；
     * 对于 {@code add/goodscount}，data 直接是 Integer（件数）。
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> dataMap(Object result) {
        return (Map<String, Object>) resp(result).get("data");
    }

    private Object data(Object result) {
        return resp(result).get("data");
    }

    private List<LitemallCart> carts(LitemallCart... items) {
        return new ArrayList<>(Arrays.asList(items));
    }

    // ═══════════════════ AC-1 加入购物车 ═══════════════════

    /** TC-001｜AC-1｜未登录返回 501 */
    @Test
    public void add_unlogin_returns501() {
        assertEquals(501, errno(controller.add(null, addRequest(GOODS_ON_SALE, SKU_100, 1))));
    }

    /** TC-002｜AC-1｜请求体为空返回 401 */
    @Test
    public void add_nullBody_returns401() {
        assertEquals(401, errno(controller.add(UID, null)));
    }

    /** TC-003｜AC-1｜number 为 0 返回 401 */
    @Test
    public void add_zeroNumber_returns401() {
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        assertEquals(401, errno(controller.add(UID, addRequest(GOODS_ON_SALE, SKU_100, 0))));
    }

    /** TC-004｜AC-1｜number 为负数返回 401 */
    @Test
    public void add_negativeNumber_returns401() {
        assertEquals(401, errno(controller.add(UID, addRequest(GOODS_ON_SALE, SKU_100, -1))));
    }

    /** TC-005｜AC-1｜商品下架返回 710 */
    @Test
    public void add_goodsOffSale_returns710() {
        when(goodsService.findById(GOODS_OFF_SALE)).thenReturn(goodsOffSale());
        Object result = controller.add(UID, addRequest(GOODS_OFF_SALE, SKU_80_OFF, 1));
        assertEquals(710, errno(result));
        assertEquals("商品已下架", errmsg(result));
    }

    /** TC-006｜AC-1｜商品不存在返回 710 */
    @Test
    public void add_goodsNotExist_returns710() {
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(null);
        assertEquals(710, errno(controller.add(UID, addRequest(GOODS_ON_SALE, SKU_100, 1))));
    }

    /** TC-007｜AC-1｜新加购数量超过 SKU 库存返回 711 */
    @Test
    public void add_newSku_exceedStock_returns711() {
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_100)).thenReturn(product100());
        when(cartService.queryExist(GOODS_ON_SALE, SKU_100, UID)).thenReturn(null);
        Object result = controller.add(UID, addRequest(GOODS_ON_SALE, SKU_100, 6));
        assertEquals(711, errno(result));
        assertEquals("库存不足", errmsg(result));
    }

    /** TC-008｜AC-1｜SKU 不存在返回 711 */
    @Test
    public void add_newSku_productNotExist_returns711() {
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_100)).thenReturn(null);
        when(cartService.queryExist(GOODS_ON_SALE, SKU_100, UID)).thenReturn(null);
        assertEquals(711, errno(controller.add(UID, addRequest(GOODS_ON_SALE, SKU_100, 1))));
    }

    /** TC-009｜AC-1｜新 SKU 加购成功：写入快照字段、checked=true、id 防注入、返回件数 */
    @Test
    public void add_newSku_success_writesSnapshot() {
        LitemallGoods goods = goodsOnSale();
        LitemallGoodsProduct product = product50(); // 带 SKU 图
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goods);
        when(productService.findById(SKU_50)).thenReturn(product);
        when(cartService.queryExist(GOODS_ON_SALE, SKU_50, UID)).thenReturn(null);
        LitemallCart saved = cartItem3(); // 加购后 queryByUid 返回 2 件（模拟落库回填 id）
        when(cartService.queryByUid(UID)).thenReturn(carts(saved, addRequest(GOODS_ON_SALE, SKU_50, 2)));

        Object result = controller.add(UID, addRequest(GOODS_ON_SALE, SKU_50, 2));

        assertEquals(0, errno(result));
        assertEquals(5, data(result)); // 3 + 2 = 5 件

        ArgumentCaptor<LitemallCart> captor = ArgumentCaptor.forClass(LitemallCart.class);
        verify(cartService, times(1)).add(captor.capture());
        LitemallCart written = captor.getValue();
        assertNull("前端注入的 id 必须被置空", written.getId());
        assertEquals(Integer.valueOf(UID), written.getUserId());
        assertEquals(goods.getGoodsSn(), written.getGoodsSn());
        assertEquals(goods.getName(), written.getGoodsName());
        assertEquals(product.getPrice(), written.getPrice());
        assertEquals(product.getSpecifications(), written.getSpecifications());
        assertEquals("SKU 图优先于商品主图", product.getUrl(), written.getPicUrl());
        assertTrue("新加购项默认勾选", written.getChecked());
    }

    /** TC-010｜AC-1｜SKU 无图时快照使用商品主图 */
    @Test
    public void add_newSku_skuPicEmpty_usesGoodsPic() {
        LitemallGoods goods = goodsOnSale();
        LitemallGoodsProduct product = product100(); // url=null
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goods);
        when(productService.findById(SKU_100)).thenReturn(product);
        when(cartService.queryExist(GOODS_ON_SALE, SKU_100, UID)).thenReturn(null);
        when(cartService.queryByUid(UID)).thenReturn(carts(addRequest(GOODS_ON_SALE, SKU_100, 1)));

        controller.add(UID, addRequest(GOODS_ON_SALE, SKU_100, 1));

        ArgumentCaptor<LitemallCart> captor = ArgumentCaptor.forClass(LitemallCart.class);
        verify(cartService).add(captor.capture());
        assertEquals("无 SKU 图时使用商品主图", goods.getPicUrl(), captor.getValue().getPicUrl());
    }

    /** TC-011｜AC-1｜已存在 SKU：数量累加（3+2=5） */
    @Test
    public void add_existSku_accumulates() {
        LitemallCart exist = cartItem3();
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_100)).thenReturn(product100());
        when(cartService.queryExist(GOODS_ON_SALE, SKU_100, UID)).thenReturn(exist);
        when(cartService.queryByUid(UID)).thenReturn(carts(exist));
        when(cartService.updateById(exist)).thenReturn(1);

        Object result = controller.add(UID, addRequest(GOODS_ON_SALE, SKU_100, 2));

        assertEquals(0, errno(result));
        assertEquals("累加语义：3+2=5", 5, exist.getNumber().intValue());
        verify(cartService, times(1)).updateById(exist);
        verify(cartService, never()).add(any(LitemallCart.class));
    }

    /** TC-012｜AC-1｜已存在 SKU：累加后超库存返回 711（3+3>5） */
    @Test
    public void add_existSku_accumulateExceedStock_returns711() {
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_100)).thenReturn(product100());
        when(cartService.queryExist(GOODS_ON_SALE, SKU_100, UID)).thenReturn(cartItem3());

        Object result = controller.add(UID, addRequest(GOODS_ON_SALE, SKU_100, 3));

        assertEquals(711, errno(result));
        verify(cartService, never()).updateById(any(LitemallCart.class));
    }

    /** TC-013｜AC-1｜已知缺陷 D-01：购物车已有项但 SKU 已删除时 NPE（500 而非 711） */
    @Test(expected = NullPointerException.class)
    public void add_existSku_skuDeleted_npe_defectD01() {
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_100)).thenReturn(null); // SKU 已删除
        when(cartService.queryExist(GOODS_ON_SALE, SKU_100, UID)).thenReturn(cartItem3());

        controller.add(UID, addRequest(GOODS_ON_SALE, SKU_100, 1));
    }

    /** TC-014｜AC-1｜更新失败返回 505 */
    @Test
    public void add_existSku_updateFailed_returns505() {
        LitemallCart exist = cartItem3();
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_100)).thenReturn(product100());
        when(cartService.queryExist(GOODS_ON_SALE, SKU_100, UID)).thenReturn(exist);
        when(cartService.updateById(exist)).thenReturn(0);

        assertEquals(505, errno(controller.add(UID, addRequest(GOODS_ON_SALE, SKU_100, 2))));
    }

    /** TC-015｜AC-1｜已知缺陷 D-04：请求体 number 缺失时先于参数校验发生 NPE（应为 401） */
    @Test(expected = NullPointerException.class)
    public void add_numberMissing_npe_defectD04() {
        LitemallCart body = new LitemallCart();
        body.setGoodsId(GOODS_ON_SALE);
        body.setProductId(SKU_100); // number 为 null
        controller.add(UID, body);
    }

    // ═══════════════════ AC-2 立即购买 ═══════════════════

    /** TC-016｜AC-2｜未登录返回 501 */
    @Test
    public void fastadd_unlogin_returns501() {
        assertEquals(501, errno(controller.fastadd(null, addRequest(GOODS_ON_SALE, SKU_100, 1))));
    }

    /** TC-017｜AC-2｜商品下架返回 710 */
    @Test
    public void fastadd_goodsOffSale_returns710() {
        when(goodsService.findById(GOODS_OFF_SALE)).thenReturn(goodsOffSale());
        assertEquals(710, errno(controller.fastadd(UID, addRequest(GOODS_OFF_SALE, SKU_80_OFF, 1))));
    }

    /** TC-018｜AC-2｜新 SKU 立即购买成功并返回 cartId */
    @Test
    public void fastadd_newSku_returnsCartId() {
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_50)).thenReturn(product50());
        when(cartService.queryExist(GOODS_ON_SALE, SKU_50, UID)).thenReturn(null);

        Object result = controller.fastadd(UID, addRequest(GOODS_ON_SALE, SKU_50, 1));

        assertEquals(0, errno(result));
        verify(cartService, times(1)).add(any(LitemallCart.class));
    }

    /** TC-019｜AC-2｜覆盖语义：已存在 3 件，立即购买 1 件 → 数量覆盖为 1 而非累加 */
    @Test
    public void fastadd_existSku_overwritesNumber() {
        LitemallCart exist = cartItem3();
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_100)).thenReturn(product100());
        when(cartService.queryExist(GOODS_ON_SALE, SKU_100, UID)).thenReturn(exist);
        when(cartService.updateById(exist)).thenReturn(1);

        Object result = controller.fastadd(UID, addRequest(GOODS_ON_SALE, SKU_100, 1));

        assertEquals(0, errno(result));
        assertEquals("覆盖语义：3→1", 1, exist.getNumber().intValue());
        assertEquals("返回该购物车项 id", Integer.valueOf(CART_ID), data(result));
    }

    /** TC-020｜AC-2｜覆盖数量超过库存返回 711 */
    @Test
    public void fastadd_existSku_overwriteExceedStock_returns711() {
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_100)).thenReturn(product100());
        when(cartService.queryExist(GOODS_ON_SALE, SKU_100, UID)).thenReturn(cartItem3());

        assertEquals(711, errno(controller.fastadd(UID, addRequest(GOODS_ON_SALE, SKU_100, 6))));
    }

    // ═══════════════════ AC-3 修改数量 ═══════════════════

    /** TC-021｜AC-3｜未登录返回 501 */
    @Test
    public void update_unlogin_returns501() {
        assertEquals(501, errno(controller.update(null, updateRequest(CART_ID, GOODS_ON_SALE, SKU_100, 1))));
    }

    /** TC-022｜AC-3｜购物车项不存在（或越权）返回 402 */
    @Test
    public void update_cartNotExist_returns402() {
        when(cartService.findById(UID, CART_ID)).thenReturn(null);
        assertEquals(402, errno(controller.update(UID, updateRequest(CART_ID, GOODS_ON_SALE, SKU_100, 1))));
    }

    /** TC-023｜AC-3｜goodsId 与购物车项不一致返回 402 */
    @Test
    public void update_goodsIdMismatch_returns402() {
        when(cartService.findById(UID, CART_ID)).thenReturn(cartItem3());
        assertEquals(402, errno(controller.update(UID, updateRequest(CART_ID, GOODS_LOW_PRICE, SKU_100, 1))));
    }

    /** TC-024｜AC-3｜productId 与购物车项不一致返回 402 */
    @Test
    public void update_productIdMismatch_returns402() {
        when(cartService.findById(UID, CART_ID)).thenReturn(cartItem3());
        assertEquals(402, errno(controller.update(UID, updateRequest(CART_ID, GOODS_ON_SALE, SKU_50, 1))));
    }

    /** TC-025｜AC-3｜商品下架返回 710 */
    @Test
    public void update_goodsOffSale_returns710() {
        LitemallCart offSaleCart = cartItemOffSale(); // 下架商品的购物车项（goodsId=910002, productId=920003）
        when(cartService.findById(UID, CART_ID_OFFSALE)).thenReturn(offSaleCart);
        when(goodsService.findById(GOODS_OFF_SALE)).thenReturn(goodsOffSale());

        Object result = controller.update(UID, updateRequest(CART_ID_OFFSALE, GOODS_OFF_SALE, SKU_80_OFF, 1));
        assertEquals(710, errno(result));
        assertEquals("商品已下架", errmsg(result));
    }

    /** TC-026｜AC-3｜数量超库存：现状复用 710 错误码（缺陷 D-03，PRD §7 已声明） */
    @Test
    public void update_exceedStock_returns710_currentBehavior() {
        when(cartService.findById(UID, CART_ID)).thenReturn(cartItem3());
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_100)).thenReturn(product100());

        Object result = controller.update(UID, updateRequest(CART_ID, GOODS_ON_SALE, SKU_100, 6));
        assertEquals("现状语义：库存不足复用 710（缺陷 D-03）", 710, errno(result));
        assertEquals("库存不足", errmsg(result));
    }

    /** TC-027｜AC-3｜SKU 不存在（已删除）返回 710（现状语义） */
    @Test
    public void update_productDeleted_returns710_currentBehavior() {
        when(cartService.findById(UID, CART_ID)).thenReturn(cartItem3());
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_100)).thenReturn(null);

        assertEquals(710, errno(controller.update(UID, updateRequest(CART_ID, GOODS_ON_SALE, SKU_100, 1))));
    }

    /** TC-028｜AC-3｜修改成功返回 ok 且数量更新 */
    @Test
    public void update_success_returnsOk() {
        LitemallCart exist = cartItem3();
        when(cartService.findById(UID, CART_ID)).thenReturn(exist);
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_100)).thenReturn(product100());
        when(cartService.updateById(exist)).thenReturn(1);

        Object result = controller.update(UID, updateRequest(CART_ID, GOODS_ON_SALE, SKU_100, 2));

        assertEquals(0, errno(result));
        assertEquals(2, exist.getNumber().intValue());
    }

    /** TC-029｜AC-3｜更新失败返回 505 */
    @Test
    public void update_updateFailed_returns505() {
        LitemallCart exist = cartItem3();
        when(cartService.findById(UID, CART_ID)).thenReturn(exist);
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(productService.findById(SKU_100)).thenReturn(product100());
        when(cartService.updateById(exist)).thenReturn(0);

        assertEquals(505, errno(controller.update(UID, updateRequest(CART_ID, GOODS_ON_SALE, SKU_100, 2))));
    }

    // ═══════════════════ AC-4 勾选与删除 ═══════════════════

    /** TC-030｜AC-4｜未登录返回 501 */
    @Test
    public void checked_unlogin_returns501() {
        assertEquals(501, errno(controller.checked(null, "{\"productIds\":[920001],\"isChecked\":0}")));
    }

    /** TC-031｜AC-4｜productIds 缺失返回 401 */
    @Test
    public void checked_missingProductIds_returns401() {
        assertEquals(401, errno(controller.checked(UID, "{\"isChecked\":0}")));
    }

    /** TC-032｜AC-4｜isChecked 缺失返回 401 */
    @Test
    public void checked_missingIsChecked_returns401() {
        assertEquals(401, errno(controller.checked(UID, "{\"productIds\":[920001]}")));
    }

    /** TC-033｜AC-4｜批量取消勾选：更新勾选状态并返回最新购物车数据 */
    @Test
    public void checked_batchUncheck_returnsFreshCart() {
        LitemallCart exist = cartItem3();
        exist.setChecked(false);
        when(cartService.updateCheck(eq(UID), eq(Arrays.asList(SKU_100)), eq(false))).thenReturn(1);
        when(cartService.queryByUid(UID)).thenReturn(carts(exist));
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());

        Object result = controller.checked(UID, "{\"productIds\":[" + SKU_100 + "],\"isChecked\":0}");

        assertEquals(0, errno(result));
        verify(cartService, times(1)).updateCheck(eq(UID), eq(Arrays.asList(SKU_100)), eq(false));
        Map<String, Object> cartData = dataMap(result);
        Map<String, Object> cartTotal = (Map<String, Object>) cartData.get("cartTotal");
        assertEquals("取消勾选后 checkedGoodsCount=0", 0, cartTotal.get("checkedGoodsCount"));
        assertEquals("总件数不变", 3, cartTotal.get("goodsCount"));
    }

    /** TC-034｜AC-4｜未登录删除返回 501 */
    @Test
    public void delete_unlogin_returns501() {
        assertEquals(501, errno(controller.delete(null, "{\"productIds\":[920001]}")));
    }

    /** TC-035｜AC-4｜productIds 为空数组返回 401 */
    @Test
    public void delete_emptyProductIds_returns401() {
        assertEquals(401, errno(controller.delete(UID, "{\"productIds\":[]}")));
    }

    /** TC-036｜AC-4｜批量删除后返回最新购物车数据 */
    @Test
    public void delete_batch_returnsFreshCart() {
        when(cartService.delete(eq(Arrays.asList(SKU_100)), eq(UID))).thenReturn(1);
        when(cartService.queryByUid(UID)).thenReturn(carts());
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());

        Object result = controller.delete(UID, "{\"productIds\":[" + SKU_100 + "]}");

        assertEquals(0, errno(result));
        verify(cartService, times(1)).delete(eq(Arrays.asList(SKU_100)), eq(UID));
        Map<String, Object> cartData = dataMap(result);
        List<?> cartList = (List<?>) cartData.get("cartList");
        assertTrue("删除后购物车为空", cartList.isEmpty());
    }

    // ═══════════════════ AC-7 失效商品自动清理 ═══════════════════

    /** TC-037｜AC-7｜未登录返回 501 */
    @Test
    public void index_unlogin_returns501() {
        assertEquals(501, errno(controller.index(null)));
    }

    /** TC-038｜AC-7｜下架商品自动清理：直接删除且不出现在返回列表 */
    @Test
    public void index_offSaleGoods_autoCleaned() {
        LitemallCart valid = cartItem3();
        LitemallCart offSale = cartItemOffSale();
        when(cartService.queryByUid(UID)).thenReturn(carts(valid, offSale));
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(goodsService.findById(GOODS_OFF_SALE)).thenReturn(goodsOffSale());

        Object result = controller.index(UID);

        assertEquals(0, errno(result));
        verify(cartService, times(1)).deleteById(CART_ID_OFFSALE);
        Map<String, Object> cartData = dataMap(result);
        List<?> cartList = (List<?>) cartData.get("cartList");
        assertEquals("失效商品已清理，仅剩在售商品", 1, cartList.size());
        assertEquals(Integer.valueOf(CART_ID), ((LitemallCart) cartList.get(0)).getId());
    }

    /** TC-039｜AC-7｜已删除商品自动清理（goods=null） */
    @Test
    public void index_goodsDeleted_autoCleaned() {
        LitemallCart offSale = cartItemOffSale();
        when(cartService.queryByUid(UID)).thenReturn(carts(offSale));
        when(goodsService.findById(GOODS_OFF_SALE)).thenReturn(null);

        Object result = controller.index(UID);

        assertEquals(0, errno(result));
        verify(cartService, times(1)).deleteById(CART_ID_OFFSALE);
        List<?> cartList = (List<?>) dataMap(result).get("cartList");
        assertTrue(cartList.isEmpty());
    }

    /** TC-040｜AC-7｜汇总数据正确（件数/金额/勾选件数/勾选金额） */
    @Test
    public void index_totalsCorrect() {
        LitemallCart checkedItem = cartItem3();                    // 100 元 × 3，已勾选
        LitemallCart uncheckedItem = cartItemOffSale();            // 80 元 × 1，未勾选但商品在售
        LitemallGoods goodsB = goodsOffSale();
        goodsB.setIsOnSale(true); // 使其保留在列表中，仅验证汇总
        when(cartService.queryByUid(UID)).thenReturn(carts(checkedItem, uncheckedItem));
        when(goodsService.findById(GOODS_ON_SALE)).thenReturn(goodsOnSale());
        when(goodsService.findById(GOODS_OFF_SALE)).thenReturn(goodsB);

        Object result = controller.index(UID);

        assertEquals(0, errno(result));
        Map<String, Object> cartTotal = (Map<String, Object>) dataMap(result).get("cartTotal");
        assertEquals(4, cartTotal.get("goodsCount"));
        assertEquals(0, ((java.math.BigDecimal) cartTotal.get("goodsAmount")).compareTo(new java.math.BigDecimal("380")));
        assertEquals(0, ((java.math.BigDecimal) cartTotal.get("checkedGoodsAmount")).compareTo(new java.math.BigDecimal("300")));
    }

    // ═══════════════════ AC-8 购物车角标 ═══════════════════

    /** TC-041｜AC-8｜未登录返回 0（不返回 501） */
    @Test
    public void goodscount_unlogin_returns0() {
        Object result = controller.goodscount(null);
        assertEquals(0, errno(result));
        assertEquals(0, data(result));
    }

    /** TC-042｜AC-8｜已登录返回各 SKU 数量之和 */
    @Test
    public void goodscount_login_returnsTotalNumber() {
        LitemallCart a = cartItem3();                                   // 3 件
        LitemallCart b = cartItemOffSale(); b.setNumber((short) 2);     // 2 件
        when(cartService.queryByUid(UID)).thenReturn(carts(a, b));

        Object result = controller.goodscount(UID);

        assertEquals(0, errno(result));
        assertEquals(5, data(result));
    }
}
