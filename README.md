# 와이파이 스캔

와이파이 스티커나 안내문을 카메라로 비추면 **이름(SSID)과 비밀번호를 읽어서 바로 저장·연결**해 주는 안드로이드 앱이에요.

```
앱 실행 → 비추기 → 결과 카드가 자동으로 뜸 → [연결하기] → 시스템 창에서 [저장] → 완료
```

- 메뉴·로그인·광고 없음
- **인터넷 권한이 아예 없어요.** 비밀번호가 밖으로 나갈 길이 없어요. (CI가 APK마다 검사해요)
- 글자 인식은 폰 안에서만 해요 (ML Kit 한국어 모델 내장)

## 폰에 설치하기

1. GitHub 저장소의 **Actions** 탭 → 원하는 커밋의 빌드 → 아래 **Artifacts**에서 `wifi-scan-debug-apk` 다운로드
2. 압축을 풀고 `wifi-scan-xxxxxxx.apk` 설치 (처음이면 "출처를 알 수 없는 앱 설치" 허용)

모든 빌드가 같은 디버그 키로 서명돼서, 새 버전을 지우지 않고 덮어 설치할 수 있어요.

> 안드로이드 11 이상에서 동작해요 (시스템 "네트워크 저장" 창이 11부터 있어요). 최신 안드로이드 17(API 37) 기준으로 만들었어요.

## 직접 빌드하기

- Android Studio에서 이 폴더를 열고 실행하거나
- 터미널에서 `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`

JDK 17 이상이 필요해요. (Gradle 9.8 · AGP 9.4 · Kotlin 2.4)

## 기술

Kotlin · Jetpack Compose · CameraX · ML Kit 글자 인식(한국어, 모델 내장) · `Settings.ACTION_WIFI_ADD_NETWORKS`
