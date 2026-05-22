"use strict";
Object.defineProperty(exports, Symbol.toStringTag, { value: "Module" });
const common_vendor = require("./common/vendor.js");
const stores_authStore = require("./stores/authStore.js");
if (!Math) {
  "./pages/index/index.js";
  "./pages/classify/classify.js";
  "./pages/user/user.js";
  "./pages/classlist/classlist.js";
  "./pages/preview/preview.js";
  "./pages/notice/notice.js";
  "./pages/notice/detail.js";
  "./pages/search/search.js";
  "./pages/login/login.js";
}
const _sfc_main = {
  onLaunch: function() {
    common_vendor.index.__f__("log", "at App.vue:5", "App Launch");
    const token = common_vendor.index.getStorageSync("token");
    if (!token) {
      common_vendor.index.redirectTo({
        url: "/pages/login/login"
      });
    } else {
      common_vendor.index.redirectTo({
        url: "/pages/user/user"
      });
    }
  },
  onShow: function() {
    common_vendor.index.__f__("log", "at App.vue:21", "App Show");
  },
  onHide: function() {
    common_vendor.index.__f__("log", "at App.vue:24", "App Hide");
  }
};
function createApp() {
  const app = common_vendor.createSSRApp(_sfc_main);
  const pinia = common_vendor.createPinia();
  app.use(pinia);
  const authStore = stores_authStore.useAuthStore();
  let hideTimeout = null;
  common_vendor.index.onAppHide(() => {
    common_vendor.index.__f__("log", "at main.js:31", "小程序进入后台");
    hideTimeout = setTimeout(() => {
      authStore.clearToken();
      common_vendor.index.__f__("log", "at main.js:36", "token 已清除");
    }, 30 * 60 * 1e3);
    getApp().globalData.hideTimeout = hideTimeout;
  });
  common_vendor.index.onAppShow(() => {
    common_vendor.index.__f__("log", "at main.js:45", "小程序回到前台");
    if (getApp().globalData.hideTimeout) {
      clearTimeout(getApp().globalData.hideTimeout);
      getApp().globalData.hideTimeout = null;
    }
  });
  return {
    app
  };
}
createApp().app.mount("#app");
exports.createApp = createApp;
//# sourceMappingURL=../.sourcemap/mp-weixin/app.js.map
