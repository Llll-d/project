import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('../views/Login.vue')
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('../views/Register.vue')
    },
    {
        path: '/',
        name: 'Layout',
        component: () => import('../layout/index.vue'),
        redirect: '/monitor',
        children: [
            {
                path: 'monitor',
                name: 'Monitor',
                component: () => import('../views/Monitor.vue')
            },
            {
                path: 'users',
                name: 'Users',
                component: () => import('../views/Users.vue')
            },
            {
                path: 'devices',
                name: 'Devices',
                component: () => import('../views/Devices.vue')
            },
            {
                path: 'sensors',
                name: 'Sensors',
                component: () => import('../views/Sensors.vue')
            },
            {
                path: 'alert-rules',
                name: 'AlertRules',
                component: () => import('../views/AlertRules.vue')
            },
            {
                path: 'alert-records',
                name: 'AlertRecords',
                component: () => import('../views/AlertRecords.vue')
            },
            {
                path: 'sensor/:id',
                name: 'SensorDetail',
                component: () => import('../views/SensorDetail.vue')
            }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 添加全局前置守卫
router.beforeEach((to, from, next) => {
    const userInfo = localStorage.getItem('userInfo')

    // 如果访问的不是登录页或注册页，且没有登录信息，则跳转到登录页
    if (to.path !== '/login' && to.path !== '/register' && !userInfo) {
        ElMessage.warning('请先登录')
        next('/login')
    } else {
        next()
    }
})

export default router