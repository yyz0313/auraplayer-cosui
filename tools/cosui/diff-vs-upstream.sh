#!/usr/bin/env bash
# 生成 cosui-docs/UPSTREAM_DIFF.md：证明“除适配外与上游一致”。
set -euo pipefail

root=$(git rev-parse --show-toplevel)
cd "$root"

if ! git remote get-url upstream >/dev/null 2>&1; then
  git remote add upstream https://github.com/ColdP/AuraPlayer.git
fi
git fetch --no-tags upstream main

tmp=$(mktemp)
{
  echo "# 与上游的差异（自动生成）"
  echo
  echo "- 上游：\`ColdP/AuraPlayer\` main @ \`$(git rev-parse --short=7 upstream/main)\`"
  echo "- 本分支：\`$(git rev-parse --short=7 HEAD)\`"
  echo "- 生成时间：\`$(date -u +%Y-%m-%dT%H:%M:%SZ)\`"
  echo
  echo "## 统计"
  echo
  echo '```'
  git diff --stat upstream/main
  echo '```'
  echo
  echo "## 文件清单"
  echo
  echo '```'
  git diff --name-status upstream/main
  echo '```'
} > "$tmp"

mv "$tmp" cosui-docs/UPSTREAM_DIFF.md
echo "已写入 cosui-docs/UPSTREAM_DIFF.md"
