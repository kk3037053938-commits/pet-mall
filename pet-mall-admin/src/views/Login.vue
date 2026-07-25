<template>
  <div class="login-page">
    <div class="login-card">
      <div class="head">
        <span class="logo">🐾</span>
        <h2>PetMall 后台管理系统</h2>
        <p class="tip">宠物商城运营管理平台</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="管理员账号" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" show-password :prefix-icon="Lock" />
        </el-form-item>
        <el-button type="primary" size="large" class="btn" :loading="loading" @click="submit">
          登 录
        </el-button>
      </el-form>
      <p class="default-tip">默认账号：admin / 123456</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useAdminStore } from '../stores/admin'

const router = useRouter()
const adminStore = useAdminStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await adminStore.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f2d3d 0%, #2c3e50 50%, #4b7bec 100%);
}

.login-card {
  width: 420px;
  background: #fff;
  border-radius: 14px;
  padding: 42px 40px 30px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.head {
  text-align: center;
  margin-bottom: 28px;
}

.logo {
  font-size: 42px;
}

.head h2 {
  margin: 10px 0 6px;
  font-size: 22px;
}

.tip {
  color: #999;
  font-size: 13px;
}

.btn {
  width: 100%;
  margin-top: 6px;
}

.default-tip {
  text-align: center;
  margin-top: 18px;
  color: #bbb;
  font-size: 12px;
}
</style>
