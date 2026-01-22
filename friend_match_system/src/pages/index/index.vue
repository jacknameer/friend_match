<template>
  <view class="partner-matching-container">
    <!-- 左侧个人信息 -->
    <view class="profile-section">
      <view class="profile-card">
        <view class="profile-avatar">
          <image :src="currentUser.avatar" mode="aspectFill" />
        </view>
        <text class="profile-name">{{ currentUser.name }}</text>
        <text class="profile-location">{{ currentUser.location }}</text>
        <text class="profile-bio">{{ currentUser.bio }}</text>

        <view class="profile-stats">
          <view class="stat-item">
            <text class="stat-number">{{ currentUser.teamCount }}</text>
            <text class="stat-label">加入队伍</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-item">
            <text class="stat-number">{{ currentUser.projectCount }}</text>
            <text class="stat-label">参与项目</text>
          </view>
        </view>

        <view class="profile-tags">
          <text class="profile-tags-title">我的技能</text>
          <view class="profile-tags-list">
            <text
              v-for="tag in currentUser.tags"
              :key="tag"
              class="profile-tag"
            >
              {{ tag }}
            </text>
          </view>
        </view>

        <button class="edit-profile-button" @click="handleEditProfile">
          编辑资料
        </button>

        <view class="profile-footer">
          <text class="join-date">加入于 {{ currentUser.joinDate }}</text>
        </view>
      </view>

      <!-- 快捷菜单 -->
      <view class="quick-menu">
        <view class="menu-item" @click="handleMenuClick('data')">
          <text class="menu-icon">📊</text>
          <text class="menu-text">我的数据</text>
        </view>
        <view class="menu-item" @click="handleMenuClick('teams')">
          <text class="menu-icon">👥</text>
          <text class="menu-text">我的队伍</text>
        </view>
        <view class="menu-item" @click="handleMenuClick('settings')">
          <text class="menu-icon">⚙️</text>
          <text class="menu-text">设置</text>
        </view>
      </view>
    </view>

    <!-- 中间文章内容 -->
    <scroll-view class="article-section" scroll-y>
      <view class="article-list-container">
        <!-- 列表模式 -->
        <view v-if="!currentArticle && !isPublishing">
          <view class="section-header-box">
            <view class="tabs-header">
              <text
                v-for="tab in tabs"
                :key="tab.value"
                :class="['tab-item', { active: activeTab === tab.value }]"
                @click="handleTabChange(tab.value)"
              >
                {{ tab.label }}
              </text>
            </view>
            <button class="publish-btn-mini" @click="startPublish">
              + 发布
            </button>
          </view>

          <view v-if="articles.length === 0" class="empty-state">
            <text class="empty-text">暂时没有文章发布</text>
          </view>

          <view
            v-else
            v-for="article in articles"
            :key="article.id"
            class="article-card"
            @click="handleArticleClick(article)"
          >
            <view class="article-info">
              <text class="article-title">{{ article.title }}</text>
              <text class="article-desc">{{
                article.summary ||
                (article.content
                  ? article.content.substring(0, 50) + "..."
                  : "暂无简介")
              }}</text>
              <view class="article-meta">
                <text class="article-tag" v-if="article.tags">{{
                  getFirstTag(article.tags)
                }}</text>
                <text class="article-date">{{
                  formatTime(article.createTime)
                }}</text>
              </view>
            </view>
            <view class="article-cover" v-if="article.coverImg">
              <image :src="article.coverImg" mode="aspectFill" />
            </view>
          </view>
        </view>

        <!-- 详情模式 -->
        <view v-else-if="currentArticle" class="article-detail-view">
          <view class="detail-header">
            <view class="header-left" @click="goBackToList">
              <text class="back-icon">←</text>
              <text class="back-text">返回文章列表</text>
            </view>
            <view
              class="header-right"
              @click="handleDelete"
              v-if="
                currentUser &&
                currentArticle &&
                String(currentUser.id) === String(currentArticle.ownerId)
              "
            >
              <text class="delete-btn-text">删除文章</text>
            </view>
          </view>

          <view class="detail-content-box">
            <text class="detail-title">{{ currentArticle.title }}</text>

            <view class="detail-meta-row">
              <view class="meta-left">
                <image
                  class="author-avatar"
                  :src="
                    currentArticle.author?.avatarUrl ||
                    'https://api.dicebear.com/7.x/avataaars/svg?seed=admin'
                  "
                />
                <text class="author-name">{{
                  currentArticle.author?.nickname || "官方发布"
                }}</text>
              </view>
              <text class="publish-time">{{
                formatTime(currentArticle.createTime)
              }}</text>
            </view>

            <view class="tag-row">
              <text class="detail-tag">{{
                getFirstTag(currentArticle.tags)
              }}</text>
            </view>

            <view class="detail-body">
              <text class="body-text">{{ currentArticle.content }}</text>
            </view>
          </view>
        </view>

        <!-- 发布模式 -->
        <view v-else-if="isPublishing" class="publish-view">
          <view class="detail-header" @click="cancelPublish">
            <text class="back-icon">←</text>
            <text class="back-text">取消发布</text>
          </view>

          <view class="publish-form">
            <view class="form-item">
              <text class="form-label">文章标题</text>
              <input
                class="form-input"
                v-model="publishForm.title"
                placeholder="请输入标题"
              />
            </view>

            <view class="form-item">
              <text class="form-label">封面图片</text>
              <view class="upload-box" @click="handleChooseImage">
                <image
                  v-if="publishForm.coverImg"
                  :src="publishForm.coverImg"
                  mode="aspectFill"
                  class="cover-preview"
                />
                <view v-else class="upload-placeholder">
                  <text class="upload-icon">+</text>
                  <text class="upload-text">上传封面</text>
                </view>
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">文章标签</text>
              <input
                class="form-input"
                v-model="publishForm.tags"
                placeholder="多个标签用空格或逗号分隔"
              />
            </view>

            <view class="form-item">
              <text class="form-label">正文内容</text>
              <textarea
                class="form-textarea"
                v-model="publishForm.content"
                placeholder="分享你的想法..."
                maxlength="-1"
              />
            </view>

            <button class="submit-btn" @click="handlePublish">立即发布</button>
          </view>
        </view>
      </view>
    </scroll-view>

    <!-- 右侧用户列表 -->
    <view class="users-section">
      <view class="users-header">
        <text class="users-title">伙伴列表</text>
        <text class="users-count">{{ filteredUsers.length }} 位伙伴</text>
      </view>

      <!-- 标签筛选 -->
      <view class="tags-filter">
        <text class="tags-filter-title">选择标签筛选</text>
        <view class="tags-container">
          <text
            v-for="tag in allTags"
            :key="tag"
            :class="['tag', { active: selectedTags.includes(tag) }]"
            @click="toggleTag(tag)"
          >
            {{ tag }}
          </text>
        </view>
      </view>

      <!-- 用户列表 -->
      <scroll-view class="users-list" scroll-y>
        <view v-if="filteredUsers.length === 0" class="no-results">
          <text class="no-results-text">没有找到匹配的用户</text>
          <text class="no-results-hint">试试选择其他标签</text>
        </view>
        <!-- 用户列表 -->
        <view v-else>
          <view v-for="user in filteredUsers" :key="user.id" class="user-card">
            <view class="user-avatar">
              <image :src="user.avatar" mode="aspectFill" />
            </view>
            <view class="user-info">
              <view class="user-header">
                <text class="user-name">{{ user.name }}</text>
                <text class="user-age">{{ user.age }}岁</text>
              </view>
              <text class="user-location">{{ user.location }}</text>
              <text class="user-bio">{{ user.bio }}</text>
              <view class="user-tags">
                <text
                  v-for="tag in user.tags"
                  :key="tag"
                  :class="[
                    'user-tag',
                    { highlighted: selectedTags.includes(tag) },
                  ]"
                >
                  {{ tag }}
                </text>
              </view>
              <button class="contact-button" @click="handleContact(user)">
                联系TA
              </button>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { matchUsers, searchByTags, getCurrentUser } from "@/api/UserApi/user";
import {
  listArticles,
  getArticleById,
  createArticle,
  deleteArticle,
} from "@/api/ArticleApi/article";
import { uploadFile } from "@/api/FileApi/file";
import { getAllTags } from "@/api/TagApi/Tag";

// --- 状态定义 ---
const allTags = ref([]);
const selectedTags = ref([]);
// 当前登录用户信息（初始值）
const currentUser = ref({
  name: "加载中...",
  avatar: "",
  bio: "暂无简介",
  tags: [],
  location: "未知",
  joinDate: "未知",
  teamCount: 0,
  projectCount: 0,
});
// 用户列表数据
// 用户列表数据
const users = ref([]);
// 文章列表数据
const articles = ref([]);
// 当前选中的文章（用于详情展示）
const currentArticle = ref(null);
// 是否处于发布模式
const isPublishing = ref(false);
// 发布表单数据
const publishForm = ref({
  title: "",
  content: "",
  tags: "",
  coverImg: "",
});
// 当前激活的标签页: 'all' | 'personal' | 'team' | 'mine'
const activeTab = ref("all");
const tabs = [
  { label: "最新", value: "all" },
  { label: "个人", value: "personal" },
  { label: "队伍", value: "team" },
  { label: "我的", value: "mine" },
];

// --- 计算属性 ---
// 如果是纯前端过滤，可以使用 computed；
// 但既然要接后端搜索，建议 filteredUsers 直接指向 users，或者单独由后端控制
const filteredUsers = computed(() => {
  // 这里暂时保留前端过滤逻辑作为兜底，或者直接返回 users（如果后端已经过滤好了）
  // 实际上对接 searchByTags 后，users 已经是筛选过的了。
  // 但为了保留“未选中标签时显示全部/推荐”的逻辑：
  return users.value;
});

// --- 方法定义 ---

// 0. 加载文章列表
const loadArticles = async () => {
  try {
    let filter = {};
    if (activeTab.value === "personal") {
      filter = { ownerType: 1 };
    } else if (activeTab.value === "team") {
      filter = { ownerType: 2 };
    } else if (activeTab.value === "mine") {
      // 暂时只过滤 ownerId=我的ID (即我发布的个人文章)
      // 如果后端支持 authorId，这里应该传 authorId
      console.log("CurrentUser:", currentUser.value);
      if (currentUser.value && currentUser.value.id) {
        filter = { ownerId: currentUser.value.id, ownerType: 1 };
      } else {
        console.warn("当前用户ID为空，无法加载我的文章");
      }
    }

    console.log("Loading articles with filter:", filter);

    // 重置当前文章，防止残留
    currentArticle.value = null;

    const res = await listArticles(1, 10, filter);
    if (res.code === 0 && res.data) {
      // 兼容 Mybatis-Plus IPage 结构 (records) 或直接数组
      articles.value = res.data.records || res.data || [];
    }
  } catch (error) {
    console.error("加载文章失败", error);
  }
};

const handleTabChange = (tabValue) => {
  if (activeTab.value === tabValue) return;
  activeTab.value = tabValue;
  loadArticles();
};

const handleArticleClick = async (article) => {
  try {
    // 优先使用已有的信息展示，同时后台加载完整详情
    currentArticle.value = article;

    // 调用接口获取完整详情（如果列表页返回的不是全文）
    const res = await getArticleById(article.id);
    if (res.code === 0 && res.data) {
      currentArticle.value = res.data;
    }
  } catch (error) {
    console.error("获取文章详情失败", error);
    uni.showToast({ title: "获取详情失败", icon: "none" });
  }
};

const goBackToList = () => {
  currentArticle.value = null;
};

// --- 发布文章相关 ---
const startPublish = () => {
  isPublishing.value = true;
  publishForm.value = { title: "", content: "", tags: "", coverImg: "" };
};

const cancelPublish = () => {
  isPublishing.value = false;
};

const handleChooseImage = () => {
  uni.chooseImage({
    count: 1,
    success: async (res) => {
      const tempFilePath = res.tempFilePaths[0];
      try {
        uni.showLoading({ title: "上传中..." });
        const uploadRes = await uploadFile(tempFilePath);
        if (uploadRes.code === 0) {
          publishForm.value.coverImg = uploadRes.data; // 假设后端返回 data 是图片URL
          uni.showToast({ title: "上传成功", icon: "success" });
        } else {
          uni.showToast({
            title: "上传失败: " + uploadRes.message,
            icon: "none",
          });
        }
      } catch (err) {
        console.error(err);
        uni.showToast({ title: "上传出错", icon: "none" });
      } finally {
        uni.hideLoading();
      }
    },
  });
};

const handlePublish = async () => {
  if (!publishForm.value.title || !publishForm.value.content) {
    uni.showToast({ title: "标题和内容不能为空", icon: "none" });
    return;
  }

  uni.showLoading({ title: "发布中..." });
  try {
    // 构造提交数据，tags 转为 JSON 数组字符串
    const tagsArray = publishForm.value.tags
      .split(/[,，\s]+/)
      .filter((t) => t.trim());

    const postData = {
      ...publishForm.value,
      tags: JSON.stringify(tagsArray),
    };

    const res = await createArticle(postData);
    if (res.code === 0) {
      uni.showToast({ title: "发布成功", icon: "success" });
      isPublishing.value = false;
      // 刷新文章列表
      loadArticles();
    } else {
      uni.showToast({ title: res.message || "发布失败", icon: "none" });
    }
  } catch (err) {
    console.error(err);
    uni.showToast({ title: "请求失败", icon: "none" });
  } finally {
    uni.hideLoading();
  }
};

const handleDelete = () => {
  if (!currentArticle.value) return;

  uni.showModal({
    title: "确认删除",
    content: "确定要删除这篇文章吗？此操作无法撤销。",
    confirmColor: "#ff4d4f",
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: "删除中..." });
          const deleteRes = await deleteArticle(currentArticle.value.id);
          uni.hideLoading();
          if (deleteRes.code === 0) {
            uni.showToast({ title: "删除成功", icon: "success" });
            goBackToList();
            loadArticles();
          } else {
            uni.showToast({
              title: deleteRes.message || "删除失败",
              icon: "none",
            });
          }
        } catch (error) {
          uni.hideLoading();
          console.error("删除失败", error);
          uni.showToast({ title: "网络错误", icon: "none" });
        }
      }
    },
  });
};

const formatTime = (timeStr) => {
  if (!timeStr) return "";
  return new Date(timeStr).toLocaleDateString();
};

const getFirstTag = (tags) => {
  if (!tags) return "技术";
  try {
    const list = Array.isArray(tags) ? tags : JSON.parse(tags);
    return list[0] || "技术";
  } catch (e) {
    return "技术";
  }
};

// 1. 获取所有标签
const loadTags = async () => {
  try {
    const res = await getAllTags();
    if (res.code === 0 && res.data) {
      // 假设后端返回的是对象数组 [{ tagName: 'Java' }, ...]
      allTags.value = res.data.map((tag) => tag.tagName);
    }
  } catch (error) {
    console.error("获取标签失败", error);
    // 失败时的兜底数据
    allTags.value = ["前端开发", "Java", "Python", "Node.js", "产品经理"];
  }
};

// 2. 获取当前用户信息
const loadCurrentUser = async () => {
  try {
    const res = await getCurrentUser();
    if (res.code === 0 && res.data) {
      const user = res.data;
      currentUser.value = {
        id: user.id, // 确保有ID
        name: user.nickname || user.username || "未设置昵称",
        avatar:
          user.avatarUrl ||
          "https://images.unsplash.com/photo-1560250097-0b93528c311a?w=400",
        bio: user.profile || "这个人很懒，什么都没写",
        tags: user.tags ? JSON.parse(user.tags) : [],
        location: "北京", // 后端暂无此字段，先写死
        joinDate: user.createTime
          ? new Date(user.createTime).toLocaleDateString()
          : "2024年1月",
        teamCount: 0, // 后端暂无
        projectCount: 0, // 后端暂无
      };
    }
  } catch (error) {
    console.error("获取当前用户失败", error);
  }
};

// 3. 加载推荐用户 (模式: 推荐)
const loadRecommendUsers = async () => {
  try {
    const res = await matchUsers(10); // 获取前10个匹配用户
    if (res.code === 0 && res.data) {
      users.value = res.data.map(transformUser);
    }
  } catch (error) {
    console.error("获取推荐用户失败", error);
  }
};

// 4. 根据标签搜索 (模式: 搜索)
const handleSearch = async () => {
  if (selectedTags.value.length === 0) {
    // 如果没有标签，回退到推荐模式
    await loadRecommendUsers();
    return;
  }

  try {
    // 注意：searchByTags 后端是 OR 逻辑
    const res = await searchByTags(selectedTags.value);
    if (res.code === 0 && res.data) {
      const backendUsers = res.data.map(transformUser);

      // 前端根据 selectedTags 做 AND 过滤 (确保精准匹配)
      users.value = backendUsers.filter((u) => {
        // 如果用户没有任何标签，肯定不匹配
        if (!u.tags || u.tags.length === 0) return false;
        // 检查 selectedTags 是否都被包含在 u.tags 中
        return selectedTags.value.every((selTag) => u.tags.includes(selTag));
      });
    }
  } catch (error) {
    console.error("搜索用户失败", error);
    users.value = [];
  }
};

// 数据转换工具函数：把后端 user 对象转成前端卡片需要的格式
const transformUser = (u) => {
  let parsedTags = [];
  try {
    parsedTags = JSON.parse(u.tags);
  } catch (e) {
    parsedTags = [];
  }

  return {
    id: u.id,
    name: u.nickname || u.username,
    avatar:
      u.avatarUrl ||
      `https://api.dicebear.com/7.x/avataaars/svg?seed=${u.username}`,
    bio: u.profile || "暂无简介",
    tags: parsedTags,
    age: 20 + (u.id % 10), // 模拟年龄
    location: "未知", // 模拟地址
  };
};

// 交互：切换标签
const toggleTag = (tag) => {
  const index = selectedTags.value.indexOf(tag);
  if (index > -1) {
    selectedTags.value.splice(index, 1);
  } else {
    selectedTags.value.push(tag);
  }
  // 每次切换直接触发搜索
  handleSearch();
};

// 交互：联系用户
const handleContact = (user) => {
  uni.showToast({
    title: `联系 ${user.name}`,
    icon: "none",
  });
};

// 交互：编辑资料
const handleEditProfile = () => {
  uni.navigateTo({ url: "/pages/user/index?tab=profile" });
};

// 交互：菜单点击
const handleMenuClick = (type) => {
  if (type === "data") uni.showToast({ title: "我的数据开发中", icon: "none" });
  if (type === "teams") uni.navigateTo({ url: "/pages/team/index" });
  if (type === "settings")
    uni.navigateTo({ url: "/pages/user/index?tab=security" });
};

// --- 生命周期 ---
// 加载全部推荐
const loadAllData = async () => {
  await loadCurrentUser(); // 先加载用户，拿ID
  await loadTags();
  await loadRecommendUsers();
  await loadArticles();
};

onMounted(() => {
  loadAllData();
});
</script>

<style>
/* 容器布局 - 三栏布局 */
.partner-matching-container {
  display: flex;
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 左侧个人信息区域 */
.profile-section {
  width: 280px;
  background-color: #fafafa;
  padding: 20px;
  border-right: 1px solid #e0e0e0;
}

.profile-card {
  background-color: white;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  margin-bottom: 20px;
}

.profile-avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  margin: 0 auto 15px;
  border: 4px solid #667eea;
}

.profile-avatar image {
  width: 100%;
  height: 100%;
}

.profile-name {
  font-size: 22px;
  font-weight: 600;
  color: #1a1a1a;
  text-align: center;
  margin-bottom: 6px;
  display: block;
}

.profile-location {
  font-size: 14px;
  color: #999;
  text-align: center;
  margin-bottom: 12px;
  display: block;
}

.profile-bio {
  font-size: 14px;
  color: #666;
  text-align: center;
  line-height: 1.5;
  margin-bottom: 20px;
  display: block;
}

.profile-stats {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  padding: 15px 0;
  margin-bottom: 20px;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item {
  text-align: center;
}

.stat-number {
  font-size: 24px;
  font-weight: 700;
  color: #667eea;
  margin-bottom: 4px;
  display: block;
}

.stat-label {
  font-size: 12px;
  color: #999;
  display: block;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background-color: #e0e0e0;
}

.profile-tags {
  margin-bottom: 20px;
}

.profile-tags-title {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 12px;
  display: block;
}

.profile-tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.profile-tag {
  padding: 5px 12px;
  background-color: #667eea;
  color: white;
  border-radius: 12px;
  font-size: 12px;
  display: inline-block;
}

.edit-profile-button {
  width: 100%;
  padding: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 15px;
}

.profile-footer {
  text-align: center;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.join-date {
  font-size: 12px;
  color: #999;
  display: block;
}

/* 快捷菜单 */
.quick-menu {
  background-color: white;
  border-radius: 12px;
  padding: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 15px;
  color: #333;
  border-radius: 8px;
}

.menu-icon {
  font-size: 18px;
}

.menu-text {
  font-size: 14px;
  font-weight: 500;
}

/* 中间文章区域 */
.article-section {
  flex: 1;
  padding: 40px;
  background-color: #ffffff;
  border-right: 1px solid #e0e0e0;
  height: 100vh;
}

.article-list-container {
  max-width: 800px;
  margin: 0 auto;
}

.section-header-box {
  margin-bottom: 25px;
  padding-bottom: 5px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.tabs-header {
  display: flex;
  gap: 20px;
}

.tab-item {
  font-size: 16px;
  color: #666;
  font-weight: 500;
  padding-bottom: 10px;
  cursor: pointer;
  position: relative;
  transition: all 0.2s;
}

.tab-item.active {
  color: #1a1a1a;
  font-weight: 700;
  font-size: 18px;
}

.tab-item.active::after {
  content: "";
  position: absolute;
  bottom: -6px; /* 调整下划线位置 */
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background: linear-gradient(to right, #667eea, #764ba2);
  border-radius: 2px;
}

.section-header {
  display: none; /* 隐藏以前的标题 */
}

.article-card {
  display: flex;
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
  cursor: pointer;
}

.article-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.1);
  border-color: #e0e0e0;
}

.article-cover {
  width: 160px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  margin-left: 20px;
  flex-shrink: 0;
}

.article-cover image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.article-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.article-title {
  font-size: 18px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 8px;
  line-height: 1.4;
  display: block;
}

.article-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  /* 兼容 uni-app display block */
  display: block;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 15px;
}

.article-tag {
  font-size: 12px;
  color: #667eea;
  background-color: rgba(102, 126, 234, 0.1);
  padding: 2px 8px;
  border-radius: 4px;
  display: block;
}

.article-date {
  font-size: 12px;
  color: #999;
  display: block;
}

.empty-text {
  font-size: 15px;
  display: block;
}

/* 文章详情样式 */
.article-detail-view {
  background-color: white;
  border-radius: 12px;
  overflow: hidden;
  min-height: 100%;
}

.detail-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  color: #667eea;
  transition: background-color 0.2s;
}

.detail-header:hover {
  background-color: #f8f9fa;
}

.header-left {
  display: flex;
  align-items: center;
}

.delete-btn-text {
  color: #ff4d4f;
  font-size: 14px;
  font-weight: 500;
  padding: 4px 8px;
  background: rgba(255, 77, 79, 0.1);
  border-radius: 4px;
}

.back-icon {
  font-size: 20px;
  margin-right: 8px;
}

.back-text {
  font-size: 14px;
  font-weight: 500;
}

.detail-content-box {
  padding: 30px 40px;
}

.detail-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 20px;
  line-height: 1.3;
  display: block;
}

.detail-meta-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.meta-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.author-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

.author-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.publish-time {
  font-size: 13px;
  color: #999;
}

.tag-row {
  margin-bottom: 25px;
}

.detail-tag {
  padding: 4px 12px;
  background-color: rgba(102, 126, 234, 0.1);
  color: #667eea;
  border-radius: 4px;
  font-size: 12px;
  display: inline-block;
}

.detail-body {
  line-height: 1.8;
  color: #333;
  font-size: 16px;
}

.body-text {
  white-space: pre-wrap; /* 保留换行和空格 */
}

/* 发布文章样式 */
.publish-view {
  background-color: white;
  border-radius: 12px;
  overflow: hidden;
  min-height: 100%;
}

.publish-form {
  padding: 30px 40px;
}

.form-item {
  margin-bottom: 25px;
}

.form-label {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 10px;
  display: block;
}

.form-input {
  width: 100%;
  height: 44px;
  background-color: #f8f9fa;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 0 15px;
  font-size: 14px;
  color: #333;
}

.form-textarea {
  width: 100%;
  height: 200px;
  background-color: #f8f9fa;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 15px;
  font-size: 14px;
  color: #333;
  line-height: 1.6;
}

.upload-box {
  width: 120px;
  height: 120px;
  background-color: #f8f9fa;
  border: 1px dashed #e0e0e0;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  cursor: pointer;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #999;
}

.upload-icon {
  font-size: 24px;
  margin-bottom: 5px;
}

.upload-text {
  font-size: 12px;
}

.cover-preview {
  width: 100%;
  height: 100%;
}

.submit-btn {
  width: 100%;
  height: 48px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 16px;
  font-weight: 600;
  border-radius: 8px;
  border: none;
  margin-top: 10px;
}

.publish-btn-mini {
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  font-size: 13px;
  padding: 4px 12px;
  background-color: #667eea;
  color: white;
  border-radius: 14px;
  line-height: 1.5;
}

/* 右侧用户区域 */
.users-section {
  width: 420px;
  background-color: #fafafa;
  display: flex;
  flex-direction: column;
  border-left: 1px solid #e0e0e0;
  height: 100vh; /* 固定高度铺满屏幕 */
  overflow: hidden; /* 防止整体滚动 */
}

/* ... existing headers styles ... */
.users-header {
  padding: 25px 20px 18px;
  background-color: white;
  border-bottom: 1px solid #e0e0e0;
  flex-shrink: 0; /* 防止头部被压缩 */
}

/* ... existing title styles ... */
.users-title {
  font-size: 22px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 6px;
  display: block;
}

.users-count {
  font-size: 13px;
  color: #666;
  display: block;
}

/* 标签筛选 */
.tags-filter {
  padding: 18px 20px;
  background-color: white;
  border-bottom: 1px solid #e0e0e0;
  flex-shrink: 0; /* 防止筛选栏被压缩 */
}

/* ... existing tags styles ... */
.tags-filter-title {
  font-size: 13px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 10px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  display: block;
}

.tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
}

.tag {
  padding: 5px 11px;
  background-color: #f0f0f0;
  border: 1px solid #e0e0e0;
  border-radius: 14px;
  font-size: 12px;
  color: #666;
  display: inline-block;
}

.tag.active {
  background-color: #667eea;
  color: white;
  border-color: #667eea;
}

/* 用户列表 */
.users-list {
  flex: 1; /* 自动占据剩余空间 */
  height: 0; /* 关键：结合 flex:1 实现内部滚动 */
  padding: 18px 20px;
  /* height: calc(100vh - 280px); 移除硬编码高度 */
}

.user-card {
  background-color: white;
  border-radius: 10px;
  padding: 18px;
  margin-bottom: 14px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
}

.user-avatar {
  width: 100%;
  height: 180px;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 14px;
}

.user-avatar image {
  width: 100%;
  height: 100%;
}

.user-info {
  width: 100%;
}

.user-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 5px;
}

.user-name {
  font-size: 17px;
  font-weight: 600;
  color: #1a1a1a;
}

.user-age {
  font-size: 13px;
  color: #999;
}

.user-location {
  font-size: 12px;
  color: #999;
  margin-bottom: 9px;
  display: block;
}

.user-bio {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
  margin-bottom: 11px;
  display: block;
}

.user-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-bottom: 13px;
}

.user-tag {
  padding: 4px 9px;
  background-color: #f0f0f0;
  border-radius: 10px;
  font-size: 11px;
  color: #666;
  display: inline-block;
}

.user-tag.highlighted {
  background-color: #667eea;
  color: white;
}

.contact-button {
  width: 100%;
  padding: 9px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 7px;
  font-size: 13px;
  font-weight: 600;
}

/* 无结果提示 */
.no-results {
  text-align: center;
  padding: 50px 20px;
  color: #999;
}

.no-results-text {
  margin-bottom: 6px;
  font-size: 15px;
  display: block;
}

.no-results-hint {
  font-size: 13px;
  color: #bbb;
  display: block;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .profile-section {
    width: 240px;
    padding: 15px;
  }

  .users-section {
    width: 380px;
  }
}

@media (max-width: 1024px) {
  .partner-matching-container {
    flex-direction: column;
  }

  .profile-section {
    width: 100%;
    border-right: none;
    border-bottom: 1px solid #e0e0e0;
    display: flex;
    gap: 15px;
    padding: 20px;
  }

  .profile-card {
    flex: 1;
    margin-bottom: 0;
  }

  .quick-menu {
    flex: 1;
  }

  .article-section {
    border-right: none;
    border-bottom: 1px solid #e0e0e0;
    height: auto;
  }

  .users-section {
    width: 100%;
  }

  .users-list {
    height: 600px;
  }
}

@media (max-width: 768px) {
  .profile-section {
    flex-direction: column;
  }

  .article-section {
    padding: 20px;
  }

  .article-title {
    font-size: 26px;
  }

  .article-intro-text {
    font-size: 15px;
  }

  .section-title {
    font-size: 20px;
  }

  .step {
    padding: 14px;
  }

  .cta-section {
    padding: 28px 18px;
  }

  .users-list {
    padding: 15px;
  }
}
</style>
