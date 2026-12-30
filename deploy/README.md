# alex_miaosha 整机一键重建与部署指南

本目录用于在新服务器上通过一条命令拉起全套中间件（MySQL / Redis / Nacos / Garage / XXL-Job）与三端业务服务（Backend 5 个微服务 + PC/Mobile 双端合一 Nginx）。

## 目录结构

```text
deploy/
├── docker-compose.middleware.yml   # 中间件编排（版本与现网严格对齐）
├── bootstrap.sh                    # 新机一键重建（幂等，可重复执行）
├── deploy.sh                       # 日常手动部署（pull / local 兜底）
├── lib/common.sh                   # 公共构建与健康检查函数库
├── .env.example                    # 环境变量模板（真实 .env 仅放服务器）
├── conf/                           # 中间件配置模板（my.cnf / redis / garage / nacos）
├── nacos/                          # Nacos alex-miaosha-prod 10 份配置模板
└── sql/init/                       # MySQL 首次启动自动执行的 6 份基线 SQL（全仓唯一 SQL 入口，仅结构+基础数据，无密码哈希）
```

## 新服务器一键重建步骤

1. **安装基础工具**（CentOS Stream 9 / RHEL 示例）：
   ```bash
   dnf install -y git curl openssl gettext httpd-tools docker-ce docker-compose-plugin
   systemctl enable --now docker
   ```
2. **准备环境变量**：
   ```bash
   cd deploy
   cp .env.example .env
   vim .env   # 填写 MYSQL_ROOT_PASSWORD、REDIS_PASSWORD、JASYPT_PASSWORD 与第三方密钥；含 INIT_ADMIN_PASSWORD 在内的自动生成项留空即可
   ```
3. **执行一键重建**：
   ```bash
   chmod +x bootstrap.sh deploy.sh lib/common.sh
   ./bootstrap.sh
   ```
   > 若宿主机内存 ≤ 8Gi，脚本已采用串行镜像构建，首次执行 Maven 下载与构建约需 5~10 分钟。

## 端口与容器对照表

| 组件 | 容器名 | 宿主机端口 | 内存限制 | 说明 |
|---|---|---|---|---|
| MySQL 9.6.0 | `mysql` | `127.0.0.1:3336` -> `3306` | — | 首次空卷自动导入 `sql/init/*.sql` |
| Redis 8.4.0 | `redis` | `127.0.0.1:6679` / `16379` | `maxmemory 512mb` | `volatile-lru` + AOF |
| Nacos v3.1.1 | `nacos` | `127.0.0.1:8080/8848/9848/9849` | `1024m` | 命名空间 `439dbcdc-b721-4afd-abee-08184739eb75` |
| Garage v2.2.0 | `garage` | `3900`, `127.0.0.1:3902/3903` | — | `data`/`meta` 分离，Bucket: `common-bucket`/`user-bucket` |
| Garage WebUI | `garage-webui` | `127.0.0.1:3904` -> `3909` | — | 对象存储管理界面 |
| XXL-Job 2.3.1 | `xxl-job-admin` | `127.0.0.1:8123` -> `8080` | — | 任务调度中心 |
| Gateway | `gateway` | `30001` | `768m` | Spring Cloud Gateway |
| User | `user` | `30006` | `768m` | 用户/RBAC 服务 |
| Finance | `finance` | `30008` | `1024m` | 财务/礼尚往来服务 |
| OSS | `oss` | `30009` | `768m` | 对象存储服务 |
| AI | `ai` | `32010` | `768m` | AI 智能分析服务 |
| 前端 Nginx | `alex_front` | `80:3000`, `443:443` | `256m` | PC + Mobile 双端合一（按 UA 路由） |

> 对外安全建议：防火墙仅放行 `80`（及按需 `443`、`3900`）；`3336/6679/8848/8123/3904` 默认绑定 `127.0.0.1`，管理时使用 SSH 隧道转发。

## 日常手动部署（Drone 兜底）

```bash
# 1. 从 Gitee 拉取最新 master 并全量/增量重启
./deploy.sh pull              # 全量
./deploy.sh pull ai gateway   # 仅构建重启指定服务（可选: gateway user finance oss ai front）

# 2. 本地打包上传部署（Windows 端先执行 scripts/package-local.ps1 生成 tar.gz）
./deploy.sh local /tmp/alex_miaosha_src_20261230_140000.tar.gz ai
```

## 常见故障排查

- **Garage 启动报 `metadata_dir`/`data_dir` 错误**：确认使用的是 `dxflrs/garage:v2.2.0` 且 `data/garage/data` 与 `data/garage/meta` 目录分离。
- **Nacos 发布配置失败（403/401）**：确认 `.env` 中 `NACOS_AUTH_TOKEN` 为 Base64 且解码后不少于 32 字节；并确认 `bootstrap.sh` 的 `init_admin_accounts` 已用 `INIT_ADMIN_PASSWORD` 初始化 `nacos.users`（重跑 `./bootstrap.sh` 可幂等补齐）。
- **服务启动报错 `Unable to decrypt`（Jasypt）**：确认 `.env` 中 `JASYPT_PASSWORD` 与各服务 `application-prod.yaml` 中 `ENC(...)` 密文加密时使用的密钥一致。
- **XXL-Job 执行器注册失败**：`finance_boot/application-prod.yaml` 默认配置了 `accessToken`，如调整了 `.env` 中的 `XXL_ACCESS_TOKEN`，需同步更新 Nacos 或应用配置。
