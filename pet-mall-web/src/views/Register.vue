<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-head">
        <span class="logo">🐾</span>
        <h2>注册账号</h2>
        <p class="text-gray">加入 PetMall，给毛孩子更好的生活</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名（3-20位）" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="nickname">
          <el-input v-model="form.nickname" placeholder="昵称（选填）" :prefix-icon="Avatar" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码（6-20位）" show-password :prefix-icon="Lock" />
        </el-form-item>
        <el-form-item prop="confirm">
          <el-input v-model="form.confirm" type="password" placeholder="确认密码" show-password :prefix-icon="Lock" />
        </el-form-item>
        <el-button type="danger" size="large" class="submit-btn" round :loading="loading" @click="submit">
          注 册
        </el-button>
      </el-form>
      <div class="auth-foot">
        <span>已有账号？</span>
        <router-link to="/login">去登录</router-link>
        <router-link to="/" style="margin-left:auto">返回首页</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Avatar } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', nickname: '', password: '', confirm: '' })

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  confirm: [{
    validator: (r, v, cb) => {
      if (!v) return cb(new Error('请再次输入密码'))
      cb(v === form.password ? undefined : new Error('两次密码不一致'))
    },
    trigger: 'blur'
  }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.register({ username: form.username, password: form.password, nickname: form.nickname })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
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
