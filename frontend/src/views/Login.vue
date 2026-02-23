<template>
  <div class="auth-page">
    <div class="auth-container">
      <div class="auth-header">
        <n-icon size="48" class="logo-icon"><MusicalNote /></n-icon>
        <h1 class="auth-title">欢迎回来</h1>
        <p class="auth-subtitle">登录 MelodyHub，发现更多好音乐</p>
      </div>
      
      <n-form ref="formRef" :model="formData" :rules="rules" @submit.prevent="handleLogin">
        <n-form-item path="username" label="用户名">
          <n-input 
            v-model:value="formData.username" 
            placeholder="请输入用户名"
            size="large"
          >
            <template #prefix>
              <n-icon><PersonOutline /></n-icon>
            </template>
          </n-input>
        </n-form-item>
        
        <n-form-item path="password" label="密码">
          <n-input 
            v-model:value="formData.password" 
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password-on="click"
          >
            <template #prefix>
              <n-icon><LockClosedOutline /></n-icon>
            </template>
          </n-input>
        </n-form-item>
        
        <div class="auth-options">
          <n-checkbox v-model:checked="rememberMe">记住我</n-checkbox>
          <a href="#" class="forgot-link">忘记密码？</a>
        </div>
        
        <n-button 
          type="primary" 
          size="large" 
          block 
          :loading="loading"
          @click="handleLogin"
        >
          登录
        </n-button>
      </n-form>
      
      <div class="auth-footer">
        <span>还没有账号？</span>
        <router-link to="/register">立即注册</router-link>
      </div>
      
      <!-- 演示账号 -->
      <div class="demo-account">
        <n-divider>演示账号</n-divider>
        <n-button size="small" @click="fillDemo">使用演示账号登录</n-button>
      </div>
    </div>
    
    <div class="auth-bg">
      <div class="bg-gradient"></div>
      <div class="bg-pattern"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useMessage } from 'naive-ui'
import { MusicalNote, PersonOutline, LockClosedOutline } from '@vicons/ionicons5'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const message = useMessage()

const formRef = ref(null)
const loading = ref(false)
const rememberMe = ref(true)

const formData = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3-20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 个字符', trigger: 'blur' }
  ]
}

async function handleLogin() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  
  loading.value = true
  
  try {
    await userStore.login(formData.username, formData.password)
    message.success('登录成功！')
    
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (error) {
    message.error(error.response?.data?.message || '登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}

function fillDemo() {
  formData.username = 'demo'
  formData.password = 'demo123'
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  position: relative;
  overflow: hidden;
}

.auth-container {
  width: 100%;
  max-width: 420px;
  background: var(--bg-card);
  border-radius: 24px;
  padding: 48px 40px;
  backdrop-filter: blur(20px);
  border: 1px solid var(--border-color);
  z-index: 1;
}

.auth-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-icon {
  color: var(--accent-primary);
  margin-bottom: 16px;
}

.auth-title {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
}

.auth-subtitle {
  color: var(--text-secondary);
}

.auth-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.forgot-link {
  font-size: 14px;
}

.auth-footer {
  text-align: center;
  margin-top: 32px;
  color: var(--text-secondary);
}

.auth-footer a {
  color: var(--accent-primary);
  font-weight: 600;
}

.demo-account {
  margin-top: 24px;
}

.demo-account .n-divider {
  margin: 16px 0;
  border-color: var(--border-color);
}

.demo-account {
  text-align: center;
}

.auth-bg {
  position: fixed;
  inset: 0;
  z-index: 0;
}

.bg-gradient {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, var(--bg-primary) 0%, var(--bg-secondary) 50%, #1f1f3a 100%);
}

.bg-pattern {
  position: absolute;
  inset: 0;
  background-image: 
    radial-gradient(circle at 20% 80%, rgba(102, 126, 234, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(118, 75, 162, 0.1) 0%, transparent 50%);
}

@media (max-width: 480px) {
  .auth-container {
    padding: 32px 24px;
  }
  
  .auth-title {
    font-size: 24px;
  }
}
</style>
