<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { UserOutlined, LockOutlined, IdcardOutlined } from '@ant-design/icons-vue'
import { register, login } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  studentNo: ''
})

const handleRegister = async () => {
  if (!form.username || !form.password || !form.realName) {
    message.warning('请填写必填项')
    return
  }
  if (form.password !== form.confirmPassword) {
    message.warning('两次密码不一致')
    return
  }
  loading.value = true
  try {
    const res = await register({
      username: form.username,
      password: form.password,
      realName: form.realName,
      studentNo: form.studentNo || undefined
    })
    if (res && res.token) {
      userStore.setToken(res.token)
      if (res.userId) {
        userStore.setUserInfo({
          userId: res.userId,
          username: res.username,
          realName: res.realName,
          role: res.role,
          classId: res.classId
        })
      }
      message.success('注册成功')
      router.push('/')
    } else {
      message.success('注册成功，请登录')
      router.push('/login')
    }
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="register-page">
    <a-card class="register-card" title="班务通 - 注册">
      <a-form :model="form" @finish="handleRegister">
        <a-form-item>
          <a-input v-model:value="form.username" placeholder="用户名 *" size="large">
            <template #prefix><UserOutlined /></template>
          </a-input>
        </a-form-item>
        <a-form-item>
          <a-input v-model:value="form.realName" placeholder="真实姓名 *" size="large">
            <template #prefix><IdcardOutlined /></template>
          </a-input>
        </a-form-item>
        <a-form-item>
          <a-input v-model:value="form.studentNo" placeholder="学号" size="large" />
        </a-form-item>
        <a-form-item>
          <a-input-password v-model:value="form.password" placeholder="密码 *" size="large">
            <template #prefix><LockOutlined /></template>
          </a-input-password>
        </a-form-item>
        <a-form-item>
          <a-input-password v-model:value="form.confirmPassword" placeholder="确认密码 *" size="large">
            <template #prefix><LockOutlined /></template>
          </a-input-password>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" html-type="submit" :loading="loading" block size="large">
            注册
          </a-button>
        </a-form-item>
        <a-form-item style="text-align: center; margin-bottom: 0">
          已有账号？ <router-link to="/login">去登录</router-link>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f0f2f5;
}
.register-card {
  width: 400px;
}
</style>
