# 基于 Java 的舌象健康建议小程序设计与实现

## 项目架构

- `springboot-backend`：Java Spring Boot 主后端，承担用户、管理、舌象记录、知识库、AI 对话、日志和仪表盘接口。
- `python-ai-service`：Python AI 服务，负责舌象图像预处理、本地规则分析和结果返回。
- `admin-web`：管理员 Web 端，用于仪表盘、用户管理、舌象记录、日志和知识库管理。
- `miniapp`：微信小程序用户端，用于注册登录、舌象拍摄上传、结果查看、历史记录和 AI 问答。
- `backend`：早前的 Django 原型目录，不是当前正式后端，后续如需清理可再单独处理。

## 运行顺序

### 1. 启动 Python AI 服务

```powershell
cd python-ai-service
D:\Anaconda\envs\test3\python.exe -m pip install -r requirements.txt
D:\Anaconda\envs\test3\python.exe app.py
```

默认端口为 `8001`。

### 2. 启动 Spring Boot 主后端

```powershell
cd springboot-backend
mvn spring-boot:run
```

默认端口为 `8000`，统一 API 前缀为 `/api`。

### 3. 启动管理端

```powershell
cd admin-web
npm install
npm run dev
```

### 4. 打开微信小程序

使用微信开发者工具打开 `miniapp` 目录，确保 `app.js` 中的 `baseUrl` 指向 `http://127.0.0.1:8000/api` 或你实际可访问的后端地址。

## 测试命令

```powershell
cd springboot-backend
mvn -q -DforkCount=0 test

cd ..\python-ai-service
D:\Anaconda\envs\test3\python.exe -m unittest discover -s . -p "test_*.py"
```

## 默认管理员

- 用户名：`admin`
- 密码：`123456`

