# 와이파이 비추기 개인정보처리방침

시행일: 2026년 12월 29일

"와이파이 비추기"(이하 "앱")는 이용자가 스캔한 **와이파이 이름·비밀번호·카메라 영상을 수집하지 않고, 폰 밖으로 보내지 않아요.**
다만 앱의 일부 화면에 광고(Google AdMob)가 나오기 때문에, **광고 서비스가 광고를 보여주려고 기기 정보를 쓸 수 있어요.**
아래에 앱이 정보를 어떻게 다루는지 자세히 적었어요.

## 1. 앱이 직접 수집하는 정보

없어요. 앱은 이름·이메일·전화번호·위치·연락처를 수집하지 않아요. 회원가입이나 로그인도 없어요.
(광고 서비스가 쓰는 정보는 아래 5번에 따로 적었어요.)

## 2. 카메라와 사진

- 카메라는 [스캔] 탭에서 와이파이 스티커나 안내문의 글자를 읽을 때만 써요. 영상과 사진은 저장하지 않고, 어디로도 보내지 않아요.
- "갤러리 사진으로 하기"를 고르면, 이용자가 시스템 사진 선택기에서 직접 고른 사진 한 장만 앱이 받아요. 앱은 갤러리 전체를 볼 수 없어요(저장소 권한이 없어요). 이 사진도 글자를 읽는 데만 쓰고 저장하지 않아요.
- 글자 읽기는 Google ML Kit의 한국어 글자 인식 모델로 **폰 안에서만** 이뤄져요. 모델이 앱에 들어 있어서 따로 내려받지도 않아요.

## 3. 와이파이 이름과 비밀번호

- 읽은 이름과 비밀번호는 화면에 보여주고, 이용자가 [연결하기]를 누르면 안드로이드 시스템의 "네트워크 저장" 창으로 넘겨요. 시스템 창에서 이용자가 [저장]을 눌러야 저장돼요.
- 앱은 이 정보를 인터넷으로 보내지 않아요. 광고 요청에도 담지 않아요.
- 다른 폰이 연결할 수 있도록 보여주는 와이파이 QR도 폰 안에서 만들어서 화면에만 보여줘요.

## 4. 최근 기록 (선택 사항, 기본은 꺼짐)

- 이용자가 직접 "최근 기록 남기기"를 켜면, 저장한 와이파이의 이름·비밀번호·보안 방식을 **이 폰 안에만** 보관해요.
- 보관할 때는 안드로이드 키스토어에 있는 키로 암호화해요. 클라우드 백업이나 새 폰으로 옮기는 대상에서도 빠져 있어요.
- 설정에서 끄거나, 기록을 하나씩 지우거나, 앱을 지우면 기록이 없어져요. 끄면 기록이 모두 지워져요.

## 5. 광고 (Google AdMob)

- 앱의 **기록 · 설정 화면 맨 아래에 작은 배너 광고 하나**가 나와요. 스캔 화면, 결과 카드, 완료 화면, QR 화면에는 광고가 없어요.
- 광고를 보여주려고 Google AdMob(Google LLC)의 광고 SDK가 인터넷으로 다음과 같은 정보를 수집하고 쓸 수 있어요: 광고 ID(광고 식별자), IP 주소(대략적인 위치를 짐작하는 데 쓰일 수 있어요), 기기·운영체제·앱 정보, 광고를 보고 누른 기록, 오류·성능 진단 정보.
  이 정보는 광고 제공, 광고 성과 측정, 부정 사용 방지, 서비스 개선에 쓰여요.
- 앱은 광고 SDK에 와이파이 이름·비밀번호·카메라 영상·갤러리 사진을 주지 않아요.
- 광고 SDK가 수집한 정보는 [Google 개인정보처리방침](https://policies.google.com/privacy)과 [Google이 파트너 사이트나 앱의 정보를 사용하는 방법](https://policies.google.com/technologies/partner-sites)에 따라 처리돼요.
- **맞춤 광고 끄기**: 안드로이드 설정 → Google(또는 개인정보 보호) → 광고에서 "광고 맞춤설정"을 끄거나 광고 ID를 삭제할 수 있어요. (메뉴 이름은 기기마다 조금 달라요)
- 앱은 이 밖의 광고, 사용 통계·분석, 오류 수집 도구를 쓰지 않아요.

## 6. 그 밖의 외부 구성요소

- Google ML Kit(글자 인식), AndroidX·CameraX(화면과 카메라), ZXing(QR 만들기)을 써요. 글자 인식과 QR 만들기는 모두 폰 안에서만 해요.
- ML Kit은 API 사용량·성능 같은 지표를 Google에 보낼 수 있게 만들어져 있어요. 앱에 인터넷 권한이 있으니 이 지표가 보내질 수 있어요. 카메라 영상, 사진, 인식된 글자는 보내지 않아요.

## 7. 앱이 쓰는 권한

| 권한 | 쓰는 이유 |
|---|---|
| 카메라 | 스티커를 비춰서 글자를 읽어요 |
| 진동 | 이름과 비밀번호를 찾으면 짧게 진동으로 알려줘요 |
| 와이파이 상태 보기 | 완료 화면에서 폰의 와이파이가 꺼져 있는지만 확인해요 |
| 인터넷 | 광고(Google AdMob)를 불러와요. 와이파이 이름·비밀번호는 보내지 않아요 |
| 네트워크 상태 보기 | 광고·ML Kit 라이브러리가 넣는 권한이에요. 연결 상태를 읽기만 해요 |
| 절전 해제 · 포그라운드 서비스 | 광고 라이브러리가 넣는 보통 권한이에요. 앱이 직접 쓰지는 않아요 |
| 광고 ID | 광고 SDK가 광고를 보여주고 성과를 재는 데 써요. 설정에서 삭제할 수 있어요 |

## 8. 어린이

앱은 어린이를 대상으로 하지 않아요.

## 9. 보관과 삭제

- 앱이 직접 보관하는 정보는 폰 안의 최근 기록(선택 사항)뿐이고, 앱을 지우면 함께 지워져요.
- 광고 SDK가 수집한 정보는 Google이 보관해요. 위 5번의 방법으로 광고 맞춤설정을 끄거나 광고 ID를 삭제할 수 있어요.

## 10. 이 방침이 바뀔 때

내용이 바뀌면 이 페이지에 새 시행일과 함께 올려요.

## 11. 문의

개인정보에 관한 문의는 아래로 보내 주세요.

**sghj1101@gmail.com**

---

## English summary

**Wi-Fi Aim (와이파이 비추기)** does not collect, transmit or share the Wi-Fi names, passwords or camera images you scan.

- The camera is used only to read Wi-Fi names and passwords from stickers or notices. Images are processed on the device by Google ML Kit (bundled model) and are never saved or sent anywhere by the app.
- The app shows **one small banner ad (Google AdMob)** at the bottom of the History and Settings screens only. There are no ads on the scan, result, done or QR screens. To serve ads, the AdMob SDK may collect your advertising ID, IP address (approximate location), device and app information, ad interactions and diagnostics. The app never passes Wi-Fi names, passwords or images to the ad SDK. You can reset your advertising ID or turn off ad personalization in Android settings. See the [Google Privacy Policy](https://policies.google.com/privacy).
- Google ML Kit may send API usage and performance metrics to Google (never images or recognized text).
- The optional "recent history" feature (off by default) stores saved networks on the device only, encrypted with an Android Keystore key, and is excluded from cloud backup. Turning it off deletes the history.
- No accounts, no sign-in. Contact: sghj1101@gmail.com
