<template>
  <div class="common-layout">
    <el-container class="layout-container">
      <el-aside width="200px" class="aside">
        <el-menu
          :default-active="$route.path"
          class="menu"
          background-color="#545c64"
          text-color="#fff"
          active-text-color="#ffd04b"
          router>
          <el-menu-item index="/monitor">
            <el-icon><Monitor /></el-icon>
            <span>温度监测</span>
          </el-menu-item>
          <el-menu-item v-if="userInfo.roleName === 'admin'" index="/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/devices">
            <el-icon><Monitor /></el-icon>
            <span>设备管理</span>
          </el-menu-item>
          <el-menu-item index="/sensors">
            <el-icon><Odometer /></el-icon>
            <span>传感器管理</span>
          </el-menu-item>
          <el-menu-item index="/alert-rules">
            <el-icon><Warning /></el-icon>
            <span>警告规则</span>
          </el-menu-item>
          <el-menu-item index="/alert-records">
            <el-icon><Bell /></el-icon>
            <span>告警记录</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="header">
          <div>商场中央空调温湿度监测系统</div>
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
              {{ userInfo.name }}
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-header>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Monitor, Setting, User, Odometer, Warning, Bell } from '@element-plus/icons-vue'

const router = useRouter()
const userInfo = ref({})

onMounted(() => {
  const storedUserInfo = localStorage.getItem('userInfo')
  if (storedUserInfo) {
    userInfo.value = JSON.parse(storedUserInfo)
  }
})

const handleCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('userInfo')
    router.push('/login')
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.aside {
  background-color: #545c64;
}

.header {
  background-color: #fff;
  color: #333;
  line-height: 60px;
  font-size: 20px;
  font-weight: bold;
  border-bottom: 1px solid #ddd;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.menu {
  height: 100%;
}

.el-dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
}
</style>