<template>
  <div class="container">
    <div class="page-card" style="margin-top: 16px">
      <div class="user-head">
        <el-upload :show-file-list="false" accept="image/*" :http-request="uploadAvatar">
          <el-avatar :size="72" :src="imgUrl(userStore.user?.avatar)" class="avatar-upload" />
        </el-upload>
        <div>
          <h2>{{ userStore.user?.nickname }}</h2>
          <p class="text-gray">@{{ userStore.user?.username }}</p>
        </div>
      </div>

      <el-tabs v-model="tab" style="margin-top: 10px">
        <!-- 基本资料 -->
        <el-tab-pane label="基本资料" name="profile">
          <el-form :model="profileForm" label-width="80px" style="max-width: 480px">
            <el-form-item label="昵称">
              <el-input v-model="profileForm.nickname" maxlength="20" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="profileForm.phone" maxlength="11" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="profileForm.email" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="profileForm.gender">
                <el-radio :value="0">保密</el-radio>
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 收货地址 -->
        <el-tab-pane label="收货地址" name="address">
          <el-button type="primary" plain style="margin-bottom: 14px" @click="openAddr()">
            新增地址
          </el-button>
          <el-table :data="addresses" v-if="addresses.length">
            <el-table-column prop="receiver" label="收货人" width="100" />
            <el-table-column prop="phone" label="手机号" width="130" />
            <el-table-column label="地址">
              <template #default="{ row }">
                {{ row.province }}{{ row.city }}{{ row.district }}{{ row.detail }}
              </template>
            </el-table-column>
            <el-table-column label="默认" width="80">
              <template #default="{ row }">
                <el-tag v-if="row.isDefault === 1" type="danger" size="small">默认</el-tag>
                <el-button v-else link type="primary" size="small" @click="setDefault(row)">设为默认</el-button>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button link type="primary" size="small" @click="openAddr(row)">编辑</el-button>
                <el-button link type="danger" size="small" @click="delAddr(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无收货地址" />
        </el-tab-pane>

        <!-- 我的优惠券 -->
        <el-tab-pane label="我的优惠券" name="coupon">
          <div class="coupon-list" v-if="coupons.length">
            <div v-for="uc in coupons" :key="uc.id" class="coupon-card"
              :class="{ disabled: uc.status !== 0 }">
              <div class="coupon-left">
                <span class="amount">¥{{ uc.coupon?.discountAmount }}</span>
                <span class="threshold">满{{ uc.coupon?.thresholdAmount }}可用</span>
              </div>
              <div class="coupon-right">
                <b>{{ uc.coupon?.name }}</b>
                <span class="text-gray">有效期至 {{ (uc.coupon?.validEnd || '').slice(0, 10) }}</span>
                <el-tag size="small" :type="uc.status === 0 ? 'danger' : 'info'">
                  {{ ['未使用', '已使用', '已过期'][uc.status] }}
                </el-tag>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无优惠券，去领券中心看看吧">
            <el-button type="primary" round @click="$router.push('/coupon')">去领券</el-button>
          </el-empty>
        </el-tab-pane>

        <!-- 修改密码 -->
        <el-tab-pane label="修改密码" name="password">
          <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="80px" style="max-width: 480px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirm">
              <el-input v-model="pwdForm.confirm" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="savePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>

    <AddressForm v-model="addrDialog" :address="editingAddr" @saved="loadAddresses" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  apiUpdateProfile, apiChangePassword, apiAddressList, apiAddressDefault,
  apiAddressDelete, apiCouponMy, apiUpload
} from '../api'
import { imgUrl } from '../api/request'
import { useUserStore } from '../stores/user'
import AddressForm from '../components/AddressForm.vue'

const userStore = useUserStore()
const tab = ref('profile')
const profileForm = reactive({ nickname: '', phone: '', email: '', gender: 0 })
const addresses = ref([])
const coupons = ref([])
const addrDialog = ref(false)
const editingAddr = ref(null)
const pwdRef = ref()
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  confirm: [{
    validator: (r, v, cb) => cb(v === pwdForm.newPassword ? undefined : new Error('两次密码不一致')),
    trigger: 'blur'
  }]
}

async function uploadAvatar({ file }) {
  const res = await apiUpload(file)
  await apiUpdateProfile({ avatar: res.data.url })
  await userStore.refreshProfile()
  ElMessage.success('头像已更新')
}

async function saveProfile() {
  await apiUpdateProfile(profileForm)
  await userStore.refreshProfile()
  ElMessage.success('资料已保存')
}

async function loadAddresses() {
  const res = await apiAddressList()
  addresses.value = res.data
}

function openAddr(row) {
  editingAddr.value = row || null
  addrDialog.value = true
}

async function setDefault(row) {
  await apiAddressDefault(row.id)
  ElMessage.success('已设为默认地址')
  loadAddresses()
}

async function delAddr(row) {
  await ElMessageBox.confirm('确定删除该地址吗？', '提示', { type: 'warning' })
  await apiAddressDelete(row.id)
  ElMessage.success('已删除')
  loadAddresses()
}

async function savePassword() {
  await pwdRef.value.validate()
  await apiChangePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
  ElMessage.success('密码修改成功')
  pwdForm.oldPassword = pwdForm.newPassword = pwdForm.confirm = ''
}

onMounted(async () => {
  const u = userStore.user || {}
  Object.assign(profileForm, {
    nickname: u.nickname, phone: u.phone, email: u.email, gender: u.gender ?? 0
  })
  loadAddresses()
  const res = await apiCouponMy()
  coupons.value = res.data
})
</script>

<style scoped>
.user-head {
  display: flex;
  align-items: center;
  gap: 18px;
}

.avatar-upload {
  cursor: pointer;
  border: 2px dashed #eee;
}

.coupon-list {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
}

.coupon-card {
  display: flex;
  width: 300px;
  border-radius: 10px;
  overflow: hidden;
  background: linear-gradient(90deg, #ff6b81, #ff9f43);
  color: #fff;
}

.coupon-card.disabled {
  filter: grayscale(0.9);
  opacity: 0.6;
}

.coupon-left {
  width: 100px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16px 0;
  border-right: 2px dashed rgba(255, 255, 255, 0.5);
}

.amount {
  font-size: 26px;
  font-weight: 700;
}

.threshold {
  font-size: 12px;
}

.coupon-right {
  flex: 1;
  padding: 12px 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
}

.coupon-right .text-gray {
  color: rgba(255, 255, 255, 0.85);
  font-size: 12px;
}
</style>
