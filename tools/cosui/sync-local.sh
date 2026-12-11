#!/usr/bin/env bash
# 本地手动同步上游（等价于 CI 的变基逻辑）
set -euo pipefail

git fetch --no-tags upstream main
if git merge-base --is-ancestor upstream/main HEAD; then
  echo "已包含上游最新提交，无需变基。"
  exit 0
fi

if ! git rebase upstream/main; then
  echo
  echo "出现冲突，冲突文件："
  git diff --name-only --diff-filter=U || true
  echo
  echo "按 cosui-docs/SYNC.md 的“冲突高发点”解决后执行："
  echo "  git add -A && git rebase --continue"
  exit 1
fi

git push --force-with-lease origin HEAD:main
echo "已同步并推送。"
