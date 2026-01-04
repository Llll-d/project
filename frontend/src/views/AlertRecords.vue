<template>
  <div class="alert-records-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>告警记录</span>
          <div class="filter-container">
            <el-button type="primary" @click="fetchRecords">刷新</el-button>
          </div>
        </div>
      </template>

      <!-- 告警记录列表 -->
      <el-table :data="recordList" style="width: 100%">
        <el-table-column prop="sensorName" label="传感器" width="150" />
        <el-table-column
          prop="alertMessage"
          label="告警信息"
          show-overflow-tooltip
        />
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

      <!-- 添加分页组件 -->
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
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { ElMessage, ElMessageBox, ElPagination } from "element-plus";
import triggeredAtDate from "../utils/getDate.js";

const recordList = ref([]);
const sensorList = ref([]);
const ruleList = ref([]);
const selectedSensor = ref("");
const selectedRule = ref("");
// 获取传感器列表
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

// 获取规则列表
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

// 添加分页相关变量
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

// 修改获取告警记录的方法，添加分页参数
const fetchRecords = async () => {
  try {
    let url = `http://localhost:8080/alert-record/list?page=${
      currentPage.value - 1
    }&size=${pageSize.value}`;

    // 如果有筛选条件，添加到URL
    if (selectedSensor.value) {
      url = `http://localhost:8080/alert-record/list/sensor/${
        selectedSensor.value
      }?page=${currentPage.value - 1}&size=${pageSize.value}`;
    } else if (selectedRule.value) {
      url = `http://localhost:8080/alert-record/list/rule/${
        selectedRule.value
      }?page=${currentPage.value - 1}&size=${pageSize.value}`;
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

// 处理每页显示数量变化
const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1; // 重置到第一页
  fetchRecords();
};

// 处理页码变化
const handleCurrentChange = (val) => {
  currentPage.value = val;
  fetchRecords();
};

// 修改筛选条件变化的处理方法
const handleFilterChange = () => {
  if (selectedSensor.value && selectedRule.value) {
    if (selectedSensor.value === lastSelected.value) {
      selectedRule.value = "";
    } else {
      selectedSensor.value = "";
    }
  }
  lastSelected.value = selectedSensor.value ? "sensor" : "rule";
  currentPage.value = 1; // 重置到第一页
  fetchRecords();
};

// 标记已处理
const handleMarkProcessed = async (record) => {
  try {
    const response = await fetch("http://localhost:8080/alert-record/update", {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
      },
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

// 删除记录
const handleDelete = (record) => {
  ElMessageBox.confirm("确认删除该告警记录?", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(async () => {
    try {
      const response = await fetch(
        `http://localhost:8080/alert-record/delete/${record.id}`,
        {
          method: "DELETE",
        }
      );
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

// 记录最后选择的筛选类型
const lastSelected = ref("");

onMounted(() => {
  fetchSensorList();
  fetchRuleList();
  fetchRecords();
});
</script>

<style scoped>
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