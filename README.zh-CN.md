# suitime-kitchen

“岁岁食光小厨房”是一个全栈多端工程，包含 Spring Boot 后端、UniApp 多端前端、Vue 3 PC 后台管理端、Tauri 桌面端壳工程和项目文档。

## 目录

```text
suitime-kitchen/
├── server/          # Java Spring Boot API 服务
├── uni-client/      # UniApp 多端客户端
├── admin-web/       # Vue 3 PC 后台管理端
├── tauri-desktop/   # Tauri 桌面端壳工程
└── docs/            # 接口、部署和打包文档
```

## 本地启动

```bash
cd server
mvn spring-boot:run
```

```bash
cd uni-client
npm install
npm run dev:h5
```

```bash
cd admin-web
npm install
npm run dev
```

```bash
cd tauri-desktop
npm install
npm run tauri:dev
```

默认后端地址为 `http://localhost:8080`。UniApp 可通过 `uni-client/src/config/env.js` 调整，管理端可通过 `admin-web/.env.local` 配置 `VITE_API_BASE_URL`。当前 UniApp CLI 工程的真实源码入口在 `uni-client/src/`。

## 当前能力

- 账号注册、登录、用户信息、微信 OpenID 绑定。
- 厨房、分类、菜谱、用料、步骤、每日菜单、购物清单、反馈。
- 真实图、缩略图、卡通图统一走后端上传接口。
- `/api/suisui/action` 兼容旧小程序 action 调用。
- H5、微信小程序、App、桌面端共用 `uni-client` 业务代码。
- PC 后台管理端支持厨房、分类、菜谱、每日菜单、反馈和首页统计。

## 当前边界

- 后端使用 MySQL 8+ 真落库，首次启动会按 `server/src/main/resources/schema.sql` 初始化核心表结构。
- 登录 token 仍是运行时会话，服务重启后需要重新登录，业务数据不会丢失。
- 新上传文件通过后端统一接口写入阿里云 OSS，历史本地文件记录仍可从 `server/data/uploads` 兼容读取。

## 平台说明

- 安卓、iOS、小程序、H5 由 UniApp 输出。
- Windows、macOS 由 Tauri 加载 H5 产物。
- 鸿蒙移动端需要按 DCloud/HBuilderX/DevEco 当前工具链单独验证。
- 鸿蒙桌面端不是 Tauri 官方承诺目标，后续需要单独立项验证。
