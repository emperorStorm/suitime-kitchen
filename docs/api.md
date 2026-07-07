# API 文档

默认地址：`http://localhost:8080`。

## 认证

### 注册

`POST /api/auth/register`

```json
{
  "phone": "13800000000",
  "password": "suitime123",
  "nickname": "岁时主厨"
}
```

### 登录

`POST /api/auth/login`

返回 `token`，后续请求头使用：

```text
Authorization: Bearer <token>
```

### 当前用户

`GET /api/auth/me`

### 绑定微信 OpenID

`POST /api/auth/bind-wechat`

```json
{
  "openid": "wx-openid"
}
```

## 厨房

- `GET /api/kitchen/context`：返回小程序兼容上下文，包含 `user`、`kitchen`、`kitchenList`、`categories`、`recipes`、`favoriteRecipeIds`、`recentRecipeIds`、`weekPlan`、`datePlan`。
- `GET /api/kitchen/kitchen?keyword=&status=`：查询当前用户可访问厨房。
- `POST /api/kitchen/kitchen`：创建厨房。
- `PUT /api/kitchen/kitchen/{id}`：编辑厨房名称和状态，仅厨房创建者可操作。
- `DELETE /api/kitchen/kitchen/{id}`：停用厨房，仅厨房创建者可操作。
- `POST /api/kitchen/kitchen/{id}/switch`：切换厨房。

## 分类

- `GET /api/kitchen/category?kitchenId=1`
- `POST /api/kitchen/category`
- `PUT /api/kitchen/category/{id}`
- `DELETE /api/kitchen/category/{id}`

## 菜谱

- `GET /api/kitchen/recipe?kitchenId=1&categoryId=101&keyword=排骨&status=1`
- `GET /api/kitchen/recipe/{id}`
- `POST /api/kitchen/recipe`
- `PUT /api/kitchen/recipe/{id}`
- `DELETE /api/kitchen/recipe/{id}`

菜谱图片字段保持旧小程序语义：

- `image`：卡通图或默认图。
- `realImage`：真实原图。
- `realImageThumb`：真实缩略图，列表优先使用。
- `displayImage`：服务端派生展示图。
- `thumbImage`：服务端派生列表图。

## 每日菜单和购物清单

- `GET /api/kitchen/date-plan?kitchenId=1&date=2026-07-04`
- `POST /api/kitchen/date-plan`
- `DELETE /api/kitchen/date-plan`
- `GET /api/kitchen/shopping-list?kitchenId=1&date=2026-07-04`

## 反馈和后台统计

- `GET /api/kitchen/feedback?status=new&keyword=建议`
- `POST /api/kitchen/feedback`
- `PUT /api/kitchen/feedback/{id}`：处理反馈状态和备注。
- `GET /api/kitchen/admin/summary`：返回当前账号可管理的厨房、分类、菜谱、今日菜单和待处理反馈数量。

## 文件

- `POST /api/file/upload`，表单字段：`file`、`module`。
- `GET /api/file/{id}`：OSS 文件返回跳转地址，本地历史文件直接返回文件流。

## 旧小程序兼容

`POST /api/suisui/action`

请求头可传：

```text
X-WX-OPENID: openid
Authorization: Bearer <token>
```

支持 action：`getCurrentUser`、`getKitchenData`、`createKitchen`、`switchKitchen`、`saveCategory`、`saveRecipe`、`deleteRecipe`、`addRecipeToDate`、`removeRecipeFromDate`。
