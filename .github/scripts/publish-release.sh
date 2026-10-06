#!/usr/bin/env bash
# 파일을 GitHub 릴리스에 올려요. 릴리스가 없으면 만들고, 있으면 같은 이름의 파일을 덮어써요.
# 태그는 늘 이번 커밋으로 옮겨서 "최신" 빌드를 가리키게 해요.
# 사용법: bash publish-release.sh <태그> <제목> <릴리스 설명에 덧붙일 글> <파일>...
# (GH_TOKEN 환경변수가 있어야 해요. 설명 첫 줄에는 커밋과 빌드 번호가 자동으로 들어가요)
set -euo pipefail

tag="${1:?태그가 필요해요}"
title="${2:?제목이 필요해요}"
extra="${3:?설명이 필요해요}"
shift 3
[ "$#" -gt 0 ] || { echo "올릴 파일이 없어요"; exit 1; }

notes="커밋 ${GITHUB_SHA::7} · 빌드 #${GITHUB_RUN_NUMBER}"$'\n\n'"${extra}"

git tag -f "$tag" "$GITHUB_SHA"
git push -f origin "refs/tags/$tag"

if gh release view "$tag" >/dev/null 2>&1; then
  gh release upload "$tag" "$@" --clobber
  gh release edit "$tag" --notes "$notes"
else
  gh release create "$tag" "$@" --title "$title" --notes "$notes" --verify-tag --prerelease
fi
