# ghost-web-frame

全栈基础框架项目。后端 Spring Boot，前端 Vue 3（Vite），数据库 MySQL，鉴权 JWT。不使用 Docker。

---

## 技术栈

| 层 | 选型 | 状态 |
| --- | --- | --- |
| 后端 | Java 17 + Spring Boot 3.5.16 + Maven | 已接入 Web / Validation / Security |
| 前端 | Vue 3 + Vite + Element Plus 2.14 | 登录 / 注册 / 首页、管理后台壳、axios、Pinia、路由守卫已落地。侧栏与后台路由已按 `/me` 的可见菜单过滤 |
| 数据库 | MySQL + MyBatis-Plus 3.5.9 | 已接入。`user`、`api_resource` 已用。`menu`、`menu_api`、`permission_role`、`permission_role_menu`、`user_permission_role` 的全量与增量脚本已入库，需手工执行 |
| 鉴权 | JWT（jjwt 0.12.6）+ Spring Security | 已接入登录态与接口级校验。`SUPER_ADMIN` 跳过接口授权 |
| 接口文档 | knife4j 4.5.0 + springdoc-openapi 2.7.0 | 已接入 |
| 工具库 | Hutool 5.8.47、Lombok | 已引入 |
| 容器化 | 无 | 按约定不加 Docker |

---

## 当前目录结构

```text
ghost-web-frame/
├── AGENTS.md
├── README.md
├── .gitattributes / .gitignore
├── ghost-frame-backend/
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd / .mvn/（已入库）
│   ├── apifox/
│   │   └── ghost_frame.apifox.json        # 唯一的 Apifox 导入文件，规范见下文
│   ├── data_table/                        # 表结构脚本（规范见该目录 README.md）
│   │   ├── README.md
│   │   ├── schema/
│   │   │   ├── user.sql                   # user 表全量建表
│   │   │   ├── api_resource.sql           # api_resource 表全量建表
│   │   │   ├── menu.sql                   # menu 表全量建表
│   │   │   ├── menu_api.sql               # menu_api 表全量建表
│   │   │   ├── permission_role.sql        # permission_role 表全量建表
│   │   │   ├── permission_role_menu.sql   # permission_role_menu 表全量建表
│   │   │   └── user_permission_role.sql   # user_permission_role 表全量建表
│   │   └── migration/
│   │       ├── 2026/11/06/user_add_remark.sql   # 首个增量脚本实例
│   │       └── 2026/12/01/                  # create_menu、create_menu_api、create_permission_role、create_permission_role_menu、create_user_permission_role
│   └── src/
│       ├── main/java/com/ghost/frame/
│       │   ├── GhostFrameBackendApplication.java   # 无 @MapperScan，靠 @Mapper 自动扫描
│       │   ├── common/                    # 框架级横切能力
│       │   │   ├── MyMetaObjectHandler.java
│       │   │   └── throwable/
│       │   │       ├── GlobalExceptionHandler.java
│       │   │       ├── enums/{ErrorCode, BaseErrorCode}.java
│       │   │       └── exception/BusinessException.java
│       │   ├── config/
│       │   │   ├── OpenApiConfig.java     # knife4j / springdoc，全局 Bearer
│       │   │   └── MybatisPlusConfig.java # MySQL 分页插件
│       │   ├── security/
│       │   │   ├── SecurityConfig.java    # 过滤链 + CORS + 401 统一体
│       │   │   ├── JwtAuthenticationFilter.java   # 只接受 access token
│       │   │   ├── ApiPermissionFilter.java       # JWT 之后做接口级校验
│       │   │   ├── ApiPermissionService.java      # 每次现查用户、资源与授权
│       │   │   ├── ApiResourceMatcher.java        # PathPatternParser 匹配 path
│       │   │   ├── enums/PermissionErrorCode.java # 403 / 404 / 410
│       │   │   └── JwtUtil.java           # access / refresh，用 tokenType 区分
│       │   ├── utils/
│       │   │   └── ApiResourceScannerUtil.java    # 只读扫描容器路由，不持久化
│       │   └── modules/                   # 按业务模块分包
│       │       ├── common/                # 模块间共享
│       │       │   ├── controller/BaseController.java   # getUserId()
│       │       │   ├── entity/BaseEntity.java           # 公共字段 + deleted + remark
│       │       │   ├── entity/Response.java             # 统一响应 code / message / data
│       │       │   ├── entity/PageResult.java           # 分页结果
│       │       │   └── enums/DeleteFlag.java
│       │       ├── user/                  # 用户与鉴权
│       │       │   ├── controller/LoginRegisterController.java
│       │       │   ├── controller/UserController.java   # page、get、add、update、delete
│       │       │   ├── service/UserService.java (+ impl/UserServiceImpl.java)
│       │       │   ├── entity/{User, UserPermissionRole}.java
│       │       │   ├── mapper/{UserMapper, UserPermissionRoleMapper}.java   # @Mapper
│       │       │   ├── dto/{LoginRequestDTO, RegisterRequestDTO, RefreshRequestDTO,
│       │       │   │       UserPageDTO, NewUserDTO, UserBindRoleDTO}.java
│       │       │   ├── vo/{LoginRequestVO, CurrentUserVO, CurrentUserRoleVO,
│       │       │   │       CurrentUserMenuVO, UserPageVO, UserVO}.java
│       │       │   └── enums/{UserRole, UserStatus, UserErrorCode}.java
│       │       ├── api/                   # 接口资源池（阶段 7 第一块）
│       │           ├── controller/ApiResourceController.java
│       │           ├── service/ApiResourceService.java (+ impl/ApiResourceServiceImpl.java)
│       │           ├── entity/ApiResource.java
│       │           ├── mapper/ApiResourceMapper.java     # @Mapper
│       │           ├── dto/{ApiResourceApplyDTO, ApiResourcePageDTO}.java
│       │           ├── vo/{ApiResourceDiffVO, ApiResourceDiffItemVO,
│       │           │       ApiResourceApplyResultVO, FieldChangeVO}.java
│       │           └── enums/{ApiResourceStatus, ApiResourceDiffType, ApiResourceErrorCode}.java
│       │       ├── menu/                  # 菜单（阶段 7b）
│       │       │   ├── controller/MenuController.java   # list、save、getById、update、delete、getMenuApis、bindApi、unbindApi
│       │       │   ├── service/MenuService.java (+ impl/MenuServiceImpl.java)
│       │       │   ├── entity/{Menu, MenuApi}.java
│       │       │   ├── mapper/{MenuMapper, MenuApiMapper}.java   # @Mapper
│       │       │   ├── dto/MenuBindingApiDTO.java
│       │       │   ├── vo/{MenuApisVO, ApiResourceVO}.java
│       │       │   └── enums/{MenuType, MenuStatus, MenuErrorCode}.java
│       │       └── permission/            # 权限角色（阶段 7b）
│       │           ├── controller/PermissionRoleController.java  # page、save、getById、delete
│       │           ├── service/PermissionRoleService.java (+ impl)
│       │           ├── entity/{PermissionRole, PermissionRoleMenu}.java
│       │           ├── mapper/{PermissionRoleMapper, PermissionRoleMenuMapper}.java
│       │           ├── dto/{PermissionRolePageDTO, PermissionRoleAndMenuDTO,
│       │           │       RoleBindMenuDTO}.java
│       │           ├── vo/{RoleMenuVO, BindMenuVO}.java
│       │           └── enums/{PermissionRoleStatus, PermissionRoleErrorCode}.java
│       ├── main/resources/
│       │   ├── application.yml            # profile=local、api: /ghost、端口 10560
│       │   ├── application-local.yml      # 本机私有（不入库）
│       │   ├── application-local.yml.example
│       │   ├── config/application-knife4j.yml
│       │   └── com/ghost/frame/modules/{user,api,menu,permission}/mapper/*.xml  # 已与接口同包
│       └── test/java/com/ghost/frame/
│           ├── GhostFrameBackendApplicationTest.java   # 注意文件名无 s
│           ├── ApiResourceScannerTest.java             # @SpringBootTest，需连库
│           ├── modules/UserServiceImplTest.java        # 纯 Mockito，不连库
│           └── security/{ApiResourceMatcherTest, ApiPermissionServiceTest,
│                         ApiPermissionFilterTest}.java # 不连库
└── ghost-frame-frontend/
    ├── package.json / package-lock.json   # vue 3.5 / vite 8 / vue-router 4.6 / pinia 4.1 / axios 1.20
    ├── vite.config.js                     # 代理 /ghost → localhost:10560，port 5187；Element Plus 按需导入
    ├── index.html
    ├── public/favicon.svg、public/icons.svg
    └── src/
        ├── main.js / App.vue / style.css
        ├── api/request.js                 # axios + Bearer + 解包；401 或过期时先刷新再重放。code=500 的框架原文不直接提示
        ├── api/auth.js                    # login / register / getMe / logout
        ├── api/admin/system/user.js       # pageUsers / getUser / addUser / updateUser / deleteUser
        ├── api/admin/system/menu.js       # listMenus / getMenu / saveMenu / updateMenu / deleteMenu / getMenuApis / bindMenuApi / unbindMenuApi
        ├── api/admin/system/api-resource.js  # scanDiff / applyDiff / listResources
        ├── api/admin/system/role.js       # pagePermissionRoles / getPermissionRole / savePermissionRole / deletePermissionRole
        ├── components/PasswordInput.vue
        ├── components/AdminSideMenu.vue  # 按可见菜单递归渲染侧栏，按钮不进侧栏
        ├── constants/userRole.js         # UserRole 枚举名 → 中文，首页与后台共用
        ├── constants/admin/system/user.js # UserStatus 枚举名 → 中文
        ├── constants/admin/system/menu.js # 菜单类型、状态中文
        ├── constants/admin/system/api-resource.js  # 接口状态、差异字段中文
        ├── constants/admin/system/role.js # 权限角色状态中文
        ├── layouts/AdminLayout.vue       # 管理后台顶栏、按 menuList 渲染侧栏、返回前台、登出
        ├── router/index.js                # / /login /register /admin + beforeEach，后台路由按页面权限过滤
        ├── stores/user.js                 # token 持久化、login / register / fetchMe / logout，以及 menuList 与页面权限
        └── views/
            ├── HomeView.vue
            ├── login/{LoginView, RegisterView}.vue
            └── admin/                         # 与侧栏菜单同层，见「前端代码规范 / 目录」
                ├── DashboardView.vue          # 首页
                └── system/                    # 系统管理
                    ├── user/UserPageView.vue
                    ├── role/RolePageView.vue
                    ├── menu/MenuPageView.vue
                    └── api-resource/ApiResourceView.vue
```

access token 键名 `ghost-token`，refresh token 键名 `ghost-refresh-token`，都在 `localStorage`。

---

## 包结构约定（2026-11-09 起）

**已从「按层分包」重构为「按业务模块分包」。** 早期在 `modules/` 下直接放 `controller/`、`service/`、`entity/` 等层目录，现改为先按业务模块分，模块内再按层分：

```text
com.ghost.frame
├── common/      # 框架级横切：MyMetaObjectHandler、全局异常
│   └── throwable/{GlobalExceptionHandler, enums/{ErrorCode, BaseErrorCode}, exception/BusinessException}
├── config/      # OpenApiConfig、MybatisPlusConfig
├── security/    # SecurityConfig、JWT 过滤器、接口权限过滤器、JwtUtil
├── utils/       # 与 Spring 容器协作的工具组件
└── modules/
    ├── common/  # 跨模块共享的基类与枚举
    │   ├── controller/BaseController    # getUserId() 取当前登录用户
    │   ├── entity/{BaseEntity, Response, PageResult}
    │   └── enums/DeleteFlag
    ├── user/    # {controller, service(+impl), entity, mapper, dto, vo, enums}
    ├── api/     # {controller, service(+impl), entity, mapper, dto, vo, enums}
    ├── menu/    # 菜单、菜单与接口关联。列表和增删改查，以及功能绑定、解绑
    └── permission/  # 权限角色分页、保存、详情、删除，以及角色与菜单关联。用户与角色在 user 模块
```

新增业务时**在 `modules/` 下新建模块子包**，模块内按层组织，不要把类直接散落在 `modules/` 下。

**注意有两个 `common` 包，职责不同，不要混用：**

| 包 | 放什么 |
| --- | --- |
| `com.ghost.frame.common` | 框架级：异常体系、自动填充 |
| `com.ghost.frame.modules.common` | 业务级：`Response`、`PageResult`、实体基类、控制器基类、业务枚举 |

API 统一前缀：`/ghost/**`，由 `${api}` 配置注入。

---

## Mapper 扫描方式（2026-11-09 起）

启动类**不再有 `@MapperScan`**，改为依赖 MyBatis-Plus 自动配置的 `AutoConfiguredMapperScannerRegistrar`，从 `com.ghost.frame` 递归扫描**带 `@Mapper` 注解的接口**。

- 每个 Mapper 接口**必须标 `@Mapper`**，否则不会被注册成 bean
- 不要再加回不带 `annotationClass` 的 `@MapperScan("com.ghost.frame.modules")`——那会把 `UserService`、`ApiResourceService` 这类业务接口也注册成 `MapperFactoryBean`，导致注入崩溃
- 若确实要用 `@MapperScan`，必须写成 `@MapperScan(basePackages = "com.ghost.frame.modules", annotationClass = Mapper.class)`

**背景**：重构后 Mapper 移到了 `modules.user.mapper` 与 `modules.api.mapper`，而启动类仍写着旧路径 `@MapperScan("com.ghost.frame.modules.mapper")`，扫描落空且会屏蔽 `@Mapper` 自动扫描，启动报 `No qualifying bean of type ApiResourceMapper`。已按上述方式修复。

---

## 后端现状

### 已完成

**框架与鉴权**

- 统一响应体 `Response<T>` + `GlobalExceptionHandler` + `BusinessException`。框架错误码在 `ErrorCode`，用户 / 菜单 / 权限角色 / 接口资源 / 接口权限各有错误码枚举，都实现 `BaseErrorCode`
- Spring Security 过滤链 + `JwtUtil` + `JwtAuthenticationFilter`（Bearer Token 解析）+ `ApiPermissionFilter`（接口级校验）
- `POST /ghost/auth/register`、`POST /ghost/auth/login`（BCrypt，返回 access + refresh token）
- `POST /ghost/auth/refresh`（匿名可访问；只接受 `tokenType=refresh`，换新的 access token）
- `JwtAuthenticationFilter` 只把 `tokenType=access` 的票写入登录态
- `GET /ghost/auth/me`（经 `BaseController.getUserId()` 取 id。返回 `CurrentUserVO`：`id`、`nickname`、`username`、`role`、`roleList`、`menuList`。`roleList` 是已绑定且启用的权限角色。`menuList` 是可见菜单树：`SUPER_ADMIN` 返回全部启用菜单，其他人按启用角色授权并补齐祖先目录）
- `POST /ghost/auth/logout`（只确认登录态，**不吊销 token**）
- CORS 放行 `http://localhost:5187`；未登录走 `authenticationEntryPoint` 返回 401 统一体
- 放行路径为 `/ghost/auth/register`、`/ghost/auth/login`、`/ghost/auth/refresh` 以及文档页。已删除残留 `/test`
- 接口级校验每次现查库，不缓存。`/ghost/auth/me`、`/ghost/auth/logout` 已登录即可。`SUPER_ADMIN` 跳过资源匹配和菜单授权，但仍要求登录且账号可用。`ADMIN` 仍走权限角色
- 未匹配 `api_resource` 返回 `code=404`，匹配到但 `status=REMOVED` 返回 `code=410`，前端提示都是「接口不可用」。无授权返回 `code=403`，「没有访问该接口的权限」。账号禁用返回 `code=403`，「账号已被禁用」
- knife4j 接口文档（springdoc 强制覆盖到 2.7.0 以兼容 Spring Framework 6.2.x）
- Apifox 导入文件只维护 `apifox/ghost_frame.apifox.json`，规范见下文

**数据层**

- MySQL + MyBatis-Plus（逻辑删除 `deleted`、下划线转驼峰、`id-type: auto`）
- `BaseEntity` 承载公共字段：`createdDate` / `createdBy` / `updatedDate` / `updatedBy` / `deleted` / `remark`。`deleted` 与 `remark` 已从 `User` 上移到此基类
- `MyMetaObjectHandler` 自动填充创建/更新的时间与操作人
- 表结构只由 `data_table/` 手工维护（全量 `schema/`、增量 `migration/`）。不使用 Flyway，启动不自动建表或改表
- `UserMapper.xml` 已放到 `resources/com/ghost/frame/modules/user/mapper/`，与 Mapper 接口同包
- `MybatisPlusConfig` 注册 MySQL 分页插件。`GET /ghost/user/page` 用 Query 参数 `UserPageDTO`，返回 `Response<PageResult<UserPageVO>>`。`GET /ghost/api-resource/list` 用 Query 参数 `ApiResourcePageDTO`，返回 `Response<PageResult<ApiResource>>`。`GET /ghost/menu/list` 的 Query 只有 `menuName`，返回 `Response<List<Menu>>`，不是分页

**用户管理（阶段 7b）**

都要登录。`UserPermissionRole` 与 `UserPermissionRoleMapper` 在 `modules.user`。

| 接口 | 作用 |
| --- | --- |
| `GET /ghost/user/page` | Query：`pageNum`、`pageSize`、`username`、`nickname`、`status`。`status` 按枚举等值过滤，空则不过滤。返回 `PageResult<UserPageVO>` |
| `GET /ghost/user/get/{userId}` | 返回 `UserVO`：`id`、`nickName`、`username`、`role`、`status`、`remark`、`userBindRoleDTOList`、`updateTime`、`updateBy`。角色项是 `UserBindRoleDTO`：`roleId`、`roleCode`、`roleName`。用户不存在或已删除时失败 |
| `POST /ghost/user/add` | 请求体 `NewUserDTO`：`nickName`、`username`、`role`、`status`、`remark`、`userBindRoleDTOList`。`nickName`、`username`、`role`、`status` 必填，`username` 长度 5 到 20。密码由后端写成 `123456`。用户名与未删除用户重复时失败。若同名用户已逻辑删除，则恢复该行再绑定角色。成功时 `data` 为「新增成功」 |
| `PUT /ghost/user/update` | 请求体同样是 `NewUserDTO`，必须带 `id`。必填项与新增相同。不改密码。用户名与其他用户重复时失败，含已删除行，避免撞上 `uk_user_username`。按 `userBindRoleDTOList` 差集同步角色，列表为空或未传表示清空。用户当前没有角色时也可以更新。成功时 `data` 为「更新成功」 |
| `DELETE /ghost/user/delete/{id}` | 逻辑删除用户，并物理删除其 `user_permission_role`。不能删除当前登录用户。用户不存在或已删除时失败。成功时 `data` 为「删除成功」 |

**菜单与权限角色（阶段 7b，2026-12-01 起）**

模型已按菜单落地，不再单开「权限点」表。`UserRole` 仍只表示账号类型。

| 表 | 作用 |
| --- | --- |
| `menu` | 菜单。`type`：`DIR` 目录 / `PAGE` 页面 / `BUTTON` 按钮。`parent_id` 空为根。`route_name` 对齐前端路由 `name`，目录和按钮为空。`sort_order` 同级排序，小的在前。`status`：1 启用 / 0 停用。没有图标字段 |
| `menu_api` | 菜单与 `api_resource` 多对多。冗余 `menu_name`、`path`、`method`。唯一键 `menu_id + api_resource_id` |
| `permission_role` | 权限角色。`code` 唯一。`status`：1 启用 / 0 停用 |
| `permission_role_menu` | 角色与菜单多对多。冗余 `role_code`、`menu_name`、`menu_type`、`route_name` |
| `user_permission_role` | 用户与权限角色多对多。冗余 `username`、`role_code`、`role_name` |

已有接口，都要登录：

| 接口 | 作用 |
| --- | --- |
| `GET /ghost/menu/list` | Query 只有 `menuName`。返回 `List<Menu>`，按 `updated_date` 倒序。JSON 里 `type` 为 `DIR` / `PAGE` / `BUTTON`，`status` 为 `ENABLED` / `DISABLED` |
| `POST /ghost/menu/save` | 请求体是 `Menu`。`name`、`type`、`status` 必填。同一父节点下名称不能重复。成功时 `data` 为「添加菜单成功」 |
| `GET /ghost/menu/getById/{id}` | 按主键取一条菜单 |
| `PUT /ghost/menu/update` | 请求体是 `Menu`。成功时 `data` 为「更新菜单成功」。更新后同步 `menu_api.menu_name` 和 `permission_role_menu` 的 `menu_name`、`menu_type`、`route_name` |
| `DELETE /ghost/menu/delete/{id}` | 有子菜单时失败。成功时 `data` 为「删除菜单成功」。删除是逻辑删除，并物理删除该菜单的 `menu_api` 和 `permission_role_menu` |
| `GET /ghost/menu/getMenuApis/{id}` | 按菜单取已绑定、未绑定功能。返回 `MenuApisVO`：`menuId`、`menuName`、`menuBindingApis`、`menuNotBindingApis`。列表项是 `ApiResourceVO`（`id`、`path`、`method`、`module`、`summary`） |
| `POST /ghost/menu/bindApi` | 请求体 `MenuBindingApiDTO`：`menuId`、`menuName`、`apiId`、`path`、`method`。成功时 `data` 为「绑定功能成功」。已存在且 `deleted=0` 时失败。若旧行 `deleted=1`，恢复该行 |
| `DELETE /ghost/menu/unbindApi` | 请求体同样是 `MenuBindingApiDTO`，实际按 `menuId`、`apiId` 解绑。成功时 `data` 为「解绑成功」或「功能接口已解绑」。解绑是物理删除 `menu_api` 行 |

权限角色都要登录。`permission_role_menu` 的增删走物理删除，不改 `deleted`。用户的分页、详情、新增、更新、删除已有接口，并已写入 Apifox「用户管理」。运行时改归属后，接口校验每次现查库，下一次请求即可生效。`page`、`save`、`getById`、`delete` 已写入 Apifox「权限角色管理」。`getMenuApis`、`bindApi`、`unbindApi` 已写入 Apifox「菜单管理」。

| 接口 | 作用 |
| --- | --- |
| `GET /ghost/permission-role/page` | Query：`pageNum`、`pageSize`、`roleName`。`roleName` 按 `name` 模糊查。返回 `PageResult<PermissionRole>`，按 `updated_date` 倒序。`status` 为 `ENABLED` / `DISABLED` |
| `POST /ghost/permission-role/save` | 请求体 `PermissionRoleAndMenuDTO`：`roleId`、`roleName`、`roleCode`、`status`、`remark`、`roleBindMenuDTOList`。无 `roleId` 为新增，成功时 `data` 为「新增成功」；有 `roleId` 为更新，成功时 `data` 为「更新成功」。菜单项是 `RoleBindMenuDTO`：`menuId`、`menuName`、`menuType`、`routeName`。名称或编码与未删除角色重复时失败。更新时编码查重用 `roleCode`。菜单列表为空或未传时，新增不写关联，更新清空该角色菜单。更新后同步 `permission_role_menu.role_code` 和 `user_permission_role` 的 `role_code`、`role_name`。更新时按菜单差集同步：请求里没有的关联物理删除，两边都有的不改，多出来的插入 |
| `GET /ghost/permission-role/getById/{id}` | 返回 `RoleMenuVO`：`id`、`name`、`code`、`status`、`remark`、`bindMenuVOList`。菜单项是 `BindMenuVO`：`id`（菜单 ID）、`name`、`type`、`routeName`。角色不存在时失败 |
| `DELETE /ghost/permission-role/delete/{id}` | 按主键物理删除角色，并物理删除 `permission_role_menu` 和 `user_permission_role`。成功时 `data` 为「删除成功」 |

**接口资源池（阶段 7 第一块，2026-11-09）**

三段式流程，**扫描只读、入库需人工确认**：

| 接口 | 作用 |
| --- | --- |
| `POST /ghost/api-resource/scan-diff` | 扫描容器路由并与表比对，返回新增/修改/删除三类差异，**不写库** |
| `POST /ghost/api-resource/apply` | 提交人工勾选的差异，**唯一写入口** |
| `GET /ghost/api-resource/list` | 分页查询已入库接口。Query：`pageNum`、`pageSize`、`path`、`method`、`module`。返回 `PageResult` |

- `ApiResourceScannerUtil` 通过 `applicationContext.getBean("requestMappingHandlerMapping", ...)` 按名取 bean 读路由。必须按名取：springdoc 也注册了 `springDocHandlerMapping`，按类型注入会 `NoUniqueBeanDefinitionException`
- 只收录 `${api}` 前缀下的路由，`/v3/api-docs`、`/doc.html`、`/webjars`、`/error` 等框架端点自动排除
- `module` 取控制器类上的 `@Tag.name`（`@Tag` 是 `@Repeatable`，必须用 `getAnnotationsByType`，用 `getAnnotation` 在多个标注时会返回 null）；`summary` 取方法上的 `@Operation.summary`
- 唯一键为 `path + "|" + method`，与 `uk_ar_path_method` 一致
- 差异比对只覆盖 `module` / `summary` / `handler` / `status` 四个字段；**`remark` 是人工维护的，不参与比对也不被覆盖**（`updateById` 走 `NOT_NULL` 策略，patch 对象不 set 该字段即保留原值）
- 「删除」只置 `status=0`（`REMOVED`），**不置 `deleted`、不物理删除**——后续权限表要按 `id` 引用这张表，真删会造成孤儿引用，且管理员再也看不到失效的权限点
- `apply` 对每条重新查库校验（新增查重、更新查 id 存在性），冲突计入 `skipped` 而非抛异常，避免扫描到应用之间的并发脏写
- 存的是**路径 pattern**（如 `/ghost/user/{id}`），不是字面路径。后续权限校验必须用 `PathPatternParser` 匹配，不能用字符串相等

**测试**

- `UserServiceImplTest`：`@ExtendWith(MockitoExtension.class)`，mock `UserMapper` / `PasswordEncoder` / `JwtUtil`，覆盖重复用户名注册、密码错误、登录成功签发 token。**不连库**
- `ApiResourceMatcherTest`、`ApiPermissionServiceTest`、`ApiPermissionFilterTest`：覆盖路径 pattern 匹配、未匹配 / 已移除分码同文案、无授权、`SUPER_ADMIN` 跳过、`/me` 与 `/logout` 只要求登录。**不连库**
- `ApiResourceScannerTest`：`@SpringBootTest`，会启动完整上下文，**需要可用的 MySQL**
- `GhostFrameBackendApplicationTest`：上下文加载测试（文件名无 `s`）

### 尚未实现

- **服务端 token 吊销**：登出不使已签发的票失效，两张票在各自过期前仍可用
- 前端工程化：无 ESLint / Prettier、无前端单元测试。UI 已选用 Element Plus。管理后台已有首页、用户管理、角色管理、菜单管理、功能管理。侧栏和后台路由已按可见页面过滤，页面上的新增、编辑、删除等按钮尚未按 `BUTTON` 菜单显隐

---

## 前端现状（ghost-frame-frontend）

**2026-11-27**：在阶段 5 的登录闭环上加了 Element Plus 和管理后台壳。开发端口改为 **5187**，与后端 CORS 一致。

- 依赖：`vue ^3.5.44`、`vue-router ^4.6.4`、`pinia ^4.1.0`、`axios ^1.20.0`、`element-plus ^2.14.8`、`@element-plus/icons-vue ^2.3.2`。devDeps：`vite ^8.3.4`、`@vitejs/plugin-vue ^6.0.10`、`unplugin-auto-import`、`unplugin-vue-components`。scripts 只有 `dev` / `build` / `preview`
- `vite.config.js` 代理 `/ghost` → `http://localhost:10560`，`host: true`、`port: 5187`。Element Plus 按需自动导入，模板里直接写 `el-*`
- `App.vue` 用 `el-config-provider` 包一层中文 locale，内部仍是 `<router-view />`。没有 `app.use(ElementPlus)`
- Vite 默认模板已清理（`HelloWorld.vue`、`assets/{hero.png, vite.svg, vue.svg}`）

| 文件 | 当前状态 |
| --- | --- |
| `src/main.js` | `createApp(App).use(pinia).use(router).mount('#app')`，Pinia 在 Router 之前 |
| `src/api/request.js` | `baseURL: '/ghost'`；带 `Authorization: Bearer`；业务码 200 解包 `data`。本地 access token 的 `exp` 已过、或接口返回 401，且存在 `ghost-refresh-token` 时，先调 `POST /auth/refresh` 再重放原请求。`skipAuthRedirect` 只禁止跳登录页。业务失败用 `Response.message`。`code` 为 500 且 `message` 是框架原文时：唯一键冲突提示「数据已存在」，校验原文里的 `default message` 抽出来提示，其余提示「服务器错误」 |
| `src/api/auth.js` | `login` / `register` / `getMe` / `logout` |
| `src/api/admin/system/user.js` | `pageUsers` / `getUser` / `addUser` / `updateUser` / `deleteUser`。新增走 `POST /user/add`，更新走 `PUT /user/update`，删除走 `DELETE /user/delete/{id}` |
| `src/api/admin/system/menu.js` | `listMenus` / `getMenu` / `saveMenu` / `updateMenu` / `deleteMenu` / `getMenuApis` / `bindMenuApi` / `unbindMenuApi`。解绑是 `DELETE`，请求体放在 `data` |
| `src/api/admin/system/api-resource.js` | `scanDiff` / `applyDiff` / `listResources`（列表走 Query 分页） |
| `src/api/admin/system/role.js` | `pagePermissionRoles` / `getPermissionRole` / `savePermissionRole` / `deletePermissionRole`。保存走 `POST /permission-role/save` |
| `src/stores/user.js` | 两张票写入 `localStorage`；`login`、`register` 写入用户信息；`fetchMe` 合并 `/me` 的 `roleList`、`menuList`；`hasAdminAccess` 看是否有可见页面；`canAccessAdminRoute` 按页面 `routeName` 判断；`logout` 先调接口，无论成败都清本地 |
| `src/router/index.js` | `/`、`/login`、`/register`、`/admin`。`beforeEach`：无 token 去登录；目标是首页时不带 `redirect`，避免有后台权限的人登录后被送回首页。已登录再进登录/注册时，有后台页面权限去 `/admin`，其余回首页。进入 `/admin` 时没有可见页面则回首页；目标页面不在 `menuList` 里则落到第一个有权限的后台页 |
| `src/components/PasswordInput.vue` | `toggleVisible` 在明文和圆点间切换，按钮为眼睛图标 |
| `src/views/login/LoginView.vue` | 密码框用 `PasswordInput`；用户名框回车聚焦密码框；校验与登录失败显示在对应输入框下方。成功后优先按 `redirect` 回跳，否则有后台页面权限进 `/admin`，其余回首页 |
| `src/views/login/RegisterView.vue` | 字段顺序：昵称、用户名、密码、确认密码。两个密码框用 `PasswordInput`；校验与 `RegisterRequestDTO` 对齐；成功后自动登录 |
| `src/constants/userRole.js` | `roleLabel` 把 `USER` / `ADMIN` / `SUPER_ADMIN` 转成中文。首页与管理后台共用 |
| `src/views/HomeView.vue` | 展示昵称、用户名、角色、权限角色；无 `userInfo`、没有 `menuList` 或 access token 已过期时调 `fetchMe`，并按 `exp` 定时再拉一次以触发刷新；有后台页面权限才显示进入管理后台；登出后回 `/login` |
| `src/components/AdminSideMenu.vue` | 按传入菜单树渲染目录和页面。按钮不进侧栏。页面用 `routeName` 解析路径，旧数据里的路径也能对上 |
| `src/layouts/AdminLayout.vue` | 顶栏：折叠按钮、品牌、返回前台、用户菜单。`handleCommand` 只在 `logout` 时清登录态并去 `/login`。侧栏来自 `/me` 的 `menuList`，会跳过名为「根目录」「管理后台」的单层包装目录，并去掉空目录。宽度 ≤ 768px 时默认收起，宽屏默认展开 |
| `src/views/admin/DashboardView.vue` | `/admin` 默认页。页头「首页」加通栏个人信息（昵称、用户名、角色标签、权限角色）。没有 `userInfo` 或没有 `menuList` 时拉 `/me`，失败则登出并回登录页 |
| `src/views/admin/system/user/UserPageView.vue` | `/admin/users`。无页头标题。用户名、昵称、状态筛选，分页列表。查询失败时清空列表并提示。可新增、编辑、查看详情、删除。新增和编辑共用弹窗：左侧昵称、用户名、账户、状态、备注，右侧勾选权限角色。新增初始密码为 `123456`。编辑先调 `GET /user/get/{userId}` 回填备注和已绑定角色。删除前确认，不能删除当前登录用户 |
| `src/views/admin/system/menu/MenuPageView.vue` | `/admin/menus`。无页头标题。先拉完整 `GET /menu/list`，再在前端按名称过滤并保留祖先，按 `parentId` 组成树，默认展开。父菜单可选目录、页面和按钮，选项显示上级路径。新增默认类型是目录。可编辑、添加下级、删除。功能弹窗分已绑定、未绑定两表；未绑定可绑定，已绑定可解绑，成功后重新拉 `GET /menu/getMenuApis/{id}` |
| `src/views/admin/system/role/RolePageView.vue` | `/admin/roles`，路由名 `admin-roles`。无页头标题。按角色名称分页。新增、编辑共用弹窗：左侧名称、编码、状态、备注，右侧菜单树。树来自 `GET /menu/list`，按 `parentId` 组成并默认展开。保存提交 `PermissionRoleAndMenuDTO`。编辑先调 `GET /permission-role/getById/{id}`，用 `bindMenuVOList` 勾选已授权的叶子菜单 |
| `src/views/admin/system/api-resource/ApiResourceView.vue` | `/admin/api-resources`。无页头标题。路径、方法、模块筛选，分页表（方法、路径、模块、说明、状态）。「扫描接口」在筛选栏下方，差异弹窗分新增 / 修改 / 删除三区勾选后保存 |

`ghost-frame-frontend/README.md` 仍是 Vite 默认模板，未定制。

能否进入管理后台看 `/me` 返回的可见页面，不看账号类型 `ADMIN`。`SUPER_ADMIN` 跳过后端接口授权，并拿到全部启用菜单。`ADMIN` 与 `USER` 走权限角色。侧栏和后台路由已按可见页面过滤。页面按钮尚未按 `BUTTON` 菜单显隐。

---

## 前端代码规范（2026-11-27 起）

按当前仓库已经形成的习惯收束。新代码照此写，不顺手全库格式化。

### 技术边界

- Vue 3 `<script setup>`，JavaScript，不引入 TypeScript。
- 新页面用 Element Plus。组件按需自动导入，模板里写 `el-*`，不要 `app.use(ElementPlus)`。图标从 `@element-plus/icons-vue` 按名引入。
- 登录、注册现在的原生表单先留着。管理后台和以后的新页面不再混用原生 `button` 和手写输入框。
- 请求只走 `src/api/request.js`，页面和 store 不直接使用 `axios`。接口按模块放在 `src/api/`，例如 `auth.js`。
- 登录态只通过 `src/stores/user.js` 读写。新代码不要在组件里直接动 `localStorage`。

### 目录

- `api/` 请求，`stores/` Pinia，`router/` 路由，`layouts/` 只放壳，`views/` 按路由分（`login/`、`admin/`），`components/` 可复用组件，`constants/` 枚举文案。
- 管理后台页面目录与侧栏菜单同层。侧栏顶层的一项（如首页）直接放在 `views/admin/`。有子菜单的分组先建一级目录，每个菜单项再单独建一个目录，页面文件放进该项目录，不要把多个菜单页平铺在同一层。目录名用英文，与菜单中文对应，例如：

```text
views/admin/
├── DashboardView.vue                 # 首页
└── system/                           # 系统管理
    ├── user/UserPageView.vue         # 用户管理
    ├── role/RolePageView.vue         # 角色管理
    ├── menu/MenuPageView.vue         # 菜单管理
    └── api-resource/ApiResourceView.vue  # 功能管理
```

后台页面对应的请求和文案与 `views` 同层：`src/api/admin/system/`、`src/constants/admin/system/`。登录请求仍在 `src/api/auth.js`，角色文案仍在 `src/constants/userRole.js`。

- 一个 `.vue` 文件只放一个组件。组件文件 PascalCase。路由页面放 `views`，不要把页面塞进 `components`。
- 还没有第二处复用前，不新建 `composables/`、`utils/`。

### 格式

- 新代码：2 空格、单引号、不加分号、一行一条语句。Vue 单文件和 `vite.config.js` 已经是 2 空格。
- `router/index.js`、`stores/user.js`、`api/request.js` 仍是 4 空格，`request.js` 还用了双引号和分号。改到哪个文件，哪个文件再对齐，不要为对齐单独开一次全库格式化。
- `<script setup>` 顺序：依赖 import、本地常量、`useRoute` / `useRouter` / store、`ref` 与 `computed`、函数、生命周期。

### 页面与样式

- 页面样式 `scoped`。管理后台颜色用 Element Plus 的 `var(--el-*)`，不把管理端规则写进 `style.css`。`style.css` 只留全站 reset 和登录注册共用类。
- 路由必须有 `name`。公开页用 `meta.public`。管理子路由挂在 `/admin` 下面，继续懒加载。
- 后端枚举名（`USER`、`ADMIN`）不直接展示。中文映射只放 `constants/`，例如 `userRole.js` 的 `roleLabel`。
- 注释只解释非显而易见的原因（例如为什么首页登录跳转不带 `redirect`）。不写复述代码的注释。

### 工程化（尚未接入）

- 以后用 ESLint（`plugin:vue/vue3-recommended`）加 Prettier，规则与上面的 2 空格、单引号、无分号对齐，再补 `npm run lint`。单独一次接上，不要和页面改动混在一起。
- `ghost-frame-frontend/README.md` 仍是 Vite 默认模板。根 `README.md` 的「前端」一节是给开发者看的入口。

---

## 开发阶段与进度

| 阶段 | 内容 | 状态 |
| --- | --- | --- |
| 0 | 仓库结构、根 `.gitignore`、git 仓库 | 已完成 |
| 1 | 后端空壳：统一响应、异常 | 已完成 |
| 2 | MySQL + MyBatis-Plus + `user` 表 | 已完成 |
| 3 | JWT 鉴权：注册 / 登录 / `/me` | 已完成 |
| 4 | 前端 Vite 壳 + axios 代理 | 已完成 |
| 5 | 前端登录页 + 路由守卫 + 联调 | 已完成（2026-10-24 验收） |
| 6 | 登出与刷新 Token、测试、日志、仓库补齐 | 已完成（2026-11-06 验收）。Token 刷新链路、`mvn test` 实测通过。表结构后改为 `data_table/` 手工维护 |
| **7a** | **按业务模块重构分包 + 接口资源池** | **代码已落地，未单独验收**。分包、扫描/比对/应用、去掉 `@MapperScan`、Mapper XML 同包、移除 Flyway 均已完成。2026-11-27 另增用户分页。2026-11-30 `GET /api-resource/list` 改为分页，功能管理页接上筛选与分页 |
| **7b** | **菜单 + 权限角色** | **已完成（2026-12-23）**。五张表已入库。菜单有列表、新增、详情、修改、删除。菜单功能有查询、绑定、解绑，管理后台功能弹窗已接上。`menu` 已去掉 `icon`。权限角色有分页、保存、详情、删除，保存同时维护角色菜单；管理后台有角色管理页。用户有分页、详情、新增、更新、删除，保存同时维护用户角色；管理后台用户页可新增、编辑、查看、删除 |
| **7c** | **接口级校验过滤器 + `SecurityConfig` 放行收紧** | **代码已落地（2026-12-23）**。JWT 之后按 `api_resource` 与权限角色校验。每次现查库。`SUPER_ADMIN` 跳过授权。未匹配与已移除对前端同一句提示，业务码分别为 404 与 410。放行已收紧，已删 `/test` |
| **7d** | **前端权限：拉取权限集合、路由与菜单过滤** | **代码已落地（2026-12-25）**。`/me` 返回 `roleList`、`menuList`。登录后拉取可见菜单，侧栏按菜单树渲染，后台路由按页面 `routeName` 过滤。页面按钮尚未按 `BUTTON` 菜单显隐 |

进度以本表为准。不要再引用 2026-11-09 的工作区清单或提交号。

---

## 已知问题与约束（改动前必读）

### A. 重构遗留

1. **`mapper-locations` 已改为斜杠通配** `classpath*:com/ghost/frame/modules/**/mapper/*.xml`。`UserMapper.xml` 与接口同包。

2. **不再使用 Flyway。** 空库启动不会建表。新环境需手工执行 `data_table/schema/` 下的全量脚本：`user.sql`、`api_resource.sql`、`menu.sql`、`menu_api.sql`、`permission_role.sql`、`permission_role_menu.sql`、`user_permission_role.sql`。已有库执行 `data_table/migration/` 中尚未跑过的增量。库里残留的 `flyway_schema_history` 可手工删除，应用不再读写它。

3. **`data_table/README.md` 的公共字段表已对齐 `BaseEntity`（含 `remark`）。** 目录示例已列出当前 `schema/` 下的全量脚本。

### B. 既有约定与隐患

5. **`${api}` 占位符必须解析成功**：控制器用 `@RequestMapping("${api}/auth")`、`@RequestMapping("${api}/api-resource")`，**统一前缀 `/ghost`**。`application.yml` 与 `application-local.yml` 都定义了 `api: /ghost`，改前缀两处必须同步。
6. **`@RequestMapping` 不要在 `${api}` 前再加斜杠**：写成 `/${api}` 会拼出双斜杠。
7. **数据库名为 `silly_ghost_frame`**（不是早期建议的 `ghost_frame`）。建表与改表只通过 `data_table/` 手工执行。
8. **access token 有效期 6 小时**（`jwt.expiration-ms: 21600000`，`application.yml` 注释写作「半天」），**refresh token 7 天**（`jwt.refresh-expiration-ms: 604800000`）。Secret 从 `application-local.yml` 的 `jwt.jwt-secret` 注入，不入库。两种票用 claim `tokenType` 区分。
9. **后端端口 10560**（`server.port`），不是 8080。`vite.config.js` 代理 target 已是 `http://localhost:10560`，两处必须一起改。前端 dev 端口 **5187**，`application.yml` 的 `allowed-origin` 只放行 `http://localhost:5187`。改端口时这两处一起改。
10. **不要把 `application-local.yml` 提交进去**（`.gitignore` 第 36 行 `**/application-local.yml` 已覆盖，仓库只留 `.example`）。`.idea/` 也已被根 `.gitignore` 第 11 行忽略。
11. **`UserRole` 区分账号类型。** `USER` 与 `ADMIN` 的接口授权走权限角色。`SUPER_ADMIN` 跳过接口授权，但仍要登录且账号可用。**不要用 `@PreAuthorize` 或 `hasRole`** 把角色绑到接口上（全后端已无这类注解，别加回去）。
12. **公开注册固定为 `UserRole.USER`**。`RegisterRequestDTO` 里不要加 `role`。
13. **登出不等于失效**：JWT 无状态，登出后已签发的 access token 在过期前仍能调通受保护接口。当前验收口径是「前端清掉本地 token、后续请求不再带 Authorization」。做服务端吊销前，不要在文档或注释里声称登出已使 token 失效。
14. **`api_resource` 表不要用 `deleted` 表达接口生命周期**。唯一索引 `uk_ar_path_method` 与逻辑删除会打架：某行被置 `deleted=1` 后仍占着唯一索引，下次扫到相同 path+method 想插入就撞索引。约定是生命周期一律用 `status`（1-存在 / 0-已移除），`deleted` 仅为对齐 `BaseEntity` 而存在，扫描与应用流程都不置它为 1。
15. **`SecurityConfig` 放行已收紧**为 `${api}/auth/register`、`${api}/auth/login`、`${api}/auth/refresh` 以及文档页，并已删除 `/test`。

### C. 代码风格

16. **`UserServiceImpl`、`ApiResourceServiceImpl`、`MenuServiceImpl` 存在重复依赖**：都 `extends ServiceImpl<XxxMapper, XxxEntity>`（父类已持有 `baseMapper`），又额外注入了同一个 Mapper。功能正常，可直接用父类的 `getBaseMapper()` 去掉冗余字段。
17. **`@RequiredArgsConstructor` 与 `@Value` 的配合**：`ApiResourceScannerUtil` 的 `apiPrefix` 字段刻意**不加 `final`**。加了它会变成构造器参数，而 Lombok 默认不把字段上的 `@Value` 复制到构造器参数，结果占位符不解析、启动报 `Could not resolve placeholder 'api'`。
18. **`@Qualifier` 在 `@RequiredArgsConstructor` 下默认失效**：Lombok 不会把它复制到构造器参数。若要用，需在 `ghost-frame-backend/` 根加 `lombok.config`：`lombok.copyableAnnotations += org.springframework.beans.factory.annotation.Qualifier`。目前项目未加该文件，按名取 bean 的写法不依赖它。
19. **菜单名称筛选、业务异常和 `menu_api` 再绑定已按当前代码处理。** `selectListMenu` 按 `name` 模糊查。业务失败走 `BusinessException`。框架错误码在 `ErrorCode`，模块错误码分别在 `UserErrorCode`、`MenuErrorCode`、`PermissionRoleErrorCode`、`ApiResourceErrorCode`，接口权限错误码在 `PermissionErrorCode`，都实现 `BaseErrorCode`。解绑是物理删除 `menu_api`。若库里仍有 `deleted=1` 的旧行，再绑定会恢复该行，避免撞上 `uk_ma_menu_api`。

---

## 接口文档规范与 Apifox 文件（2026-11-27 起）

knife4j / springdoc 看代码上的注解。Apifox 只维护一份导入文件：`ghost-frame-backend/apifox/ghost_frame.apifox.json`。不要再拆 `json-schema/`，也不要加生成脚本。改接口、请求体或响应体时，注解和这份文件一起改。

### 代码

- 控制器类用 `@Tag(name, description)`，方法用 `@Operation(summary)`。补充约束写在 `description`，不要另起一套命名。
- 请求用 `*RequestDTO` / `*DTO`，响应用 `*VO`。类和每个字段都写 `@Schema(description = "...")`，说明与字段注释一致。
- 统一响应是 `Response<T>`：`code`、`message`、`data`。成功时 `code = 200`，`message = 运行成功`。
- 会出现在 JSON 里的公共字段也要有 `@Schema`，包括 `BaseEntity`、`PageResult`。
- 枚举在 JSON 里是枚举名（如 `USER`、`NORMAL`、`EXISTS`），不是库里的 code。枚举类用 `@Schema` 写明每个名字的含义。
- GET 的查询对象用 `@ParameterObject`，按 Query 传，不要写成 JSON Body。`GET /ghost/user/page` 的参数是 `UserPageDTO`，`GET /ghost/api-resource/list` 的参数是 `ApiResourcePageDTO`。`GET /ghost/menu/list` 是散参数 `menuName`，写接口直接收 `Menu`，还没有单独的请求 DTO。
- 匿名接口在 `@Operation` 上写 `security = {}`：`POST /ghost/auth/login`、`/register`、`/refresh`。其余接口走 `OpenApiConfig` 的 Bearer Token。
- 登出成功时 `data` 为 `null`，且不吊销已签发的 token。文档里不要写成 token 已失效。

### Apifox 文件

- 在 Apifox 里选「导入数据 → Apifox」导入 `ghost_frame.apifox.json`。环境 `baseUrl` 为 `http://localhost:10560/ghost`，文件里的 path 不再重复 `/ghost`。
- 接口目录：`用户管理`、`API资源管理`、`登录注册`、`菜单管理`、`权限角色管理`。数据模型目录：`用户模块`、`登录模块`、`API资源管理模块`、`菜单模块`、`权限角色模块`，其下分 `请求体` 与 `响应体`。
- 需要登录的接口通过公共参数带 `Authorization: Bearer <token>`。登录、注册、刷新不带这个头。
- 成功响应引用对应的 `*Response` 模型，结构与 `Response<T>` 一致。分页数据是 `PageResult`：`current`、`size`、`total`、`pages`、`records`。

---

## 数据库脚本规范

详见 `ghost-frame-backend/data_table/README.md`。关键约束：

- **一张表一个 `.sql` 文件**，文件名 = 表名；建表与建索引分两段写，不要内嵌
- **每个字段必须带 `COMMENT`**，表本身也要有 `COMMENT`
- 公共字段对齐 `com.ghost.frame.modules.common.entity.BaseEntity`：`id` / `created_date` / `created_by` / `updated_date` / `updated_by` / `deleted` / `remark`
- 索引命名：唯一索引 `uk_{表缩写}_{字段}`，普通索引 `idx_{表缩写}_{字段}`
- 全量脚本放 `data_table/schema/`（可带 `DROP TABLE IF EXISTS`）；增量脚本放 `data_table/migration/{年}/{月}/{日}/`，动词开头命名，开头必须有中英文双语注释块，只允许 `ALTER` / 新建表，禁止 `DROP TABLE`
- **改表时同步全量脚本，并新增一份增量脚本**。两处都要人工执行到目标库，启动不会跑它们
- **不要再引入 Flyway，也不要恢复 `src/main/resources/db/migration/`**

### 当前表

| 表 | 全量脚本 | 增量 | 说明 |
| --- | --- | --- | --- |
| `user` | `schema/user.sql` | `migration/2026/11/06/user_add_remark.sql` | 已有库若缺 `remark`，执行该增量 |
| `api_resource` | `schema/api_resource.sql` | 无 | 空库直接执行全量脚本 |
| `menu` | `schema/menu.sql` | `migration/2026/12/01/create_menu.sql`、`migration/2026/12/03/menu_drop_icon.sql` | 菜单。已有库若仍有 `icon`，执行删除字段的增量 |
| `menu_api` | `schema/menu_api.sql` | `migration/2026/12/01/create_menu_api.sql` | 菜单与接口资源 |
| `permission_role` | `schema/permission_role.sql` | `migration/2026/12/01/create_permission_role.sql` | 权限角色 |
| `permission_role_menu` | `schema/permission_role_menu.sql` | `migration/2026/12/01/create_permission_role_menu.sql` | 角色与菜单 |
| `user_permission_role` | `schema/user_permission_role.sql` | `migration/2026/12/01/create_user_permission_role.sql` | 用户与权限角色 |

---

## 下一步

### 1. 表结构

空库按 `data_table/schema/` 手工执行全部全量脚本。已有库补跑 `migration/2026/12/01/` 下五份建表增量，以及 `migration/2026/12/03/menu_drop_icon.sql`。启动不会建表。

### 2. 阶段 7b：把菜单和权限角色的接口补齐

模型已经定了，见上文「菜单与权限角色」。不要再加 `permission` 权限点表，也不要在 `api_resource` 上加 `permission_code`。

菜单功能的查询、绑定、解绑已经有接口，管理后台弹窗已接上。权限角色的分页、保存、详情、删除已有，保存会按差集维护 `permission_role_menu`，管理后台角色页已接上。用户已有分页、详情、新增、更新、删除，保存会按差集维护 `user_permission_role`，管理后台用户页已接上。

### 3. 阶段 7c：接口级校验

代码已落地。校验每次现查库，改完归属后下一次请求生效。联调前需先扫描入库接口、给菜单绑功能、给角色勾菜单、给用户分配角色。`SUPER_ADMIN` 可不配权限角色。

### 4. 阶段 7d：前端配合

- 接口资源页的扫描弹窗、分页列表和筛选已经接上。差异仍按新增 / 修改 / 删除三区展示，每区带全选框，**删除区默认不勾**。修改区渲染「旧值 → 新值」。提交拼成 `ApiResourceApplyDTO`；`skipped > 0` 时提示重新扫描
- 登录后拉取 `/me` 的 `roleList`、`menuList`，路由守卫与侧栏已按可见页面过滤
- 页面上的新增、编辑、删除、绑定等按钮尚未按 `BUTTON` 菜单显隐。没有对应按钮权限时，接口仍由后端返回 403

### 5. 可与上述并行的补齐项

- **服务端 token 吊销**：给 refresh token 加服务端存储或黑名单。当前鉴权闭环唯一的实质缺口
- **前端工程化**：ESLint + Prettier、`request.js` 与 store 的单测、定制前端 README。UI 组件库已选 Element Plus
- **通用能力**：分页封装、统一 CRUD 基类、操作日志、文件上传
- **CI**：`mvn test` + `npm run build` 自动校验
- **清理冗余**：问题 16 的重复 Mapper 注入

---

## 本机依赖

| 工具 | 用途 |
| --- | --- |
| JDK 17 | 运行 Spring Boot（本机路径 `S:\configuration\Java\jdk-17`） |
| Maven（或项目内 `mvnw`） | 构建后端（本机仓库 `S:\configuration\maven-repository`） |
| Node.js + npm | 前端 Vite |
| MySQL | 数据持久化 |
| IntelliJ IDEA 2025.3.3 | 开发 |

---

## 给 AI Agent 的协作约定

- **后端由用户手动开发。** 对 `ghost-frame-backend/` 只给步骤、接口约定和示例片段，不直接改 Java、XML、SQL 或 `pom.xml`，除非用户在当次对话里明确要求改某个后端文件
- **前端可以由 AI 写。** 可以改 `ghost-frame-frontend/`。写前端时遵守上文「前端代码规范」。每次交付前端代码时，用中文说明每个改动文件的作用，以及关键函数、请求和路由各自做什么
- 修改代码时**不改动无关文件**；保持包名 `com.ghost.frame` 与「按业务模块分包」结构
- 改接口、请求体或响应体时，同步改 `ghost-frame-backend/apifox/ghost_frame.apifox.json`。不要另建 schema 目录或生成脚本
- 密钥、数据库密码不进仓库；本地配置用 `application-local.yml` 或环境变量
- 问答与请求权限用中文；代码注释保持简洁，仅解释非显而易见的逻辑
- **不要加回 Flyway。** 表结构只维护在 `data_table/`，由人工执行。阶段 7b 的表和菜单、权限角色、用户管理接口已经落地。不要再加权限点表。接口级校验已按每次现查库落地，不要先上权限缓存
- 进度基线：阶段 0–6 已验收；阶段 7a 代码已落地、未单独验收。2026-11-12 已移除 Flyway。2026-12-23 起 7b 已完成，7c 代码已落地：接口权限过滤器、路径 pattern 匹配、`SUPER_ADMIN` 跳过授权、`SecurityConfig` 放行收紧。2026-12-25 起 7d 代码已落地：`/me` 返回可见菜单，侧栏与后台路由按页面过滤。页面按钮尚未按 `BUTTON` 菜单显隐

---

## 参考：联调拓扑

```text
浏览器 (localhost:5187)
    ↓ Vite 代理 /ghost
Spring Boot (localhost:10560)
    ↓ SecurityFilterChain → JwtAuthenticationFilter → ApiPermissionFilter
modules.{user, api, menu, permission} (controller → service → mapper)
    ↓ MyBatis-Plus
MySQL (本机，库名 silly_ghost_frame)
    user / api_resource / menu / menu_api
    permission_role / permission_role_menu / user_permission_role
```
