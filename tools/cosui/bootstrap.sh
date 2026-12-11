#!/usr/bin/env bash
# 克隆 auraplayer-cosui 并配好 upstream 远端（Linux / macOS）
set -euo pipefail

repo_url="${1:-}"
directory="${2:-$HOME/Projects/auraplayer-cosui}"

if [ -z "$repo_url" ]; then
  read -r -p "仓库地址（https://github.com/<你>/auraplayer-cosui.git）: " repo_url
fi

if [ ! -d "$directory/.git" ]; then
  mkdir -p "$(dirname "$directory")"
  git clone "$repo_url" "$directory"
else
  git -C "$directory" pull --ff-only
fi

if ! git -C "$directory" remote get-url upstream >/dev/null 2>&1; then
  git -C "$directory" remote add upstream https://github.com/ColdP/AuraPlayer.git
fi
git -C "$directory" fetch --no-tags upstream main

git -C "$directory" remote -v
git -C "$directory" status -sb
