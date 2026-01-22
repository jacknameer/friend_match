# 伙伴匹配系统前端设计规划

## 项目概述

基于 uni-app + Vue 3 + Vite 构建的伙伴匹配系统前端，对接已完成的 Spring Boot 后端 API。

---

## 1. 技术栈

| 类型 | 技术 | 说明 |
|------|------|------|
| 框架 | uni-app + Vue 3 | 跨平台开发 |
| 构建工具 | Vite | 快速热更新 |
| UI 组件库 | **uni-ui** | DCloud 官方组件库 |
| 状态管理 | Pinia | Vue 3 官方推荐 |
| 网络请求 | uni.request 封装 | 统一拦截、Token 管理 |

---

## 2. 页面结构与路由

```
src/
├── pages/
│   ├── login/              # 登录注册页
│   │   └── index.vue
│   ├── index/              # 首页（推荐用户）
│   │   └── index.vue
│   ├── search/             # 搜索页
│   │   └── index.vue
│   ├── team/               # 队伍列表页
│   │   └── index.vue
│   ├── team-detail/        # 队伍详情页
│   │   └── index.vue
│   ├── team-create/        # 创建队伍页
│   │   └── index.vue
│   ├── user/               # 个人中心页
│   │   └── index.vue
│   └── user-edit/          # 编辑个人信息页
│       └── index.vue
├── components/             # 公共组件
│   ├── UserCard.vue        # 用户卡片
│   ├── TeamCard.vue        # 队伍卡片
│   └── TagSelector.vue     # 标签选择器
├── api/                    # API 接口
│   ├── request.js          # 请求封装
│   ├── user.js             # 用户相关 API
│   └── team.js             # 队伍相关 API
├── store/                  # 状态管理
│   └── user.js             # 用户状态
└── utils/                  # 工具函数
    └── common.js
```

---

## 3. 底部导航栏 (TabBar)

4 个主要标签页：

| 图标 | 页面 | 路由 |
|------|------|------|
| 🏠 | 首页 | /pages/index/index |
| 🔍 | 搜索 | /pages/search/index |
| 👥 | 队伍 | /pages/team/index |
| 👤 | 我的 | /pages/user/index |

---

## 4. 设计风格

### 4.1 配色方案

| 用途 | 颜色 | 说明 |
|------|------|------|
| 主色 | `#1890ff` | 蓝色，象征社交连接 |
| 成功 | `#52c41a` | 绿色 |
| 警告 | `#faad14` | 橙色 |
| 错误 | `#ff4d4f` | 红色 |
| 背景 | `#f5f5f5` | 浅灰色 |
| 文字 | `#333333` | 深灰色 |
| 次要文字 | `#999999` | 浅灰色 |

### 4.2 UI 风格
- 卡片式布局，圆角设计
- 使用渐变色按钮
- 标签用彩色药丸样式
- 头像使用圆形

---

## 5. 后端 API 对接

基于你之前开发的后端接口：

### 用户模块
| 功能 | 方法 | 路径 |
|------|------|------|
| 登录 | POST | `/api/user/login` |
| 注册 | POST | `/api/user/register` |
| 获取当前用户 | GET | `/api/user/current` |
| 按标签搜索 | GET | `/api/user/search/tags` |
| 推荐用户 | GET | `/api/user/recommend` |

### 队伍模块
| 功能 | 方法 | 路径 |
|------|------|------|
| 创建队伍 | POST | `/api/team/add` |
| 队伍列表 | GET | `/api/team/list` |
| 加入队伍 | POST | `/api/team/join` |
| 退出队伍 | POST | `/api/team/quit` |

---

## 6. 开发顺序

### Phase 1: 基础架构（1-2 天）
1. 安装 uni-ui 组件库
2. 创建目录结构
3. 封装网络请求模块
4. 配置 TabBar 导航

### Phase 2: 核心页面（3-4 天）
1. 登录/注册页
2. 首页（用户推荐列表）
3. 搜索页（按标签搜索）
4. 个人中心

### Phase 3: 队伍功能（2-3 天）
1. 队伍列表页
2. 创建队伍页
3. 队伍详情页

### Phase 4: 优化完善（1-2 天）
1. 用户状态管理（Pinia）
2. 接口联调
3. UI 优化
