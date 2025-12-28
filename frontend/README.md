# 课题组科研材料管理平台 - 前端项目

## 项目概述

基于Vue 3 + TypeScript + Element Plus的科研材料管理平台前端。

## 技术栈

- **Vue 3**（Composition API + `<script setup>`）
- **TypeScript**（类型安全）
- **Element Plus**（UI组件库）
- **Vue Router 4**（路由管理）
- **Pinia**（状态管理）
- **Axios**（HTTP客户端）
- **Vite**（构建工具）

## 项目结构

```
src/
├── assets/                 # 静态资源
├── components/            # 公共组件
├── views/                 # 页面组件
│   ├── LoginView.vue      # 登录页面
│   ├── dashboard/         # 仪表板
│   ├── materials/         # 材料管理
│   ├── papers/           # 文章管理
│   ├── projects/         # 项目管理
│   └── admin/            # 管理后台
├── router/               # 路由配置
├── stores/               # Pinia状态管理
├── api/                  # API接口封装
├── types/                # TypeScript类型定义
├── utils/                # 工具函数
└── main.ts              # 应用入口
```

## 核心设计

### 1. 响应式布局
- 使用Element Plus的Layout组件
- 支持桌面端和移动端适配
- 主题色可配置

### 2. 状态管理（Pinia）
- 用户状态：登录信息、权限
- 实验室状态：当前实验室信息
- 材料状态：缓存材料数据
- UI状态：侧边栏折叠、主题等

### 3. API封装（Axios）
- 请求拦截器：自动添加Token
- 响应拦截器：统一错误处理
- 接口类型：TypeScript类型定义

### 4. 权限控制
- 路由级权限：根据用户角色显示菜单
- 组件级权限：根据权限控制按钮显示
- 数据级权限：根据安全级别控制数据访问

## 页面设计

### 1. 登录页
- 用户名/密码登录
- 多因素认证（MFA）
- 实验室选择

### 2. 仪表板
- 数据概览：材料统计、待办事项
- 快速操作：创建材料、上传附件
- 动态通知：状态变更、审批任务

### 3. 材料管理
- 材料列表：搜索、筛选、排序
- 材料详情：基本信息、附件、状态历史
- 材料编辑：表单验证、实时保存
- 附件管理：拖拽上传、版本控制

### 4. 状态流转
- 状态机可视化：显示当前状态和可用操作
- 审批流程：多级审批、意见填写
- 状态历史：完整的状态变更记录

### 5. 经验沉淀
- 经验模板：预定义模板
- 经验总结：Markdown编辑器
- 经验复用：从历史经验中学习

## 快速开始

### 1. 环境准备
```bash
# 安装Node.js 18+
# 安装pnpm（推荐）或npm
```

### 2. 安装依赖
```bash
pnpm install
# 或
npm install
```

### 3. 开发运行
```bash
pnpm dev
# 或
npm run dev
```

### 4. 构建部署
```bash
pnpm build
# 或
npm run build
```

## 开发指南

### 添加新页面
1. 在 `views/` 目录下创建页面组件
2. 在 `router/index.ts` 中添加路由
3. 在 `types/` 中定义页面数据类型
4. 在 `stores/` 中创建状态管理（如果需要）

### 添加新组件
1. 在 `components/` 目录下创建组件
2. 使用TypeScript定义Props和Emits
3. 使用Composition API编写逻辑
4. 导出组件并在页面中使用

### API接口调用
```typescript
// 在api目录下创建接口文件
import { request } from '@/utils/request'
import type { Material, PageResult } from '@/types/material'

export function getMaterials(params: any) {
  return request.get<PageResult<Material>>('/api/materials', { params })
}

export function createMaterial(data: any) {
  return request.post<Material>('/api/materials', data)
}
```

### 状态管理
```typescript
// 在stores目录下创建store
import { defineStore } from 'pinia'

export const useMaterialStore = defineStore('material', {
  state: () => ({
    materials: [] as Material[],
    currentMaterial: null as Material | null,
  }),
  actions: {
    async loadMaterials() {
      const { data } = await getMaterials()
      this.materials = data.items
    },
  },
})
```

## 配置说明

### Vite配置（vite.config.ts）
- 开发服务器代理：解决跨域问题
- 自动导入：Element Plus组件自动导入
- 代码分割：优化打包体积

### 环境变量
```env
VITE_API_BASE_URL=http://localhost:8080/api
VITE_APP_TITLE=科研材料管理平台
```

### Element Plus主题
可以通过CSS变量自定义主题色：
```css
:root {
  --el-color-primary: #409eff;
  --el-color-success: #67c23a;
  --el-color-warning: #e6a23c;
  --el-color-danger: #f56c6c;
}
```

## 最佳实践

### 1. 组件设计
- 单一职责：每个组件只做一件事
- 组合优于继承：使用插槽和组合式API
- 响应式设计：支持不同屏幕尺寸

### 2. 性能优化
- 组件懒加载：路由级和组件级懒加载
- 图片优化：使用WebP格式、懒加载
- 代码分割：按路由分割代码包

### 3. 可访问性
- 语义化HTML：使用正确的标签
- 键盘导航：支持键盘操作
- ARIA属性：增强屏幕阅读器支持

### 4. 代码质量
- TypeScript：严格类型检查
- ESLint：代码规范检查
- Prettier：代码格式化
- 单元测试：重要逻辑单元测试

## 部署说明

### 开发环境
```bash
pnpm dev
```
访问 http://localhost:3000

### 生产环境
1. 构建静态文件
2. 配置Nginx反向代理
3. 启用HTTPS
4. 配置CDN（可选）

### Docker部署
```dockerfile
FROM node:18-alpine as builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

## 扩展性考虑

### 微前端架构
- 支持模块独立部署
- 实验室自定义模块
- 插件系统扩展功能

### 多语言支持
- 使用Vue I18n
- 支持中英文切换
- 动态加载语言包

### 主题系统
- 多套主题切换
- 实验室自定义主题
- 用户个性化设置

## 联系和支持

如有问题或建议，请参考项目文档或联系开发团队。