# Drone CI/CD 从 GitHub 迁移至 Gitee 升级记录

> 记录日期：2026-12-28 ~ 2026-12-29  
> 适用范围：`alex_miaosha_backend` / `alex_miaosha_front` / `alex_miaosha_mobile` 三条流水线与服务器 Drone 部署环境  
> 目标：CI/CD 代码托管由 GitHub 切换到 Gitee，保留历史构建与 secrets，最终实现 push 自动构建部署与飞书通知

---

## 1. 最终架构与拓扑

```text
Gitee push (AlexhahahaDrug/*)
        │  webhook: http://115.190.181.243:8611/hook  (X-Gitee-Token 明文 password)
        ▼
gitee-hook-proxy.py  [systemd 常驻, 0.0.0.0:8611]
        │  将明文 X-Gitee-Token 转算为 base64(HMAC-SHA256(ts+"\n"+signer, signer))
        ▼
drone-server 容器  [127.0.0.1:8612:80, 环境变量 DRONE_GITEE_*]
        │  RPC :8611 (经代理转发)
        ▼
drone-runner 容器  [capacity=2, docker runner]
        │  clone Gitee / Maven / pnpm / appleboy/drone-ssh
        ▼
业务服务容器 (alex_front / finance / user / oss / gateway)
        │  notify 步骤
        ▼
飞书单人群自定义机器人 Webhook
```

关键点：对外入口仍是 `115.190.181.243:8611`，由宿主机 Python 代理监听；Drone 本体只绑定 `127.0.0.1:8612`，两者通过 systemd + Docker `restart: always` 自启。

---

## 2. 代码与仓库改动

### 2.1 仓库映射与本地 origin

| 原 GitHub 仓库 | Gitee 仓库 | 本地 origin |
| --- | --- | --- |
| `AlexhahahaDrag/alex_miaosha` | `AlexhahahaDrug/alex_miaosha_backend` | `https://gitee.com/AlexhahahaDrug/alex_miaosha_backend.git` |
| `AlexhahahaDrag/alex_miaosha_front` | `AlexhahahaDrug/alex_miaosha_front` | `https://gitee.com/AlexhahahaDrug/alex_miaosha_front.git` |
| `AlexhahahaDrag/alex_miaosha_mobile` | `AlexhahahaDrug/alex_miaosha_mobile` | `https://gitee.com/AlexhahahaDrug/alex_miaosha_mobile.git` |

代码通过本地 bundle 中转（mobile 大文件上行限速）同步至 Gitee，三个仓库 `master` 与本地一致；本地三仓库 `origin` 已全部切换为 Gitee。

### 2.2 `.drone.yml` 修改

- `frontend/alex_miaosha_front/.drone.yml`
  - `pnpm-package` 镜像统一为 `node:24-alpine`，增加 `pull: if-not-exists`。
  - 删除未使用的 `retry` volume（`image: drone/retry`）与 `plugins.retriable` 块；该镜像 Docker Hub 拉取超时且无步骤引用，删除后不再阻塞构建。
- `frontend/alex_miaosha_mobile/.drone.yml`
  - 镜像统一为 `node:24-alpine`，增加 `pull: if-not-exists`。
- `backend/alex_miaosha/.drone.yml`
  - `pre-deploy-runtime-snapshot` 中 `docker events --since 30m` 无结束条件会永久挂起，改为：
    `timeout 5 docker events --since 30m --until 0s --filter event=oom --filter event=restart || true`
  - `notify`（飞书通知）步骤增加保护：webhook 未配置或为 `disabled` 时跳过；`FEISHU_SIGN=disabled` 归一化为未设置，避免误用占位值加签。

### 2.3 `.env`

新增 `feishu_webhook`（飞书单人群自定义机器人地址）；凭据明文存储，注意权限管控，勿提交到 Git。

---

## 3. 服务器 Drone 配置与数据库迁移

### 3.1 `/usr/local/soft/alex_miaosha/drone/drone.yml`

- 由 `DRONE_GITHUB_*` 改为 **`DRONE_GITEE_*`**（Drone 官方 Gitee provider，不是 `DRONE_GITEA_*`）：
  - `DRONE_GITEE_SERVER=https://gitee.com`
  - `DRONE_GITEE_CLIENT_ID` / `DRONE_GITEE_CLIENT_SECRET`（见 Gitee OAuth 应用与 `.env`）
  - `DRONE_GITEE_SCOPE=user_info,projects,pull_requests,hook`
  - `DRONE_USER_CREATE=username:AlexhahahaDrug,admin:true`
- `drone-server` 端口映射：`127.0.0.1:8612:80`
- `DRONE_SERVER_HOST=115.190.181.243:8611`、`DRONE_SERVER_PROTO=http`
- `DRONE_RPC_SECRET` 与 runner 保持一致；runner 配置不动。
- 服务器文件为 **CRLF 行尾**，脚本修改需按行处理并保留行尾。

### 3.2 Gitee OAuth 应用

- 应用主页：`http://115.190.181.243:8611`
- 回调地址：`http://115.190.181.243:8611/login`（与 `DRONE_GITEE_REDIRECT_URL` 默认值一致，末尾无斜杠）
- 权限：`user_info / projects / pull_requests / hook`
- 授权登录后 Drone 用户 `AlexhahahaDrug`（`user_id=1`, `admin=1`），`users` 表写入 OAuth token 与 refresh token。

### 3.3 `data/database.sqlite` 映射（保留历史）

| repo_id | Gitee repo_uid | repo_slug | repo_secret / repo_signer 长度 | 状态 |
| --- | --- | --- | --- | --- |
| 8 | 33038694 | `AlexhahahaDrug/alex_miaosha_front` | 32 / 32 | active=1, trusted=1 |
| 15 | 33037837 | `AlexhahahaDrug/alex_miaosha_backend` | 32 / 32 | active=1, trusted=1 |
| 18 | 33038898 | `AlexhahahaDrug/alex_miaosha_mobile` | 32 / 32 | active=1, trusted=1 |

- `users.user_login` 由 `AlexhahahaDrag` 改为 `AlexhahahaDrug`，保留 `user_id=1` 与 admin 权限。
- `repos` 同步更新 `repo_namespace`、`repo_name`、`repo_slug`、`repo_scm='git'`、`repo_clone_url`、`repo_ssh_url`、`repo_html_url`、`repo_branch='master'`，并同步更新 `perms.perm_repo_uid`。
- `repo_id`、`secrets`（15 条部署/邮件/飞书 secret）与 `builds`（487 条历史）全部保留。

### 3.4 Gitee Webhooks

三个仓库各一条 push webhook，指向 `http://115.190.181.243:8611/hook`，`password` 使用对应仓库的 **`repo_signer`**（不是 `repo_secret`）：

| 仓库 | hook_id | password |
| --- | --- | --- |
| `alex_miaosha_backend` | 2177041 | 对应 `repos.repo_signer` |
| `alex_miaosha_front` | 2177040 | 对应 `repos.repo_signer` |
| `alex_miaosha_mobile` | 2177043 | 对应 `repos.repo_signer` |

### 3.5 备份

`/usr/local/soft/alex_miaosha/drone/backup/`：
- `drone.yml.bak-github-20261228-180106`
- `database.sqlite.bak-github-20261228-180106`
- `database.sqlite.bak-pre-gitee-20261228-180528`

---

## 4. Webhook 签名兼容代理

### 4.1 根因

Drone `go-scm v1.28.0` 的 Gitee webhook 验签逻辑为：

```go
stringToSign := timestamp + "\n" + key   // key 来自 repos.repo_signer
computed := base64(HMAC-SHA256(key, stringToSign))
if computed != X-Gitee-Token { return ErrSignatureInvalid }
```

而 Gitee 实际推送发送的 `X-Gitee-Token` 是**明文密码**（即 hook 的 `password`），且官方文档另有 `urlEncode` 签名描述；两者不兼容，导致真实 push 持续 `400 Invalid webhook signature`。

### 4.2 实现

- 脚本：`/usr/local/soft/alex_miaosha/drone/gitee-hook-proxy.py`（Python 3.9 标准库，无外部依赖）
- systemd 单元：`/etc/systemd/system/drone-gitee-hook-proxy.service`（`Restart=always`，`enabled`）
- 监听 `0.0.0.0:8611`，转发到 `127.0.0.1:8612`；`/hook` 请求若 `X-Gitee-Token` 不是 44 位 base64 签名，则按 `X-Gitee-Timestamp` 与明文密码计算 Drone 期望的 HMAC 签名后转发；其余路径（含 SSE `/api/stream`、RPC）透明流式转发。
- Drone 侧仍执行真实验签，无效签名返回 `400`，安全性不降级。

---

## 5. 问题与修复清单

| 现象 | 根因 | 修复 |
| --- | --- | --- |
| 替换 `drone.yml` 断言 `GitHub env still present` | 服务器文件为 CRLF，正则按行尾匹配失败 | 按行精确替换并保留 CRLF |
| 授权跳 `gitee.com/login/oauth/authorize` 返回 404 | 误用 `DRONE_GITEA_*`（Gitea provider） | 改为 `DRONE_GITEE_*`，授权路径变为 `/oauth/authorize` |
| OAuth 应用页显示 `0 users` | 授权从未成功（上述 404） | 修正 provider 后完成 Gitee 授权登录 |
| Webhook `400 Cannot find repository` | 构造的 payload 缺 `repository.namespace`；Gitee Test 按钮发送固定示例数据 | 真实 payload 含 namespace；Test 按钮结果不可作为验收依据 |
| Webhook `400 Invalid webhook signature` | ① hook password 填了 `repo_secret`，Drone 实际用 `repo_signer` 验签；② Gitee 发明文密码，Drone 要 HMAC 签名 | hook password 改为 `repo_signer` + 部署签名转换代理 |
| 前端引用 `drone/retry` 镜像拉取超时 | 未使用的历史 volume 定义 | 删除 `retry` volume 与 `plugins.retriable` |
| 后端 `pre-deploy-runtime-snapshot` 永久挂起 | `docker events --since 30m` 持续监听不退出 | 增加 `--until 0s` 与 `timeout 5` |
| 后端 notify 缺 `ssh_feishu_webhook` 失败 | secrets 表中无该 secret | 补录 `ssh_feishu_webhook`（真实值）与 `ssh_feishu_sign`（`disabled`），脚本跳过/归一化占位值 |
| 僵尸构建 #170 / #171 状态长期 running | 服务器重启杀掉构建容器，Drone DB 未同步 | `DELETE /api/repos/.../builds/{number}` 取消后重跑 |
| 服务器重启后业务容器全部 Exited | 业务容器未设置 `restart: always` | 由下一次后端/前端流水线自动重新 `docker run` 拉起 |

---

## 6. 验证结果

最终三条流水线均为 **Gitee 真实 push → webhook `200` → Drone 构建 `success`**：

| 仓库 | 构建号 | 事件 | 结果 |
| --- | --- | --- | --- |
| `alex_miaosha_front` | #111、#112 | push | success（4/4 步骤） |
| `alex_miaosha_backend` | #172、#173、#174 | push | success（12/12 步骤） |
| `alex_miaosha_mobile` | #210 | push | success（4/4 步骤） |

- 服务容器恢复运行：`alex_front`、`finance`、`user`、`oss`、`gateway` 均 Up。
- 飞书通知：直连 webhook 返回 `code:0 success`；后端 #174 的 `notify` 步骤 success，群内收到构建结果。
- `drone-gitee-hook-proxy` active；`drone` / `drone-runner` Up；`/login` 303 指向 Gitee 正确授权地址；`/api/user`、`/api/stream` 正常。

---

## 7. 运维 SOP

### 7.1 查看状态

```bash
systemctl is-active drone-gitee-hook-proxy
docker ps --format '{{.Names}} | {{.Status}}' | grep -E 'drone|alex_front|finance|user|oss|gateway'
journalctl -u drone-gitee-hook-proxy -n 20 --no-pager
docker logs --tail 30 drone
```

Drone 数据库位于 `/usr/local/soft/alex_miaosha/drone/data/database.sqlite`，可直接用宿主机 `python3` + `sqlite3` 查询 `users` / `repos` / `secrets` / `builds` / `steps`。

### 7.2 重启

```bash
systemctl restart drone-gitee-hook-proxy
cd /usr/local/soft/alex_miaosha/drone && docker compose -f drone.yml up -d --force-recreate drone-server
```

两者均配置自启，服务器重启后自动恢复；若重启中断了构建，用 Drone API `DELETE /api/repos/AlexhahahaDrug/{repo}/builds/{number}` 清理僵尸构建后重新 push。

### 7.3 Webhook 排错

1. 查看 Gitee 仓库 → 管理 → WebHooks 的 `result_code` 与 `result`。
2. 查看代理日志 `journalctl -u drone-gitee-hook-proxy` 是否有 `POST /hook`。
3. 临时在 `drone.yml` 增加 `DRONE_DEBUG_DUMP_HOOK=true` 并重建容器，可从 `docker logs drone` 查看完整请求头与 payload；排错后务必移除。
4. 注意：Gitee Hooks 页面的 **Test** 按钮发送固定示例数据，不是本仓库事件，不能用于验收。

### 7.4 飞书通知配置

后端仓库 secret（repo 15）：`ssh_feishu_webhook` = 飞书自定义机器人 Webhook 地址；`ssh_feishu_sign` = 启用签名校验时填 `SEC...` 密钥，未启用保持 `disabled`。可通过 Drone UI（仓库 Settings → Secrets）或直接更新数据库 `secrets` 表，改完无需重启，下一次构建生效。

### 7.5 服务器 IP 变更

若公网 IP 变化需同步四处：`.env` 的 `LINUX_URL` / `DB_HOST`、服务器 `drone.yml` 的 `DRONE_SERVER_HOST` 与 runner 的 `DRONE_RPC_HOST`、Gitee OAuth 应用的主页与回调地址、三个 Gitee Webhook 的 URL（指向新的 `:8611/hook`）。

---

## 8. 安全提示

- `backend/alex_miaosha/.env` 明文保存服务器 root 密码、Gitee token、OAuth client secret、飞书 webhook，需限制文件权限并避免提交到 Git。
- 飞书 webhook 泄露会导致垃圾消息推送，建议在飞书机器人安全设置中开启签名校验并同步配置 `ssh_feishu_sign`。
- 为减少 Docker Hub 拉取超时，流水线镜像已统一加 `pull: if-not-exists` 并优先使用服务器预拉镜像。
