#!/usr/bin/env bash
# 公共构建、运行与健康检查函数库（供 bootstrap.sh 与 deploy.sh 复用）

set -euo pipefail

DEPLOY_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ENV_FILE="${DEPLOY_DIR}/.env"
SRC_ROOT="${SRC_ROOT:-/opt/alex_miaosha/src}"
BUILD_ROOT="${BUILD_ROOT:-/opt/alex_miaosha/build}"
LOG_ROOT="${LOG_ROOT:-/opt/alex_miaosha/logs}"

log_info()  { echo -e "\033[32m[INFO]\033[0m $*"; }
log_warn()  { echo -e "\033[33m[WARN]\033[0m $*"; }
log_error() { echo -e "\033[31m[ERROR]\033[0m $*" >&2; }

check_prerequisites() {
  local missing=()
  for cmd in docker git curl openssl envsubst htpasswd md5sum; do
    command -v "$cmd" >/dev/null 2>&1 || missing+=("$cmd")
  done
  if ! docker compose version >/dev/null 2>&1; then
    missing+=("docker-compose-plugin")
  fi
  if [ ${#missing[@]} -gt 0 ]; then
    log_error "缺少必要工具: ${missing[*]}"
    log_error "CentOS/RHEL 安装参考: dnf install -y git curl openssl gettext docker-ce docker-compose-plugin"
    log_error "Ubuntu/Debian 安装参考: apt-get update && apt-get install -y git curl openssl gettext-base docker.io docker-compose-v2"
    exit 1
  fi
}

load_and_validate_env() {
  if [ ! -f "$ENV_FILE" ]; then
    log_error "未找到 ${ENV_FILE}，请先执行: cp ${DEPLOY_DIR}/.env.example ${ENV_FILE} 并填写必填项"
    exit 1
  fi
  set -a
  # shellcheck disable=SC1090
  source "$ENV_FILE"
  set +a

  local required_vars=(MYSQL_ROOT_PASSWORD REDIS_PASSWORD JASYPT_PASSWORD BACKEND_REPO_URL FRONT_REPO_URL MOBILE_REPO_URL)
  for v in "${required_vars[@]}"; do
    local val="${!v:-}"
    if [ -z "$val" ] || [[ "$val" == CHANGE_ME_* ]]; then
      log_error ".env 中必填项 ${v} 未填写或仍为占位符"
      exit 1
    fi
  done
}

set_env_kv() {
  local key="$1" val="$2"
  if grep -qE "^${key}=" "$ENV_FILE"; then
    sed -i "s|^${key}=.*|${key}=${val}|" "$ENV_FILE"
  else
    echo "${key}=${val}" >> "$ENV_FILE"
  fi
  export "${key}=${val}"
}

ensure_auto_secrets() {
  [ -z "${NACOS_PASSWORD:-}" ]             && set_env_kv NACOS_PASSWORD "$(openssl rand -hex 12)"
  [ -z "${NACOS_AUTH_TOKEN:-}" ]          && set_env_kv NACOS_AUTH_TOKEN "$(openssl rand -base64 32 | tr -d '\n')"
  [ -z "${NACOS_AUTH_IDENTITY_KEY:-}" ]   && set_env_kv NACOS_AUTH_IDENTITY_KEY "nacos_id_$(openssl rand -hex 4)"
  [ -z "${NACOS_AUTH_IDENTITY_VALUE:-}" ] && set_env_kv NACOS_AUTH_IDENTITY_VALUE "$(openssl rand -hex 16)"
  [ -z "${XXL_ACCESS_TOKEN:-}" ]          && set_env_kv XXL_ACCESS_TOKEN "$(openssl rand -hex 16)"
  [ -z "${GARAGE_RPC_SECRET:-}" ]         && set_env_kv GARAGE_RPC_SECRET "$(openssl rand -hex 32)"
  [ -z "${GARAGE_ADMIN_TOKEN:-}" ]        && set_env_kv GARAGE_ADMIN_TOKEN "$(openssl rand -hex 24)"
  [ -z "${JWT_CLIENT_ID:-}" ]             && set_env_kv JWT_CLIENT_ID "$(openssl rand -hex 16)"
  [ -z "${JWT_BASE64_SECRET:-}" ]         && set_env_kv JWT_BASE64_SECRET "$(openssl rand -base64 32 | tr -d '\n')"
  [ -z "${INIT_ADMIN_PASSWORD:-}" ]       && set_env_kv INIT_ADMIN_PASSWORD "Admin_$(openssl rand -hex 6)"
  return 0
}

# 初始化三处管理员账号（SQL 基线不含密码哈希，密码来自 .env INIT_ADMIN_PASSWORD）
init_admin_accounts() {
  local pwd="${INIT_ADMIN_PASSWORD}"
  local bcrypt md5
  bcrypt="$(htpasswd -nbBC 10 "" "$pwd" | cut -d: -f2 | sed 's/^\$2y\$/\$2a\$/')"
  md5="$(printf '%s' "$pwd" | md5sum | awk '{print $1}')"
  local mysql_cmd="docker exec -i mysql mysql -uroot -p${MYSQL_ROOT_PASSWORD} -N -B"

  if [ "$($mysql_cmd -e "SELECT COUNT(*) FROM nacos.users WHERE username='nacos'" 2>/dev/null)" = "0" ]; then
    $mysql_cmd -e "INSERT INTO nacos.users (username, password, enabled) VALUES ('nacos', '${bcrypt}', 1);
                   INSERT INTO nacos.roles (username, role) VALUES ('nacos', 'ROLE_ADMIN');" 2>/dev/null
    log_info "已初始化 Nacos 管理员账号 (nacos)"
  fi

  if [ "$($mysql_cmd -e "SELECT COUNT(*) FROM alex_user.t_user" 2>/dev/null)" = "0" ]; then
    $mysql_cmd -e "INSERT INTO alex_user.t_user (id, username, password, status, is_delete, create_time) VALUES (1, 'admin', '${bcrypt}', '1', 0, NOW());
                   INSERT INTO alex_user.t_org_user_info (id, org_id, user_id, status, is_delete, create_time) VALUES (1, '0', '1', '1', 0, NOW());
                   INSERT INTO alex_user.t_role_user_info (id, role_id, user_id, status, is_delete, create_time) VALUES (1, 1746681834919378946, 1, '1', 0, NOW());" 2>/dev/null
    log_info "已初始化业务系统管理员账号 (admin / super_super)"
  fi

  if [ "$($mysql_cmd -e "SELECT COUNT(*) FROM xxl_job.xxl_job_user" 2>/dev/null)" = "0" ]; then
    $mysql_cmd -e "INSERT INTO xxl_job.xxl_job_user (id, username, password, role, permission) VALUES (1, 'admin', '${md5}', 1, NULL);" 2>/dev/null
    log_info "已初始化 XXL-Job 管理员账号 (admin)"
  fi
  log_info "初始管理员统一密码见 deploy/.env 中的 INIT_ADMIN_PASSWORD"
}

maven_build_backend() {
  local backend_dir="${SRC_ROOT}/backend"
  log_info "开始 Maven 编译后端项目 (${backend_dir})..."
  local settings_arg=""
  [ -f "${backend_dir}/settings-ci.xml" ] && settings_arg="-s settings-ci.xml"
  docker run --rm \
    -v "${backend_dir}:/src" \
    -v "alex_miaosha_m2:/root/.m2" \
    -w /src \
    maven:3.8-openjdk-17 \
    mvn clean package -DskipTests=true ${settings_arg} -B
}

# 构建并启动单个后端微服务: build_and_run_java <name> <module_rel_dir> <jar_name> <port> <memory>
build_and_run_java() {
  local name="$1" rel_dir="$2" jar_name="$3" port="$4" mem="$5"
  local stage_dir="${BUILD_ROOT}/${name}"
  local src_mod="${SRC_ROOT}/backend/${rel_dir}"

  mkdir -p "$stage_dir" "$LOG_ROOT"
  cp -f "${src_mod}/target/${jar_name}" "${stage_dir}/"
  cp -f "${src_mod}/Dockerfile" "${stage_dir}/"

  log_info "构建镜像 alex_miaosha_${name}:latest ..."
  docker build -t "alex_miaosha_${name}:latest" "$stage_dir"

  log_info "启动容器 ${name} (端口 ${port}, 内存 ${mem})..."
  docker rm -f "$name" >/dev/null 2>&1 || true
  local env_args=()
  [ -n "${NACOS_PASSWORD:-}" ] && env_args+=(-e "NACOS_PASSWORD=${NACOS_PASSWORD}")
  docker run -d \
    --name "$name" \
    --network alex_miaosha_net \
    -p "${port}:${port}" \
    --memory="$mem" \
    --memory-swap="$mem" \
    --cpus=0.5 \
    --log-opt max-size=10m \
    --log-opt max-file=30 \
    --restart unless-stopped \
    "${env_args[@]}" \
    -v "${LOG_ROOT}:/logs" \
    "alex_miaosha_${name}:latest" >/dev/null
}

build_and_run_front() {
  local front_src="${SRC_ROOT}/front"
  local mobile_src="${SRC_ROOT}/mobile"
  local stage_dir="${BUILD_ROOT}/front"
  local base_api="${VITE_APP_BASE_API:-/api}"

  log_info "构建 PC 前端 (VITE_APP_BASE_API=${base_api})..."
  docker run --rm \
    -v "${front_src}:/app" \
    -w /app \
    -e "VITE_APP_BASE_API=${base_api}" \
    node:24-alpine \
    sh -c "npm install -g pnpm@12.4.2 --registry=https://registry.npmmirror.com && pnpm config set registry https://registry.npmmirror.com && pnpm install --frozen-lockfile && pnpm build:prod"

  log_info "构建 Mobile 前端 (VITE_APP_BASE_API=${base_api})..."
  docker run --rm \
    -v "${mobile_src}:/app" \
    -w /app \
    -e "VITE_APP_BASE_API=${base_api}" \
    node:24-alpine \
    sh -c "npm install -g pnpm@12.4.2 --registry=https://registry.npmmirror.com && pnpm config set registry https://registry.npmmirror.com && pnpm install --frozen-lockfile && pnpm build"

  rm -rf "$stage_dir"
  mkdir -p "${stage_dir}/pc" "${stage_dir}/mobile"
  cp -rf "${front_src}/Dockerfile" "${stage_dir}/"
  cp -rf "${front_src}/docker/nginx.conf" "${stage_dir}/"
  cp -rf "${front_src}/dist" "${stage_dir}/pc/"
  cp -rf "${mobile_src}/dist" "${stage_dir}/mobile/"

  log_info "构建双端合一前端镜像 alex_miaosha_front:latest ..."
  docker build -t "alex_miaosha_front:latest" "$stage_dir"

  log_info "启动容器 alex_front (80:3000, 443:443, 内存 256m)..."
  docker rm -f alex_front >/dev/null 2>&1 || true
  docker run -d \
    --name alex_front \
    --network alex_miaosha_net \
    -p 80:3000 -p 443:443 \
    --memory=256m \
    --log-opt max-size=10m \
    --log-opt max-file=30 \
    --restart unless-stopped \
    "alex_miaosha_front:latest" >/dev/null
}

deploy_selected_services() {
  local targets=("$@")
  [ ${#targets[@]} -eq 0 ] && targets=(gateway user finance oss ai front)

  local need_maven=false
  for t in "${targets[@]}"; do
    case "$t" in
      gateway|user|finance|oss|ai) need_maven=true ;;
    esac
  done
  $need_maven && maven_build_backend

  for t in "${targets[@]}"; do
    case "$t" in
      gateway) build_and_run_java gateway "alex_miaosha_gateway"                  "alex_miaosha_gateway-1.0-SNAPSHOT.jar" 30001 768m ;;
      user)    build_and_run_java user    "alex_miaosha_user/user_boot"           "user_boot-1.0-SNAPSHOT.jar"            30006 768m ;;
      finance) build_and_run_java finance "alex_miaosha_finance/finance_boot"     "finance_boot-1.0-SNAPSHOT.jar"         30008 1024m ;;
      oss)     build_and_run_java oss     "alex_miaosha_oss/oss_boot"             "oss_boot-1.0-SNAPSHOT.jar"             30009 768m ;;
      ai)      build_and_run_java ai      "alex_miaosha_ai/ai_boot"               "ai_boot-1.0-SNAPSHOT.jar"              32010 768m ;;
      front)   build_and_run_front ;;
      *)       log_error "未知服务名: ${t} (可选: gateway user finance oss ai front)"; exit 1 ;;
    esac
  done
}

verify_services_health() {
  local targets=("$@")
  [ ${#targets[@]} -eq 0 ] && targets=(gateway user finance oss ai front)
  local failed=0

  for t in "${targets[@]}"; do
    local url="" cname="$t"
    case "$t" in
      gateway) url="http://127.0.0.1:30001/actuator/health" ;;
      user)    url="http://127.0.0.1:30006/actuator/health" ;;
      finance) url="http://127.0.0.1:30008/actuator/health" ;;
      oss)     url="http://127.0.0.1:30009/actuator/health" ;;
      ai)      url="http://127.0.0.1:32010/actuator/health" ;;
      front)   url="http://127.0.0.1:80/health"; cname="alex_front" ;;
    esac

    log_info "等待 ${cname} 就绪 (${url})..."
    local ok=false
    for _ in $(seq 1 30); do
      if [ "$t" = "front" ]; then
        curl -sf "$url" >/dev/null 2>&1 && ok=true && break
      else
        curl -sf "$url" 2>/dev/null | grep -q '"UP"' && ok=true && break
      fi
      sleep 5
    done

    if $ok; then
      log_info "[OK] ${cname} UP"
    else
      log_error "[FAIL] ${cname} 健康检查超时，最近日志："
      docker logs --tail 50 "$cname" || true
      failed=1
    fi
  done

  return "$failed"
}
