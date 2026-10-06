#!/usr/bin/env bash
# AAB가 서명돼 있는지 확인하고, 서명한 키의 지문(SHA-256)을 보여줘요.
# Play Console에 올린 업로드 키의 지문과 같아야 해요.
# 사용법: bash verify-aab.sh <aab 경로> [서명자 정보에 들어 있어야 하는 글자]
set -euo pipefail

aab="${1:?AAB 경로가 필요해요}"
expect="${2:-}"

ls -lh "$aab" | awk '{print $5, $NF}'

if ! jarsigner -verify "$aab" > jarsigner.txt 2>&1; then
  cat jarsigner.txt
  echo "::error::AAB 서명 검증에 실패했어요"
  exit 1
fi
if ! grep -q "jar verified" jarsigner.txt; then
  cat jarsigner.txt
  echo "::error::AAB가 서명돼 있지 않아요 (업로드 키 값 4개를 확인해 주세요)"
  exit 1
fi

keytool -printcert -jarfile "$aab" > cert.txt
grep -E "Owner:|SHA256:|Valid from:" cert.txt || cat cert.txt

if [ -n "$expect" ] && ! grep -q "$expect" cert.txt; then
  echo "::error::예상한 키로 서명되지 않았어요 ($expect)"
  exit 1
fi
echo "AAB 서명 확인 완료"
