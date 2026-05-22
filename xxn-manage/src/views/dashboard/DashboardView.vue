<template>
  <div class="dashboard-management">
    <el-card class="box-card">
      <div style="display: flex; justify-content: space-between; align-items: center;">
        <h1>系统数据可视化（数据截至 {{ getYesterdayDate() }}）</h1>
        <el-button style="margin-right: 20px;" type="primary" @click="exportUserData">导出近7天的用户数据</el-button>
      </div>
      <div class="charts-container">
        <el-row :gutter="20">
          <!-- 饼图：壁纸类别数量及比例 -->
          <el-col :span="12">
            <el-card class="chart-card">
              <div class="card-header">
                <h3>壁纸类别分布</h3>
              </div>
              <div id="category-pie-chart" class="chart"></div>
            </el-card>
          </el-col>
          
          <!-- 柱状图：下载量前8的壁纸 -->
          <el-col :span="12">
            <el-card class="chart-card">
              <div class="card-header">
                <h3>下载量前8壁纸</h3>
              </div>
              <div id="download-bar-chart" class="chart"></div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 10px;">
          <!-- 柱状图：评分前8的壁纸 -->
          <el-col :span="12">
            <el-card class="chart-card">
              <div class="card-header">
                <h3>平均评分前8壁纸</h3>
              </div>
              <div id="rating-bar-chart" class="chart"></div>
            </el-card>
          </el-col>
          
          <!-- 柱状图：发布数量前8的用户 -->
          <el-col :span="12">
            <el-card class="chart-card">
              <div class="card-header">
                <h3>发布数量前8用户</h3>
              </div>
              <div id="publisher-bar-chart" class="chart"></div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 10px;">
          <!-- 最新上传壁纸列表 -->
          <el-col :span="12">
          <el-card class="chart-card">
            <div class="card-header">
              <h3>最新上传壁纸</h3>
            </div>
            <div class="table-container">
              <el-table :data="latestWallpapers" style="width: 100%">
                <el-table-column prop="id" label="ID" width="100" show-overflow-tooltip></el-table-column>
                <el-table-column label="缩略图" width="80">
                  <template #default="scope">
                    <el-image 
                      style="width: 60px; height: 90px" 
                      :src="scope.row.wallpaperUrl" 
                      fit="cover"
                      @click="previewImage(scope.row.wallpaperUrl)"  
                    ></el-image>
                  </template>
                </el-table-column>
                <el-table-column prop="wallpaperDesc" label="简介" width="170" show-overflow-tooltip></el-table-column>
                <el-table-column prop="publisher" label="发布者" width="120" show-overflow-tooltip></el-table-column>
                <el-table-column prop="createTime" label="发布时间" width="140"></el-table-column>
              </el-table>
            </div>
          </el-card>
        </el-col>

          <!-- 管理员操作折线图 -->
          <el-col :span="12">
            <el-card class="chart-card">
              <div class="card-header">
                <h3>管理员近7天操作次数</h3>
              </div>
              <div id="admin-line-chart" class="chart"></div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>

    <!-- 引入 GlobalImagePreview 组件 -->
    <GlobalImagePreview ref="imagePreview"></GlobalImagePreview>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import * as echarts from 'echarts';
import { 
  getDashboardDataService,
  getTopDownloadaService, 
  getTopAvgScoreService,
  getTopPublisherService,
  getLatestWallpaperService,
  getAdminOperationService,
  exportUserDataService } from '@/api/dashboard.js';
import GlobalImagePreview from '@/components/GlobalImagePreview.vue'; // 引入 GlobalImagePreview 组件

// 获取昨天的日期
const getYesterdayDate = () => {
  const today = new Date();
  const yesterday = new Date(today);
  yesterday.setDate(today.getDate() - 1);

  const year = yesterday.getFullYear();
  const month = String(yesterday.getMonth() + 1).padStart(2, '0'); // Months are zero-based
  const day = String(yesterday.getDate()).padStart(2, '0');

  return `${year}-${month}-${day}`;
};

//----------- 壁纸类别分布数据 -----------
// 壁纸类别分布数据
const categoryData = ref([]);
// 获取壁纸类别分布数据
const fetchCategoryData = async () => {
  try {
    const res = await getDashboardDataService();
    if (res.data && Array.isArray(res.data)) {
      // 将后端返回的数据转换为饼图所需的格式
      categoryData.value = res.data.map(item => ({
        name: item.classname,
        value: item.count
      }));
      // 重新初始化饼图
      initCategoryPieChart();
    }
  } catch (error) {
    console.error('获取壁纸类别分布数据失败:', error);
  }
};
// 初始化饼图：壁纸类别分布
const initCategoryPieChart = () => {
  const categoryPieChart = echarts.init(document.getElementById('category-pie-chart'));
  const categoryOption = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 10,
      data: categoryData.value.map(item => item.name)
    },
    series: [
      {
        name: '壁纸类别',
        type: 'pie',
        radius: ['50%', '70%'],
        avoidLabelOverlap: false,
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '16',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: categoryData.value
      }
    ]
  };
  categoryPieChart.setOption(categoryOption);
  
  // 窗口大小变化时重新调整图表大小
  window.addEventListener('resize', () => {
    categoryPieChart.resize();
  });
};

//----------- 下载量前8壁纸数据 -----------
// 下载量前8壁纸数据
const downloadTopWallpapers = ref([]);
// 获取下载量前8壁纸数据
const fetchTopDownloadData = async () => {
  try {
    const res = await getTopDownloadaService();
    if (res.data && Array.isArray(res.data)) {
      // 将后端返回的数据转换为柱状图所需的格式
      downloadTopWallpapers.value = res.data.map(item => ({
        id: item.wallid,
        downloads: item.downloadCounts
      }));
      // 重新初始化下载量柱状图
      initDownloadBarChart();
    }
  } catch (error) {
    console.error('获取下载量前8壁纸数据失败:', error);
  }
};
// 初始化柱状图：下载量前8的壁纸
const initDownloadBarChart = () => {
  const downloadBarChart = echarts.init(document.getElementById('download-bar-chart'));
  const downloadOption = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: function(params) {
        // 显示完整的壁纸ID
        const originalId = params[0].data.id;
        return `ID: ${originalId}<br/>下载量: ${params[0].value}`;
      }
    },
    xAxis: {
      type: 'category',
      data: downloadTopWallpapers.value.map(item => ({
        value: item.id.length > 10 ? item.id.substring(0, 7) + '...' : item.id,
        id: item.id // 存储原始 ID
      })),
      axisLabel: {
        interval: 0,
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      name: '下载量'
    },
    series: [
      {
        data: downloadTopWallpapers.value.map(item => ({
          value: item.downloads,
          id: item.id // 添加 id 属性
        })),
        type: 'bar',
        showBackground: true,
        backgroundStyle: {
          color: 'rgba(180, 180, 180, 0.2)'
        }
      }
    ]
  };
  downloadBarChart.setOption(downloadOption);
  
  // 窗口大小变化时重新调整图表大小
  window.addEventListener('resize', () => {
    downloadBarChart.resize();
  });
};

//----------- 平均评分前8壁纸数据 -----------
// 平均评分前8壁纸数据
const ratingTopWallpapers = ref([]);
// 获取平均评分前8壁纸数据
const fetchTopAvgScoreData = async () => {
  try {
    const res = await getTopAvgScoreService()
    if (res.data && Array.isArray(res.data)) {
      // 转换数据格式并截断ID
      ratingTopWallpapers.value = res.data.map(item => ({
        id: item.wallid,
        avg_score: item.avg_score,
        shortId: item.wallid.length > 10 ? item.wallid.substring(0, 7) + '...' : item.wallid
      }))
      // 初始化柱状图
      initRatingBarChart()
    }
  } catch (error) {
    console.error('获取平均评分前8壁纸数据失败:', error)
  }
}
// 初始化柱状图：平均评分前8的壁纸
const initRatingBarChart = () => {
  const chartDom = document.getElementById('rating-bar-chart')
  const myChart = echarts.init(chartDom)

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: function (params) {
        // 显示完整的 wallid
        return `ID: ${params[0].data.id}<br/>平均评分: ${params[0].value}`
      }
    },
    xAxis: {
      type: 'category',
      data: ratingTopWallpapers.value.map(item => item.shortId), // 使用截断后的ID
      axisLabel: {
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      name: '平均评分'
    },
    series: [{
      type: 'bar',
      data: ratingTopWallpapers.value.map(item => ({
        value: item.avg_score,
        id: item.id // 保留原始ID用于tooltip展示
      })),
      showBackground: true,
      backgroundStyle: {
        color: 'rgba(180, 180, 180, 0.2)'
      }
    }]
  }

  myChart.setOption(option)

  window.addEventListener('resize', () => {
    myChart.resize()
  })
}

//----------- 发布数量前8的发布者数据 --------
const topPublishers = ref([]); 
// 获取发布数量前8的发布者数据
const fetchTopPublisherData = async () => {
  try {
    const res = await getTopPublisherService();
    if (res.data && Array.isArray(res.data)) {
      // 转换数据格式并截断昵称
      topPublishers.value = res.data.map(item => ({
        nickname: item.nickname,
        count: item.count,
        shortNickname: item.nickname.length > 6 ? item.nickname.substring(0, 4) + '...' : item.nickname
      }));
      // 初始化柱状图
      initPublisherBarChart();
    }
  } catch (error) {
    console.error('获取发布数量前8的发布者数据失败:', error);
  }
};
// 初始化柱状图：发布数量前8的用户
const initPublisherBarChart = () => {
  const chartDom = document.getElementById('publisher-bar-chart');
  const myChart = echarts.init(chartDom);

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: function (params) {
        // 显示完整的nickname
        return `发布者: ${params[0].data.nickname}<br/>发布数量: ${params[0].value}`;
      }
    },
    xAxis: {
      type: 'category',
      data: topPublishers.value.map(item => item.shortNickname), // 使用截断后的昵称
      axisLabel: {
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      name: '发布数量'
    },
    series: [{
      type: 'bar',
      data: topPublishers.value.map(item => ({
        value: item.count,
        nickname: item.nickname // 保留原始昵称用于tooltip展示
      })),
      showBackground: true,
      backgroundStyle: {
        color: 'rgba(180, 180, 180, 0.2)'
      }
    }]
  };

  myChart.setOption(option);

  window.addEventListener('resize', () => {
    myChart.resize();
  });
};

//----------- 最新上传的5张壁纸 -----------
const latestWallpapers = ref([]);
// 获取最新上传壁纸数据
const fetchLatestWallpaperData = async () => {
  try {
    const res = await getLatestWallpaperService();
    if (res.data && Array.isArray(res.data)) {
      // 转换数据格式并截断过长字段
      latestWallpapers.value = res.data.map(item => ({
        id: item.id,
        wallpaperUrl: item.small_picurl,
        wallpaperDesc: item.description, // 不再手动截断，使用 show-overflow-tooltip
        publisher: item.nickname,
        createTime: formatTime(item.create_time)
      }));
    }
  } catch (error) {
    console.error('获取最新上传壁纸数据失败:', error);
  }
};

// 时间格式化函数
const formatTime = (time) => {
  const date = new Date(time);
  return `${date.getFullYear()}-${padZero(date.getMonth()+1)}-${padZero(date.getDate())} ${padZero(date.getHours())}:${padZero(date.getMinutes())}:${padZero(date.getSeconds())}`;
};

const padZero = (num) => {
  return num < 10 ? '0' + num : num;
};

const imagePreview = ref(null); // 用于引用 GlobalImagePreview 组件

const previewImage = (src) => {
  imagePreview.value.openPreview(src); // 调用 GlobalImagePreview 的 openPreview 方法
};

//----------- 管理员近7天操作次数 -----------
// 获取管理员近7天操作次数数据
const fetchAdminOperationData = async () => {
  try {
    const res = await getAdminOperationService(); // 调用接口
    console.log("Admin operation response:", res); // 打印响应数据

    if (res.data && Array.isArray(res.data)) {
      // 提取年份
      const year = res.data[0]?.logDate.split("-")[0]; // 修正字段名

      // 处理数据
      const chartData = res.data.map(item => {
        const [yyyy, mm, dd] = item.logDate.split("-");
        return {
          date: `${mm}-${dd}`,
          count: item.recordCount // 修正字段名
        };
      });
      console.log("Processed admin operation data:", chartData); // 打印处理后的数据

      // 更新图表
      const chartElement = document.getElementById("admin-line-chart");
      if (chartElement) {
        const adminLineChart = echarts.init(chartElement);
        const xAxisData = chartData.map(item => item.date);
        const seriesData = chartData.map(item => item.count);

        const adminOption = {
          tooltip: {
            trigger: "axis"
          },
          xAxis: {
            type: "category",
            data: xAxisData,
            name: `日期(${year})`,
            nameLocation: 'middle',  // 将名称位置调整为中间
            nameGap: 30, // 增加名称与轴线之间的距离
          },
          yAxis: {
            type: "value",
            name: "操作次数"
          },
          series: [
            {
              data: seriesData,
              type: "line",
              smooth: true
            }
          ]
        };
        console.log("Admin line chart option:", adminOption); // 打印配置选项

        adminLineChart.setOption(adminOption);

        // 监听窗口变化
        window.addEventListener("resize", () => {
          adminLineChart.resize();
        });
      } else {
        console.error("Admin line chart element not found!");
      }
    }
  } catch (error) {
    console.error("获取管理员操作数据失败:", error);
  }
};

//----------- 导出近7天的用户数据 -----------
const exportUserData = async () => {
  try {
    const response = await exportUserDataService();

    // 创建一个 Blob 对象
    const blob = new Blob([response.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });

    // 创建一个链接元素
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = '近7天的用户数据.xlsx'; // 设置文件名

    // 触发点击事件
    link.click();

    // 释放 URL 对象
    URL.revokeObjectURL(link.href);
  } catch (error) {
    console.error("导出用户数据失败:", error);
  }
}



// 页面加载时初始化图表
onMounted(() => {
  // 确保DOM已经渲染完成
  setTimeout(() => {
    // 先获取壁纸类别分布数据
    fetchCategoryData();
    // 获取下载量前8壁纸数据
    fetchTopDownloadData();
    // 获取平均评分前8壁纸数据
    fetchTopAvgScoreData();
    // 获取发布数量前8的发布者数据
    fetchTopPublisherData(); 
    //获取最新上传壁纸数据
    fetchLatestWallpaperData();
    // 获取管理员操作数据
    fetchAdminOperationData(); 
  }, 100);
});
</script>

<style scoped>
.dashboard-management {
  padding: 10px;
  height: calc(100vh - 100px);
}

.box-card {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.charts-container {
  flex: 1;
  overflow-y: auto;
  padding-right: 5px;
  max-height: calc(100vh - 200px);
}

.chart-card {
  margin-bottom: 10px;
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.card-header h3 {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
}

.chart {
  height: 180px;
}

.table-container {
  height: 180px;
  overflow-y: auto;
}

/* 表格样式 */
:deep(.el-table) {
  font-size: 12px;
}

:deep(.el-table th) {
  padding: 5px 0;
}

:deep(.el-table td) {
  padding: 5px 0;
}

/* 自定义滚动条样式 */
.charts-container::-webkit-scrollbar {
  width: 6px;
}

.charts-container::-webkit-scrollbar-thumb {
  background-color: #dcdfe6;
  border-radius: 3px;
}

.charts-container::-webkit-scrollbar-track {
  background-color: #f5f7fa;
}
</style>