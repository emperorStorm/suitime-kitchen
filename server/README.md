# suitime-kitchen-server

SpringBoot 统一 API 服务。

## 启动

```bash
mvn spring-boot:run
```

默认端口：`8080`。

## 数据库

默认连接本机 MySQL：

```text
jdbc:mysql://localhost:3306/suitime_kitchen
```

启动前需要先创建数据库：

```bash
mysql -uroot -p -e "create database if not exists suitime_kitchen default character set utf8mb4 collate utf8mb4_unicode_ci;"
```

可通过 `SUITIME_DB_URL`、`SUITIME_DB_USER`、`SUITIME_DB_PASSWORD` 覆盖连接。

## 默认账号

- 手机号：`13800000000`
- 密码：`suitime123`

## 接口

- Swagger UI：`http://localhost:8080/swagger-ui/index.html`
- 兼容接口：`POST /api/suisui/action`

当前版本使用 MySQL + MyBatis 持久化业务数据，首次启动会初始化表结构和默认账号。登录 token 是运行时会话，服务重启后需要重新登录。

文件服务通过 `ObjectStorageService` 抽象访问，当前实现是本地磁盘；生产环境切 MinIO 时新增实现并保持 `/api/file/*` 契约不变。
