<template>
  <div class="monitor-container">
    <!-- 新增测试钉钉告警按钮 -->
    <el-button
      type="primary"
      style="margin-bottom: 15px;"
      @click="testDingTalkAlert"
    >
      测试钉钉告警推送
    </el-button>

    <!-- ======== 智能推荐卡片 ======== -->
    <el-card class="recommendation-card" v-loading="recommendationLoading">
      <template #header>
        <div class="card-header">
          <el-icon><Sunny /></el-icon>
          <span>智能温度推荐</span>
        </div>
      </template>
      
      <div v-if="recommendation" class="recommendation-content">
        <div class="weather-info">
          <p>🌡️ 室外温度：<span class="temp">{{ recommendation.outdoorTemp }}°C</span></p>
          <p>🏠 室内温度：<span class="temp">{{ recommendation.indoorTemp }}°C</span></p>
          <p>☁️ 天气状况：<span class="weather-text">{{ recommendation.weatherText }}</span></p>
        </div>
        
        <div class="recommendation-result">
          <el-tag type="success" size="large" effect="dark">
            💡 推荐设置：{{ recommendation.recommendedTemp }}°C
          </el-tag>
          <p class="saving-tip">
            📉 预计节能：{{ recommendation.savingRate }}%
          </p>
        </div>
        
        <el-button 
          type="primary" 
          size="large" 
          @click="applyRecommendation"
          :disabled="!recommendation">
          一键应用推荐
        </el-button>
      </div>
      
      <div v-else class="loading-tip">
        <el-icon class="is-loading"><Loading /></el-icon>
        正在加载推荐数据...
      </div>
    </el-card>

    <!-- 中央空调设备状态及温湿度监测（按楼层/区域展示） -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>中央空调设备状态及温湿度监测（按楼层/区域展示）</span>
        </div>
      </template>

      <div class="monitor-content" style="color: #000;">
        <el-row :gutter="20">
          <!-- 楼层1 办公区域 -->
          <el-col :span="5">
            <el-card 
              shadow="hover" 
              :style="{ 
                backgroundImage: 'url(src/images/index1.png)',
                border: `2px solid ${getDeviceStatusColor(floorData[0].deviceStatus)}`
              }"
              class="device-card"
            >
              <template #header>
                <div class="temperature-header">
                  <span style="color: #fdfdfdff;">1层</span>
                  <el-tag :type="getDeviceStatusTagType(floorData[0].deviceStatus)">
                    {{ floorData[0].deviceStatus === 'normal' ? '正常' : '异常' }}
                  </el-tag>
                </div>
              </template>
              <div class="temperature-chart">
                <div class="temp-info">
                  <div class="humidity-display">
                    <el-icon class="temp-icon"><Sunny /></el-icon>
                    <span  
                      :style="{ 
                        color: floorData[0].temp > 30 ? '#f56c6c' : '#ffffffff',
                        fontWeight: floorData[0].temp > 30 ? 'bold' : 'normal'
                      }"
                    >
                      温度：{{ floorData[0].temp.toFixed(1) }}°C
                    </span>
                    <el-tag v-if="floorData[0].temp > 30" type="danger" size="mini">异常</el-tag>
                  </div>
                  <div class="humidity-display">
                    <el-icon class="humidity-icon"><Stopwatch /></el-icon>
                    <span  
                      :style="{ 
                        color: isHumidityAbnormal(floorData[0].humidity) ? '#f56c6c' : '#ffffffff',
                        fontWeight: isHumidityAbnormal(floorData[0].humidity) ? 'bold' : 'normal'
                      }"
                    >
                      湿度：{{ floorData[0].humidity.toFixed(1) }}%
                    </span>
                  </div>
                  <div class="time-display">
                    <el-icon><Timer /></el-icon>
                    <span style="color: #ffffffff;">更新时间：{{ updateTime }}</span>
                  </div>
                  <div style="margin-top: 10px;">
                    <el-button 
                      size="mini" 
                      type="primary" 
                      @click="openTrendDialog(1, 'temperature')"
                      style="margin-right: 5px;"
                    >
                      温度趋势
                    </el-button>
                    <el-button 
                      size="mini" 
                      type="primary" 
                      @click="openTrendDialog(1, 'humidity')"
                    >
                      湿度趋势
                    </el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>

          <!-- 楼层2 会议室区域 -->
          <el-col :span="5">
            <el-card 
              shadow="hover" 
              :style="{ 
                backgroundImage: 'url(src/images/index2.png)',
                border: `2px solid ${getDeviceStatusColor(floorData[1].deviceStatus)}`
              }"
              class="device-card"
            >
              <template #header>
                <div class="temperature-header">
                  <span style="color: #fdfdfdff;">2层</span>
                  <el-tag :type="getDeviceStatusTagType(floorData[1].deviceStatus)">
                    {{ floorData[1].deviceStatus === 'normal' ? '正常' : '异常' }}
                  </el-tag>
                </div>
              </template>
              <div class="temperature-chart">
                <div class="temp-info">
                  <div class="humidity-display">
                    <el-icon class="temp-icon"><Sunny /></el-icon>
                    <span  
                      :style="{ 
                        color: floorData[1].temp > 30 ? '#f56c6c' : '#ffffffff',
                        fontWeight: floorData[1].temp > 30 ? 'bold' : 'normal'
                      }"
                    >
                      温度：{{ floorData[1].temp.toFixed(1) }}°C
                    </span>
                    <el-tag v-if="floorData[1].temp > 30" type="danger" size="mini">异常</el-tag>
                  </div>
                  <div class="humidity-display">
                    <el-icon class="humidity-icon"><Stopwatch /></el-icon>
                    <span  
                      :style="{ 
                        color: isHumidityAbnormal(floorData[1].humidity) ? '#f56c6c' : '#ffffffff',
                        fontWeight: isHumidityAbnormal(floorData[1].humidity) ? 'bold' : 'normal'
                      }"
                    >
                      湿度：{{ floorData[1].humidity.toFixed(1) }}%
                    </span>
                  </div>
                  <div class="time-display">
                    <el-icon><Timer /></el-icon>
                    <span style="color: #ffffffff;">更新时间：{{ updateTime }}</span>
                  </div>
                  <div style="margin-top: 10px;">
                    <el-button 
                      size="mini" 
                      type="primary" 
                      @click="openTrendDialog(2, 'temperature')"
                      style="margin-right: 5px;"
                    >
                      温度趋势
                    </el-button>
                    <el-button 
                      size="mini" 
                      type="primary" 
                      @click="openTrendDialog(2, 'humidity')"
                    >
                      湿度趋势
                    </el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>

          <!-- 楼层3 机房区域 -->
          <el-col :span="5">
            <el-card 
              shadow="hover" 
              :style="{ 
                backgroundImage: 'url(src/images/index3.png)',
                border: `2px solid ${getDeviceStatusColor(floorData[2].deviceStatus)}`
              }"
              class="device-card"
            >
              <template #header>
                <div class="temperature-header">
                  <span style="color: #fdfdfdff;">3层</span>
                  <el-tag :type="getDeviceStatusTagType(floorData[2].deviceStatus)">
                    {{ floorData[2].deviceStatus === 'normal' ? '正常' : '异常' }}
                  </el-tag>
                </div>
              </template>
              <div class="temperature-chart">
                <div class="temp-info">
                  <div class="humidity-display">
                    <el-icon class="temp-icon"><Sunny /></el-icon>
                    <span  
                      :style="{ 
                        color: floorData[2].temp > 30 ? '#f56c6c' : '#ffffffff',
                        fontWeight: floorData[2].temp > 30 ? 'bold' : 'normal'
                      }"
                    >
                      温度：{{ floorData[2].temp.toFixed(1) }}°C
                    </span>
                    <el-tag v-if="floorData[2].temp > 30" type="danger" size="mini">异常</el-tag>
                  </div>
                  <div class="humidity-display">
                    <el-icon class="humidity-icon"><Stopwatch /></el-icon>
                    <span  
                      :style="{ 
                        color: isHumidityAbnormal(floorData[2].humidity) ? '#f56c6c' : '#ffffffff',
                        fontWeight: isHumidityAbnormal(floorData[2].humidity) ? 'bold' : 'normal'
                      }"
                    >
                      湿度：{{ floorData[2].humidity.toFixed(1) }}%
                    </span>
                  </div>
                  <div class="time-display">
                    <el-icon><Timer /></el-icon>
                    <span style="color: #ffffffff;">更新时间：{{ updateTime }}</span>
                  </div>
                  <div style="margin-top: 10px;">
                    <el-button 
                      size="mini" 
                      type="primary" 
                      @click="openTrendDialog(3, 'temperature')"
                      style="margin-right: 5px;"
                    >
                      温度趋势
                    </el-button>
                    <el-button 
                      size="mini" 
                      type="primary" 
                      @click="openTrendDialog(3, 'humidity')"
                    >
                      湿度趋势
                    </el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>

          <!-- 楼层4 展厅区域 -->
          <el-col :span="5">
            <el-card 
              shadow="hover" 
              :style="{ 
                backgroundImage: 'url(src/images/index4.png)',
                border: `2px solid ${getDeviceStatusColor(floorData[3].deviceStatus)}`
              }"
              class="device-card"
            >
              <template #header>
                <div class="temperature-header">
                  <span style="color: #fdfdfdff;">4层</span>
                  <el-tag :type="getDeviceStatusTagType(floorData[3].deviceStatus)">
                    {{ floorData[3].deviceStatus === 'normal' ? '正常' : '异常' }}
                  </el-tag>
                </div>
              </template>
              <div class="temperature-chart">
                <div class="temp-info">
                  <div class="humidity-display">
                    <el-icon class="temp-icon"><Sunny /></el-icon>
                    <span  
                      :style="{ 
                        color: floorData[3].temp > 30 ? '#f56c6c' : '#ffffffff',
                        fontWeight: floorData[3].temp > 30 ? 'bold' : 'normal'
                      }"
                    >
                      温度：{{ floorData[3].temp.toFixed(1) }}°C
                    </span>
                    <el-tag v-if="floorData[3].temp > 30" type="danger" size="mini">异常</el-tag>
                  </div>
                  <div class="humidity-display">
                    <el-icon class="humidity-icon"><Stopwatch /></el-icon>
                    <span  
                      :style="{ 
                        color: isHumidityAbnormal(floorData[3].humidity) ? '#f56c6c' : '#ffffffff',
                        fontWeight: isHumidityAbnormal(floorData[3].humidity) ? 'bold' : 'normal'
                      }"
                    >
                      湿度：{{ floorData[3].humidity.toFixed(1) }}%
                    </span>
                  </div>
                  <div class="time-display">
                    <el-icon><Timer /></el-icon>
                    <span style="color: #ffffffff;">更新时间：{{ updateTime }}</span>
                  </div>
                  <div style="margin-top: 10px;">
                    <el-button 
                      size="mini" 
                      type="primary" 
                      @click="openTrendDialog(4, 'temperature')"
                      style="margin-right: 5px;"
                    >
                      温度趋势
                    </el-button>
                    <el-button 
                      size="mini" 
                      type="primary" 
                      @click="openTrendDialog(4, 'humidity')"
                    >
                      湿度趋势
                    </el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>

    <!-- 告警记录列表（新增） -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>告警记录</span>
          <div class="filter-container">
            <el-button type="primary" @click="fetchRecords">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table :data="recordList" style="width: 100%">
        <el-table-column prop="sensorName" label="传感器" width="150" />
        <el-table-column prop="alertMessage" label="告警信息" show-overflow-tooltip />
        <el-table-column prop="triggeredAt" label="触发时间" width="180">
          <template #default="scope">
            {{ triggeredAtDate(scope.row.triggeredAt).toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button
              size="small"
              type="warning"
              @click="handleMarkProcessed(scope.row)"
              v-if="!scope.row.alertMessage.includes('已处理')"
            >
              标记已处理
            </el-button>
            <el-button
              size="small"
              type="danger"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 趋势图弹窗 -->
    <el-dialog 
      v-model="trendDialogVisible" 
      :title="`${currentFloor}层 - ${currentSensorType === 'temperature' ? '温度' : '湿度'}趋势（近24小时）`" 
      width="800px"
      @open="renderTrendChart"
      @close="destroyChart"
    >
      <div ref="trendChartRef" style="width: 100%; height: 400px;"></div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ElMessage, ElMessageBox, ElPagination } from "element-plus";
import { ref, onMounted, onUnmounted, nextTick } from "vue";
import { Sunny, Stopwatch, Timer, Loading } from '@element-plus/icons-vue';
import * as echarts from 'echarts';
import triggeredAtDate from "../utils/getDate.js";

// ======== 钉钉告警测试 ========
const testDingTalkAlert = async () => {
  try {
    const response = await fetch("http://localhost:8080/api/sensor/data", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        sensorName: "温度传感器A",
        dataType: "temperature",
        value: 35,
        timestamp: new Date().getTime(),
      }),
    });

    if (response.ok) {
      ElMessageBox.alert("测试数据已上报！钉钉告警已触发", "提示", {
        confirmButtonText: "确定",
      });
    } else {
      ElMessage.error("测试数据上报失败");
    }
  } catch (error) {
    ElMessage.error("钉钉告警测试失败：" + error.message);
  }
};

// ======== 智能推荐数据 ========
const recommendation = ref(null);
const recommendationLoading = ref(false);
const loadRecommendation = async () => {
  recommendationLoading.value = true;
  try {
    const response = await fetch("http://localhost:8080/api/recommendation");
    const data = await response.json();
    if (data.code === 200) {
      recommendation.value = data.data;
      if (data.data.status === 'error') {
        ElMessage.warning('温度推荐功能异常：' + data.data.message);
      }
    }
  } catch (error) {
    console.error('获取推荐失败:', error);
    ElMessage.error('获取温度推荐失败');
  } finally {
    recommendationLoading.value = false;
  }
};
const applyRecommendation = async () => {
  if (!recommendation.value) return;
  try {
    const res = await fetch("http://localhost:8080/api/mqtt/control", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        deviceId: 'AC_MAIN',
        temperature: recommendation.value.recommendedTemp,
        action: 'set_temp'
      })
    });
    const data = await res.json();
    if (data.code === 200) {
      ElMessage.success('已下发温度设置指令：' + recommendation.value.recommendedTemp + '°C');
    } else {
      ElMessage.error('下发指令失败：' + data.message);
    }
  } catch (error) {
    ElMessage.error('网络错误，下发指令失败');
  }
};

// ======== 楼层监控数据 ========
const floorData = ref([
  { temp: 25.6, humidity: 62.3, deviceStatus: 'normal' },
  { temp: 31.2, humidity: 48.5, deviceStatus: 'abnormal' },
  { temp: 28.9, humidity: 35.7, deviceStatus: 'normal' },
  { temp: 32.5, humidity: 56.2, deviceStatus: 'abnormal' }
]);
const updateTime = ref(new Date().toLocaleTimeString());
const getDeviceStatusColor = (status) => {
  return status === 'normal' ? '#67c23a' : '#f56c6c';
};
const getDeviceStatusTagType = (status) => {
  return status === 'normal' ? 'success' : 'danger';
};
const isHumidityAbnormal = (humidity) => {
  return humidity > 80 || humidity < 20;
};
const dataTimer = ref(null);
onMounted(() => {
  dataTimer.value = setInterval(() => {
    floorData.value.forEach((item, index) => {
      if (index === 1 || index === 3) {
        item.temp = Number((28 + (Math.random() - 0.5) * 10).toFixed(1));
      } else {
        item.temp = Number((25 + (Math.random() - 0.5) * 8).toFixed(1));
      }
      item.humidity = Number((item.humidity + (Math.random() - 0.5) * 3).toFixed(1));
      if (Math.random() < 0.1) {
        item.deviceStatus = item.deviceStatus === 'normal' ? 'abnormal' : 'normal';
      }
    });
    updateTime.value = new Date().toLocaleTimeString();
  }, 5000);
  loadRecommendation();
});
onUnmounted(() => {
  clearInterval(dataTimer.value);
  destroyChart();
});

// ======== 趋势图 ========
const trendDialogVisible = ref(false);
const trendChartRef = ref(null);
const trendChart = ref(null);
const currentFloor = ref(1);
const currentSensorType = ref('temperature');
const openTrendDialog = (floor, type) => {
  currentFloor.value = floor;
  currentSensorType.value = type;
  trendDialogVisible.value = true;
};
const destroyChart = () => {
  if (trendChart.value) {
    trendChart.value.dispose();
    trendChart.value = null;
  }
};
const renderTrendChart = async () => {
  await nextTick();
  if (!trendChartRef.value) return;
  if (trendChart.value) {
    trendChart.value.dispose();
  }
  trendChart.value = echarts.init(trendChartRef.value);
  const now = new Date();
  const trendData = [];
  for (let i = 23; i >= 0; i--) {
    const time = new Date(now.getTime() - i * 3600 * 1000);
    let value = 0;
    let abnormal = false;
    if (currentSensorType.value === 'temperature') {
      value = Number((25 + Math.random() * 15).toFixed(1));
      abnormal = value >= 30;
    } else {
      value = Number((Math.random() * 100).toFixed(1));
      abnormal = value > 80 || value < 20;
    }
    trendData.push({
      time: time,
      value: value,
      abnormal: abnormal
    });
  }
  const xData = trendData.map(item => item.time.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }));
  const yData = trendData.map(item => item.value);
  const abnormalPoints = [];
  let abnormalCount = 0;
  trendData.forEach((item, idx) => {
    if (item.abnormal && abnormalCount < 5) {
      abnormalPoints.push({
        name: '异常',
        value: [xData[idx], item.value],
        symbol: 'circle',
        symbolSize: 15,
        itemStyle: {
          color: '#f56c6c',
          borderColor: '#ff0000',
          borderWidth: 2,
          borderRadius: 7.5
        },
        label: {
          show: true,
          formatter: '异常',
          color: '#ffffff',
          fontSize: 12,
          fontWeight: 'bold',
          position: 'inside'
        }
      });
      abnormalCount++;
    }
  });
  const option = {
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: xData,
      axisLabel: { rotate: 30 }
    },
    yAxis: {
      type: 'value',
      name: currentSensorType.value === 'temperature' ? '℃' : '%',
      min: currentSensorType.value === 'temperature' ? 20 : 0,
      max: currentSensorType.value === 'temperature' ? 40 : 100
    },
    series: [
      {
        type: 'line',
        data: yData,
        lineStyle: {
          color: currentSensorType.value === 'temperature' ? '#e6a23c' : '#409eff'
        },
        markPoint: {
          data: abnormalPoints,
          silent: false,
          emphasis: {
            disabled: false,
            itemStyle: {
              symbolSize: 17
            }
          }
        }
      }
    ]
  };
  trendChart.value.setOption(option, true);
  trendChart.value.resize();
};

// ======== 告警记录 ========
const recordList = ref([]);
const sensorList = ref([]);
const ruleList = ref([]);
const selectedSensor = ref("");
const selectedRule = ref("");
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const fetchSensorList = async () => {
  try {
    const response = await fetch("http://localhost:8080/sensor/list");
    const data = await response.json();
    if (data.code === 200) {
      sensorList.value = data.data;
    }
  } catch (error) {
    ElMessage.error("获取传感器列表失败");
  }
};
const fetchRuleList = async () => {
  try {
    const response = await fetch("http://localhost:8080/alert-rule/list");
    const data = await response.json();
    if (data.code === 200) {
      ruleList.value = data.data;
    }
  } catch (error) {
    ElMessage.error("获取规则列表失败");
  }
};
const fetchRecords = async () => {
  try {
    let url = `http://localhost:8080/alert-record/list?page=${currentPage.value - 1}&size=${pageSize.value}`;
    if (selectedSensor.value) {
      url = `http://localhost:8080/alert-record/list/sensor/${selectedSensor.value}?page=${currentPage.value - 1}&size=${pageSize.value}`;
    } else if (selectedRule.value) {
      url = `http://localhost:8080/alert-record/list/rule/${selectedRule.value}?page=${currentPage.value - 1}&size=${pageSize.value}`;
    }
    const response = await fetch(url);
    const data = await response.json();
    if (data.code === 200) {
      if (selectedSensor.value) {
        recordList.value = data.data;
        total.value = data.data.total;
      } else {
        recordList.value = data.data.records;
        total.value = data.data.total;
      }
    }
  } catch (error) {
    ElMessage.error("获取告警记录失败");
  }
};
const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1;
  fetchRecords();
};
const handleCurrentChange = (val) => {
  currentPage.value = val;
  fetchRecords();
};
const handleFilterChange = () => {
  // 筛选逻辑
  currentPage.value = 1;
  fetchRecords();
};
const handleMarkProcessed = async (record) => {
  try {
    const response = await fetch("http://localhost:8080/alert-record/update", {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        ...record,
        alertMessage: record.alertMessage + "（已处理）",
      }),
    });
    const data = await response.json();
    if (data.code === 200) {
      ElMessage.success("更新成功");
      fetchRecords();
    } else {
      ElMessage.error(data.message || "更新失败");
    }
  } catch (error) {
    ElMessage.error("更新失败");
  }
};
const handleDelete = (record) => {
  ElMessageBox.confirm("确认删除该告警记录?", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(async () => {
    try {
      const response = await fetch(`http://localhost:8080/alert-record/delete/${record.id}`, { method: "DELETE" });
      const data = await response.json();
      if (data.code === 200) {
        ElMessage.success("删除成功");
        fetchRecords();
      } else {
        ElMessage.error(data.message || "删除失败");
      }
    } catch (error) {
      ElMessage.error("删除失败");
    }
  });
};
const lastSelected = ref("");
onMounted(() => {
  fetchSensorList();
  fetchRuleList();
  fetchRecords();
});
</script>

<style scoped>
.recommendation-card {
  margin-bottom: 20px;
  background: linear-gradient(135deg, #ffffffff 0%, #e3f2ffff 100%);
  border: 1px solid #ffffffff;
}
.recommendation-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 20px;
}
.weather-info p {
  margin: 8px 0;
  font-size: 14px;
}
.temp {
  font-size: 26px;
  font-weight: bold;
  color: #409EFF;
  margin-left: 10px;
}
.weather-text {
  color: #606266;
  margin-left: 10px;
}
.recommendation-result {
  text-align: center;
}
.saving-tip {
  color: #67C23A;
  margin-top: 10px;
  font-size: 14px;
  font-weight: bold;
}
.loading-tip {
  text-align: center;
  padding: 20px;
  color: #909399;
}

.device-card {
  margin-bottom: 20px;
  border-radius: 8px;
  transition: all 0.3s ease;
}
::v-deep .el-card__body {
  padding: 20px 5px;
}
::v-deep .el-card {
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
}
::v-deep .el-card__header {
  padding: 10px 5px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.monitor-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}
.monitor-content {
  margin-top: 20px;
}
.temperature-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.temp-icon {
  font-size: 20px;
  color: #e6a23c;
}
.humidity-icon {
  font-size: 20px;
  color: #409eff;
}
.humidity-display {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  justify-content: center;
}
.time-display {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #666;
  justify-content: center;
}
.temperature-chart {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.temp-info {
  text-align: center;
  line-height: 1.8;
}
:deep(.el-icon) {
  vertical-align: middle;
}
:deep(.el-dialog__body) {
  padding: 20px !important;
}

.alert-records-container {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.filter-container {
  display: flex;
  gap: 20px;
}
.el-select {
  width: 200px;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>