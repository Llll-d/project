<template>
  <div class="devices-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备管理</span>
          <el-button type="primary" @click="handleAdd">添加设备</el-button>
        </div>
      </template>
      
      <el-table :data="deviceList" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '在线' : '离线' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createUser" label="创建人" />
        <el-table-column prop="createTime" label="创建时间">
          <template #default="scope">
            {{ triggeredAtDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button 
              size="small" 
              type="danger" 
              @click="handleDelete(scope.row)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑设备对话框 -->
    <el-dialog 
      :title="dialogType === 'add' ? '添加设备' : '编辑设备'" 
      v-model="dialogVisible" 
      width="500px"
    >
      <el-form :model="deviceForm" :rules="rules" ref="deviceFormRef" label-width="100px">
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="deviceForm.deviceName" />
        </el-form-item>
        <el-form-item label="设备状态" prop="status" v-if="dialogType === 'edit'">
          <el-switch
            v-model="deviceForm.status"
            :active-value="1"
            :inactive-value="0"
            active-text="在线"
            inactive-text="离线"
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
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import triggeredAtDate from "../utils/getDate";
const deviceList = ref([])
const dialogVisible = ref(false)
const dialogType = ref('add')
const deviceFormRef = ref(null)

const deviceForm = ref({
  deviceName: '',
  status: 0
})

const rules = {
  deviceName: [
    { required: true, message: '请输入设备名称', trigger: 'blur' }
  ]
}

// 获取设备列表
const fetchDeviceList = async () => {
  try {
    const response = await fetch('http://localhost:8080/device/list')
    const data = await response.json()
    if (data.code === 200) {
      deviceList.value = data.data
    }
  } catch (error) {
    ElMessage.error('获取设备列表失败')
  }
}

// 添加设备
const handleAdd = () => {
  dialogType.value = 'add'
  deviceForm.value = {
    deviceName: '',
    status: 0
  }
  dialogVisible.value = true
}

// 编辑设备
const handleEdit = (row) => {
  dialogType.value = 'edit'
  deviceForm.value = {
    id: row.id,
    deviceName: row.deviceName,
    status: row.status,
    updateUser: JSON.parse(localStorage.getItem('userInfo')).nickName
  }
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = () => {
  deviceFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const url = dialogType.value === 'add' 
          ? 'http://localhost:8080/device/add'
          : 'http://localhost:8080/device/update'
        
        const method = dialogType.value === 'add' ? 'POST' : 'PUT'
        
        // 如果是添加设备，添加创建者信息
        if (dialogType.value === 'add') {
          deviceForm.value.createUser = JSON.parse(localStorage.getItem('userInfo')).nickName
        }

        const response = await fetch(url, {
          method,
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(deviceForm.value)
        })
        
        const data = await response.json()
        if (data.code === 200) {
          ElMessage.success(dialogType.value === 'add' ? '添加成功' : '更新成功')
          dialogVisible.value = false
          fetchDeviceList()
        } else {
          ElMessage.error(data.message || '操作失败')
        }
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

// 删除设备
const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除该设备?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await fetch(`http://localhost:8080/device/delete/${row.id}`, {
        method: 'DELETE'
      })
      const data = await response.json()
      if (data.code === 200) {
        ElMessage.success('删除成功')
        fetchDeviceList()
      } else {
        ElMessage.error(data.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

onMounted(() => {
  fetchDeviceList()
})
</script>

<style scoped>
.devices-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dialog-footer {
  margin-top: 20px;
}
</style>