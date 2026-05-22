"use strict";
const common_vendor = require("../common/vendor.js");
const utils_request = require("../utils/request.js");
const apiLogin = (code) => {
  return common_vendor.index.request({
    url: "http://localhost:8080/user/login",
    method: "POST",
    data: {
      code
    }
  });
};
function apiGetBanner() {
  return utils_request.request({
    url: "/banner/homeBanner"
  });
}
function apiGetNotice(data = {}) {
  return utils_request.request({
    url: "/notice/wallNewsDetail?id=653507c6466d417a3718e94b",
    data
  });
}
function apiGetDayRandom() {
  return utils_request.request({
    url: "/wallpaper/randomWall"
  });
}
function apiGetClassify(data = {}) {
  return utils_request.request({
    url: "/wallpaperClassify/classify",
    data
  });
}
function apiGetClassList(data = {}) {
  return utils_request.request({
    url: "/wallpaper/wallList",
    data
  });
}
function apiGetSetupScore(data = {}) {
  return utils_request.request({
    url: "/wallpaper/setupScore",
    data
  });
}
function apiWriteDownload(data = {}) {
  return utils_request.request({
    url: "/wallpaper/downloadWall",
    data
  });
}
function apiDetailWall(data = {}) {
  return utils_request.request({
    url: "/wallpaper/detailWall",
    data
  });
}
function apiUserInfo() {
  return utils_request.request({
    url: "/user/userInfo"
  });
}
function apiGetHistoryList(data = {}) {
  return utils_request.request({
    url: "/user/userWallList",
    data
  });
}
function apiNoticeDetail(data = {}) {
  return utils_request.request({
    url: "/notice/wallNewsDetail",
    data
  });
}
function apiSearchData(data = {}) {
  return utils_request.request({
    url: "/wallpaper/searchWall",
    data
  });
}
exports.apiDetailWall = apiDetailWall;
exports.apiGetBanner = apiGetBanner;
exports.apiGetClassList = apiGetClassList;
exports.apiGetClassify = apiGetClassify;
exports.apiGetDayRandom = apiGetDayRandom;
exports.apiGetHistoryList = apiGetHistoryList;
exports.apiGetNotice = apiGetNotice;
exports.apiGetSetupScore = apiGetSetupScore;
exports.apiLogin = apiLogin;
exports.apiNoticeDetail = apiNoticeDetail;
exports.apiSearchData = apiSearchData;
exports.apiUserInfo = apiUserInfo;
exports.apiWriteDownload = apiWriteDownload;
//# sourceMappingURL=../../.sourcemap/mp-weixin/api/apis.js.map
