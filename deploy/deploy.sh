#!/usr/bin/env bash
# 日常手动部署脚本（Drone 兜底）
# 用法:
#   ./deploy.sh pull [service...]          # 从 Gitee 拉取最新代码并增量构建重启
#   ./deploy.sh local <tar.gz> [service...] # 解包本地上传源码包并构建重启
# 可选 service: gateway user finance oss ai front（留空则全量）
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib/common.sh
source "${SCRIPT_DIR}/lib/common.sh"

usage() {
  echo "用法:"
  echo "  $0 pull [service...]"
  echo "  $0 local <源码包.tar.gz> [service...]"
  echo "可选 service: gateway user finance oss ai front"
  exit 1
}

[ $# -lt 1 ] && usage
MODE="$1"
shift

check_prerequisites
load_and_validate_env

case "$MODE" in
  pull)
    local_branch="${GIT_BRANCH:-master}"
    for name in backend front mobile; do
      dir="${SRC_ROOT}/${name}"
      if [ ! -d "${dir}/.git" ]; then
        log_error "未找到仓库 ${dir}，请先执行一次 bootstrap.sh"
        exit 1
      fi
      log_info "拉取 ${name} (${local_branch})..."
      git -C "$dir" pull origin "$local_branch"
    done
    ;;
  local)
    [ $# -lt 1 ] && usage
    PKG="$1"
    shift
    if [ ! -f "$PKG" ]; then
      log_error "源码包不存在: ${PKG}"
      exit 1
    fi
    log_info "解压源码包 ${PKG} -> ${SRC_ROOT}..."
    mkdir -p "$SRC_ROOT"
    tar -xzf "$PKG" -C "$SRC_ROOT"
    ;;
  *)
    usage
    ;;
esac

deploy_selected_services "$@"
verify_services_health "$@"
log_info "部署完成！"
