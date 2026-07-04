# 数智瞭望系统

> 内江师范学院人工智能专业实习项目 — 数据采集·清洗·分析·可视化全链路平台

## 技术栈

| 层 | 技术 |
|---|---|
| 前端（用户端） | Vue3 + Element Plus + Socket.IO Client |
| 前端（管理端） | Vue3 + Element Plus + ECharts + ECharts-GL + ECharts-Wordcloud |
| 后端 | Spring Boot 3.2 + Spring Data JPA + Spring Security + Socket.IO (Netty) |
| 数据库 | MySQL 8 |
| AI 能力 | DeepSeek API（智能问数 / 数字员工 / 舆情分析） |
| 实时通信 | Socket.IO（私聊 + 群聊 + 文件传输 + 在线状态） |

## 功能模块

### 用户端
- 实时聊天（私聊 / 群聊 / 文件传输）
- 好友管理（搜索 / 添加 / 同意 / 删除）
- 群组管理（创建 / 邀请入群审批 / 解散群）
- 智能问数（自然语言转 SQL）
- AI 数字员工对话
- 通讯录

### 管理端
- 用户管理
- 群组管理
- 聊天审计
- 数据大屏（3D 地球 / 词云 / 折线图 / 柱状图）
- 数据源管理（爬虫 / API / 数据库）
- 采集任务
- 数据仓库
- 数据清洗
- 数字员工管理
- 舆情监控
- 文件管理

## 快速启动

### 环境要求
- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.8+

### 1. 配置环境变量

```bash
export DB_USERNAME=root
export DB_PASSWORD=你的MySQL密码
export DEEPSEEK_API_KEY=你的DeepSeek API Key
export JWT_SECRET=你的JWT密钥
```

### 2. 初始化数据库

```sql
CREATE DATABASE smart_watch DEFAULT CHARACTER SET utf8mb4;
```

### 3. 启动后端

```bash
cd backend-spring
mvn spring-boot:run
```

后端运行在 http://localhost:9000，WebSocket 在端口 9090

### 4. 启动用户端

```bash
cd user-frontend
npm install
npm run dev
```

用户端运行在 http://localhost:3001

### 5. 启动管理端

```bash
cd admin-frontend
npm install
npm run dev
```

管理端运行在 http://localhost:3000

### 默认管理员账号
- 用户名：`su`
- 密码：`123456`

## 项目结构

```
├── admin-frontend/        # 管理端 Vue3 前端
├── user-frontend/         # 用户端 Vue3 前端
├── backend-spring/        # Spring Boot 后端
│   └── src/main/java/com/smartwatch/
│       ├── controller/    # REST 控制器
│       ├── entity/        # JPA 实体
│       ├── repository/    # 数据访问层
│       ├── dto/           # 数据传输对象
│       ├── config/        # 配置类
│       ├── util/          # 工具类
│       └── websocket/     # WebSocket 处理器
├── setup_env.sh           # 环境初始化脚本
├── start.sh               # 一键启动脚本
└── 启动说明.md             # 详细启动说明
```

## License

MIT
