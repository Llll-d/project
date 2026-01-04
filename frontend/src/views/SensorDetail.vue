<template>
  <div class="sensor-detail-container">
    <!-- 添加返回按钮 -->
    <div class="page-header">
      <el-button @click="handleBack" type="primary" plain>
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
    </div>

    <!-- 基本信息卡片 -->
    <el-card class="info-card">
      <template #header>
        <div class="card-header">
          <span>传感器基本信息</span>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="传感器名称">{{
          sensorInfo.sensorName
        }}</el-descriptions-item>
        <el-descriptions-item label="传感器类型">
          {{ sensorInfo.dataType === "temperature" ? "温度" : "湿度" }}
        </el-descriptions-item>
        <el-descriptions-item label="当前数值">
          {{ sensorInfo.dataValue
          }}{{ sensorInfo.dataType === "temperature" ? "°C" : "%" }}
        </el-descriptions-item>
        <el-descriptions-item label="所属设备">{{
          sensorInfo.deviceId
        }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 历史数据图表卡片 -->
    <el-card class="chart-card">
      <template #header>
        <div class="card-header">
          <span>历史数据</span>
          <div class="date-picker">
            <el-date-picker
              v-model="dateRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              :default-time="defaultTime"
              @change="handleDateChange"
            />
          </div>
        </div>
      </template>
      <v-chart class="chart" :option="chartOption" autoresize />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import VChart from "vue-echarts";
import { use } from "echarts/core";
import { LineChart } from "echarts/charts";
import {
  TitleComponent,
  TooltipComponent,
  GridComponent,
  DataZoomComponent,
  LegendComponent,
} from "echarts/components";
import { CanvasRenderer } from "echarts/renderers";
import triggeredAtDate from "../utils/getDate.js";
import { ArrowLeft } from '@element-plus/icons-vue';

// 注册 ECharts 组件
use([
  CanvasRenderer,
  LineChart,
  TitleComponent,
  TooltipComponent,
  GridComponent,
  DataZoomComponent,
  LegendComponent,
]);

const route = useRoute();
const router = useRouter();
const sensorInfo = ref({});
const dateRange = ref([]);
const historyData = ref([]);
const defaultTime = [
  new Date(2000, 1, 1, 0, 0, 0),
  new Date(2000, 1, 1, 23, 59, 59),
];

// 获取传感器基本信息
const fetchSensorInfo = async () => {
  try {
    const response = await fetch(
      `http://localhost:8080/sensor/detail/${route.params.id}`
    );
    const data = await response.json();
    if (data.code === 200) {
      console.log(data);
      sensorInfo.value = data.data ? data.data : [];
    }
  } catch (error) {
    ElMessage.error("获取传感器信息失败");
  }
};

// 格式化日期时间
const formatDateTime = (date) => {
  return new Date(date)
    .toLocaleString("zh-CN", {
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
      second: "2-digit",
    })
    .replace(/\//g, "-");
};

// 获取历史数据
const fetchHistoryData = async () => {
  if (!dateRange.value || !dateRange.value[0] || !dateRange.value[1]) return;

  const startTime = formatDateTime(dateRange.value[0]);
  const endTime = formatDateTime(dateRange.value[1]);

  try {
    const response = await fetch(
      `http://localhost:8080/sensor-history/list/${route.params.id}?startTime=${startTime}&endTime=${endTime}`
    );
    const data = await response.json();
    if (data.code === 200) {
      historyData.value = data.data;
    }
  } catch (error) {
    ElMessage.error("获取历史数据失败");
  }
};

// 处理日期变化
const handleDateChange = () => {
  fetchHistoryData();
};

// 图表配置
const chartOption = computed(() => ({
  title: {
    text: sensorInfo.value.sensorName + "历史数据",
    left: 'center',
    top: 0
  },
  tooltip: {
    trigger: "axis",
    formatter: function (params) {
      const data = params[0];
      return `${data.name}<br/>数值: ${data.value}${
        sensorInfo.value.dataType === "temperature" ? "°C" : "%"
      }`;
    },
    axisPointer: {
      type: 'line',
      label: {
        backgroundColor: '#6a7985',
        formatter: function(params) {
          const time = params.value.split(' ')[1];
          return time.substring(0, 5);
        }
      }
    }
  },
  xAxis: {
    type: "category",
    data: historyData.value.map((item) =>
      triggeredAtDate(item.timestamp).toLocaleString()
    ),
    axisLabel: {
      rotate: 0,
      interval: Math.floor(historyData.value.length / 6),
      formatter: function(value) {
        const time = value.split(' ')[1];
        return time.substring(0, 5);
      },
      overflow: 'break',
      width: 60,
      hideOverlap: true,
      align: 'center'
    },
    boundaryGap: true,
    axisTick: {
      alignWithLabel: true
    }
  },
  yAxis: {
    type: "value",
    name: sensorInfo.value.dataType === "temperature" ? "温度 (°C)" : "湿度 (%)",
    nameLocation: 'middle',
    nameGap: 30,
    splitLine: {
      show: true,
      lineStyle: {
        type: 'dashed'
      }
    }
  },
  dataZoom: [
    {
      type: "inside",
      start: 0,
      end: 100
    },
    {
      start: 0,
      end: 100,
      bottom: 0
    }
  ],
  series: [
    {
      data: historyData.value.map((item) => item.value),
      type: "line",
      smooth: true,
      name: sensorInfo.value.dataType === "temperature" ? "温度" : "湿度",
      symbol: 'none',
      lineStyle: {
        width: 2
      },
      areaStyle: {
        opacity: 0.1
      }
    }
  ],
  grid: {
    top: '10%',
    left: '5%',
    right: '5%',
    bottom: '15%',
    containLabel: true
  }
}));

// 添加返回方法
const handleBack = () => {
  router.push('/sensors');
};

onMounted(() => {
  fetchSensorInfo();
  // 设置默认时间范围为最近24小时
  const end = new Date();
  const start = new Date(end.getTime() - 24 * 60 * 60 * 1000);
  dateRange.value = [start, end];
  fetchHistoryData();
});
</script>

<style scoped>
.sensor-detail-container {
  padding: 20px;
}

/* 添加返回按钮样式 */
.page-header {
  margin-bottom: 20px;
}

.info-card {
  margin-bottom: 20px;
}

.chart-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart {
  height: 500px;
  margin: 20px 0;
}

.date-picker {
  margin-left: 20px;
}
</style>