#!/usr/bin/env bash
# 新服务器整机一键重建脚本（幂等，可重复执行）
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib/common.sh
source "${SCRIPT_DIR}/lib/common.sh"

COMPOSE_FILE="${DEPLOY_DIR}/docker-compose.middleware.yml"
RENDER_CONF_DIR="${DEPLOY_DIR}/conf/.rendered"
RENDER_NACOS_DIR="${DEPLOY_DIR}/nacos/.rendered"
NACOS_NAMESPACE_ID="439dbcdc-b721-4afd-abee-08184739eb75"
NACOS_GROUP="alex-miaosha-prod"

render_middleware_configs() {
  mkdir -p "$RENDER_CONF_DIR" "${DEPLOY_DIR}/data/mysql" "${DEPLOY_DIR}/data/redis" \
           "${DEPLOY_DIR}/data/garage/data" "${DEPLOY_DIR}/data/garage/meta" \
           "${DEPLOY_DIR}/logs/mysql" "${DEPLOY_DIR}/logs/xxljob"

  envsubst '${REDIS_PASSWORD}' \
    < "${DEPLOY_DIR}/conf/redis/redis.conf.template" > "${RENDER_CONF_DIR}/redis.conf"
  envsubst '${GARAGE_RPC_SECRET} ${GARAGE_ADMIN_TOKEN}' \
    < "${DEPLOY_DIR}/conf/garage/garage.toml.template" > "${RENDER_CONF_DIR}/garage.toml"
  envsubst '${MYSQL_ROOT_PASSWORD} ${NACOS_AUTH_TOKEN} ${NACOS_AUTH_IDENTITY_KEY} ${NACOS_AUTH_IDENTITY_VALUE}' \
    < "${DEPLOY_DIR}/conf/nacos/nacos-hostname.env.template" > "${RENDER_CONF_DIR}/nacos-hostname.env"
}

wait_mysql_healthy() {
  log_info "等待 MySQL 健康检查通过..."
  for _ in $(seq 1 40); do
    if [ "$(docker inspect -f '{{.State.Health.Status}}' mysql 2>/dev/null || true)" = "healthy" ]; then
      log_info "MySQL 已就绪"
      return 0
    fi
    sleep 3
  done
  log_error "MySQL 启动超时"
  docker logs --tail 50 mysql || true
  exit 1
}

wait_nacos_ready() {
  log_info "等待 Nacos 8848 端口就绪..."
  for _ in $(seq 1 40); do
    if curl -sf "http://127.0.0.1:8848/nacos/" >/dev/null 2>&1; then
      log_info "Nacos 已就绪"
      return 0
    fi
    sleep 3
  done
  log_error "Nacos 启动超时"
  docker logs --tail 50 nacos || true
  exit 1
}

init_garage() {
  log_info "初始化 Garage layout 与 Bucket (common-bucket / user-bucket)..."
  sleep 3
  local node_id
  node_id="$(docker exec garage /garage node id -q | head -n1 | cut -d'@' -f1)"
  if [ -z "$node_id" ]; then
    log_error "无法获取 Garage Node ID"
    exit 1
  fi

  if ! docker exec garage /garage layout show 2>/dev/null | grep -q "$node_id"; then
    docker exec garage /garage layout assign -z dc1 -c 1G "$node_id"
    docker exec garage /garage layout apply --version 1
  fi

  for bucket in common-bucket user-bucket; do
    if ! docker exec garage /garage bucket list 2>/dev/null | grep -qw "$bucket"; then
      docker exec garage /garage bucket create "$bucket"
    fi
    docker exec garage /garage bucket website --allow "$bucket" >/dev/null 2>&1 || true
  done

  if [ -z "${GARAGE_S3_ACCESS_KEY:-}" ] || [ -z "${GARAGE_S3_SECRET_KEY:-}" ]; then
    local key_out
    if docker exec garage /garage key list 2>/dev/null | grep -q "alex-miaosha-key"; then
      log_warn "Garage 已存在 alex-miaosha-key 但 .env 未记录，请手动补全或删除旧 key 后重跑"
    else
      key_out="$(docker exec garage /garage key create alex-miaosha-key)"
      local ak sk
      ak="$(echo "$key_out" | awk -F': ' '/Key ID:/{print $2}' | tr -d '[:space:]')"
      sk="$(echo "$key_out" | awk -F': ' '/Secret key:/{print $2}' | tr -d '[:space:]')"
      set_env_kv GARAGE_S3_ACCESS_KEY "$ak"
      set_env_kv GARAGE_S3_SECRET_KEY "$sk"
    fi
  fi

  for bucket in common-bucket user-bucket; do
    docker exec garage /garage bucket allow --read --write --owner "$bucket" --key alex-miaosha-key >/dev/null
  done
  log_info "Garage 初始化完成"
}

publish_nacos_configs() {
  # Nacos v3 Admin API（v1 OpenAPI 已在 3.2.0+ 移除，console 类 v1 在 3.1.x 已 410）
  # 统一响应为 JSON：{"code":0,"message":"success","data":...}，accessToken 走请求头
  log_info "登录 Nacos v3 OpenAPI 并推送 ${NACOS_GROUP} 10 份配置..."
  local token
  token="$(curl -sf -X POST "http://127.0.0.1:8848/nacos/v3/auth/user/login" \
    -d "username=nacos&password=${NACOS_PASSWORD}" | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p' || true)"

  if [ -z "$token" ] && [ "${NACOS_PASSWORD}" != "nacos" ]; then
    log_info "首次初始化：使用默认凭据登录并更新 Nacos 管理员密码..."
    token="$(curl -sf -X POST "http://127.0.0.1:8848/nacos/v3/auth/user/login" \
      -d "username=nacos&password=nacos" | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p' || true)"
    if [ -n "$token" ]; then
      curl -sf -X PUT "http://127.0.0.1:8848/nacos/v3/auth/user" \
        -H "accessToken: ${token}" \
        --data-urlencode "username=nacos" \
        --data-urlencode "newPassword=${NACOS_PASSWORD}" >/dev/null
      token="$(curl -sf -X POST "http://127.0.0.1:8848/nacos/v3/auth/user/login" \
        -d "username=nacos&password=${NACOS_PASSWORD}" | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p' || true)"
    fi
  fi

  if [ -z "$token" ]; then
    log_error "Nacos 登录失败，请确认 .env 中 NACOS_PASSWORD 与 nacos.users 凭据一致"
    exit 1
  fi

  export DEFAULT_USER_PASSWORD="${DEFAULT_USER_PASSWORD:-1234@com}"

  # 幂等创建命名空间（若 01-nacos.sql 已预置则自动跳过；失败不阻断，由 SQL 兜底）
  curl -sf -X POST "http://127.0.0.1:8848/nacos/v3/admin/core/namespace" \
    -H "accessToken: ${token}" \
    --data-urlencode "namespaceId=${NACOS_NAMESPACE_ID}" \
    --data-urlencode "namespaceName=${NACOS_GROUP}" \
    --data-urlencode "namespaceDesc=prod" >/dev/null 2>&1 || true

  mkdir -p "$RENDER_NACOS_DIR"
  local subst_vars='${REDIS_PASSWORD} ${JASYPT_PASSWORD} ${JWT_CLIENT_ID} ${JWT_BASE64_SECRET} ${DEFAULT_USER_PASSWORD} ${GARAGE_S3_ACCESS_KEY} ${GARAGE_S3_SECRET_KEY} ${OSS_PUBLIC_URL} ${WECHAT_APP_ID} ${WECHAT_APP_SECRET} ${WECHAT_USER_ID} ${XXL_ACCESS_TOKEN} ${AI_DEEPSEEK_API_KEY} ${AI_SENSENOVA_API_KEY} ${AI_SENSENOVA_VISION_MODEL}'

  for tpl in "${DEPLOY_DIR}"/nacos/*.yaml; do
    local filename
    filename="$(basename "$tpl")"
    envsubst "$subst_vars" < "$tpl" > "${RENDER_NACOS_DIR}/${filename}"

    local resp
    resp="$(curl -sf -X POST "http://127.0.0.1:8848/nacos/v3/admin/cs/config" \
      -H "accessToken: ${token}" \
      --data-urlencode "namespaceId=${NACOS_NAMESPACE_ID}" \
      --data-urlencode "groupName=${NACOS_GROUP}" \
      --data-urlencode "dataId=${filename}" \
      --data-urlencode "type=yaml" \
      --data-urlencode "content@${RENDER_NACOS_DIR}/${filename}")"
    if ! printf '%s' "$resp" | grep -q '"code":0'; then
      log_error "发布 Nacos 配置失败: ${filename} -> ${resp}"
      exit 1
    fi
    log_info "已发布 Nacos 配置: ${filename}"
  done
}

sync_repos() {
  mkdir -p "$SRC_ROOT"
  local branch="${GIT_BRANCH:-master}"
  local repos=("backend:${BACKEND_REPO_URL}" "front:${FRONT_REPO_URL}" "mobile:${MOBILE_REPO_URL}")
  for item in "${repos[@]}"; do
    local dir="${SRC_ROOT}/${item%%:*}"
    local url="${item#*:}"
    if [ -d "${dir}/.git" ]; then
      log_info "更新仓库 ${dir} (${branch})..."
      git -C "$dir" fetch origin "$branch" && git -C "$dir" checkout "$branch" && git -C "$dir" pull origin "$branch"
    else
      log_info "克隆仓库 ${url} -> ${dir}..."
      git clone -b "$branch" "$url" "$dir"
    fi
  done
}

main() {
  check_prerequisites
  load_and_validate_env
  ensure_auto_secrets
  render_middleware_configs

  log_info "启动基础中间件 (mysql / redis / garage)..."
  docker compose -f "$COMPOSE_FILE" up -d mysql redis garage
  wait_mysql_healthy
  init_admin_accounts

  log_info "启动控制面中间件 (nacos / xxl-job-admin / garage-webui)..."
  docker compose -f "$COMPOSE_FILE" up -d nacos xxl-job-admin garage-webui
  wait_nacos_ready

  init_garage
  publish_nacos_configs
  sync_repos

  deploy_selected_services gateway user finance oss ai front
  verify_services_health gateway user finance oss ai front

  log_info "=========================================="
  log_info "alex_miaosha 整机一键重建完成！"
  log_info "前端入口: http://<服务器IP>:80"
  log_info "网关地址: http://<服务器IP>:30001"
  log_info "=========================================="
}

main "$@"
