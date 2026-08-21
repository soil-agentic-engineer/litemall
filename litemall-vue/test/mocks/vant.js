// 单测用 vant mock：避免加载组件样式（babel-plugin-import style:true 会在真实包引入 css）。
// 组件在局部 components 中使用 [Card.name]: Card 形式，同时模板依赖全局注册的 van-* 标签
// （原 main.js 通过 Vue.use(Vant) 全局注册）。本 mock 提供 install 方法模拟全局注册。
const makeComponent = name => ({ name, render: () => null })

const components = {
  Card: makeComponent('Card'),
  Tag: makeComponent('Tag'),
  Stepper: makeComponent('Stepper'),
  Checkbox: makeComponent('Checkbox'),
  CheckboxGroup: makeComponent('CheckboxGroup'),
  SubmitBar: makeComponent('SubmitBar'),
  Icon: makeComponent('Icon'),
  Dialog: {
    confirm: jest.fn(() => Promise.resolve()),
    alert: jest.fn(() => Promise.resolve())
  }
}

// 模拟 Vue.use(Vant)：将每个组件按 vant 约定注册为 van-<kebab-name>
const install = Vue => {
  Object.keys(components).forEach(key => {
    if (key === 'Dialog') return
    const name = components[key].name
    const kebab = name.replace(/([a-z])([A-Z])/g, '$1-$2').toLowerCase()
    Vue.component('van-' + kebab, components[key])
  })
}

module.exports = Object.assign({}, components, { install })
