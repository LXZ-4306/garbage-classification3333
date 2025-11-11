# 内网穿透快速指南

## 🚀 最简单的使用方法（ngrok）

### 步骤1：下载 ngrok

1. 访问 https://ngrok.com/
2. 注册账号（免费）
3. 下载 Windows 版本：https://ngrok.com/download
4. 将 `ngrok.exe` 放到项目根目录

### 步骤2：设置授权令牌

1. 登录后访问：https://dashboard.ngrok.com/get-started/your-authtoken
2. 复制你的 authtoken
3. 运行命令：
   ```powershell
   .\ngrok.exe config add-authtoken YOUR_AUTHTOKEN
   ```

### 步骤3：启动本地应用

**方式A：使用启动脚本**
```powershell
.\start-local.bat
```

**方式B：使用 Maven**
```powershell
mvn spring-boot:run
```

**方式C：在 IDE 中运行**
- 打开 IntelliJ IDEA
- 运行 `GarbageClassificationApplication`

### 步骤4：启动 ngrok 隧道

**方式A：使用启动脚本**
```powershell
.\start-ngrok.bat
```

**方式B：手动运行**
```powershell
.\ngrok.exe http 8081
```

### 步骤5：获取公网地址

ngrok 会显示类似这样的地址：
```
Forwarding    https://abc123.ngrok-free.app -> http://localhost:8081
```

这个地址（`https://abc123.ngrok-free.app`）就是其他人访问你游戏的地址！

### 步骤6：分享地址

将公网地址分享给朋友即可。

---

## ⚠️ 重要提示

1. **本地应用必须保持运行**
   - 关闭应用后，其他人无法访问

2. **你的电脑必须保持开机**
   - 关闭电脑后，其他人无法访问

3. **地址可能会变化**
   - 免费版每次重启 ngrok，地址会变化
   - 需要重新分享新地址

4. **确保数据库数据已初始化**
   - 参考 `数据库使用说明.md`

---

## 📝 完整流程

```
1. 启动本地应用 (start-local.bat 或 mvn spring-boot:run)
   ↓
2. 验证本地访问 (http://localhost:8081)
   ↓
3. 启动 ngrok 隧道 (start-ngrok.bat 或 ngrok.exe http 8081)
   ↓
4. 获取公网地址 (例如: https://xxx.ngrok-free.app)
   ↓
5. 分享地址给朋友
```

---

## 🔧 其他内网穿透工具

### cpolar（国内推荐）

1. 访问：https://www.cpolar.com/
2. 注册并下载客户端
3. 安装并登录
4. 创建隧道：本地地址 `localhost:8081`
5. 启动隧道，获取公网地址

### frp（需要自己的服务器）

如果你有自己的云服务器，可以使用 frp 实现更稳定的内网穿透。

---

## 💡 快速测试

1. **启动本地应用**
   ```powershell
   .\start-local.bat
   ```

2. **等待应用启动完成**（看到 "Started GarbageClassificationApplication"）

3. **测试本地访问**
   - 浏览器打开：http://localhost:8081
   - 应该能看到游戏页面

4. **启动 ngrok**
   ```powershell
   .\start-ngrok.bat
   ```

5. **复制公网地址分享**

---

完成！现在其他人就可以访问你的游戏了！

详细说明请查看：`内网穿透部署指南.md`

