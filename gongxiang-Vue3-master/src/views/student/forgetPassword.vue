<template>
  <div class="forget-password">
    <el-form ref="forgetFormRef" :model="forgetForm" :rules="forgetRules" class="forget-form">
      <h3 class="title">找回密码</h3>
      
      <!-- 选择找回方式 -->
      <div class="method-select">
        <el-radio-group v-model="forgetForm.method" class="radio-group">
          <el-radio label="email">通过邮箱找回</el-radio>
          <el-radio label="phone">通过手机号找回</el-radio>
        </el-radio-group>
      </div>

      <!-- 邮箱输入 -->
      <el-form-item prop="email" v-if="forgetForm.method === 'email'">
        <el-input
          v-model="forgetForm.email"
          type="text"
          size="large"
          auto-complete="off"
          placeholder="请输入注册时的邮箱"
        >
          <template #prefix><svg-icon icon-class="email" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>

      <!-- 手机号输入 -->
      <el-form-item prop="phone" v-if="forgetForm.method === 'phone'">
        <el-input
          v-model="forgetForm.phone"
          type="text"
          size="large"
          auto-complete="off"
          placeholder="请输入注册时的手机号"
        >
          <template #prefix><svg-icon icon-class="phone" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>

      <!-- 验证码输入 -->
      <el-form-item prop="verificationCode">
        <div class="code-input">
          <el-input
            v-model="forgetForm.verificationCode"
            type="text"
            size="large"
            auto-complete="off"
            placeholder="请输入验证码"
          >
            <template #prefix><svg-icon icon-class="code" class="el-input__icon input-icon" /></template>
          </el-input>
          <el-button
            type="primary"
            size="large"
            :disabled="!canSendCode || sendingCode"
            @click="sendVerificationCode"
            class="send-code-btn"
          >
            <span v-if="!sendingCode && !countdown">{{ canSendCode ? '发送验证码' : '请先填写邮箱或手机号' }}</span>
            <span v-else-if="countdown">{{ countdown }}s后重新发送</span>
            <span v-else>发送中...</span>
          </el-button>
        </div>
      </el-form-item>

      <!-- 新密码输入 -->
      <el-form-item prop="newPassword">
        <el-input
          v-model="forgetForm.newPassword"
          type="password"
          size="large"
          auto-complete="off"
          placeholder="请输入新密码"
        >
          <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>

      <!-- 确认新密码 -->
      <el-form-item prop="confirmPassword">
        <el-input
          v-model="forgetForm.confirmPassword"
          type="password"
          size="large"
          auto-complete="off"
          placeholder="请确认新密码"
        >
          <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>

      <el-form-item style="width:100%;">
        <el-button
          :loading="loading"
          size="large"
          type="primary"
          style="width:100%;"
          @click.prevent="handleResetPassword"
        >
          <span v-if="!loading">重置密码</span>
          <span v-else>重置中...</span>
        </el-button>
        <div style="float: right;">
          <router-link class="link-type" :to="'/student/login'">返回登录</router-link>
        </div>
      </el-form-item>
    </el-form>
    <div class="el-forget-footer">
      <span>共享自习室预约管理系统</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, getCurrentInstance } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from "element-plus"
import { usePasswordRule } from "@/utils/passwordRule"
import { forgetPasswordByEmail, forgetPasswordByPhone, resetPassword } from "@/api/user"

const router = useRouter()
const { proxy } = getCurrentInstance()
const passwordRule = usePasswordRule()

const forgetForm = ref({
  method: 'email',
  email: '',
  phone: '',
  verificationCode: '',
  newPassword: '',
  confirmPassword: ''
})

const loading = ref(false)
const sendingCode = ref(false)
const countdown = ref(0)

const canSendCode = computed(() => {
  if (forgetForm.value.method === 'email') {
    return forgetForm.value.email && /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(forgetForm.value.email)
  } else {
    return forgetForm.value.phone && /^1[3-9]\d{9}$/.test(forgetForm.value.phone)
  }
})

const forgetRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/, message: '请输入有效的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }
  ],
  verificationCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { length: 6, message: '验证码长度为6位', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    ...passwordRule.registerPwdValidator.value.slice(1)
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== forgetForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

function sendVerificationCode() {
  sendingCode.value = true
  if (forgetForm.value.method === 'email') {
    forgetPasswordByEmail({ email: forgetForm.value.email }).then(res => {
      if (res.code === 200) {
        ElMessage.success(res.msg)
        startCountdown()
      } else {
        ElMessage.error(res.msg)
      }
    }).finally(() => {
      sendingCode.value = false
    })
  } else {
    forgetPasswordByPhone({ phone: forgetForm.value.phone }).then(res => {
      if (res.code === 200) {
        ElMessage.success(res.msg)
        startCountdown()
      } else {
        ElMessage.error(res.msg)
      }
    }).finally(() => {
      sendingCode.value = false
    })
  }
}

function startCountdown() {
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
}

function handleResetPassword() {
  proxy.$refs.forgetFormRef.validate(valid => {
    if (valid) {
      loading.value = true
      const data = {
        email: forgetForm.value.method === 'email' ? forgetForm.value.email : '',
        phone: forgetForm.value.method === 'phone' ? forgetForm.value.phone : '',
        newPassword: forgetForm.value.newPassword
      }
      resetPassword(data).then(res => {
        if (res.code === 200) {
          ElMessageBox.alert('密码重置成功，请重新登录', '系统提示', {
            type: 'success'
          }).then(() => {
            router.push('/student/login')
          }).catch(() => {})
        } else {
          ElMessage.error(res.msg)
        }
      }).catch(() => {
        ElMessage.error('重置密码失败')
      }).finally(() => {
        loading.value = false
      })
    }
  })
}
</script>

<style lang='scss' scoped>
.forget-password {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background-image: url("../assets/images/login-background.jpg");
  background-size: cover;
}
.title {
  margin: 0px auto 30px auto;
  text-align: center;
  color: #707070;
}
.method-select {
  margin-bottom: 20px;
}
.radio-group {
  display: flex;
  justify-content: center;
  gap: 30px;
}
.forget-form {
  border-radius: 6px;
  background: #ffffff;
  width: 400px;
  padding: 25px 25px 5px 25px;
  .el-input {
    height: 40px;
    input {
      height: 40px;
    }
  }
  .input-icon {
    height: 39px;
    width: 14px;
    margin-left: 0px;
  }
}
.code-input {
  display: flex;
  gap: 10px;
}
.send-code-btn {
  width: 120px;
}
.el-forget-footer {
  height: 40px;
  line-height: 40px;
  position: fixed;
  bottom: 0;
  width: 100%;
  text-align: center;
  color: #fff;
  font-family: Arial;
  font-size: 12px;
  letter-spacing: 1px;
}
</style>
