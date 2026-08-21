module.exports = {
  testEnvironment: 'jsdom',
  transform: {
    '^.+\\.vue$': '@vue/vue2-jest',
    '^.+\\.jsx?$': ['babel-jest', {
      presets: [['@babel/preset-env', { targets: { node: 'current' } }]]
    }]
  },
  moduleFileExtensions: ['js', 'json', 'vue'],
  // @ 别名指向 src；vant mock 避免加载样式
  moduleNameMapper: {
    '^@/(.*)$': '<rootDir>/src/$1',
    '^vant$': '<rootDir>/test/mocks/vant.js'
  },
  transformIgnorePatterns: ['/node_modules/(?!(@babel|core-js|regenerator-runtime)/)'],
  testMatch: ['<rootDir>/test/**/*.spec.js']
}
