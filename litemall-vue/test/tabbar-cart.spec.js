// tabbar-cart 购物车组件逻辑测试（CART 特性前端）
// 对应 TEST-STRATEGY-CART §3 前端单测：购物车勾选/金额计算/全选/删除
//
// 注意：原组件依赖全局注册 vant（main.js: Vue.use(Vant)）与全局变量 checkouttype，
// 本测试用 createLocalVue + Vue.use(vantMock) 模拟全局注册，并提供 checkouttype 全局变量。
import { createLocalVue, shallowMount } from '@vue/test-utils'
import Cart from '@/views/order/tabbar-cart.vue'
import * as api from '@/api/api'
import vantMock from '@/../test/mocks/vant.js'

// checkouttype 是 webpack DefinePlugin 注入的全局构建变量，jest 环境需手动提供
global.checkouttype = '1'

jest.mock('@/api/api', () => ({
  cartList: jest.fn(() => Promise.resolve({ data: { data: { cartList: [], cartTotal: {} } } })),
  cartChecked: jest.fn(() => Promise.resolve({ data: { errmsg: '成功' } })),
  cartDelete: jest.fn(() => Promise.resolve({ data: { errmsg: '成功' } })),
  cartUpdate: jest.fn(() => Promise.resolve({ data: { errmsg: '成功' } })),
  cartCheckedAll: jest.fn(() => Promise.resolve({ data: { errmsg: '成功' } })),
  cartGoodsCount: jest.fn(() => Promise.resolve({ data: { data: { cartTotal: {} } } }))
}))

const localVue = createLocalVue()
// 模拟原 main.js 的 Vue.use(Vant) 全局注册，消除 <van-*> 未注册警告
localVue.use(vantMock)

const factory = (data = {}) => {
  return shallowMount(Cart, {
    localVue,
    mocks: {
      $router: { push: jest.fn() }
    },
    data() {
      return Object.assign({ isEditor: false, checkedAll: false, isSubmit: false, checkedGoods: [], allGoods: [], goods: [] }, data)
    }
  })
}

describe('tabbar-cart 勾选与金额计算', () => {
  beforeEach(() => {
    jest.clearAllMocks()
  })

  it('init 成功后填充 goods/allGoods/checkedGoods', async () => {
    const cartList = [
      { id: 1, checked: 1, number: 1, productId: 11 },
      { id: 2, checked: 0, number: 2, productId: 22 }
    ]
    // mockResolvedValue（持续生效）：覆盖 created 自动触发的 init 与测试中手动调用的 init
    api.cartList.mockResolvedValue({ data: { data: { cartList, cartTotal: {} } } })
    const wrapper = factory()
    await wrapper.vm.init()
    expect(wrapper.vm.goods.length).toBe(2)
    expect(wrapper.vm.allGoods).toEqual([1, 2])
    expect(wrapper.vm.checkedGoods).toEqual([1]) // 仅 checked=1 的
  })

  it('getAllList 返回所有商品 id', () => {
    const wrapper = factory({
      goods: [{ id: 1 }, { id: 2 }, { id: 3 }]
    })
    expect(wrapper.vm.getAllList()).toEqual([1, 2, 3])
  })

  it('getCheckedList 仅返回 checked 商品的 id', () => {
    const wrapper = factory()
    const goods = [
      { id: 1, checked: 1 },
      { id: 2, checked: 0 },
      { id: 3, checked: 1 }
    ]
    expect(wrapper.vm.getCheckedList(goods)).toEqual([1, 3])
  })

  it('setCheckAll：已全选则清空，否则全选', () => {
    // 已全选 -> 清空
    let wrapper = factory({ allGoods: [1, 2], checkedGoods: [1, 2] })
    wrapper.vm.setCheckAll({ checked: true })
    expect(wrapper.vm.checkedGoods).toEqual([])

    // 未全选 -> 设为全部
    wrapper = factory({ allGoods: [1, 2], checkedGoods: [1] })
    wrapper.vm.setCheckAll({ checked: false })
    expect(wrapper.vm.checkedGoods).toEqual([1, 2])
  })

  it('toggle：勾选项变化后调用 cartChecked 带 productId', () => {
    const wrapper = factory({
      goods: [
        { id: 1, productId: 11 },
        { id: 2, productId: 22 }
      ],
      allGoods: [1, 2]
    })
    // 模拟勾选了 id=1（取消 2）
    wrapper.vm.toggle([1])
    // delProductIds 应为 [22]（id=2 未勾选）
    expect(api.cartChecked).toHaveBeenCalledWith({ productIds: [22], isChecked: 0 })
    // addProductIds 应为 [11]（id=1 勾选）
    expect(api.cartChecked).toHaveBeenCalledWith({ productIds: [11], isChecked: 1 })
  })

  it('cartSubmit 非编辑态跳转结算页', () => {
    const wrapper = factory({
      goods: [{ id: 1, productId: 11 }],
      checkedGoods: [1]
    })
    wrapper.vm.cartSubmit()
    expect(wrapper.vm.isSubmit).toBe(true)
  })
})
