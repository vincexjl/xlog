# XLog 博客系统

一个现代化的技术博客平台，采用前后端分离架构，具有完整的文章创作、评论互动、用户权限等功能。致力于为开发者和写作者提供一个简洁、高效的内容创作与分享空间。

## 🚀 技术栈

### 后端
- **框架**: Spring Boot 2.7.6
- **数据库**: MySQL 8.0
- **缓存**: Redis (Lettuce 连接池)
- **持久层**: MyBatis
- **认证**: JWT (JSON Web Token)
- **密码加密**: BCrypt
- **日志**: Log4j2 + SLF4J
- **定时任务**: Spring @EnableScheduling

### 前端
- **框架**: Vue 3.3 + Composition API
- **构建工具**: Vite 5.0
- **UI组件库**: Element Plus 2.4
- **状态管理**: Pinia 2.1
- **路由**: Vue Router 4.2
- **HTTP客户端**: Axios 1.6
- **Markdown编辑器**: md-editor-v3 6.4（类CSDN专业编辑器）
- **Markdown渲染**: markdown-it 13.0
- **代码高亮**: highlight.js 11.11（atom-one-dark 深色主题）
- **预处理器**: Sass 1.69

### 部署
- **Web服务器**: Nginx 1.18+
- **反向代理**: Nginx

## 📋 功能特性

### 用户模块
- ✅ 用户注册/登录（JWT认证，Token有效期24小时）
- ✅ 权限控制（管理员/普通用户，role字段区分）
- ✅ 用户信息管理（昵称、头像、邮箱等）
- ✅ 密码修改（BCrypt加密）

### 文章模块
- ✅ 发布文章（支持Markdown语法）
- ✅ 编辑/删除文章（作者本人或管理员）
- ✅ 分类和标签管理（多选标签、单选分类）
- ✅ 草稿/发布状态（支持草稿保存）
- ✅ 文章搜索功能（关键词搜索）
- ✅ 热门文章排行（按阅读量排序）
- ✅ 文章置顶功能
- ✅ 封面图片支持

### 评论模块
- ✅ 发表评论（支持@回复）
- ✅ 回复评论（树形结构展示）
- ✅ Redis限流防刷（1分钟最多5条）
- ✅ 评论审核（管理员可审核/删除）
- ✅ 评论点赞

### 统计模块
- ✅ 阅读量统计（Redis ZSet + 定时同步到数据库）
- ✅ 点赞功能（Redis Set记录用户）
- ✅ 热门文章排行（Redis + 定时任务）
- ✅ 评论数统计

### 管理后台
- ✅ 数据概览仪表盘（文章数、评论数、用户数）
- ✅ 文章管理（查看所有状态文章、删除）
- ✅ 评论审核（待审核列表、通过/拒绝）
- ✅ 分类管理（创建、编辑、删除）
- ✅ 标签管理（创建、编辑、删除）

### 页面模块
- ✅ 首页（文章列表、分页、热门文章侧边栏、分类导航、标签云）
- ✅ 热门页面（按阅读量排序的文章列表、阅读排行TOP10）
- ✅ 关于页面（平台介绍、核心功能、技术架构、联系方式）
- ✅ 文章详情页（Markdown渲染、代码高亮、评论互动、点赞）
- ✅ 文章撰写页（专业Markdown编辑器、工具栏、实时预览、图片上传）
- ✅ 我的文章（个人文章管理、状态筛选）
- ✅ 账号设置（个人信息修改、密码修改）
- ✅ 登录/注册页

## 🛠️ 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Redis 5.0+
- Node.js 16+
- Nginx 1.18+

## 📦 安装部署

### 1. 数据库配置

执行SQL脚本创建数据库和表：

```bash
mysql -u root -p < src/main/resources/db/schema.sql
```

默认管理员账号：
- 用户名: `admin`
- 密码: `admin123`

### 2. 后端配置

修改 `src/main/resources/application.yml` 中的数据库和Redis配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/xlog?...
    username: your_username
    password: your_password
  
  redis:
    host: localhost
    port: 6379
    password: your_redis_password
```

### 3. 启动后端

```bash
cd xlog
mvn clean package
java -jar target/xlog-1.0.0.jar
```

或使用Maven直接运行：

```bash
mvn spring-boot:run
```

或使用一键启动脚本（Windows）：

```bash
start.bat
```

后端服务将在 `http://localhost:8080` 启动

### 4. 前端配置

进入前端目录并安装依赖：

```bash
cd frontend
npm install
```

### 5. 启动前端开发服务器

```bash
npm run dev
```

前端开发服务器将在 `http://localhost:3000` 启动

### 6. 生产环境部署

#### 构建前端

```bash
cd frontend
npm run build
```

构建后的文件在 `frontend/dist` 目录

#### Nginx配置

将 `nginx.conf` 复制到Nginx配置目录，并根据实际情况修改：

```bash
cp nginx.conf /etc/nginx/conf.d/xlog.conf
```

修改配置文件中的：
- `server_name`: 你的域名
- `root`: 前端静态文件路径
- `proxy_pass`: 后端服务地址

重启Nginx：

```bash
nginx -t
nginx -s reload
```

## 📁 项目结构

```
xlog/
├── src/
│   ├── main/
│   │   ├── java/com/blog/xlog/
│   │   │   ├── common/          # 通用类
│   │   │   ├── config/          # 配置类
│   │   │   ├── context/         # 上下文
│   │   │   ├── controller/      # 控制器
│   │   │   ├── dto/             # 数据传输对象
│   │   │   ├── entity/          # 实体类
│   │   │   ├── interceptor/     # 拦截器
│   │   │   ├── mapper/          # MyBatis Mapper
│   │   │   ├── service/         # 业务层
│   │   │   └── util/            # 工具类
│   │   └── resources/
│   │       ├── db/              # 数据库脚本
│   │       ├── mapper/          # MyBatis XML
│   │       └── application.yml  # 配置文件
│   └── test/                    # 测试代码
├── frontend/                    # 前端项目
│   ├── src/
│   │   ├── api/                # API接口
│   │   ├── router/             # 路由配置
│   │   ├── utils/              # 工具函数
│   │   └── views/              # 页面组件
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── nginx.conf                   # Nginx配置
└── pom.xml                      # Maven配置
```

## 🔑 API接口

### 用户接口
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `GET /api/user/info` - 获取用户信息
- `PUT /api/user/update` - 更新用户信息

### 文章接口
- `POST /api/article/publish` - 发布文章
- `POST /api/article/draft` - 保存草稿
- `PUT /api/article/update` - 更新文章
- `DELETE /api/article/delete/{id}` - 删除文章
- `GET /api/article/detail/{id}` - 获取文章详情
- `GET /api/article/list` - 获取文章列表
- `GET /api/article/hot` - 获取热门文章
- `POST /api/article/like/{id}` - 点赞文章
- `DELETE /api/article/like/{id}` - 取消点赞
- `GET /api/article/my` - 获取我的文章

### 分类接口
- `GET /api/category/tree` - 获取分类树
- `GET /api/category/list` - 获取所有分类
- `POST /api/category/create` - 创建分类
- `PUT /api/category/update` - 更新分类
- `DELETE /api/category/delete/{id}` - 删除分类

### 标签接口
- `GET /api/tag/list` - 获取所有标签
- `POST /api/tag/create` - 创建标签
- `PUT /api/tag/update` - 更新标签
- `DELETE /api/tag/delete/{id}` - 删除标签

### 评论接口
- `POST /api/comment/add` - 发表评论
- `GET /api/comment/list/{articleId}` - 获取文章评论
- `DELETE /api/comment/delete/{id}` - 删除评论
- `POST /api/comment/like/{id}` - 点赞评论
- `DELETE /api/comment/like/{id}` - 取消点赞
- `GET /api/comment/pending` - 获取待审核评论（管理员）
- `PUT /api/comment/audit/{id}` - 审核评论（管理员）

### 搜索接口
- `GET /api/search/article?keyword=xxx` - 搜索文章

### 管理接口
- `GET /api/admin/article/list` - 获取所有文章（管理员）
- `DELETE /api/admin/article/delete/{id}` - 删除文章（管理员）
- `GET /api/admin/comment/pending` - 获取待审核评论（管理员）
- `PUT /api/admin/comment/audit/{id}` - 审核评论（管理员）

## 🎨 界面预览

### 主要页面
- **首页**: 文章列表、分页器、热门文章侧边栏、分类导航、标签云、搜索框、用户菜单
- **热门**: 按阅读量排序的文章列表、阅读排行TOP10、热门统计
- **关于**: 平台介绍、核心功能展示、技术架构说明、联系方式
- **文章详情**: Markdown渲染、CSDN风格代码块（深色背景+语法高亮+语言标识）、评论互动、点赞
- **文章撰写**: md-editor-v3专业编辑器、工具栏（加粗/斜体/代码/表格/图片等）、实时预览、全屏编辑
- **个人中心**: 我的文章管理、状态筛选（全部/草稿/已发布）
- **账号设置**: 个人信息修改、密码修改
- **管理后台**: 数据概览、文章管理、评论审核、分类管理、标签管理
- **登录/注册**: 简洁的表单页面

### 设计特色
- 清新青绿色主题配色（#4db6ac / #26a69a）
- 文章卡片悬浮效果（上移+阴影加深）
- CSDN风格代码块（深色背景 + 语法高亮 + 右上角语言标识）
- 流畅的动画过渡效果
- 响应式布局设计
- 卡片式UI组件
- 优雅的交互体验（自定义下拉菜单、点击外部关闭）

## 🔒 安全特性

- JWT Token认证
- BCrypt密码加密
- Redis限流防刷
- SQL注入防护（MyBatis参数化查询）
- XSS防护
- CORS跨域配置

## ⚡ 性能优化

- Redis缓存热点数据
- 文章阅读量异步统计
- 数据库索引优化
- 前端路由懒加载
- 静态资源CDN缓存
- Gzip压缩

## 📝 开发说明

### 定时任务
- 每5分钟同步Redis阅读量到数据库

### Redis键设计
- `article:view:` - 文章阅读量（ZSet）
- `article:like:{articleId}` - 文章点赞用户（Set）
- `comment:like:{commentId}` - 评论点赞用户（Set）
- `comment:rate_limit:{userId}` - 评论限流（String）
- `category:all` - 分类缓存
- `tag:all` - 标签缓存
- `article:{id}` - 文章详情缓存

## 🐛 常见问题

### 1. 数据库连接失败
检查MySQL是否启动，配置文件中的用户名密码是否正确。

### 2. Redis连接失败
检查Redis是否启动，确认端口和密码配置正确。

### 3. 前端跨域问题
开发环境已配置代理，生产环境需配置Nginx反向代理。

### 4. JWT Token过期
Token有效期为24小时，过期后需重新登录。

## 📄 许可证

本项目仅供学习参考使用。

## 👨‍💻 作者

XLog Blog System

## 🎯 已实现功能

- [x] 完整的用户注册/登录系统
- [x] JWT Token认证与权限控制
- [x] 文章发布、编辑、删除（Markdown支持）
- [x] 专业Markdown编辑器（md-editor-v3，类CSDN风格）
- [x] 文章分类与标签管理
- [x] 评论系统（树形回复、限流防刷）
- [x] 阅读量/点赞统计（Redis异步）
- [x] 热门文章排行
- [x] 搜索功能
- [x] 管理后台（数据概览、内容审核）
- [x] 清新青绿色主题UI
- [x] 关于页面 / 热门页面
- [x] 账号设置（个人信息、密码修改）
- [x] Nginx反向代理部署配置

## 📌 后续优化方向

- [ ] 集成图片上传接口（本地存储或OSS）
- [ ] 实现文章收藏功能
- [ ] 添加消息通知系统
- [ ] 添加数据统计图表（ECharts）
- [ ] 实现RSS订阅
- [ ] 添加SEO优化（Meta标签、Open Graph）
- [ ] 集成Elasticsearch实现全文搜索
- [ ] 支持多语言（i18n）
- [ ] 移动端适配优化
- [ ] PWA支持
- [ ] 深色模式切换
- [ ] 文章导出（PDF/Markdown）

---

**Enjoy Coding! 🚀**
