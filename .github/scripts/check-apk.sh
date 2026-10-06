#!/usr/bin/env bash
# APK 점검: 크기, 권한(인터넷 없음), 기기 요구사항, 16KB 페이지 크기 지원.
# 사용법: bash check-apk.sh <apk 경로>
set -euo pipefail

apk="${1:?APK 경로가 필요해요}"
bt_tool() { find "$ANDROID_HOME/build-tools" -name "$1" -type f | sort -V | tail -n 1; }
aapt2=$(bt_tool aapt2)
zipalign=$(bt_tool zipalign)

echo "::group::크기"
ls -lh "$apk" | awk '{print $5, $NF}'
echo "::endgroup::"

echo "::group::권한"
"$aapt2" dump permissions "$apk" | tee permissions.txt
echo "::endgroup::"
if grep -q "android.permission.INTERNET" permissions.txt; then
  echo "::error::APK에 INTERNET 권한이 들어 있어요"
  exit 1
fi

# 기기 요구사항(필수 기능)은 플레이스토어가 "이 앱을 설치할 수 있는 기기"를 거를 때 써요.
echo "::group::앱 정보와 기기 요구사항 (aapt2 badging)"
"$aapt2" dump badging "$apk" | grep -v -E "^application-(label|icon)-" | head -n 60 || true
echo "::endgroup::"

echo "::group::합쳐진 매니페스트"
"$aapt2" dump xmltree "$apk" --file AndroidManifest.xml | head -n 300 || true
echo "::endgroup::"

# 안드로이드 15+는 메모리 페이지가 16KB인 폰이 있어서, 네이티브 라이브러리(.so)가 거기에 맞아야 해요.
# 플레이스토어도 이걸 요구해요. 문제가 있어도 빌드를 멈추진 않고 경고만 남겨요.
echo "::group::16KB 페이지 크기"
if "$zipalign" -c -P 16 -v 4 "$apk" > zipalign.txt 2>&1; then
  echo "zip 정렬: OK"
else
  tail -n 15 zipalign.txt
  echo "::warning::.so 파일이 16KB 경계에 맞춰져 있지 않아요 (zipalign)"
fi

if command -v readelf >/dev/null 2>&1; then
  work=$(mktemp -d)
  unzip -q -o "$apk" 'lib/arm64-v8a/*.so' 'lib/x86_64/*.so' -d "$work" || true
  checked=0
  while IFS= read -r so; do
    checked=$((checked + 1))
    while read -r align; do
      if [ $((align)) -lt 16384 ]; then
        echo "::warning::${so#"$work"/}: 정렬이 $((align))바이트라서 16KB(16384)보다 작아요"
      fi
    done < <(readelf -lW "$so" | awk '$1 == "LOAD" { print $NF }')
  done < <(find "$work" -name '*.so' | sort)
  echo "ELF 정렬을 확인한 .so: ${checked}개"
else
  echo "readelf가 없어서 ELF 정렬 확인은 건너뛰어요"
fi
echo "::endgroup::"
