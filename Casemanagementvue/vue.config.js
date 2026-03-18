const { defineConfig } = require("@vue/cli-service");
module.exports = defineConfig({
  transpileDependencies: true,/**表示vue项目中哪些包需要被webpack处理 */
  devServer: {
    port:8081,//前端端口
    client: {//浏览器控制台的配置
      overlay: {
        warnings: false,
        errors: false
      }
    }
  },
  lintOnSave: false, // 关闭保存时的lint检查
});
