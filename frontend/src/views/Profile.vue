<template>
  <div class="profile-wrap">
    <div class="page-card info-card">
      <h3 class="page-title">账号信息</h3>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="登录账号">{{ user?.username }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ user?.realName }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ roleName }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <div class="page-card info-card">
      <h3 class="page-title">修改密码</h3>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 420px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="form.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirm">
          <el-input v-model="form.confirm" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit">保存修改</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { changePassword } from '@/api'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const user = computed(() => userStore.user)
const roleName = computed(() => userStore.roleName)

const formRef = ref()
const form = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6 到 20 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

async function submit() {
  await formRef.value.validate()
  await changePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword })
  ElMessage.success('密码修改成功，请重新登录')
  await userStore.logout()
  window.location.href = '/login'
}
</script>

<style scoped>
.profile-wrap {
  display: grid;
  grid-template-columns: 1fr 1.2fr;
  gap: 16px;
}

@media (max-width: 900px) {
  .profile-wrap {
    grid-template-columns: 1fr;
  }
}
</style>
