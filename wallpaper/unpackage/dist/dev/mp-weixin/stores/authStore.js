"use strict";
const common_vendor = require("../common/vendor.js");
const useAuthStore = common_vendor.defineStore("auth", {
  state: () => ({
    token: null
  }),
  actions: {
    setToken(token) {
      this.token = token;
    },
    getToken() {
      return this.token;
    },
    clearToken() {
      this.token = null;
    }
  }
});
exports.useAuthStore = useAuthStore;
//# sourceMappingURL=../../.sourcemap/mp-weixin/stores/authStore.js.map
