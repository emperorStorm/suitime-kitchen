# 多端打包

## H5

```bash
cd uni-client
npm run build:h5
```

产物在：

```text
uni-client/dist/build/h5
```

## PC 后台管理端

```bash
cd admin-web
npm run build
```

产物在：

```text
admin-web/dist
```

后台管理端默认请求 `http://localhost:8080`，生产打包前可通过 `admin-web/.env.local` 或环境变量设置 `VITE_API_BASE_URL`。

## 微信小程序

```bash
cd uni-client
npm run build:mp-weixin
```

产物在：

```text
uni-client/dist/build/mp-weixin
```

## App

```bash
cd uni-client
npm run build:app
```

Android/iOS 真机包仍需 HBuilderX、对应 SDK、Android Studio 或 Xcode 环境。

## Tauri 桌面端

```bash
cd tauri-desktop
npm run tauri:build
```

打包前会先构建 UniApp H5 产物。

## 鸿蒙限制

鸿蒙移动端按 UniApp 或 UniApp X 工具链验证，需要 HBuilderX、DevEco Studio 和对应 HarmonyOS SDK。鸿蒙桌面端不按 Tauri 官方目标承诺交付，需要独立验证。
