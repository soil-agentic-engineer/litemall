// 测试环境（jest 运行时 NODE_ENV=test）使用简化 preset，避免 @vue/app 要求 polyfills 选项，
// 同时跳过 vant 的 babel-plugin-import（会引入 css 导致 jest 解析失败）。
// 非测试环境（vue-cli-service build/serve）保持原 Vue CLI 3 配置不变。
let config
if (process.env.NODE_ENV === 'test') {
  config = {
    presets: ['@babel/preset-env']
  }
} else {
  config = {
    presets: ['@vue/app'],
    plugins: [
      'lodash',
      [
        'import',
        {
          libraryName: 'vant',
          libraryDirectory: 'es',
          style: true
        },
        'vant'
      ]
    ]
  }
}
module.exports = config
