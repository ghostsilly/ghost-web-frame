# ghost-web-frame

全栈基础框架。后端 Spring Boot，前端 Vue 3，数据库 MySQL，鉴权 JWT。不使用 Docker。

## 环境

| 工具 | 版本 |
| --- | --- |
| JDK | 17 |
| Spring Boot | 3.5.16 |
| Maven | 使用 `ghost-frame-backend/mvnw`，不必单独安装 |
| Node.js | 建议 20 及以上（需能运行 Vite 8） |
| MySQL | 8.x |

## 目录

```text
ghost-frame-backend/     Spring Boot，接口前缀 /ghost，端口 10560
ghost-frame-frontend/    Vue 3 + Vite + Element Plus，开发端口 5187
```

后端包结构按**业务模块**划分，模块内再按层组织：

```text
com.ghost.frame
├── common/      框架级横切：MyMetaObjectHandler、全局异常
├── config/      OpenApiConfig、MybatisPlusConfig
├── security/    SecurityConfig、JWT 过滤器、接口权限过滤器、JwtUtil
├── utils/       ApiResourceScannerUtil（只读扫描容器路由）
└── modules/
    ├── common/  跨模块共享：Response、PageResult、BaseController、BaseEntity、DeleteFlag
    ├── user/        用户与鉴权：controller / service / entity / mapper / dto / vo / enums
    ├── api/         接口资源池：controller / service / entity / mapper / dto / vo / enums
    ├── menu/        菜单：列表、增删改查，以及功能查询、绑定、解绑
    └── permission/  权限角色：分页、保存、详情、删除，以及角色与菜单。用户与角色在 user 模块
```

新增业务时在 `modules/` 下新建模块子包，不要把类直接散落在 `modules/` 下。

## 准备数据库

创建库 `silly_ghost_frame`，字符集 `utf8mb4`。

表结构不由启动自动维护。在空库上按顺序手工执行 `ghost-frame-backend/data_table/schema/` 下的全量脚本；已有库只执行尚未跑过的 `data_table/migration/{年}/{月}/{日}/` 增量脚本。

当前涉及的表：

| 表 | 全量脚本 | 说明 |
| --- | --- | --- |
| `user` | `ghost-frame-backend/data_table/schema/user.sql` | 用户与鉴权 |
| `api_resource` | `ghost-frame-backend/data_table/schema/api_resource.sql` | 接口资源池 |
| `menu` | `ghost-frame-backend/data_table/schema/menu.sql` | 菜单。类型 `DIR` / `PAGE` / `BUTTON` |
| `menu_api` | `ghost-frame-backend/data_table/schema/menu_api.sql` | 菜单与接口资源 |
| `permission_role` | `ghost-frame-backend/data_table/schema/permission_role.sql` | 权限角色，与账号类型 `UserRole` 分开 |
| `permission_role_menu` | `ghost-frame-backend/data_table/schema/permission_role_menu.sql` | 权限角色与菜单 |
| `user_permission_role` | `ghost-frame-backend/data_table/schema/user_permission_role.sql` | 用户与权限角色 |

已有库不要重跑全量脚本，补执行 `data_table/migration/2026/12/01/` 下的五份建表增量。

`data_table/` 是唯一的表结构来源（全量 `schema/` + 按日期分目录的增量 `migration/`），规范见 `ghost-frame-backend/data_table/README.md`。改表时同步全量脚本，并另写一份增量脚本供已有库执行。

## 后端

在 `ghost-frame-backend/src/main/resources/` 复制本地配置（该文件已忽略，不要提交）：

```powershell
copy application-local.yml.example application-local.yml
```

编辑 `application-local.yml`，填入 MySQL 账号、密码和 JWT 密钥。`application.yml` 会读取 `mysql.username`、`mysql.password`、`jwt.jwt-secret`。默认 profile 为 `local`，端口 `10560`。

access token 有效期 6 小时（`jwt.expiration-ms: 21600000`），refresh token 有效期 7 天（`jwt.refresh-expiration-ms: 604800000`）。两种票用 `tokenType` 区分，业务接口只接受 access token。

在 `ghost-frame-backend` 目录启动：

```powershell
.\mvnw.cmd spring-boot:run
```

接口文档：<http://localhost:10560/doc.html>

### 已有接口

鉴权（`modules/user`）：

- `POST /ghost/auth/register`：注册并登录，返回 `token` 与 `refreshToken`
- `POST /ghost/auth/login`：登录，返回 `token` 与 `refreshToken`
- `POST /ghost/auth/refresh`：用 `{ "refreshToken": "..." }` 换新的 access token，无需登录
- `GET /ghost/auth/me`：当前用户，请求头 `Authorization: Bearer <token>`。返回 `id`、`nickname`、`username`、`role`、`roleList`、`menuList`。`menuList` 是当前用户可见菜单树
- `POST /ghost/auth/logout`：确认已登录后返回成功，**不吊销 JWT**——已签发的票在过期前仍然可用

接口资源（`modules/api`），需登录：

- `POST /ghost/api-resource/scan-diff`：扫描容器路由并与 `api_resource` 表比对，返回新增 / 修改 / 删除三类差异，**只读不写库**
- `POST /ghost/api-resource/apply`：提交人工勾选的差异，**唯一写入口**
- `GET /ghost/api-resource/list`：分页查询已入库接口。参数走 Query（`pageNum`、`pageSize`、`path`、`method`、`module`），返回 `PageResult`

用户（`modules/user`），需登录：

- `GET /ghost/user/page`：分页查询用户。参数走 Query（`pageNum`、`pageSize`、`username`、`nickname`、`status`），不是 JSON Body。返回 `PageResult`（`current`、`size`、`total`、`pages`、`records`）
- `GET /ghost/user/get/{userId}`：用户详情。返回 `UserVO`，含 `remark`、`userBindRoleDTOList`（`roleId`、`roleCode`、`roleName`）
- `POST /ghost/user/add`：新增用户。请求体是 `NewUserDTO`（`nickName`、`username`、`role`、`status`、`remark`、`userBindRoleDTOList`）。`nickName`、`username`、`role`、`status` 必填，`username` 长度 5 到 20。密码由后端写成 `123456`。若同名用户已逻辑删除，则恢复该行。成功时 `data` 为「新增成功」
- `PUT /ghost/user/update`：更新用户。请求体同样是 `NewUserDTO`，必须带 `id`。必填项与新增相同。不改密码。按 `userBindRoleDTOList` 同步角色。成功时 `data` 为「更新成功」
- `DELETE /ghost/user/delete/{id}`：逻辑删除用户，并删除其角色关联。不能删除当前登录用户。成功时 `data` 为「删除成功」

菜单（`modules/menu`），需登录：

- `GET /ghost/menu/list`：查询菜单列表。Query 只有 `menuName`。返回 `List<Menu>`，不是分页
- `POST /ghost/menu/save`：新增菜单。请求体是 `Menu`。`name`、`type`、`status` 必填。`type` 取 `DIR` / `PAGE` / `BUTTON`，`status` 取 `ENABLED` / `DISABLED`。同一父节点下名称不能重复。成功时 `data` 为「添加菜单成功」
- `GET /ghost/menu/getById/{id}`：按主键取一条菜单
- `PUT /ghost/menu/update`：修改菜单。请求体是 `Menu`。成功时 `data` 为「更新菜单成功」
- `DELETE /ghost/menu/delete/{id}`：删除菜单。有子菜单时失败。删除后会清掉该菜单的功能绑定和角色菜单关联。成功时 `data` 为「删除菜单成功」
- `GET /ghost/menu/getMenuApis/{id}`：按菜单返回已绑定和未绑定功能
- `POST /ghost/menu/bindApi`：绑定功能。请求体是 `MenuBindingApiDTO`（`menuId`、`menuName`、`apiId`、`path`、`method`）。已绑定且未删除时失败；若旧行已逻辑删除，则恢复该行。成功时 `data` 为「绑定功能成功」
- `DELETE /ghost/menu/unbindApi`：解绑功能。请求体同样是 `MenuBindingApiDTO`。解绑是物理删除 `menu_api` 行。成功时 `data` 为「解绑成功」或「功能接口已解绑」

权限角色（`modules/permission`），需登录：

- `GET /ghost/permission-role/page`：分页查询。Query 为 `pageNum`、`pageSize`、`roleName`。返回 `PageResult<PermissionRole>`
- `POST /ghost/permission-role/save`：新增或更新。请求体是 `PermissionRoleAndMenuDTO`（`roleId`、`roleName`、`roleCode`、`status`、`remark`、`roleBindMenuDTOList`）。无 `roleId` 为新增，`data` 为「新增成功」；有 `roleId` 为更新，`data` 为「更新成功」。菜单项含 `menuId`、`menuName`、`menuType`、`routeName`。更新时按差集同步角色菜单，关联行物理删除
- `GET /ghost/permission-role/getById/{id}`：返回 `RoleMenuVO`，含 `bindMenuVOList`
- `DELETE /ghost/permission-role/delete/{id}`：物理删除角色，并删除角色菜单、用户角色关联。`data` 为「删除成功」

Apifox 只维护 `ghost-frame-backend/apifox/ghost_frame.apifox.json`。导入时环境地址是 `http://localhost:10560/ghost`，文件里的路径不再重复 `/ghost`。用户接口在「用户管理」目录，模型在「用户模块」。菜单接口在「菜单管理」目录，模型在「菜单模块」。权限角色接口在「权限角色管理」目录，模型在「权限角色模块」。

扫描只收录 `/ghost` 前缀下的路由，`/v3/api-docs`、`/doc.html`、`/webjars`、`/error` 等框架端点自动排除。表里的「删除」只把 `status` 置为 0，不物理删除记录——后续权限表要按 `id` 引用这张表。`remark` 字段由人工维护，扫描同步不会覆盖它。

公开接口以外的请求都要求已登录，登录后再做接口级校验。`USER` 与 `ADMIN` 按权限角色判断能否调用接口。`SUPER_ADMIN` 跳过接口授权，但仍要登录且账号可用。未匹配到接口资源和接口已移除时，前端提示都是「接口不可用」，业务码分别是 404 和 410。

## 前端

在 `ghost-frame-frontend` 目录：

```powershell
npm install
npm run dev
```

浏览器打开 <http://localhost:5187>。Vite 把以 `/ghost` 开头的请求代理到 `http://localhost:10560`。后端 CORS 只放行这个端口。

登录态放在 `localStorage`：access token 键名 `ghost-token`，refresh token 键名 `ghost-refresh-token`。access token 过期或接口返回 401 时，前端会先调 `/ghost/auth/refresh`，再重放原来的请求。未登录访问首页会跳到登录页。

前端使用 Element Plus，组件按需自动导入，模板里直接写 `el-*`。页面有登录、注册、首页，以及 `/admin` 管理后台。管理后台顶栏有折叠侧栏、返回前台和登出。侧栏按 `/me` 返回的可见菜单渲染，常见项是「首页」，以及「系统管理」下的「用户管理」（`/admin/users`）、「角色管理」（`/admin/roles`）、「菜单管理」（`/admin/menus`）和「功能管理」（`/admin/api-resources`）。没有对应页面权限时，侧栏不显示该项，直接访问该路由会落到第一个有权限的后台页；一个后台页面都没有则回首页。这些页面没有单独的页头标题，筛选栏直接放在内容区。用户管理可按用户名、昵称、状态筛选并分页，可新增、编辑、查看详情、删除；新增和编辑弹窗左侧是用户字段，右侧勾选权限角色，新增初始密码为 `123456`。删除前会确认，不能删除当前登录用户。角色管理按名称分页，新增和编辑弹窗左侧是角色字段，右侧用菜单树做授权。菜单管理按名称查询后在页面上组成树，功能弹窗可以绑定和解绑接口。功能管理可按路径、方法、模块筛选并分页，扫描按钮在筛选栏下方。业务失败时提示 `Response.message`；`code` 为 500 且内容是框架原文时，唯一键冲突显示「数据已存在」，其余显示「服务器错误」。窗口窄于 768px 时侧栏默认收起。有后台页面权限的人登录后进入 `/admin`，否则进入首页。页面上的新增、编辑、删除按钮尚未按按钮菜单隐藏。后端已按权限拦截接口，没有授权时提示「没有访问该接口的权限」。

管理后台的页面目录与侧栏同层：顶层菜单直接放在 `src/views/admin/`，分组菜单先建一级目录，每个菜单项再单独一个目录。

```text
src/views/admin/
├── DashboardView.vue                      # 首页
└── system/                                # 系统管理
    ├── user/UserPageView.vue              # 用户管理
    ├── role/RolePageView.vue              # 角色管理
    ├── menu/MenuPageView.vue              # 菜单管理
    └── api-resource/ApiResourceView.vue   # 功能管理
```

角色枚举名不直接展示，中文在 `src/constants/userRole.js`。写前端时的目录、格式和请求约定见 `AGENTS.md` 的「前端代码规范」。要点：

- Vue 3 `<script setup>`，JavaScript，不引入 TypeScript
- 请求只走 `src/api/request.js`，登录态只通过 `src/stores/user.js` 读写
- 新代码 2 空格、单引号、不加分号。`router/index.js`、`stores/user.js`、`api/request.js` 仍是旧格式，改到哪个文件再对齐哪个文件
- 登录、注册保持现有原生表单。管理后台和以后的新页面用 Element Plus
- 新的后台菜单页按侧栏层级建目录：分组一个文件夹，菜单项再单独一个文件夹，不要平铺在 `views/admin/` 下
- 尚无 ESLint / Prettier。`ghost-frame-frontend/README.md` 仍是 Vite 默认模板

## 联调顺序

1. MySQL 已建库，并已手工执行 `data_table/schema/` 中的全量脚本
2. `application-local.yml` 已填写
3. 后端在 10560 启动
4. 前端在 5187 启动
5. 注册 → 登录 → 首页能看到用户信息 → 刷新页面后仍保持登录 → 登出。有后台页面权限的人登录后应进入 `/admin`

## 当前状态

阶段 0–6 已完成并验收（鉴权闭环、Token 刷新、测试、仓库补齐）。表结构只由 `data_table/` 手工维护，启动不再执行迁移。

阶段 7a 的代码已落地、尚未单独验收：按业务模块分包、接口资源池三接口、用户分页、Apifox 导入文件、Element Plus 管理后台（首页、用户管理、功能管理）。

阶段 7b 已完成：菜单、菜单与接口、权限角色、角色菜单、用户角色五张表已有脚本。菜单提供列表、新增、详情、修改和删除，以及功能查询、绑定、解绑；管理后台有树形菜单页和功能弹窗。`menu` 已去掉图标字段。权限角色提供分页、保存、详情和删除，保存同时维护角色菜单；管理后台有角色管理页。用户提供分页、详情、新增、更新和删除，保存同时维护用户角色；管理后台用户页可新增、编辑、查看、删除。框架错误码在 `ErrorCode`，用户、菜单、权限角色、接口资源、接口权限各有错误码枚举。

阶段 7c 代码已落地：JWT 过滤器之后按接口资源和权限角色校验，每次现查库。`SecurityConfig` 只放行 `/ghost/auth/login`、`/register`、`/refresh` 和文档页。

阶段 7d 代码已落地：`GET /ghost/auth/me` 返回权限角色和可见菜单树。前端登录后拉取这份菜单，侧栏和后台路由按可见页面过滤。页面按钮尚未按按钮菜单隐藏。

## 开发约定

`AGENTS.md` 记录了完整的项目结构、包结构约定、前端代码规范、数据库脚本规范、已知问题和下一步计划，改动代码前请先读它。要点：

- 后端代码由开发者手动维护
- 密钥、数据库密码不进仓库
- 改表时同步 `data_table/schema/` 全量脚本，并在 `data_table/migration/` 新增增量脚本后手工执行
