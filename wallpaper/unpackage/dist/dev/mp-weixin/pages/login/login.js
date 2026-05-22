"use strict";
const common_vendor = require("../../common/vendor.js");
const common_assets = require("../../common/assets.js");
const api_apis = require("../../api/apis.js");
const utils_auth = require("../../utils/auth.js");
const _sfc_main = {
  __name: "login",
  setup(__props) {
    const login = async () => {
      try {
        const { code } = await common_vendor.index.login({ provider: "weixin" });
        const res = await api_apis.apiLogin(code);
        const token = res.data.data.token;
        utils_auth.setToken(token);
        common_vendor.index.redirectTo({ url: "/pages/index/index" });
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/login/login.vue:24", "登录失败:", error);
        common_vendor.index.showToast({ title: "登录失败，请稍后重试", icon: "none" });
      }
    };
    return (_ctx, _cache) => {
      return {
        a: common_assets._imports_0$1,
        b: common_vendor.o(login)
      };
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-e4e4508d"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/login/login.js.map
