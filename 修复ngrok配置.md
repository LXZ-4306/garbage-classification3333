# 修复 ngrok Authtoken 错误

如果遇到 `ERR_NGROK_105` 错误，表示 authtoken 配置有问题。

## 🔍 问题原因

错误信息显示：
```
ERROR: authentication failed: The authtoken you specified does not look like a proper ngrok authtoken.
Your authtoken: cr_34tIrMihx9f4XRV3cj3fwiKHus3
```

可能的原因：
1. **authtoken 格式不正确**（你的是旧格式 `cr_` 开头，新版本格式是 `2` 开头的长字符串）
2. **配置文件位置错误**
3. **authtoken 已过期或无效**

## ✅ 解决方案

### 方法一：重新获取正确的 authtoken（推荐）

1. **访问 ngrok 仪表盘**
   - 打开：https://dashboard.ngrok.com/get-started/your-authtoken
   - 登录你的账号

2. **复制新的 authtoken**
   - 新格式应该是：`2xxxxx...` 开头的长字符串（约40-50个字符）
   - 格式类似：`2xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`

3. **重新配置 authtoken**

   方法A：使用命令行（推荐）
   ```powershell
   # 删除旧配置
   Remove-Item "$env:LOCALAPPDATA\ngrok\ngrok.yml" -ErrorAction SilentlyContinue
   
   # 设置新的 authtoken
   .\ngrok.exe config add-authtoken YOUR_NEW_AUTHTOKEN
   ```

   方法B：手动创建配置文件
   
   创建或编辑文件：`C:\Users\12859\AppData\Local\ngrok\ngrok.yml`
   ```yaml
   version: "2"
   authtoken: YOUR_NEW_AUTHTOKEN_HERE
   ```
   注意：将 `YOUR_NEW_AUTHTOKEN_HERE` 替换为你从仪表盘复制的 authtoken

### 方法二：检查 authtoken 格式

**新版本 ngrok (v3+) authtoken 格式：**
- 以 `2` 开头
- 长度约 40-50 个字符
- 示例：`2xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`

**旧版本 authtoken 格式（已不支持）：**
- 以 `cr_` 开头
- 你当前的格式：`cr_34tIrMihx9f4XRV3cj3fwiKHus3`（这是旧格式）

如果你看到的是旧格式，需要：
1. 升级 ngrok 到最新版本
2. 从仪表盘获取新的 authtoken

### 方法三：升级 ngrok（如果是旧版本）

1. **下载最新版本**
   - 访问：https://ngrok.com/download
   - 下载最新的 Windows 版本

2. **替换旧版本**
   - 将新的 `ngrok.exe` 放到项目目录
   - 删除旧的 `ngrok.exe`

3. **重新配置 authtoken**
   ```powershell
   .\ngrok.exe config add-authtoken YOUR_NEW_AUTHTOKEN
   ```

## 🔧 快速修复脚本

创建并运行 `fix-ngrok.bat`：

```batch
@echo off
echo ========================================
echo  Fix ngrok Authtoken
echo ========================================
echo.

echo [1] Please get your authtoken from:
echo     https://dashboard.ngrok.com/get-started/your-authtoken
echo.
set /p authtoken="Enter your authtoken (2xxxxxxxxx...): "

if "%authtoken%"=="" (
    echo [ERROR] Authtoken cannot be empty
    pause
    exit /b 1
)

echo.
echo [2] Configuring ngrok...
.\ngrok.exe config add-authtoken %authtoken%

echo.
echo [3] Testing configuration...
.\ngrok.exe version

echo.
echo ========================================
echo  Configuration completed!
echo ========================================
echo.
echo Now you can run: .\start-ngrok.bat
echo.
pause
```

## 📝 步骤总结

1. **访问 ngrok 仪表盘**
   - https://dashboard.ngrok.com/get-started/your-authtoken

2. **复制新的 authtoken**
   - 应该是 `2` 开头的长字符串

3. **重新配置**
   ```powershell
   .\ngrok.exe config add-authtoken YOUR_NEW_AUTHTOKEN
   ```

4. **验证配置**
   ```powershell
   .\ngrok.exe version
   ```

5. **测试隧道**
   ```powershell
   .\ngrok.exe http 8081
   ```

## ⚠️ 常见问题

### Q: 为什么我的 authtoken 是 `cr_` 开头？
A: 这是旧版本的 authtoken 格式，新版本 ngrok 不再支持。需要：
   - 升级 ngrok 到最新版本
   - 从仪表盘获取新的 authtoken

### Q: 如何知道 ngrok 版本？
A: 运行：
   ```powershell
   .\ngrok.exe version
   ```

### Q: 配置后仍然失败？
A: 尝试：
   1. 删除配置文件：`C:\Users\12859\AppData\Local\ngrok\ngrok.yml`
   2. 重新运行配置命令
   3. 确保 authtoken 是从仪表盘复制的最新版本

## 🚀 修复后

修复成功后，运行：
```powershell
.\start-ngrok.bat
```

或：
```powershell
.\ngrok.exe http 8081
```

应该能看到类似输出：
```
ngrok
Forwarding    https://xxxx.ngrok-free.app -> http://localhost:8081
```

---
按照以上步骤操作后，应该就能正常使用 ngrok 了！

