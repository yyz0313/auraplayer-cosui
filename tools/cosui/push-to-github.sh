#!/usr/bin/env bash
# 把本仓库作为 ColdP/AuraPlayer 的 fork 推到 GitHub，并打开 Actions。
#
# 用法：
#   GH_TOKEN=github_pat_xxx ./tools/cosui/push-to-github.sh
#   GH_TOKEN=xxx ./tools/cosui/push-to-github.sh yanzi3313cpu   # 指定账号（默认取 token 所属账号）
#
# Token 需要 repo + workflow 权限（要推 .github/workflows，必须有 workflow）。
set -euo pipefail

REPO_NAME="${REPO_NAME:-auraplayer-cosui}"
UPSTREAM="ColdP/AuraPlayer"
API="https://api.github.com"

if [ -z "${GH_TOKEN:-}" ]; then
  echo "缺少 GH_TOKEN。示例：GH_TOKEN=github_pat_xxx $0" >&2
  exit 1
fi

api() {
  curl -sS -H "Authorization: Bearer ${GH_TOKEN}" \
       -H "Accept: application/vnd.github+json" \
       -H "X-GitHub-Api-Version: 2022-11-28" "$@"
}

LOGIN="${1:-$(api "${API}/user" | python3 -c 'import sys,json;print(json.load(sys.stdin)["login"])')}"
echo "账号：${LOGIN}"

# 1) 已存在就直接用；不存在则创建 fork（保留 fork 关系）
if api -o /dev/null -w "%{http_code}" "${API}/repos/${LOGIN}/${REPO_NAME}" | grep -q '^200$'; then
  echo "仓库已存在：${LOGIN}/${REPO_NAME}"
else
  echo "创建 fork：${UPSTREAM} -> ${LOGIN}/${REPO_NAME}"
  api -X POST "${API}/repos/${UPSTREAM}/forks" \
      -d "{\"name\":\"${REPO_NAME}\",\"default_branch_only\":true}" >/dev/null
  for i in $(seq 1 30); do
    sleep 2
    if api -o /dev/null -w "%{http_code}" "${API}/repos/${LOGIN}/${REPO_NAME}" | grep -q '^200$'; then break; fi
  done
fi

# 2) 推送 main（凭证只放在这次命令的 header 里，不写进 .git/config）
cd "$(git rev-parse --show-toplevel)"
AUTH=$(printf 'x-access-token:%s' "${GH_TOKEN}" | base64 | tr -d '\n')
echo "推送 main..."
git -c http.extraHeader="AUTHORIZATION: basic ${AUTH}" \
    push "https://github.com/${LOGIN}/${REPO_NAME}.git" HEAD:main --force-with-lease

# 3) origin 指向干净地址（不带 token）
git remote set-url origin "https://github.com/${LOGIN}/${REPO_NAME}.git"
git remote set-url upstream "https://github.com/${UPSTREAM}.git" 2>/dev/null || \
  git remote add upstream "https://github.com/${UPSTREAM}.git"

# 4) fork 默认关闭 Actions，显式打开
api -X PUT "${API}/repos/${LOGIN}/${REPO_NAME}/actions/permissions" \
    -d '{"enabled":true,"allowed_actions":"all"}' >/dev/null || \
  echo "提示：Actions 需要在网页 Settings -> Actions 手动 Enable"

# 5) 校验 fork 关系
api "${API}/repos/${LOGIN}/${REPO_NAME}" | python3 -c '
import sys, json
d = json.load(sys.stdin)
print("repo:", d["full_name"])
print("fork:", d["fork"], "| parent:", (d.get("parent") or {}).get("full_name"))
print("default_branch:", d["default_branch"], "| url:", d["html_url"])
'
