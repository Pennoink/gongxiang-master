<template>
  <div class="login">
    <el-form ref="loginRef" :model="loginForm" :rules="loginRules" class="login-form">
      <h3 class="title">共享自习室预约系统 - 用户登录</h3>
      <el-form-item prop="loginName">
        <el-input
          v-model="loginForm.loginName"
          type="text"
          size="large"
          auto-complete="off"
          :placeholder="loginPlaceholder"
        >
          <template #prefix><svg-icon :icon-class="loginIcon" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>
      <el-form-item prop="password">
        <el-input
          v-model="loginForm.password"
          type="password"
          size="large"
          auto-complete="off"
          placeholder="请输入密码"
          @keyup.enter="handleLogin"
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
          @click.prevent="handleLogin"
        >
          <span v-if="!loading">登 录</span>
          <span v-else>登 录 中...</span>
        </el-button>
        <div style="float: right;">
          <router-link class="link-type" :to="'/student/register'">立即注册</router-link>
        </div>
      </el-form-item>
      <div style="text-align: center;">
        <router-link class="link-type" :to="'/student/forgetPassword'" style="margin-right: 20px;">忘记密码？</router-link>
        <router-link class="link-type" :to="'/admin/login'">管理员登录</router-link>
      </div>
    </el-form>
    <div class="el-login-footer">
      <span>共享自习室预约与管理系统</span>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed, getCurrentInstance } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Cookies from "js-cookie"
import { encrypt, decrypt } from "@/utils/jsencrypt"
import useUserStore from '@/store/modules/user'

const userStore = useUserStore()
const route = useRoute()
const router = useRouter()
const { proxy } = getCurrentInstance()

const loginForm = ref({
  loginName: "",
  password: "",
  rememberMe: false
})

const loginRules = {
  loginName: [{ required: true, trigger: "blur", message: "请输入用户名/邮箱/手机号" }],
  password: [{ required: true, trigger: "blur", message: "请输入密码" }]
}

const loading = ref(false)
const redirect = ref(undefined)

const loginPlaceholder = computed(() => {
  return '请输入用户名/邮箱/手机号'
})

const loginIcon = computed(() => {
  return 'user'
})

watch(route, (newRoute) => {
    redirect.value = newRoute.query && newRoute.query.redirect
}, { immediate: true })

function handleLogin() {
  proxy.$refs.loginRef.validate(valid => {
    if (valid) {
      loading.value = true
      if (loginForm.value.rememberMe) {
        Cookies.set("student_loginName", loginForm.value.loginName, { expires: 30 })
        Cookies.set("student_password", encrypt(loginForm.value.password), { expires: 30 })
        Cookies.set("student_rememberMe", loginForm.value.rememberMe, { expires: 30 })
      } else {
        Cookies.remove("student_loginName")
        Cookies.remove("student_password")
        Cookies.remove("student_rememberMe")
      }
      const loginData = {
        username: loginForm.value.loginName,
        password: loginForm.value.password
      }
      userStore.login(loginData).then(() => {
        userStore.getInfo().then(() => {
          router.push({ path: redirect.value || "/student/home", query: { userType: 'student' } })
        }).catch(() => {
          loading.value = false
        })
      }).catch(() => {
        loading.value = false
      })
    }
  })
}

function getCookie() {
  const loginName = Cookies.get("student_loginName")
  const password = Cookies.get("student_password")
  const rememberMe = Cookies.get("student_rememberMe")
  loginForm.value = {
    loginName: loginName === undefined ? loginForm.value.loginName : loginName,
    password: password === undefined ? loginForm.value.password : decrypt(password),
    rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
  }
}

getCookie()
</script>

<style lang='scss' scoped>
.login {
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

.login-form {
  border-radius: 6px;
  background: #ffffff;
  width: 400px;
  padding: 25px 25px 5px 25px;
  z-index: 1;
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
.el-login-footer {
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

html.dark .login {
  background-image: linear-gradient(rgba(0, 0, 0, 0.55), rgba(0, 0, 0, 0.55)), url("../assets/images/login-background.jpg");
  .login-form {
    background: var(--el-bg-color-overlay) !important;
    box-shadow: 0 12px 40px rgba(0, 0, 0, 0.55);
  }
}
</style>
