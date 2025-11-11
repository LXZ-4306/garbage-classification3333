# 垃圾分类游戏 🗑️

一个基于Spring Boot的垃圾分类在线游戏，支持用户注册、登录、答题和积分排名功能。

## 功能特性

- ✅ 垃圾分类题目测试
- ✅ 用户注册和登录
- ✅ 积分系统和排行榜
- ✅ 答题统计和历史记录
- ✅ 响应式设计，支持多设备访问

## 快速开始

### 使用内网穿透部署（推荐，快速测试）

1. **启动本地应用**
   
   在 IntelliJ IDEA 中运行 `GarbageClassificationApplication`
   
   或使用脚本：
   ```powershell
   .\start-local-ide.bat
   ```

2. **启动内网穿透（ngrok）**
   
   下载 ngrok：https://ngrok.com/download
   
   配置并启动：
   ```powershell
   .\ngrok.exe config add-authtoken YOUR_TOKEN
   .\ngrok.exe http 8081
   ```

3. **获取公网地址**
   
   ngrok 会显示公网地址，例如：`https://xxxx.ngrok-free.app`
   
   将这个地址分享给朋友即可访问！

详细说明请查看：[内网穿透部署指南.md](内网穿透部署指南.md)

### 本地开发

1. **环境要求**
   - Java 17+
   - Maven 3.6+
   - MySQL 8.0+

2. **配置数据库**
   
   编辑 `src/main/resources/application.properties`，配置数据库连接信息

3. **运行应用**
   ```bash
   mvn spring-boot:run
   ```

4. **访问应用**
   
   `http://localhost:8081`

## 项目结构

```
garbage-classification/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/example/garbageclassification/
│   │   │       ├── controller/     # 控制器（API接口）
│   │   │       ├── entity/        # 实体类
│   │   │       ├── repository/    # 数据访问层
│   │   │       ├── service/       # 业务逻辑层
│   │   │       └── config/        # 配置类
│   │   └── resources/
│   │       ├── static/           # 前端静态文件
│   │       │   ├── index.html    # 游戏主页
│   │       │   ├── login.html    # 登录页面
│   │   │       ├── register.html  # 注册页面
│   │   │       └── leaderboard.html # 排行榜页面
│   │       └── application.properties # 配置文件
├── Dockerfile                     # Docker镜像构建文件
├── docker-compose.yml            # Docker Compose配置
├── pom.xml                       # Maven依赖配置
└── README.md                     # 项目说明文档
```

## API接口

### 认证接口
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录
- `GET /api/auth/user/{userId}` - 获取用户信息

### 游戏接口
- `GET /api/categories` - 获取所有分类
- `GET /api/questions/random` - 获取随机题目
- `POST /api/game/submit-batch` - 批量提交答案

### 积分接口
- `GET /api/user/score/{userId}` - 获取用户积分
- `GET /api/user/score/leaderboard/total` - 累计积分排行榜
- `GET /api/user/score/leaderboard/highest` - 单局最高分排行榜

## 技术栈

- **后端**: Spring Boot 3.5.6, Spring Data JPA, MySQL
- **前端**: HTML5, CSS3, JavaScript (Vanilla JS)
- **部署**: Docker, Docker Compose

## 注意事项

1. **密码安全**：生产环境请务必修改默认密码，建议使用强密码
2. **数据库备份**：定期备份数据库数据
3. **HTTPS**：生产环境建议配置HTTPS
4. **CORS**：当前配置允许所有跨域请求，生产环境建议限制

## 文档

- [部署指南.md](部署指南.md) - 详细部署说明
- [Docker部署说明.md](Docker部署说明.md) - Docker部署详细说明
- [数据库使用说明.md](数据库使用说明.md) - 数据库使用说明

## 许可证

MIT License

## 贡献

欢迎提交Issue和Pull Request！

