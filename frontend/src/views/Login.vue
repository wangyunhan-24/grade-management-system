<template>
  <div class="login-page">
    <div class="login-card">
      <div class="brand">
        <h1>大学成绩管理系统</h1>
        <p>Grade Management System</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" clearable />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
          登录
        </el-button>
      </el-form>
      <div class="tips">
        <p>演示账号：管理员 admin，教师 T2001，学生 0000001</p>
        <p>初始密码均为 123456</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1d3f8f 0%, #3a7bd5 55%, #6fb1fc 100%);
  padding: 16px;
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: #fff;
  border-radius: 12px;
  padding: 36px 32px 28px;
  box-shadow: 0 18px 40px rgba(16, 36, 79, 0.24);
}

.brand h1 {
  margin: 0;
  font-size: 22px;
  color: #1d3f8f;
  text-align: center;
}

.brand p {
  margin: 6px 0 26px;
  text-align: center;
  color: #9aa4b8;
  letter-spacing: 1px;
  font-size: 12px;
}

.login-btn {
  width: 100%;
  margin-top: 4px;
}

.tips {
  margin-top: 20px;
  text-align: center;
  color: #9aa4b8;
  font-size: 12px;
  line-height: 1.8;
}

.tips p {
  margin: 0;
}
</style>
