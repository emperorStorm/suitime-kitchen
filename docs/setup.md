# 环境搭建

## 后端

要求：

- JDK 21
- Maven 3.9+
- MySQL 8+，后端默认连接本机 `suitime_kitchen` 数据库并自动执行 `server/src/main/resources/schema.sql`

建库：

```bash
mysql -uroot -p -e "create database if not exists suitime_kitchen default character set utf8mb4 collate utf8mb4_unicode_ci;"
```

启动：

```bash
cd server
mvn spring-boot:run
```

配置项：

```bash
export SUITIME_DB_URL='jdbc:mysql://localhost:3306/suitime_kitchen?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai'
export SUITIME_DB_USER=root
export SUITIME_DB_PASSWORD=
export SUITIME_PUBLIC_BASE_URL=http://localhost:8080
export SUITIME_UPLOAD_DIR=data/uploads
export SUITIME_OSS_ENDPOINT=oss-cn-hangzhou.aliyuncs.com
export SUITIME_OSS_REGION=cn-hangzhou
export SUITIME_OSS_BUCKET=suitime-kitchen
export SUITIME_OSS_ACCESS_KEY_ID=你的AccessKeyId
export SUITIME_OSS_ACCESS_KEY_SECRET=你的AccessKeySecret
export SUITIME_OSS_PUBLIC_BASE_URL=https://suitime-kitchen.oss-cn-hangzhou.aliyuncs.com
```

首次启动会自动创建默认账号和示例厨房数据。登录 token 为运行时会话，重启后需要重新登录。新上传图片会写入阿里云 OSS，`SUITIME_UPLOAD_DIR` 仅用于兼容旧本地文件记录。

## UniApp

```bash
cd uni-client
npm install
npm run dev:h5
```

微信小程序：

```bash
npm run dev:mp-weixin
```

然后用微信开发者工具打开 `uni-client/dist/dev/mp-weixin`。

## PC 后台管理端

```bash
cd admin-web
npm install
npm run dev
```

默认访问：`http://localhost:5174`。

如需修改后端地址：

```bash
echo "VITE_API_BASE_URL=http://localhost:8080" > admin-web/.env.local
```

## 桌面端

```bash
cd tauri-desktop
npm install
npm run tauri:dev
```

## 默认账号

- 手机号：`13800000000`
- 密码：`suitime123`
