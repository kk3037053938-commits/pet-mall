<template>
  <el-dialog
    :model-value="modelValue"
    :title="form.id ? '编辑地址' : '新增地址'"
    width="520px"
    @update:model-value="$emit('update:modelValue', $event)"
    @open="onOpen"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="收货人" prop="receiver">
        <el-input v-model="form.receiver" placeholder="收货人姓名" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="form.phone" placeholder="11位手机号" maxlength="11" />
      </el-form-item>
      <el-form-item label="所在地区" prop="region">
        <el-cascader
          v-model="form.region"
          :options="regionOptions"
          placeholder="省 / 市 / 区"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="详细地址" prop="detail">
        <el-input v-model="form.detail" type="textarea" :rows="2" placeholder="街道、楼栋、门牌号等" />
      </el-form-item>
      <el-form-item label="默认地址">
        <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="$emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :loading="saving" @click="save">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { apiAddressAdd, apiAddressUpdate } from '../api'
import { regionOptions } from '../utils/regions'

const props = defineProps({
  modelValue: Boolean,
  address: Object
})
const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref()
const saving = ref(false)
const form = reactive({
  id: null,
  receiver: '',
  phone: '',
  region: [],
  detail: '',
  isDefault: 0
})

const rules = {
  receiver: [{ required: true, message: '请输入收货人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  region: [{ required: true, type: 'array', len: 3, message: '请选择省市区', trigger: 'change' }],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

function onOpen() {
  if (props.address) {
    form.id = props.address.id
    form.receiver = props.address.receiver
    form.phone = props.address.phone
    form.region = [props.address.province, props.address.city, props.address.district]
    form.detail = props.address.detail
    form.isDefault = props.address.isDefault
  } else {
    form.id = null
    form.receiver = ''
    form.phone = ''
    form.region = []
    form.detail = ''
    form.isDefault = 0
  }
}

async function save() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = {
      receiver: form.receiver,
      phone: form.phone,
      province: form.region[0],
      city: form.region[1],
      district: form.region[2],
      detail: form.detail,
      isDefault: form.isDefault
    }
    if (form.id) {
      await apiAddressUpdate(form.id, payload)
    } else {
      await apiAddressAdd(payload)
    }
    ElMessage.success('保存成功')
    emit('update:modelValue', false)
    emit('saved')
  } finally {
    saving.value = false
  }
}
</script>
