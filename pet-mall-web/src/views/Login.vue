<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-head">
        <span class="logo">🐾</span>
        <h2>欢迎回来</h2>
        <p class="text-gray">登录 PetMall 宠物商城</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" show-password :prefix-icon="Lock" />
        </el-form-item>
        <el-button type="danger" size="large" class="submit-btn" round :loading="loading" @click="submit">
          登 录
        </el-button>
      </el-form>
      <div class="auth-foot">
        <span>还没有账号？</span>
        <router-link to="/register">立即注册</router-link>
        <router-link to="/" style="margin-left:auto">返回首页</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ffd3a5 0%, #ff9f43 45%, #ff6b81 100%);
}

.auth-card {
  width: 400px;
  background: #fff;
  border-radius: 16px;
  padding: 40px 36px 28px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
}

.auth-head {
  text-align: center;
  margin-bottom: 26px;
}

.logo {
  font-size: 44px;
}

.auth-head h2 {
  margin: 8px 0 4px;
}

.submit-btn {
  width: 100%;
  margin-top: 6px;
}

.auth-foot {
  margin-top: 18px;
  display: flex;
  gap: 8px;
  font-size: 13px;
  color: #888;
}

.auth-foot a {
  color: #ff5000;
}
</style>
