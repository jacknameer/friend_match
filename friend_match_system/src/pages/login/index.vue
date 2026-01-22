<template>
  <view class="container">
    <!-- 背景装饰 -->
    <view class="background-text" v-if="!isMobile">
      <view class="title">Match your</view>
      <view class="highlight">Partner</view>
      <view class="features">
        <view class="item">• 寻找志同道合的伙伴</view>
        <view class="item">• 组建最强竞赛队伍</view>
        <view class="item">• 共同进步，一起成长</view>
      </view>
    </view>

    <!-- 登录/注册卡片 -->
    <view class="auth-card">
      <view class="card-header">
        <text class="card-title">{{ isLogin ? '登录账号' : '创建账号' }}</text>
      </view>

      <view class="form-item">
        <text class="label">账号</text>
 <input class="input" v-model="userAccount" placeholder="请输入账号：手机号或邮箱" />      </view>

      <view class="form-item">
        <view class="label-row">
          <text class="label">密码</text>
          <text class="forgot" v-if="isLogin">忘记密码?</text>
        </view>
        <input class="input" v-model="userPassword" password placeholder="请输入密码" />
      </view>

      <view class="form-item" v-if="!isLogin">
        <text class="label">确认密码</text>
        <input class="input" v-model="checkPassword" password placeholder="请再次输入密码" />
      </view>

      <button class="submit-btn" @click="handleSubmit">
        {{ isLogin ? '登录' : '注册' }}
      </button>

      <!-- GitHub 登录按钮 -->
      <button class="github-btn" @click="loginWithGithub" v-if="isLogin">
        <image class="github-icon" src="/static/github.png"></image>
        <text>GitHub 登录</text>
      </button>

      <view class="footer">
        <text>{{ isLogin ? '还没有账号？' : '已有账号？' }}</text>
        <text class="link" @click="isLogin = !isLogin">
          {{ isLogin ? '去注册' : '去登录' }} 
        </text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { userLogin, userRegister } from '@/api/UserApi/user' // 注意这里引用的路径

const isLogin = ref(true)
const userAccount = ref('')
const userPassword = ref('')
const checkPassword = ref('')
const isMobile = ref(false)

// 简单的响应式判断（实际项目中可用 uni.getSystemInfo）
// 这里为了简化，假设手机端不显示左侧文字

const loginWithGithub = () => {
  // 跳转到后端 GitHub OAuth 接口
  // 后端会重定向到 GitHub，用户授权后再回调回来
  window.location.href = 'http://localhost:8080/api/oauth/github/login'
}

const handleSubmit = async () => {
  if (!userAccount.value || !userPassword.value) {
    uni.showToast({ title: '请输入账号密码', icon: 'none' })
    // setTimeout(() => {
    //       uni.switchTab({ url: '/pages/index/index' })
    //     }, 1000)
    return
  }

  try {
    if (isLogin.value) {
      // 登录
      const res = await userLogin({
        account: userAccount.value,
        password: userPassword.value
      })
      if (res.code === 0 && res.data) {
        uni.showToast({ title: '登录成功' })
        uni.setStorageSync('user', res.data)
        setTimeout(() => {
          uni.switchTab({ url: '/pages/index/index' })
        }, 1000)
      } else {
        uni.showToast({ title: '登录失败', icon: 'none' })
      }
    } else {
      // 注册
      if (userPassword.value !== checkPassword.value) {
        uni.showToast({ title: '两次密码不一致', icon: 'none' })
        return
      }
      const res = await userRegister({
        account: userAccount.value,
        password: userPassword.value,
        checkpassword: checkPassword.value
      })
      if (res.code === 0) {
        uni.showToast({ title: '注册成功' })
        isLogin.value = true // 切换回登录
      } else {
        uni.showToast({ title: '注册失败', icon: 'none' })
      }
    }
  } catch (error) {
    console.error(error)
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  gap: 60px;
  background-image: url('@/static/background.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
}

/* 左侧文字区域（桌面端显示） */
.background-text {
  color: white;
  display: none; /* 默认隐藏，大屏显示 */
}

/* 响应式：大屏显示左侧文字 */
@media (min-width: 768px) {
  .background-text {
    display: block;
  }
}

.title {
  font-size: 40px;
  font-weight: bold;
}
.highlight {
  font-size: 60px;
  font-weight: 800;
  color: #ff6b35; /* 橙色强调 */
  line-height: 1.1;
  margin-bottom: 20px;
}
.features .item {
  margin-bottom: 10px;
  font-size: 16px;
  opacity: 0.8;
}

/* 右侧卡片 */
.auth-card {
  background: white;
  border-radius: 20px;
  padding: 40px;
  width: 100%;
  max-width: 400px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.2);
}

.card-title {
  font-size: 24px;
  font-weight: bold;
  color: #1a1b1e;
  display: block;
  margin-bottom: 30px;
}

.form-item {
  margin-bottom: 20px;
}

.label-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.label {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
  display: block;
}

.forgot {
  font-size: 12px;
  color: #666;
}

.input {
  width: 100%;
  height: 48px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 0 16px;
  font-size: 16px;
  box-sizing: border-box;
  transition: border-color 0.3s;
}

.input:focus {
  border-color: #ff6b35; /* 聚焦时变成橙色 */
}

.submit-btn {
  width: 100%;
  height: 50px;
  line-height: 50px;
  border-radius: 25px;
  background: white;
  color: #1a1b1e;
  border: 2px solid #ff6b35; /* 橙色边框 */
  font-size: 16px;
  font-weight: bold;
  margin-top: 30px;
  cursor: pointer;
  transition: all 0.3s;
}

.submit-btn:active {
  background: #ff6b35;
  color: white;
}

.footer {
  margin-top: 20px;
  text-align: center;
  font-size: 14px;
  color: #666;
}

.link {
  color: #1a1b1e;
  font-weight: bold;
  text-decoration: underline;
  margin-left: 5px;
  cursor: pointer;
}

.github-btn {
  width: 100%;
  height: 45px;
  border-radius: 22px;
  background: #24292e;
  color: white;
  font-size: 14px;
  margin-top: 15px;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.github-icon {
  width: 20px;
  height: 20px;
  filter: invert(1); /* 反转颜色，黑变白 */
}
</style>
