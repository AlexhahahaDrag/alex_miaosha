## ⚡ 分级执行指令（Execution Modes - 最高优先级）

本项目采用**双轨分级执行机制**，默认开启极速模式以保证敏捷开发响应速度：

1. **极速模式（Fast Execution — 默认行为）**
   - **适用范围**：常规页面样式调整、单点 Bug 修复、局部逻辑修改、组件细节微调、明确的单文件或小范围需求。
   - **执行规范**：
     - **直接修改代码**：精准定位后立即修改目标代码，**禁止**先生成 Implementation Plan Artifact 并停下等待 `Proceed`。
     - **免自动全量跑测**：**不要**自动运行全量 Vitest 或 Maven 测试（仅在涉及复杂核心算法或用户明确要求时，按需只跑单个受影响的测试文件）。
     - **免同步知识库**：**不要**自动读写 `my_alex_brain` 知识库。
     - **免浏览器自动走查**：**不要**强制启动浏览器（`chrome-devtools-mcp`）进行截屏走查。
     - **代码红线不降级**：极速模式下仍须严格遵守代码工程红线（ID 字符串防精度丢失、响应解构、禁止重复手动 `import`、`DateUtils` 时区安全等）。

2. **完整流程（Full Workflow — 仅按需显式触发）**
   - **触发条件**：仅当用户明确指令**「完整流程」**、**「规划方案」**、**「先出方案」**、**「/plan」**，或任务涉及**全新独立大模块开发 / 数据库表结构设计 / 跨端重大 API 契约重构**时触发。
   - **执行规范**：严格执行「输出 Plan Artifact 停下等待 `Proceed` ➔ 按测试金字塔执行测试验证 ➔ 同步更新 `my_alex_brain` 知识库 ➔ 浏览器工具视觉走查」。

---

## Learned User Preferences

- 用户说「git提交代码」时，默认执行 **commit + push 到 GitHub (`origin`)**（推送到当前分支的 remote tracking branch，不推 `gitee`）；仅当用户明确说「只 commit / 不要 push」时才跳过 push。
- 用户说「git提交代码并发布版本」时，默认执行 **commit + push 当前分支到 GitHub (`origin`) → 切换到 `master` 合并当前分支（先同步 `origin/master` 与 `gitee/master` 避免冲突/分叉）→ 同时推送 `origin/master`（GitHub）与 `gitee/master`（Gitee）→ 切回原分支 → 自动校验并兜底触发 Drone CI**（推完 `gitee/master` 后检查服务器 Drone 是否已为最新提交生成构建；若 Gitee Webhook 异常未触发，则通过服务器 `127.0.0.1:8612` Drone API 自动触发对应仓库 `master` 构建并汇报构建号，严禁打印任何凭据）。三端 Gitee remote 均为 `gitee`（后端 `AlexhahahaDrug/alex_miaosha_backend.git`、PC `AlexhahahaDrug/alex_miaosha_front.git`、移动 `AlexhahahaDrug/alex_miaosha_mobile.git`）。
- 提交时禁止写入/暂存 `.git-commit-msg.txt`、`.merge-commit-msg.txt` 等临时 commit message 文件；消息一律通过 `git commit -m`（或等价管道/heredoc）直接传入，提交后也不在仓库里残留这类文件。
- 为绕过环境限制而创建的临时脚本（如 `%TEMP%\git-*-commit.bat`）必须在用完后立即删除，不得留在 TEMP、工作区或被 Git 跟踪。
- 提交 Git 记录时，切勿在提交信息中携带 `Co-authored-by: Cursor <cursoragent@cursor.com>` 尾缀信息，并且在 Windows 环境下提交时注意避免中文注释产生乱码。
- 前端处理 ID 数据时，必须避免将其作为 JavaScript `number` 类型处理（以防精度丢失导致低位数字变为 00），前端一律保持为 `string` 字符串类型，后端维持 `Long` 并通过特定注解与序列化机制进行互转。
- 前端发起 API 请求并处理响应时，统一采用对象解构的形式，即 `const { code, data, message } = await api()`，禁止直接通过 `res.code` 链式点读取。
- 前端导入 Pinia 状态或 Vue 组件中的用户、角色、机构相关数据类型时，必须统一参考并在对应页面配置文件夹中导入（例如从 `@/views/user/roleInfo/config`、`@/views/user/menuInfo/config` 等路径导入，避免直接在页面内新增或重复定义类型）。
- 前端开发中，对于已配置由 `unplugin-auto-import` 和 `unplugin-vue-components` 插件自动导入和注册的常用 API（如 `ref`, `computed`, `watch`） and 常用组件（如 Vant、Ant Design Vue），严禁在文件中手动重复显式 `import`。
- 前端 PC 端所有弹窗与抽屉（基于 `<BaseRbacDrawer>`、`<a-drawer>` 或 `<a-modal>`）在承载详情查看（`readonly`）或数据编辑（`edit`）时，**必须引入 `detailLoading` 全生命周期受控与骨架屏防穿透规范**：前置设置 `detailLoading.value = true` 并清空 `formState.value = {}`；接口必须由 `try/finally` 保证 `detailLoading.value = false`；主体采用 `v-if="detailLoading"` 现代骨架屏平滑过渡；数据未返回来前底部的「保存/提交」等操作按钮必须彻底隐藏（抽屉配置 `:show-footer="!isReadonly && !detailLoading"`，模态框配置 `<template v-if="!detailLoading" #footer>`），严防误触与提交空数据；副标题与模式专有逻辑统一采用 `isEdit = computed(() => Boolean(modelInfo.value?.id || formState.value?.id))` 等稳定属性判定。
- 移动端开发中，格式化日期/时间推荐优先引入并使用 `@alex_miaosha_mobile/src/utils/dayjs/index.ts` 中封装好的工具函数。
- 后端开发中，严禁在业务代码中直接调用 `LocalDate.now()` 或 `LocalDateTime.now()`（不带时区），统一优先使用 `common_core` 中的 `com.alex.common.utils.date.DateUtils`（如 `DateUtils.now()`、`DateUtils.getNowTimeStr(...)`）并复用其预编译的静态 Formatter 常量（如 `DateUtils.FORMATTER_YYYY_MM`），以保证时区安全并彻底消除 SonarQube java:S6888 告警。
- 移动端导航栏配置，建议统一使用 `const info = ref<Pick<NavBarConfig, 'title' | 'rightButton' | 'leftPath'>>(...)` 的响应式配置模式。
- **【完整流程触发】**仅在完整流程或涉及重大业务逻辑、模型字段及跨端契约变更时，同步更新 `F:\workplace\project\myself\my_alex_brain` 知识库对应端文档及规范规约文件；常规极速修改免更新。
- 新增功能开发前必须先阅读项目根目录的 `TESTING_STANDARD.md`，按测试金字塔分层落地（后端 单元 70%/集成 25%/AI 5%，PC 端 60/25/15，移动端 55/25/20），并在 `tests/checklists/{feature}.md` 中沿用 `gift.md` 样板补齐字段边界（七点法）、状态机、权限矩阵与"不测理由"。
- AI/E2E 测试统一使用 Midscene + Playwright 组合：所有可交互 DOM 必须挂 `data-testid` 并禁止用中文文案做精确匹配；等待必须用 `waitForResponse` / `waitForSelector` / `aiWaitFor`，禁用 `Thread.sleep` 或 `waitForTimeout`；测试数据需 try/finally 通过 API 清理，禁止直接连 dev 库跑 CRUD 残留脏数据。
- **【完整流程触发】**仅在完整流程下制定 Implementation Plan 或大型重构方案后，必须立即终止工具调用并结束当前 Turn（回合），严禁在未获得用户通过 "Proceed" 或显式消息授权前自动执行后续的文件修改或命令运行；极速模式下直接修改代码，不输出方案。
- **【完整流程或显式要求触发】**仅在完整流程或用户明确要求视觉验收时，在前端页面 UI 样式大型重构完成后，通过浏览器工具（如 `chrome-devtools-mcp`）访问实际运行的页面并截取视图进行视觉走查；常规样式微调免自动走查。

## Learned Workspace Facts

- 后端项目采用微服务和多模块架构，主要包含：`alex_miaosha_user`（用户服务，含 `user_boot` 与 `user_api`）、`alex_miaosha_common`（公共基础底座，含 `common_api` 纯契约层与 `common_core` 运行时核心层）、`alex_miaosha_oss`（OSS 服务）、`alex_miaosha_finance`（财务/礼尚往来微服务，含 `finance_boot` 与 `finance_api`，其中 gift 业务按 `record/person/event` 三个子领域 + `analysis` 聚合分包，对应三张表 `gift_record_info_t/gift_person_info_t/gift_event_info_t`；原 `relation` 子域与 `gift_relation_info_t` 表已于 2026-08-04 下线，关系语义由 `gift_person_info_t.relation_type` + `gift_person_relation_option_t` 词典承载）。
- 权限上下文构建由 `UserPermissionContextService.buildContext()` 统一负责，聚合了用户的第一有效机构、关联角色列表、菜单树及按钮/API权限码，并可靠地写入 Redis 缓存。
- 组织关系和角色管理逻辑中，机构关系采用单用户唯一有效机构模式（调用 `assignSingleOrg` 时将原有效关系置为 `status=0` 且新增有效关系 `status=1`，需严密事务保障），而角色关系支持多角色绑定（调用 `assignRoles` 时替换并过滤掉 null 等无效角色 ID）。
- 登录逻辑（`TUserServiceImpl.login()`）中，必须通过 `allFutures.join()` 显式同步/等待异步头像获取（`avatarFuture`）及权限上下文构建（`buildContext`）等 CompletableFuture，再装配登录响应并写入 Redis 缓存，以防并发写盘及查询缺失。
- 数据权限控制（`DataPermissionHandlerImpl`）结合 `@DataPermission` 注解，利用 JSqlParser 插件进行 SQL 过滤：超级管理员角色不受限；机构管理员（admin）通过子查询在 `alex_user.t_org_user_info` 中关联其机构 ID 过滤；普通用户通过 `user_id` 精确限制；实现侧已在 `alex_miaosha_user/user_api` 引入基于 `ConcurrentHashMap` 的注解缓存与 `ThreadLocal` 重入保护，避免反射热点与 `getLoginUser` 触发的死循环。
- `@DataPermission` 注解的 SQL 过滤仅在 service 显式调用挂注解的自定义 mapper 方法时生效；若 service 走 MyBatis-Plus `IService` 默认 `page(Page, Wrapper)`/`updateById`/`removeBatchByIds` 等，注解会被绕过、数据权限失效——需要测试用例覆盖跨用户/跨机构访问场景。
- 后端 VO 的 `Long` 主键/外键字段统一通过 `@JsonSerialize(using = Long2StringSerializer.class)` 序列化为前端字符串；前端 `views/finance/gift/api/index.ts` 中由 `normalizeGiftIds` 递归把所有 `*Id` 字段转 String，是\"ID 安全\"前后端契约的护城河，单测必须锁住该行为。
- AI 测试基建：PC 与移动端均采用 `@midscene/web` + `@playwright/test`，case 数据放在 `tests/midscene/{module}/cases/*.json`，执行脚本位于 `scripts/midscene/run-*-smoke.mjs`，分 `smoke/button/flow` 三层并通过 `super_super`/`rbac_user_manager`/`rbac_readonly` 三种 persona 跑权限矩阵；移动端使用 `installHapticProbe` 拦截 `navigator.vibrate` 做副作用断言，并默认配置 390×844 viewport + `isMobile` + `hasTouch`。
- 微服务在 Nacos 中的注册服务名分别为：用户微服务 `alex-miaosha@@alex-user-dev`（主端口 `30006`），商品微服务 `alex-miaosha@@alex-product-dev`（主端口 `30007`），财务微服务 `alex-miaosha@@alex-finance-dev`（主端口 `30008`），OSS 存储微服务 `alex-miaosha@@alex-oss-dev`（主端口 `30009`），AI 智能分析微服务 `alex-ai-dev`（主端口 `30010`，采用 DeepSeek + 规则引擎降级双路由）。
- Redis 缓存了所有的登录态和共享菜单树（Key 类似 `LoginKey:login:in:menu_all_tree`），在前端/后端做菜单重组或过滤渲染时，严禁修改/污染原始 children 的内存结构以防止 Redis 缓存共享干扰。
- 管理端菜单树 `GET/POST /menu-info/tree`（`MenuInfoServiceImp#getTree`）必须走带 `@DataPermission` 的 scoped `getList` 在内存拼 `children`，禁止调用 `getListAll`，禁止读写 `menu_all_tree`（该键仅服务登录全量缓存）。
- 项目专属外部全栈工程知识库位于 `F:\workplace\project\myself\my_alex_brain`，采用 Ponytail 矩阵编排（入口 `Home.md`、`00-System/` 系统底座与架构全景、`01-Standards/` 跨端工程规约、`02-Features/` 各垂直业务自闭环包包含 PRD/TechSpec/历史方案/避坑SOP）。AI 与开发者在修改程序中的业务逻辑、模型字段、API契约或排错后，**必须在同一会话中同步更新 `F:\workplace\project\myself\my_alex_brain` 对应功能包或规范文档**，确保知识库与代码逻辑保持 100% 同步一致。
