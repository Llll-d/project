<template>
  <div class="alert-rules-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>警告规则管理</span>
          <el-button type="primary" @click="handleAdd">添加规则</el-button>
        </div>
      </template>

      <!-- 规则列表 -->
      <el-table :data="ruleList" style="width: 100%; margin-top: 20px">
        <el-table-column prop="sensorName" label="传感器" />
        <el-table-column prop="threshold" label="阈值">
          <template #default="scope">
            {{ scope.row.threshold }}
            {{ scope.row.dataType==="temperature"? '°C' : ' %' }}
          </template>
        </el-table-column>
        <el-table-column prop="conditionType" label="条件类型">
          <template #default="scope">
            {{ scope.row.conditionType === 'ABOVE' ? '高于' : '低于' }}
          </template>
        </el-table-column>

        <el-table-column width="360" prop="alertMessage" label="警告信息" show-overflow-tooltip />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑规则对话框 -->
    <el-dialog
      :title="dialogType === 'add' ? '添加规则' : '编辑规则'"
      v-model="dialogVisible"
      width="500px"
    >
      <el-form
        :model="ruleForm"
        :rules="rules"
        ref="ruleFormRef"
        label-width="100px"
      >
        <el-form-item label="传感器" prop="sensorId">
          <el-select 
            v-model="ruleForm.sensorId" 
            placeholder="请选择传感器"
            @change="handleSensorTypeChange"
          >
            <el-option
              v-for="sensor in sensorList"
              :key="sensor.id"
              :label="sensor.sensorName"
              :value="sensor.id"
              :data-type="sensor.dataType"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="条件类型" prop="conditionType">
          <el-radio-group @change="radioChange()" v-model="ruleForm.conditionType">
            <el-radio label="ABOVE">高于</el-radio>
            <el-radio label="BELOW">低于</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="阈值" prop="threshold">
          <el-input-number
            v-model="ruleForm.threshold"
            :precision="1"
            :step="0.1"
          />
          <span class="unit">{{ currentUnit }}</span>
        </el-form-item>
        <el-form-item label="警告信息" prop="alertMessage">
          <el-input
            v-model="ruleForm.alertMessage"
            type="textarea"
            :rows="3"
            placeholder="支持使用 {value} 和 {threshold} 作为占位符"
          />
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
import { ref, onMounted, computed } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";

const ruleList = ref([]);
const sensorList = ref([]);
const selectedSensor = ref("");
const dialogVisible = ref(false);
const dialogType = ref("add");
const ruleFormRef = ref(null);

const ruleForm = ref({
  sensorId: "",
  sensorName: "",
  conditionType: "ABOVE",
  threshold: 0,
  alertMessage: "",
});

const rules = {
  sensorId: [{ required: true, message: "请选择传感器", trigger: "change" }],
  conditionType: [{ required: true, message: "请选择条件类型", trigger: "change" }],
  threshold: [{ required: true, message: "请输入阈值", trigger: "blur" }],
  alertMessage: [{ required: true, message: "请输入警告信息", trigger: "blur" }],
};

// 当前选中的传感器类型
const currentSensorType = ref('');

// 根据传感器类型计算单位
const currentUnit = computed(() => {
  return currentSensorType.value === 'temperature' ? '°C' : '%';
});

// 处理传感器选择变更
const handleSensorTypeChange = (value) => {
  const selectedSensor = sensorList.value.find(sensor => sensor.id === value);
  if (selectedSensor) {
    currentSensorType.value = selectedSensor.dataType;
    ruleForm.value.sensorName = selectedSensor.sensorName;
    
    // 设置默认的警告信息模板
    const unit = selectedSensor.dataType === 'temperature' ? '°C' : '%';
    ruleForm.value.alertMessage = `${selectedSensor.sensorName}${ruleForm.value.conditionType === 'ABOVE' ? '过高' : '过低'}警告：当前值 {value}${unit} ${ruleForm.value.conditionType === 'ABOVE' ? '超过' : '低于'}阈值 {threshold}${unit}`;
  }
};

const radioChange = () =>{
  const unit = selectedSensor.dataType === 'temperature' ? '°C' : '%';
  ruleForm.value.alertMessage = `${ruleForm.value.sensorName}${ruleForm.value.conditionType === 'ABOVE' ? '过高' : '过低'}警告：当前值 {value}${unit} ${ruleForm.value.conditionType === 'ABOVE' ? '超过' : '低于'}阈值 {threshold}${unit}`;
}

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

// 获取警告规则列表
const fetchRuleList = async () => {
  try {
    const url = selectedSensor.value
      ? `http://localhost:8080/alert-rule/list/${selectedSensor.value}`
      : "http://localhost:8080/alert-rule/list";

    const response = await fetch(url);
    const data = await response.json();
    if (data.code === 200) {
      ruleList.value = data.data;
    }
  } catch (error) {
    ElMessage.error("获取警告规则失败");
  }
};

// 处理传感器变更
const handleSensorChange = () => {
  fetchRuleList();
};

// 添加规则
const handleAdd = () => {
  dialogType.value = "add";
  currentSensorType.value = '';
  ruleForm.value = {
    sensorId: "",
    sensorName: "",
    conditionType: "ABOVE",
    threshold: 0,
    alertMessage: "",
  };
  dialogVisible.value = true;
};

// 编辑规则
const handleEdit = (row) => {
  dialogType.value = "edit";
  const selectedSensor = sensorList.value.find(sensor => sensor.id === row.sensorId);
  if (selectedSensor) {
    currentSensorType.value = selectedSensor.dataType;
  }
  ruleForm.value = { 
    ...row,
    sensorName: row.sensorName || selectedSensor?.sensorName || ''
  };
  dialogVisible.value = true;
};

// 提交表单
const handleSubmit = () => {
  ruleFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const url =
          dialogType.value === "add"
            ? "http://localhost:8080/alert-rule/add"
            : "http://localhost:8080/alert-rule/update";

        const method = dialogType.value === "add" ? "POST" : "PUT";

        const response = await fetch(url, {
          method,
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify(ruleForm.value),
        });

        const data = await response.json();
        if (data.code === 200) {
          ElMessage.success(
            dialogType.value === "add" ? "添加成功" : "更新成功"
          );
          dialogVisible.value = false;
          fetchRuleList();
        } else {
          ElMessage.error(data.message || "操作失败");
        }
      } catch (error) {
        ElMessage.error("操作失败");
      }
    }
  });
};

// 删除规则
const handleDelete = (row) => {
  ElMessageBox.confirm("确认删除该规则?", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(async () => {
    try {
      const response = await fetch(
        `http://localhost:8080/alert-rule/delete/${row.id}`,
        {
          method: "DELETE",
        }
      );
      const data = await response.json();
      if (data.code === 200) {
        ElMessage.success("删除成功");
        fetchRuleList();
      } else {
        ElMessage.error(data.message || "删除失败");
      }
    } catch (error) {
      ElMessage.error("删除失败");
    }
  });
};

onMounted(() => {
  fetchSensorList();
  fetchRuleList();
});
</script>

<style scoped>
.alert-rules-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-container {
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