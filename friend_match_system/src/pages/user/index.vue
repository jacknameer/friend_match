<template>
  <view class="user-center">
    <!-- 个人资料头部 -->
    <view class="profile-header">
      <!-- 背景图 -->
      <view class="cover-image"></view>

      <!-- 用户信息 -->
      <view class="profile-content">
        <view class="profile-top">
          <!-- 头像 -->
          <view class="avatar-wrapper">
            <image class="avatar" :src="user.avatar" mode="aspectFill"></image>
            <view class="avatar-edit">
              <text class="icon">📷</text>
            </view>
          </view>

          <!-- 编辑按钮 -->
          <!-- <button class="edit-btn" @click="handleEdit">编辑资料</button> -->
        </view>

        <!-- 用户详情 -->
        <view class="user-info">
          <text class="user-name">{{ user.name }}</text>
          <view class="user-meta">
            <view class="meta-item">
              <text class="icon">✉️</text>
              <text class="meta-text">{{ user.email }}</text>
            </view>
            <view class="meta-item">
              <text class="icon">💬</text>
              <text class="meta-text">{{ user.profile }}</text>
            </view>
          </view>
          <text class="join-date">加入时间：{{ user.joinDate }}</text>
        </view>
      </view>
    </view>

    <!-- 统计数据 -->
    <view class="stats-grid">
      <view v-for="stat in stats" :key="stat.title" class="stat-card">
        <view class="stat-header">
          <text class="stat-title">{{ stat.title }}</text>
          <text class="stat-icon">{{ stat.icon }}</text>
        </view>
        <text class="stat-value">{{ stat.value }}</text>
      </view>
    </view>

    <!-- 标签页 -->
    <view class="tabs-section">
      <view class="tabs-header">
        <view
          v-for="tab in tabs"
          :key="tab.value"
          class="tab-item"
          :class="{ active: activeTab === tab.value }"
          @click="activeTab = tab.value"
        >
          <text>{{ tab.label }}</text>
        </view>
      </view>

      <!-- 概览标签 -->
      <view v-if="activeTab === 'overview'" class="tab-content">
        <!-- 最近活动 -->
        <view class="card activity-card">
          <view class="card-header">
            <text class="card-title">最近活动</text>
            <text class="card-desc">您最近的账户活动记录</text>
          </view>
          <view class="card-content">
            <view
              v-for="(activity, index) in activities"
              :key="index"
              class="activity-item"
            >
              <view class="activity-icon" :class="activity.status">
                <text>{{ activity.icon }}</text>
              </view>
              <view class="activity-info">
                <text class="activity-title">{{ activity.title }}</text>
                <text class="activity-desc">{{ activity.description }}</text>
              </view>
              <text class="activity-time">{{ activity.time }}</text>
            </view>
          </view>
        </view>

        <!-- 设置 -->
        <view class="card settings-card">
          <view class="card-header">
            <text class="card-title">设置</text>
            <text class="card-desc">管理您的账户设置和偏好</text>
          </view>
          <view class="card-content">
            <view
              v-for="setting in settings"
              :key="setting.title"
              class="setting-item"
            >
              <view class="setting-info">
                <view class="setting-icon">
                  <text>{{ setting.icon }}</text>
                </view>
                <view class="setting-text">
                  <text class="setting-title">{{ setting.title }}</text>
                  <text class="setting-desc">{{ setting.description }}</text>
                </view>
              </view>
              <switch
                :checked="setting.checked"
                @change="handleSettingChange(setting)"
              />
            </view>
          </view>
        </view>
      </view>

      <!-- 个人信息标签 -->
      <view v-if="activeTab === 'profile'" class="tab-content">
        <view class="card">
          <view class="card-header">
            <text class="card-title">👤 个人信息</text>
            <text class="card-desc">更新您的个人信息和联系方式</text>
          </view>

          <view class="card-content">
            <view class="form-group">
              <text class="form-label">姓名</text>
              <input
                class="form-input"
                v-model:value="formData.name"
                placeholder="请输入姓名"
              />
            </view>
            <view class="form-group">
              <text class="form-label">邮箱地址</text>
              <input
                class="form-input"
                v-model="formData.email"
                type="email"
                placeholder="请输入邮箱"
              />
            </view>
            <view class="form-group">
              <text class="form-label">手机号码</text>
              <input
                class="form-input"
                v-model="formData.phone"
                type="number"
                placeholder="请输入手机号"
              />
            </view>
            <view class="form-group">
              <text class="form-label">个人简介</text>
              <input
                class="form-input"
                v-model="formData.profile"
                placeholder="请输入个人简介--一段关于您的简短介绍"
              />
            </view>
            <view class="form-actions">
              <button class="btn btn-primary" @click="handleSave">
                保存更改
              </button>
              <button class="btn btn-outline" @click="handleCancel">
                取消
              </button>
            </view>
          </view>
        </view>
      </view>

      <!-- 安全设置标签 -->
      <view v-if="activeTab === 'security'" class="tab-content">
        <view class="card">
          <view class="card-header">
            <text class="card-title">🔑 安全设置</text>
            <text class="card-desc">管理您的密码和安全选项</text>
          </view>
          <view class="card-content">
            <view class="form-group">
              <text class="form-label">当前密码</text>
              <input class="form-input" password placeholder="请输入当前密码" />
            </view>
            <view class="form-group">
              <text class="form-label">新密码</text>
              <input class="form-input" password placeholder="请输入新密码" />
            </view>
            <view class="form-group">
              <text class="form-label">确认新密码</text>
              <input
                class="form-input"
                password
                placeholder="请再次输入新密码"
              />
            </view>
            <view class="form-actions">
              <button class="btn btn-primary">更新密码</button>
              <button class="btn btn-outline">取消</button>
            </view>
            <view class="security-options">
              <text class="section-title">其他安全选项</text>
              <button class="btn btn-outline btn-full">🔑 管理登录设备</button>
              <button class="btn btn-outline btn-full btn-danger">
                🚪 退出所有设备
              </button>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { getCurrentUser, updateUser } from "@/api/UserApi/user";
// 用户信息
const user = reactive({
  name: "",
  email: "",
  profile: "",
  avatar: "",
  joinDate: "",
});

// 统计数据
const stats = ref([
  { title: "里程碑数", value: "128", icon: "🛍️" },
  { title: "收藏夹", value: "43", icon: "⭐" },
  { title: "个人积分", value: "2,840", icon: "❤️" },
  { title: "创建队伍数量", value: "156", icon: "📊" },
]);

// 标签页
const tabs = ref([
  { label: "概览", value: "overview" },
  { label: "个人信息", value: "profile" },
  { label: "安全设置", value: "security" },
]);

const activeTab = ref("overview");

// 最近活动
const activities = ref([
  {
    icon: "🛒",
    title: "完成订单",
    description: "购买了 3 件商品",
    time: "2小时前",
    status: "success",
  },
  {
    icon: "⭐",
    title: "获得积分",
    description: "签到获得 50 积分",
    time: "1天前",
    status: "info",
  },
  {
    icon: "📦",
    title: "订单已发货",
    description: "订单 #12345 正在配送中",
    time: "2天前",
    status: "warning",
  },
  {
    icon: "👤",
    title: "个人资料更新",
    description: "更新了头像和个人信息",
    time: "3天前",
    status: "default",
  },
]);

// 设置选项
const settings = ref([
  {
    icon: "🔔",
    title: "通知设置",
    description: "接收系统通知和更新",
    checked: true,
  },
  {
    icon: "✉️",
    title: "邮件订阅",
    description: "接收优惠信息和活动邮件",
    checked: false,
  },
  {
    icon: "🛡️",
    title: "双重验证",
    description: "提高账户安全性",
    checked: true,
  },
  {
    icon: "🔒",
    title: "隐私模式",
    description: "隐藏个人信息和活动",
    checked: false,
  },
]);

// 表单数据
const formData = reactive({
  name: "",
  email: "",
  phone: "",
  profile: "",
});

// 方法
const handleEdit = () => {
  uni.showToast({
    title: "编辑资料",
    icon: "none",
  });
};

const handleSettingChange = (setting) => {
  setting.checked = !setting.checked;
};

const handleSave = async () => {
  try {
    const res = await updateUser({
      nickname: formData.name,
      email: formData.email,
      phone: formData.phone,
      profile: formData.profile,
    });
    if (res.code === 0) {
      uni.showToast({
        title: "保存成功",
        icon: "success",
      });
      user.name = formData.name;
      user.email = formData.email;
      user.profile = formData.profile;
      activeTab.value = "overview"; // 修改响应式数据的值
    } else {
      uni.showToast({
        title: "保存失败",
        icon: "none",
      });
    }
  } catch (error) {
    console.error("保存失败", error);
    uni.showToast({ title: "保存失败", icon: "none" });
  }
};

const handleCancel = () => {
  uni.showToast({
    title: "已取消",
    icon: "none",
  });
};

onMounted(async () => {
  try {
    const res = await getCurrentUser();
    console.log("=== 2. 开始调用 API ===");
    console.log("=== 3. API 返回 ===", res);
    console.log("=== 3.1 res 类型 ===", typeof res);
    console.log("=== 3.2 res.code ===", res.code);
    console.log("=== 3.3 res.data ===", res.data);
    if (res.code === 0 && res.data) {
      uni.setStorageSync("userInfo", res.data);
      // ========== 填充头部显示用的 user 对象 ==========
      user.name = res.data.nickname || "未设置昵称";
      user.email = res.data.email || "未设置邮箱";
      user.profile = res.data.profile || "这个人什么都没写哦";
      user.avatar =
        res.data.avatarUrl ||
        "https://images.unsplash.com/photo-1701463387028-3947648f1337?w=400";
      user.joinDate = res.data.createTime || "未设置注册时间";

      if (res.data.createTime) {
        const date = new Date(res.data.createTime);
        user.joinDate = `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`;
      } else {
        user.joinDate = "未设置注册时间";
      }
      formData.name = res.data.nickname || "";
      formData.email = res.data.email || "";
      formData.phone = res.data.phone || "";
      formData.profile = res.data.profile || "";

      console.log("=== 4. formData 填充后 ===", JSON.stringify(formData));
    }
  } catch (error) {
    console.error("获取用户信息失败", error);
  }
});
</script>

<style scoped>
.user-center {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding: 0 0 40rpx;
}

/* 个人资料头部 */
.profile-header {
  background: #fff;
  margin-bottom: 24rpx;
}

.cover-image {
  height: 320rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.profile-content {
  padding: 0 32rpx 32rpx;
}

.profile-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-top: -120rpx;
  margin-bottom: 24rpx;
}

.avatar-wrapper {
  position: relative;
}

.avatar {
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  border: 8rpx solid #fff;
}

.avatar-edit {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 48rpx;
  height: 48rpx;
  background: #667eea;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-edit .icon {
  font-size: 24rpx;
}

.edit-btn {
  padding: 12rpx 32rpx;
  background: #fff;
  border: 2rpx solid #e5e5e5;
  border-radius: 8rpx;
  font-size: 28rpx;
  line-height: 1.5;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.user-name {
  font-size: 40rpx;
  font-weight: 600;
  color: #333;
}

.user-meta {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.meta-item .icon {
  font-size: 28rpx;
}

.meta-text {
  font-size: 28rpx;
  color: #666;
}

.join-date {
  font-size: 24rpx;
  color: #999;
}

/* 统计数据 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24rpx;
  padding: 0 32rpx;
  margin-bottom: 24rpx;
}

.stat-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 32rpx;
}

.stat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.stat-title {
  font-size: 24rpx;
  color: #999;
}

.stat-icon {
  font-size: 32rpx;
}

.stat-value {
  font-size: 48rpx;
  font-weight: 600;
  color: #333;
}

/* 标签页 */
.tabs-section {
  padding: 0 32rpx;
}

.tabs-header {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
  background: #fff;
  border-radius: 16rpx;
  padding: 8rpx;
  margin-bottom: 24rpx;
}

.tab-item {
  padding: 16rpx;
  text-align: center;
  border-radius: 12rpx;
  font-size: 28rpx;
  color: #666;
  transition: all 0.3s;
}

.tab-item.active {
  background: #667eea;
  color: #fff;
}

.tab-content {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

/* 卡片 */
.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 32rpx;
}

.card-header {
  margin-bottom: 32rpx;
}

.card-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  display: block;
  margin-bottom: 8rpx;
}

.card-desc {
  font-size: 24rpx;
  color: #999;
  display: block;
}

.card-content {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

/* 活动项 */
.activity-item {
  display: flex;
  align-items: flex-start;
  gap: 24rpx;
}

.activity-icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
}

.activity-icon.success {
  background: rgba(52, 211, 153, 0.1);
}

.activity-icon.info {
  background: rgba(59, 130, 246, 0.1);
}

.activity-icon.warning {
  background: rgba(251, 191, 36, 0.1);
}

.activity-icon.default {
  background: rgba(107, 114, 128, 0.1);
}

.activity-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.activity-title {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
}

.activity-desc {
  font-size: 24rpx;
  color: #999;
}

.activity-time {
  font-size: 24rpx;
  color: #999;
  white-space: nowrap;
}

/* 设置项 */
.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24rpx;
}

.setting-info {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.setting-icon {
  width: 64rpx;
  height: 64rpx;
  background: #f5f5f5;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
}

.setting-text {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.setting-title {
  font-size: 28rpx;
  color: #333;
}

.setting-desc {
  font-size: 24rpx;
  color: #999;
}

/* 表单 */
.form-group {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.form-label {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

/* .form-input {
  padding: 24rpx;
  background: #f5f5f5;
  border-radius: 12rpx;
  font-size: 28rpx;
  border: 2rpx solid transparent; */
/* color: #333;  添加这一行 */
/* } */

/* .form-input:focus { */
/* border-color: #667eea; */
/* background: #fff; */
/* } */

.form-input {
  width: 100%;
  box-sizing: border-box;
  background: #f5f5f5;
  border-radius: 12rpx;
  border: 2rpx solid transparent;
}

/* 关键：命中 uni-app 内部真实 input */
:deep(.form-input .uni-input-input) {
  padding: 24rpx;
  font-size: 28rpx;
  color: #333;
  height: 80rpx;
  line-height: 80rpx;
  box-sizing: border-box;
}

:deep(.form-input.uni-input-focus) {
  border-color: #667eea;
  background: #fff;
}

.form-actions {
  display: flex;
  gap: 16rpx;
  margin-top: 16rpx;
}

/* 按钮 */
.btn {
  padding: 24rpx 48rpx;
  border-radius: 12rpx;
  font-size: 28rpx;
  border: none;
  line-height: 1.5;
}

.btn-primary {
  background: #667eea;
  color: #fff;
}

.btn-outline {
  background: #fff;
  border: 2rpx solid #e5e5e5;
  color: #333;
}

.btn-full {
  width: 100%;
  text-align: center;
}

.btn-sm {
  padding: 12rpx 32rpx;
  font-size: 24rpx;
}

.btn-danger {
  color: #ef4444;
}

/* 安全选项 */
.security-options {
  margin-top: 32rpx;
  padding-top: 32rpx;
  border-top: 2rpx solid #f5f5f5;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
  margin-bottom: 8rpx;
}

/* 支付项 */
.payment-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx;
  border: 2rpx solid #e5e5e5;
  border-radius: 12rpx;
}

.payment-info {
  display: flex;
  align-items: center;
  gap: 24rpx;
  flex: 1;
}

.payment-icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  background: rgba(59, 130, 246, 0.1);
}

.payment-text {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.payment-name {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
}

.payment-detail {
  font-size: 24rpx;
  color: #999;
}

/* 技能树样式 */
.skill-tree-card {
  min-height: 600rpx;
}

.skill-tree-container {
  position: relative;
  min-height: 500rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.tree-wrapper {
  position: relative;
  width: 100%;
  min-height: 400rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(180deg, #e8f5e9 0%, #fff 100%);
  border-radius: 16rpx;
  padding: 32rpx;
}

.tree-image {
  width: 300rpx;
  height: 400rpx;
  opacity: 0.3;
}

.tags-area {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  align-content: center;
  gap: 16rpx;
  padding: 32rpx;
}

.tree-tag {
  padding: 12rpx 24rpx;
  border-radius: 32rpx;
  color: white;
  font-size: 26rpx;
  font-weight: 500;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.15);
  animation: tagFloat 3s ease-in-out infinite;
}

.tree-tag:nth-child(odd) {
  animation-delay: -1.5s;
}

@keyframes tagFloat {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8rpx);
  }
}

.tag-text {
  color: white;
}

.empty-tags {
  padding: 60rpx;
  text-align: center;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
}

.add-tag-btn {
  margin-top: 24rpx;
}

.tips {
  margin-top: 16rpx;
  text-align: center;
}

.tips-text {
  font-size: 24rpx;
  color: #999;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.modal-content {
  width: 90%;
  max-width: 600rpx;
  background: white;
  border-radius: 24rpx;
  padding: 32rpx;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
}

.modal-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #333;
}

.modal-close {
  font-size: 40rpx;
  color: #999;
  cursor: pointer;
}

.hot-tags-section,
.custom-tag-section {
  margin-bottom: 32rpx;
}

.section-label {
  font-size: 28rpx;
  font-weight: 500;
  color: #666;
  margin-bottom: 16rpx;
  display: block;
}

.hot-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.hot-tag {
  padding: 12rpx 24rpx;
  border-radius: 32rpx;
  background: #f5f5f5;
  font-size: 26rpx;
  color: #666;
  border: 2rpx solid transparent;
  transition: all 0.3s;
}

.hot-tag.selected {
  background: #667eea;
  color: white;
  border-color: #667eea;
}

.custom-input-row {
  display: flex;
  gap: 16rpx;
}

.custom-input {
  flex: 1;
  padding: 20rpx 24rpx;
  border: 2rpx solid #e5e5e5;
  border-radius: 12rpx;
  font-size: 28rpx;
}
</style>
