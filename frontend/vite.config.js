import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    host: '0.0.0.0',
    port: 5173,
    open: true,
    // 新增代理配置
    proxy: {
      '/api': {
        target: 'http://localhost:8080', // 自己的后端地址
        changeOrigin: true, // 开启跨域代理
        rewrite: (path) => path.replace(/^\/api/, '') 
 }
}
  },
  resolve: {
    extensions: ['.mjs', '.js', '.ts', '.jsx', '.tsx', '.json', '.vue']
  }
})
