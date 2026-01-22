<template>
  <view class="team-square">
    <!-- 右上角创建队伍按钮 -->
    <button class="create-btn-fixed" @click="showCreateDialog = true">
      <text class="btn-icon">+</text>
      <text>创建队伍</text>
    </button>

    <!-- 头部 -->
    <view class="header">
      <view class="header-content">
        <view class="header-text">
          <text class="title">队伍广场</text>
          <text class="subtitle">找到志同道合的伙伴，一起组队前行</text>
        </view>
      </view>

      <!-- 统计卡片 -->
      <view class="stats-grid">
        <view class="stat-card">
          <view class="stat-icon user-icon">👥</view>
          <view class="stat-info">
            <text class="stat-value">{{ stats.total }}</text>
            <text class="stat-label">全部队伍</text>
          </view>
        </view>
        <view class="stat-card">
          <view class="stat-icon time-icon">🕐</view>
          <view class="stat-info">
            <text class="stat-value">{{ stats.available }}</text>
            <text class="stat-label">可加入</text>
          </view>
        </view>
        <view class="stat-card">
          <view class="stat-icon trophy-icon">🏆</view>
          <view class="stat-info">
            <text class="stat-value">{{ stats.hot }}</text>
            <text class="stat-label">热门队伍</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 内容区域 -->
    <view class="content">
      <!-- 搜索框 -->
      <view class="search-bar">
        <text class="search-icon">🔍</text>
        <input
          class="search-input"
          v-model="searchQuery"
          placeholder="搜索队伍名称或标签..."
          placeholder-class="placeholder"
        />
      </view>

      <!-- 筛选器 -->
      <view class="filters">
        <picker
          class="filter-picker"
          mode="selector"
          :range="categories"
          :value="categoryIndex"
          @change="onCategoryChange"
        >
          <view class="picker-content">
            <text class="filter-icon">🔽</text>
            <text>{{ categories[categoryIndex] }}</text>
          </view>
        </picker>

        <picker
          class="filter-picker"
          mode="selector"
          :range="sortOptions"
          :value="sortIndex"
          @change="onSortChange"
        >
          <view class="picker-content">
            <text>{{ sortOptions[sortIndex] }}</text>
          </view>
        </picker>

        <button class="reset-btn" @click="resetFilters">
          <text class="reset-icon">✕</text>
          <text>重置</text>
        </button>
      </view>

      <!-- 标签页 -->
      <view class="tabs">
        <view
          v-for="tab in tabs"
          :key="tab.value"
          class="tab-item"
          :class="{ active: activeTab === tab.value }"
          @click="onTabChange(tab.value)"
        >
          <text>{{ tab.label }}</text>
        </view>
      </view>

      <!-- 队伍列表 -->
      <view class="team-list" v-if="filteredTeams.length > 0">
        <view v-for="team in filteredTeams" :key="team.id" class="team-card">
          <!-- 队伍头部 -->
          <view class="team-header">
            <view class="team-title-row">
              <text class="team-name">{{ team.name }}</text>
              <view class="team-badge">
                <text class="badge-icon">{{
                  team.isPrivate ? "🔒" : "🌐"
                }}</text>
              </view>
              <!-- 队长信息放右上角 -->
              <view class="captain-preview" v-if="team.captain">
                <image
                  class="captain-avatar-small"
                  :src="
                    team.captain.avatarUrl ||
                    'https://api.dicebear.com/7.x/avataaars/svg?seed=' +
                      team.captain.username
                  "
                  mode="aspectFill"
                />
                <text class="captain-name-small">{{
                  team.captain.username || "未知"
                }}</text>
              </view>
            </view>
          </view>

          <!-- 队伍描述 -->
          <text class="team-description">{{ team.description }}</text>

          <!-- 标签 -->
          <view class="tags">
            <view v-for="tag in team.tags" :key="tag" class="tag">
              <text class="tag-text">{{ tag }}</text>
            </view>
          </view>

          <!-- 成员预览 -->
          <view class="members-section">
            <view class="avatars">
              <image
                v-for="(member, index) in team.members.slice(0, 4)"
                :key="member.id"
                class="avatar"
                :src="member.avatar"
                mode="aspectFill"
                :style="{ marginLeft: index > 0 ? '-8rpx' : '0' }"
              />
              <view v-if="team.memberCount > 4" class="avatar-more">
                <text class="more-text">+{{ team.memberCount - 4 }}</text>
              </view>
            </view>
            <text class="member-count"
              >{{ team.memberCount }}/{{ team.maxMembers }} 成员</text
            >
          </view>

          <!-- 底部信息 -->
          <view class="team-footer">
            <view class="footer-info">
              <view class="info-item">
                <text class="info-icon">🕐</text>
                <text class="info-text">{{ team.createdAt }}</text>
              </view>
              <view v-if="team.level" class="info-item">
                <text class="info-icon">🏆</text>
                <text class="info-text">{{ team.level }}</text>
              </view>
            </view>
            <view class="actions">
              <button
                class="join-btn"
                :class="{ disabled: team.memberCount >= team.maxMembers }"
                :disabled="team.memberCount >= team.maxMembers"
                @click="handleJoinTeam(team)"
              >
                {{
                  team.memberCount >= team.maxMembers ? "队伍已满" : "加入队伍"
                }}
              </button>
              <button class="detail-btn" @click="handleViewDetail(team)">
                详情
              </button>
            </view>
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view v-else class="empty-state">
        <text class="empty-icon">👥</text>
        <text class="empty-title">暂无队伍</text>
        <text class="empty-desc"
          >没有找到符合条件的队伍，试试创建一个新队伍吧！</text
        >
        <button class="empty-btn" @click="showCreateDialog = true">
          创建队伍
        </button>
      </view>
    </view>

    <!-- 创建队伍弹窗 -->
    <view
      v-if="showCreateDialog"
      class="modal-overlay"
      @click.self="closeCreateDialog"
    >
      <view class="modal-content create-modal" @click.stop>
        <view class="modal-header">
          <text class="modal-title">创建新队伍</text>
          <button class="modal-close" @click="closeCreateDialog">✕</button>
        </view>
        <text class="modal-subtitle">填写队伍信息，开始组建您的团队</text>

        <view class="form">
          <view class="input-wrapper">
            <input
              class="real-input"
              v-model="formData.name"
              placeholder="请输入队伍名称"
              placeholder-class="placeholder-style"
              :adjust-position="true"
              :cursor-spacing="20"
            />
          </view>

          <view class="form-item full-width">
            <!-- <text class="form-label">队伍描述 *</text> -->
            <textarea
              class="form-textarea"
              v-model="formData.description"
              placeholder="介绍一下您的队伍..."
              maxlength="200"
            />
          </view>

          <view class="form-item">
            <text class="form-label">队伍类别 *</text>
            <view class="dropdown-container">
              <view
                class="dropdown-mask"
                v-if="showCategoryDropdown"
                @click.stop="toggleCategoryDropdown"
              ></view>
              <view
                class="dropdown-trigger"
                @click.stop="toggleCategoryDropdown"
              >
                <text>{{ createCategories[formData.categoryIndex] }}</text>
                <text class="picker-arrow">▼</text>
              </view>
              <view v-if="showCategoryDropdown" class="dropdown-list">
                <view
                  v-for="(item, index) in createCategories"
                  :key="index"
                  class="dropdown-item"
                  :class="{ active: index === formData.categoryIndex }"
                  @click.stop="selectCategory(index)"
                >
                  {{ item }}
                </view>
              </view>
            </view>
          </view>

          <view class="form-item">
            <text class="form-label">最大成员数 *</text>
            <view class="dropdown-container">
              <view
                class="dropdown-mask"
                v-if="showMaxMembersDropdown"
                @click.stop="toggleMaxMembersDropdown"
              ></view>
              <view
                class="dropdown-trigger"
                @click.stop="toggleMaxMembersDropdown"
              >
                <text>{{ maxMembersOptions[formData.maxMembersIndex] }}</text>
                <text class="picker-arrow">▼</text>
              </view>
              <view v-if="showMaxMembersDropdown" class="dropdown-list">
                <view
                  v-for="(item, index) in maxMembersOptions"
                  :key="index"
                  class="dropdown-item"
                  :class="{ active: index === formData.maxMembersIndex }"
                  @click.stop="selectMaxMembers(index)"
                >
                  {{ item }}
                </view>
              </view>
            </view>
          </view>

          <view class="input-wrapper">
            <input
              class="real-input"
              :value="formData.tags"
              @input="(e) => (formData.tags = e.detail.value)"
              placeholder="输入标签，用逗号分隔 (例如: 休闲, 友好, 新手)"
              placeholder-class="placeholder-style"
              :adjust-position="true"
              :cursor-spacing="20"
            />
          </view>

          <view class="form-item form-switch full-width">
            <view class="switch-label">
              <text class="form-label">私密队伍</text>
              <text class="form-hint">开启后需要队长邀请才能加入</text>
            </view>
            <switch :checked="formData.isPrivate" @change="onPrivateChange" />
          </view>

          <view class="form-actions full-width">
            <button class="btn-primary" @click="handleCreateTeam">
              创建队伍
            </button>
            <button class="btn-secondary" @click="closeCreateDialog">
              取消
            </button>
          </view>
        </view>
      </view>
    </view>

    <!-- 队伍详情弹窗 -->
    <view
      v-if="showDetailDialog && selectedTeam"
      class="modal-overlay"
      @click="closeDetailDialog"
    >
      <view class="modal-content detail-modal" @click.stop>
        <view class="modal-header">
          <view class="detail-title-row">
            <text class="modal-title">{{ selectedTeam.name }}</text>
            <text class="badge-icon">{{
              selectedTeam.isPrivate ? "🔒" : "🌐"
            }}</text>
          </view>
          <button class="modal-close" @click="closeDetailDialog">✕</button>
        </view>
        <text class="modal-subtitle">{{ selectedTeam.description }}</text>

        <view class="detail-content">
          <!-- 标签 -->
          <!-- <view class="tags">
            <view v-for="tag in selectedTeam.tags" :key="tag" class="tag">
              <text class="tag-text">{{ tag }}</text>
            </view>
          </view> -->

          <!-- 信息卡片 -->
          <view class="info-cards">
            <view class="info-card">
              <text class="info-card-icon">👥</text>
              <text class="info-card-label">成员</text>
              <text class="info-card-value"
                >{{ selectedTeam.memberCount }}/{{
                  selectedTeam.maxMembers
                }}</text
              >
            </view>
            <view class="info-card">
              <text class="info-card-icon">📅</text>
              <text class="info-card-label">创建时间</text>
              <text class="info-card-value">{{ selectedTeam.createdAt }}</text>
            </view>
          </view>

          <!-- 队长 -->
          <view v-if="selectedTeam.captain" class="section">
            <view class="section-title">
              <text class="section-icon">👑</text>
              <text class="section-text">队长</text>
            </view>
            <view class="captain-card">
              <image
                class="captain-avatar"
                :src="
                  selectedTeam.captain.avatarUrl ||
                  'https://api.dicebear.com/7.x/avataaars/svg?seed=' +
                    selectedTeam.captain.username
                "
                mode="aspectFill"
              />
              <view class="captain-info">
                <text class="captain-name">{{
                  selectedTeam.captain.username || "未知"
                }}</text>
                <text class="captain-role">队长</text>
              </view>
            </view>
          </view>

          <!-- 成员列表 -->
          <view class="section">
            <view class="section-title">
              <text class="section-icon">🛡️</text>
              <text class="section-text"
                >队伍成员 ({{ selectedTeam.members.length }})</text
              >
            </view>
            <scroll-view class="member-list" scroll-y>
              <view
                v-for="member in selectedTeam.members"
                :key="member.id"
                class="member-item"
              >
                <image
                  class="member-avatar"
                  :src="member.avatar"
                  mode="aspectFill"
                />
                <view class="member-info">
                  <text class="member-name">{{ member.name }}</text>
                  <text class="member-role"
                    >{{ member.role || "队员"
                    }}{{
                      member.joinedAt ? " • 加入于 " + member.joinedAt : ""
                    }}</text
                  >
                </view>
              </view>
            </scroll-view>
          </view>

          <!-- 操作按钮区域 -->
<view class="detail-actions">
  <!-- 非"我的队伍"标签：显示加入队伍 -->
  <template v-if="activeTab !== 'myteam'">
    <button
      class="detail-join-btn"
      :class="{ disabled: selectedTeam.memberCount >= selectedTeam.maxMembers }"
      :disabled="selectedTeam.memberCount >= selectedTeam.maxMembers"
      @click="handleJoinTeam(selectedTeam)"
    >
      {{ selectedTeam.memberCount >= selectedTeam.maxMembers ? "队伍已满" : "加入队伍" }}
    </button>
  </template>
  
  <!-- "我的队伍"标签 -->
  <template v-else>
    <!-- 我是队长：显示解散队伍 -->
      <button
      v-if="selectedTeam.userId == currentUserId"
      class="detail-delete-btn"
      @click="handleDeleteTeam(selectedTeam)"
    >
      解散队伍
      </button>
    <!-- 我是队员：显示退出队伍 -->
      <button
      v-else
      class="detail-quit-btn"
      @click="handleQuitTeam(selectedTeam)"
    >
      退出队伍
      </button>
  </template>
</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from "vue";
import { getOpenTeamList } from "@/api/TeamApi/team";
import { formatTime } from "@/utils/formatTime";
import { getUserById } from "@/api/UserApi/user";
import { createTeam } from "@/api/TeamApi/team";
import { getMyCreateTeams } from "@/api/TeamApi/team";
import { getMyJoinTeams } from "@/api/TeamApi/team";
import { joinTeam } from "@/api/TeamApi/team";
import {getCurrentUser} from "@/api/UserApi/user";
import { quitTeam,deleteTeam } from "@/api/TeamApi/team";

// 状态管理
const showCreateDialog = ref(false);
const showDetailDialog = ref(false);
const selectedTeam = ref(null);
const searchQuery = ref("");
const categoryIndex = ref(0);
const sortIndex = ref(0);
const activeTab = ref("all");

// 统计数据
const stats = reactive({
  total: 6,
  available: 5,
  hot: 3,
});

// 当前登录用户 ID
const currentUserId = ref(null);

// 选项数据
const categories = [
  "所有类别",
  "游戏竞技",
  "学习交流",
  "项目开发",
  "兴趣爱好",
  "运动健身",
  "其他",
];
const sortOptions = ["最新创建", "最受欢迎", "名额最多", "即将满员"];
const tabs = [
  { label: "全部队伍", value: "all" },
  { label: "可加入", value: "available" },
  { label: "已满员", value: "full" },
  { label: "我的队伍", value: "myteam" },
];

const createCategories = [
  "游戏竞技",
  "学习交流",
  "项目开发",
  "兴趣爱好",
  "运动健身",
  "其他",
];
const maxMembersOptions = ["3人", "5人", "10人", "20人", "50人"];

// 表单数据
const formData = reactive({
  name: "",
  description: "",
  categoryIndex: 0,
  maxMembersIndex: 1,
  tags: "",
  isPrivate: false,
});

// 下拉菜单状态
const showCategoryDropdown = ref(false);
const showMaxMembersDropdown = ref(false);

const toggleCategoryDropdown = () => {
  showCategoryDropdown.value = !showCategoryDropdown.value;
  showMaxMembersDropdown.value = false;
};

const toggleMaxMembersDropdown = () => {
  showMaxMembersDropdown.value = !showMaxMembersDropdown.value;
  showCategoryDropdown.value = false;
};

const selectCategory = (index) => {
  formData.categoryIndex = index;
  showCategoryDropdown.value = false;
};

const selectMaxMembers = (index) => {
  formData.maxMembersIndex = index;
  showMaxMembersDropdown.value = false;
};

const closeDropdowns = () => {
  showCategoryDropdown.value = false;
  showMaxMembersDropdown.value = false;
};

// 模拟队伍数据
const teams = ref([]);

// 计算筛选后的队伍
const filteredTeams = computed(() => {
  return teams.value.filter((team) => {
    // 搜索过滤
    const matchSearch =
      searchQuery.value === "" ||
      team.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      team.tags.some((tag) =>
        tag.toLowerCase().includes(searchQuery.value.toLowerCase()),
      );

    // 类别过滤
    const matchCategory =
      categoryIndex.value === 0 ||
      team.category === categories[categoryIndex.value];

    // 标签页过滤
    const matchTab =
      activeTab.value === "all" ||
      activeTab.value === "myteam" ||
      (activeTab.value === "available" && team.memberCount < team.maxMembers) ||
      (activeTab.value === "full" && team.memberCount >= team.maxMembers);

    return matchSearch && matchCategory && matchTab;
  });
});

// 方法
const onCategoryChange = (e) => {
  categoryIndex.value = e.detail.value;
};

const onSortChange = (e) => {
  sortIndex.value = e.detail.value;
};

const resetFilters = () => {
  searchQuery.value = "";
  categoryIndex.value = 0;
  sortIndex.value = 0;
};

const onTabChange = (tabValue) => {
  activeTab.value = tabValue;
  FetchTeams();
};

const onPrivateChange = (e) => {
  formData.isPrivate = e.detail.value;
};

const closeCreateDialog = () => {
  showCreateDialog.value = false;
};

const closeDetailDialog = () => {
  showDetailDialog.value = false;
  selectedTeam.value = null;
};

const handleQuitTeam = async (team) => {
  uni.showModal({
    title: "确认退出",
    content: `确定要退出队伍「${team.name}」吗？`,
    success: async (res) => {
      if (res.confirm) {
        try {
          const result = await quitTeam(team.id);
          if (result.code === 0) {
            uni.showToast({ title: "退出成功", icon: "success" });
            closeDetailDialog();
            FetchTeams();
          } else {
            uni.showToast({ title: result.message || "退出失败", icon: "none" });
          }
        } catch (error) {
          uni.showToast({ title: "网络请求失败", icon: "none" });
        }
      }
    },
  });
};

const handleDeleteTeam = async (team) => {
  uni.showModal({
    title: "确认解散",
    content: `确定要解散队伍「${team.name}」吗？此操作不可恢复！`,
    success: async (res) => {
      if (res.confirm) {
        try {
          const result = await deleteTeam(team.id);  // 直接传 id
          if (result.code === 0) {
            uni.showToast({ title: "解散成功", icon: "success" });
            closeDetailDialog();
            FetchTeams();
          } else {
            uni.showToast({ title: result.message || "解散失败", icon: "none" });
          }
        } catch (error) {
          uni.showToast({ title: "网络请求失败", icon: "none" });
        }
      }
    },
  });
};


const handleJoinTeam = async (team) => {
  console.log("准备发送加入请求, teamId:", team.id); // ← 加这行
  if (team.memberCount >= team.maxMembers) {
    uni.showToast({
      title: "队伍已满",
      icon: "none",
    });
    return;
  }
  try {
    const joinres = await joinTeam({ teamId: team.id });
    if (joinres.code == 0) {
      uni.showToast({ title: "加入成功", icon: "success" });
      closeDetailDialog();
      FetchTeams();
    } else {
      uni.showToast({ title: joinres.message || "加入失败", icon: "none" });
    }
  } catch (error) {
    uni.showToast({ title: "网络请求失败", icon: "none" });
  }
};

const handleViewDetail = (team) => {
  selectedTeam.value = team;
  showDetailDialog.value = true;
};
//创建队伍函数
const handleCreateTeam = async () => {
  console.log(
    "1. 点击了创建队伍按钮, 表单数据:",
    JSON.parse(JSON.stringify(formData)),
  );

  if (!formData.name.trim()) {
    console.log("校验失败: 名字为空");
    uni.showToast({ title: "请输入队伍名称", icon: "none" });
    return;
  }
  if (!formData.description.trim()) {
    console.log("校验失败: 描述为空");
    uni.showToast({ title: "请输入队伍描述", icon: "none" });
    return;
  }
  if (formData.maxMembersIndex < 0) {
    console.log("校验失败: 最大人数索引错误", formData.maxMembersIndex);
    uni.showToast({ title: "请选择最大成员数", icon: "none" });
    return;
  }
  //构造字段
  const params = {
    name: formData.name,
    description: formData.description,
    maxNum: parseInt(maxMembersOptions[formData.maxMembersIndex]),
    status: formData.isPrivate ? 1 : 0,
  };
  console.log("2. 准备发送请求, 参数:", params);

  try {
    const res = await createTeam(params);
    console.log("3. API 请求返回:", res);

    if (res.code == 0) {
      uni.showToast({ title: "创建成功", icon: "success" });
      showCreateDialog.value = false; // 关闭弹窗
      FetchTeams();
    } else {
      console.log("4. API 返回错误:", res.message);
      uni.showToast({ title: res.message || "创建失败", icon: "none" });
    }
  } catch (error) {
    console.error("5. 网络请求异常:", error);
    uni.showToast({ title: "网络请求失败", icon: "none" });
  }
};

//获取队伍列表函数
const FetchTeams = async () => {
  try {
    let rawTeams = [];

    // 如果是"我的队伍"标签
    if (activeTab.value === "myteam") {
      console.log("正在获取我的队伍列表...");
      const [createRes, joinRes] = await Promise.all([
        getMyCreateTeams(),
        getMyJoinTeams(),
      ]);

      console.log("创建的队伍:", createRes);
      console.log("加入的队伍:", joinRes);

      let myCreated = [];
      let myJoined = [];

      if (createRes.code === 0) myCreated = createRes.data || [];
      if (joinRes.code === 0) myJoined = joinRes.data || [];

      // 合并列表并去重
      const teamMap = new Map();
      [...myCreated, ...myJoined].forEach((team) => {
        if (team && team.id) {
          teamMap.set(team.id, team);
        }
      });
      rawTeams = Array.from(teamMap.values());
    } else {
      // 默认获取公开列表
      const res = await getOpenTeamList();
      console.log("后端返回的数据:", res.data);
      if (res.code == 0) {
        rawTeams = res.data;
      } else {
        uni.showToast({
          title: res.message || "获取队伍列表失败",
          icon: "none",
        });
        return;
      }
    }

    // 统一处理数据映射
    const teamsData = rawTeams.map((team) => {
      console.log("后端返回的 team:", team); // 调试：看看有没有 memberCount
      return {
        id: team.id,
        name: team.name,
        description: team.description,
        category: team.category,
        maxMembers: team.maxNum,
        memberCount: (team.memberCount || 0) + 1, // +1 是队长
        isPrivate: team.status == 2,
        createdAt: formatTime(team.createTime),
        tags: team.tags || [],
        captain: null,
        members: team.members || [],
        userId: team.userId,
      };
    });

    // 为每个队伍获取队长信息
    for (let team of teamsData) {
      try {
        const userRes = await getUserById(team.userId);
        if (userRes.code == 0) {
          // console.log("获取到的队长信息:", userRes.data);
          team.captain = userRes.data;
        }
      } catch (e) {
        console.log("获取队长信息失败:", e);
      }
    }
    teams.value = teamsData;
  } catch (error) {
    uni.showToast({ title: "网络请求失败", icon: "none" });
    console.log(error);
  }
};

onMounted(async () => {

   try {
    const userRes = await getCurrentUser();
    console.log("获取到的用户信息:", userRes);  // ← 加这行
    if (userRes.code == 0) {
      currentUserId.value = userRes.data.id;
      console.log("当前用户ID:", currentUserId.value);  // ← 加这行
    }
   } catch (error) {
    console.log("获取用户信息失败:", error);
   }
  
  FetchTeams();
});
</script>

<style scoped>
/* ====================================
   第一部分：核心修复与工具类 (最重要)
   ==================================== */

/* 1. 样式穿透：强制解决 H5/小程序端输入框偶尔无法选中、光标丢失的问题 */
:deep(.form-input input),
:deep(.form-textarea textarea),
:deep(.real-input) {
  -webkit-user-select: text !important;
  user-select: text !important;
  pointer-events: auto !important;
  cursor: text !important;
  color: #333 !important;
}

/* 2. 输入框外层容器 (Wrapper)：负责长相 (背景、圆角、边框) */
/* 解决了点击判定区过小的问题 */
.input-wrapper {
  background-color: #f5f5f5;
  border-radius: 12rpx;
  height: 88rpx; /* 固定高度，防止塌陷 */
  display: flex;
  align-items: center; /* 垂直居中 */
  padding: 0 24rpx;
  border: 2rpx solid transparent;
  box-sizing: border-box;
  position: relative;
  z-index: 1;
}
.captain-preview {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-left: auto;
}

.captain-avatar-small {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
}

.captain-name-small {
  font-size: 24rpx;
  color: #666;
}
/* 3. 输入框内核 (Real Input)：负责功能 (透明、撑满) */
.real-input {
  flex: 1;
  height: 100%;
  width: 100%;
  background: transparent;
  font-size: 28rpx;
  color: #333;
  line-height: 88rpx;
}

/* 4. 统一的占位符样式 */
.placeholder-style {
  color: #999;
  font-size: 28rpx;
}

/* ====================================
   第二部分：基础页面布局
   ==================================== */

.team-square {
  min-height: 100vh;
  background: #f5f5f5;
}

/* 头部 Header */
.header {
  background: #fff;
  border-bottom: 2rpx solid #eee;
}

.header-content {
  padding: 48rpx 32rpx 32rpx;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.header-text {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.title {
  font-size: 48rpx;
  font-weight: bold;
  color: #333;
}

.subtitle {
  font-size: 28rpx;
  color: #999;
}

/* 右上角固定悬浮按钮 */
.create-btn-fixed {
  position: fixed;
  top: 24rpx;
  right: 32rpx;
  padding: 16rpx 32rpx;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  color: #fff;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 28rpx;
  border: none;
  line-height: 1.5;
  z-index: 100;
  box-shadow: 0 4rpx 12rpx rgba(26, 26, 46, 0.3);
}

.btn-icon {
  font-size: 32rpx;
}

/* 统计卡片 Stats */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24rpx;
  padding: 0 32rpx 32rpx;
}

.stat-card {
  background: #f8f8f8;
  border: 2rpx solid #eee;
  border-radius: 12rpx;
  padding: 24rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.stat-icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
}

.user-icon {
  background: rgba(59, 130, 246, 0.1);
}
.time-icon {
  background: rgba(34, 197, 94, 0.1);
}
.trophy-icon {
  background: rgba(234, 179, 8, 0.1);
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 40rpx;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 24rpx;
  color: #999;
}

/* ====================================
   第三部分：内容区域与筛选
   ==================================== */

.content {
  padding: 32rpx;
}

/* 搜索框 */
.search-bar {
  background: #fff;
  border: 2rpx solid #eee;
  border-radius: 12rpx;
  padding: 0 24rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.search-icon {
  font-size: 32rpx;
  color: #999;
}

.search-input {
  flex: 1;
  height: 80rpx;
  font-size: 28rpx;
}

/* 筛选器 */
.filters {
  display: flex;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.filter-picker {
  flex: 1;
  background: #fff;
  border: 2rpx solid #eee;
  border-radius: 12rpx;
  padding: 24rpx;
}

.picker-content {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 28rpx;
  color: #333;
}

.filter-icon {
  font-size: 24rpx;
}

.reset-btn {
  padding: 24rpx 32rpx;
  background: #fff;
  border: 2rpx solid #eee;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 28rpx;
  line-height: 1.5;
}

.reset-icon {
  font-size: 32rpx;
}

/* 标签页 Tabs */
.tabs {
  display: flex;
  gap: 24rpx;
  margin-bottom: 32rpx;
}

.tab-item {
  padding: 16rpx 32rpx;
  background: #fff;
  border: 2rpx solid #eee;
  border-radius: 8rpx;
  font-size: 28rpx;
  color: #666;
  transition: all 0.3s;
}

.tab-item.active {
  background: #000;
  color: #fff;
  border-color: #000;
}

/* ====================================
   第四部分：队伍列表 (Team List)
   ==================================== */

.team-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24rpx;
}

.team-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 32rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.team-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.team-title-row {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.team-name {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
}

.team-badge {
  display: flex;
  align-items: center;
}
.badge-icon {
  font-size: 28rpx;
}

.category-badge {
  padding: 8rpx 16rpx;
  background: #000;
  color: #fff;
  border-radius: 6rpx;
  font-size: 24rpx;
}

.badge-text {
  font-size: 24rpx;
}

.team-description {
  font-size: 28rpx;
  color: #666;
  line-height: 1.6;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.tag {
  padding: 8rpx 16rpx;
  background: #f5f5f5;
  border: 2rpx solid #eee;
  border-radius: 6rpx;
}

.tag-text {
  font-size: 24rpx;
  color: #666;
}

.members-section {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.avatars {
  display: flex;
  align-items: center;
}
.avatar {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  border: 4rpx solid #fff;
}

.avatar-more {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: #f5f5f5;
  border: 4rpx solid #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: -8rpx;
}

.more-text {
  font-size: 20rpx;
  color: #666;
}
.member-count {
  font-size: 24rpx;
  color: #999;
}

.team-footer {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.footer-info {
  display: flex;
  gap: 24rpx;
}
.info-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
}
.info-icon {
  font-size: 24rpx;
}
.info-text {
  font-size: 24rpx;
  color: #999;
}

.actions {
  display: flex;
  gap: 16rpx;
}

.join-btn {
  flex: 1;
  padding: 20rpx;
  background: #000;
  color: #fff;
  border-radius: 8rpx;
  font-size: 28rpx;
  border: none;
  line-height: 1.5;
}
.join-btn.disabled {
  background: #ddd;
  color: #999;
}

.detail-btn {
  padding: 20rpx 32rpx;
  background: #fff;
  color: #333;
  border: 2rpx solid #eee;
  border-radius: 8rpx;
  font-size: 28rpx;
  line-height: 1.5;
}

/* 空状态 */
.empty-state {
  padding: 120rpx 32rpx;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24rpx;
}
.empty-icon {
  font-size: 120rpx;
  opacity: 0.3;
}
.empty-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
}
.empty-desc {
  font-size: 28rpx;
  color: #999;
  max-width: 500rpx;
}

/* ====================================
   第五部分：弹窗 (Modal)
   ==================================== */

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
  /* 修复：暴力提升遮罩层级，防止被 Tabbar 或其他组件遮挡 */
  z-index: 999 !important;
  padding: 32rpx;
}

.modal-content {
  /* 修复：使用 Relative 配合极高 Z-index 确保内容可点 */
  position: relative;
  z-index: 1000 !important;

  background: #fff;
  border-radius: 24rpx;
  padding: 48rpx;
  max-width: 900rpx;
  width: 100%;
  max-height: 80vh;
  overflow-y: auto;
}

.create-modal {
  max-width: 900rpx;
}
.detail-modal {
  max-width: 700rpx;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16rpx;
}

.modal-title {
  font-size: 40rpx;
  font-weight: bold;
  color: #333;
  flex: 1;
}

.detail-title-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  flex: 1;
}

.modal-close {
  width: 56rpx;
  height: 56rpx;
  background: #f5f5f5;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  color: #666;
  border: none;
}

.modal-subtitle {
  font-size: 28rpx;
  color: #999;
  margin-bottom: 32rpx;
  display: block;
}

/* ====================================
   第六部分：表单与下拉菜单 (Forms)
   ==================================== */

.form {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 32rpx;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.form-item.full-width {
  grid-column: span 2;
}

.form-label {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

.form-hint {
  font-size: 24rpx;
  color: #999;
  margin-top: 4rpx;
}

/* 文本域单独保留样式，input 样式由 .input-wrapper 接管 */
.form-textarea {
  padding: 24rpx;
  background: #f5f5f5;
  border: 2rpx solid transparent;
  border-radius: 12rpx;
  font-size: 28rpx;
  width: 100%;
  box-sizing: border-box;
  min-height: 160rpx;
}

.form-textarea:focus {
  border-color: #1a1a2e;
  background: #fff;
  outline: none;
}

.dropdown-container {
  position: relative;
  z-index: 20;
}

/* 下拉菜单遮罩 */
.dropdown-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: transparent;
  z-index: 50;
}

.dropdown-trigger {
  padding: 24rpx;
  background: #f5f5f5;
  border-radius: 12rpx;
  font-size: 28rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border: 2rpx solid transparent;
}

.dropdown-trigger:active {
  background: #e8e8e8;
}

.dropdown-list {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background: #fff;
  border: 2rpx solid #eee;
  border-radius: 12rpx;
  margin-top: 8rpx;
  max-height: 400rpx;
  overflow-y: auto;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
  z-index: 100;
}

.dropdown-item {
  padding: 24rpx;
  font-size: 28rpx;
  color: #333;
  border-bottom: 2rpx solid #f5f5f5;
}

.dropdown-item:last-child {
  border-bottom: none;
}
.dropdown-item:active {
  background: #f5f5f5;
}

.dropdown-item.active {
  color: #000;
  font-weight: bold;
  background: #f9f9f9;
}

.form-switch {
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx;
  background: #f5f5f5;
  border-radius: 12rpx;
}

.switch-label {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.form-actions {
  display: flex;
  gap: 16rpx;
  margin-top: 16rpx;
}

.btn-primary {
  flex: 1;
  padding: 24rpx;
  background: #000;
  color: #fff;
  border-radius: 12rpx;
  font-size: 28rpx;
  border: none;
}

.btn-secondary {
  padding: 24rpx 48rpx;
  background: #fff;
  color: #333;
  border: 2rpx solid #eee;
  border-radius: 12rpx;
  font-size: 28rpx;
}

/* ====================================
   第七部分：详情页与响应式
   ==================================== */

.detail-content {
  display: flex;
  flex-direction: column;
  gap: 32rpx;
}

.info-cards {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
}

.info-card {
  padding: 24rpx;
  border: 2rpx solid #eee;
  border-radius: 12rpx;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.info-card-icon {
  font-size: 32rpx;
}
.info-card-label {
  font-size: 24rpx;
  color: #999;
}
.info-card-value {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.section {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}
.section-title {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}
.section-icon {
  font-size: 28rpx;
}
.section-text {
  font-size: 28rpx;
}

.captain-card {
  padding: 24rpx;
  border: 2rpx solid #eee;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
}
.captain-avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
}
.captain-info {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}
.captain-name {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
}
.captain-role {
  font-size: 24rpx;
  color: #999;
}

.member-list {
  max-height: 400rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.member-item {
  padding: 24rpx;
  border: 2rpx solid #eee;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
}
.member-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
}
.member-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}
.member-name {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
}
.member-role {
  font-size: 24rpx;
  color: #999;
}

.detail-join-btn {
  width: 100%;
  padding: 28rpx;
  background: #000;
  color: #fff;
  border-radius: 12rpx;
  font-size: 32rpx;
  border: none;
  margin-top: 16rpx;
}
.detail-join-btn.disabled {
  background: #ddd;
  color: #999;
}

/* 响应式 */
@media screen and (max-width: 1200rpx) {
  .team-list {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media screen and (max-width: 750rpx) {
  .team-list {
    grid-template-columns: 1fr;
  }
}
</style>
