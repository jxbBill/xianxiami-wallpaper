"use strict";
const stores_authStore = require("../stores/authStore.js");
const authStore = stores_authStore.useAuthStore();
function setToken(token) {
  authStore.setToken(token);
}
function getToken() {
  return authStore.getToken();
}
exports.getToken = getToken;
exports.setToken = setToken;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/auth.js.map
