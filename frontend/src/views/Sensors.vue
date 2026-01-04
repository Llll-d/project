<template>
  <div class="sensors-container">
    
    <el-card>
      <template #header>
        <div class="card-header">
          <span>传感器数据管理</span>
          <el-button type="primary" @click="handleAdd">添加数据</el-button>
        </div>
      </template>

      <!-- 设备选择 -->
      <div class="filter-container">
        <el-select
          v-model="selectedDevice"
          placeholder="请选择设备"
          @change="handleDeviceChange"
        >
          <el-option
            v-for="device in deviceList"
            :key="device.id"
            :label="device.deviceName"
            :value="device.id"
          />
        </el-select>

        <el-select
          v-model="selectedType"
          placeholder="数据类型"
          @change="handleTypeChange"
        >
          <el-option label="温度" value="temperature" />
          <el-option label="湿度" value="humidity" />
        </el-select>

        <el-button type="primary" @click="fetchLatestData">刷新数据</el-button>
      </div>

      <!-- 数据展示 -->
      <el-table :data="sensorList" style="width: 100%; margin-top: 20px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="sensorName" label="传感器名称" />
        <el-table-column prop="dataValue" label="数值">
          <template #default="scope">
            {{ scope.row.dataValue }}
            {{ scope.row.dataType === "temperature" ? "°C" : "%" }}
          </template>
        </el-table-column>
        <el-table-column prop="dataType" label="类型">
          <template #default="scope">
            {{ scope.row.dataType === "temperature" ? "温度" : "湿度" }}
          </template>
        </el-table-column>
        <el-table-column prop="timestamp" label="时间">
          <template #default="scope">
            {{ triggeredAtDate(scope.row.timestamp).toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="scope">
            <el-button size="small" @click="handleDetail(scope.row)">查看详情</el-button>
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑数据对话框 -->
    <el-dialog
      :title="dialogType === 'add' ? '添加数据' : '编辑数据'"
      v-model="dialogVisible"
      width="500px"
    >
      <el-form
        :model="sensorForm"
        :rules="rules"
        ref="sensorFormRef"
        label-width="100px"
      >
        <el-form-item label="设备" prop="deviceId" v-if="dialogType === 'add'">
          <el-select v-model="sensorForm.deviceId" placeholder="请选择设备">
            <el-option
              v-for="device in deviceList"
              :key="device.id"
              :label="device.deviceName"
              :value="device.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="传感器名称" prop="sensorName">
          <el-input v-model="sensorForm.sensorName" />
        </el-form-item>
        <el-form-item label="数据类型" prop="dataType">
          <el-select v-model="sensorForm.dataType" placeholder="请选择数据类型">
            <el-option label="温度" value="temperature" />
            <el-option label="湿度" value="humidity" />
          </el-select>
        </el-form-item>
        <el-form-item label="数值" prop="dataValue">
          <el-input-number
            v-model="sensorForm.dataValue"
            :precision="1"
            :step="0.1"
          />
          <span class="unit">{{
            sensorForm.dataType === "temperature" ? "°C" : "%"
          }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { useRouter } from "vue-router";
import triggeredAtDate from "../utils/getDate";
const deviceList = ref([]);
const sensorList = ref([]);
const selectedDevice = ref(1);
const selectedType = ref("");
const dialogVisible = ref(false);
const dialogType = ref("add");
const sensorFormRef = ref(null);

const sensorForm = ref({
  deviceId: "",
  sensorName: "",
  dataValue: 0,
  dataType: "temperature",
});

const rules = {
  deviceId: [{ required: true, message: "请选择设备", trigger: "change" }],
  sensorName: [
    { required: true, message: "请输入传感器名称", trigger: "blur" },
  ],
  dataType: [{ required: true, message: "请选择数据类型", trigger: "change" }],
  dataValue: [{ required: true, message: "请输入数值", trigger: "blur" }],
};

const router = useRouter();

// 获取设备列表
const fetchDeviceList = async () => {
  try {
    const response = await fetch("http://localhost:8080/device/list");
    const data = await response.json();
    console.log(data);
    if (data.code === 200) {
      console.log(data);
      deviceList.value = data.data;
    }
  } catch (error) {
    ElMessage.error("获取设备列表失败");
  }
};

// 获取最新数据
const fetchLatestData = async () => {
  if (!selectedDevice.value) {
    ElMessage.warning("请先选择设备");
    return;
  }

  try {
    const url = selectedType.value
      ? `http://localhost:8080/sensor/latest/${selectedDevice.value}/${selectedType.value}`
      : `http://localhost:8080/sensor/latest/${selectedDevice.value}`;

    const response = await fetch(url);
    const data = await response.json();
    if (data.code === 200) {
      if (data.data) {
        sensorList.value = Array.isArray(data.data) ? data.data : [data.data];
      } else {
        sensorList.value = [];
      }
    }
  } catch (error) {
    ElMessage.error("获取传感器数据失败");
  }
};

// 处理设备变更
const handleDeviceChange = () => {
  selectedType.value = "";
  fetchLatestData();
};

// 处理类型变更
const handleTypeChange = () => {
  fetchLatestData();
};

// 添加数据
const handleAdd = () => {
  dialogType.value = "add";
  sensorForm.value = {
    deviceId: selectedDevice.value || "",
    sensorName: "",
    dataValue: 0,
    dataType: "temperature",
  };
  dialogVisible.value = true;
};

// 编辑数据
const handleEdit = (row) => {
  dialogType.value = "edit";
  sensorForm.value = {
    id: row.id,
    deviceId: row.deviceId,
    sensorName: row.sensorName,
    dataValue: row.dataValue,
    dataType: row.dataType,
  };
  dialogVisible.value = true;
};

// 添加数据前的验证
const validateSensorType = async (deviceId, dataType) => {
  try {
    const response = await fetch(`http://localhost:8080/sensor/latest/${deviceId}`);
    const data = await response.json();
    if (data.code === 200 && data.data) {
      const existingSensors = Array.isArray(data.data) ? data.data : [data.data];
      const hasSameTypeSensor = existingSensors.some(sensor => sensor.dataType === dataType);
      if (hasSameTypeSensor) {
        ElMessage.error(`该设备已存在${dataType === 'temperature' ? '温度' : '湿度'}传感器`);
        return false;
      }
    }
    return true;
  } catch (error) {
    ElMessage.error('验证传感器类型失败');
    return false;
  }
};

// 提交表单
const handleSubmit = () => {
  sensorFormRef.value.validate(async (valid) => {
    if (valid) {
      // 如果是添加操作，需要验证传感器类型
      if (dialogType.value === 'add') {
        const isValid = await validateSensorType(sensorForm.value.deviceId, sensorForm.value.dataType);
        if (!isValid) {
          return;
        }
      }

      try {
        const url =
          dialogType.value === "add"
            ? "http://localhost:8080/sensor/add"
            : "http://localhost:8080/sensor/update";

        const method = dialogType.value === "add" ? "POST" : "PUT";

        const response = await fetch(url, {
          method,
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify(sensorForm.value),
        });

        const data = await response.json();
        if (data.code === 200) {
          ElMessage.success(
            dialogType.value === "add" ? "添加成功" : "更新成功"
          );
          dialogVisible.value = false;
          fetchLatestData();
        } else {
          ElMessage.error(data.message || "操作失败");
        }
      } catch (error) {
        ElMessage.error("操作失败");
      }
    }
  });
};

// 删除数据
const handleDelete = (row) => {
  ElMessageBox.confirm("确认删除该数据?", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(async () => {
    try {
      const response = await fetch(
        `http://localhost:8080/sensor/delete/${row.id}`,
        {
          method: "DELETE",
        }
      );
      const data = await response.json();
      if (data.code === 200) {
        ElMessage.success("删除成功");
        fetchLatestData();
      } else {
        ElMessage.error(data.message || "删除失败");
      }
    } catch (error) {
      ElMessage.error("删除失败");
    }
  });
};

// 添加查看详情方法
const handleDetail = (row) => {
  router.push(`/sensor/${row.id}`)
}

onMounted(() => {
  fetchDeviceList();
  fetchLatestData();
});
</script>

<style scoped>
.sensors-container {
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
  margin-bottom: 20px;
}

.unit {
  margin-left: 10px;
  color: #666;
}

.dialog-footer {
  margin-top: 20px;
}
</style>