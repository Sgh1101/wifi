# 와이파이 비추기 개인정보처리방침

시행일: 2026년 10월 6일

"와이파이 비추기"(이하 "앱")는 이용자의 개인정보를 **수집하지 않고, 폰 밖으로 보내지 않고, 다른 사람에게 주지 않아요.**
아래에 앱이 정보를 어떻게 다루는지 자세히 적었어요.

## 1. 수집하는 정보

없어요. 앱은 이름·이메일·전화번호·위치·연락처·기기 식별자(광고 ID 포함)·사용 기록을 수집하지 않아요.
회원가입이나 로그인도 없어요.

## 2. 카메라와 사진

- 카메라는 [스캔] 탭에서 와이파이 스티커나 안내문의 글자를 읽을 때만 써요. 영상과 사진은 저장하지 않고, 어디로도 보내지 않아요.
- "갤러리 사진으로 하기"를 고르면, 이용자가 시스템 사진 선택기에서 직접 고른 사진 한 장만 앱이 받아요. 앱은 갤러리 전체를 볼 수 없어요(저장소 권한이 없어요). 이 사진도 글자를 읽는 데만 쓰고 저장하지 않아요.
- 글자 읽기는 Google ML Kit의 한국어 글자 인식 모델로 **폰 안에서만** 이뤄져요. 모델이 앱에 들어 있어서 따로 내려받지도 않아요.

## 3. 와이파이 이름과 비밀번호

- 읽은 이름과 비밀번호는 화면에 보여주고, 이용자가 [연결하기]를 누르면 안드로이드 시스템의 "네트워크 저장" 창으로 넘겨요. 시스템 창에서 이용자가 [저장]을 눌러야 저장돼요.
- 다른 폰이 연결할 수 있도록 보여주는 와이파이 QR도 폰 안에서 만들어서 화면에만 보여줘요.

## 4. 최근 기록 (선택 사항, 기본은 꺼짐)

- 이용자가 직접 "최근 기록 남기기"를 켜면, 저장한 와이파이의 이름·비밀번호·보안 방식을 **이 폰 안에만** 보관해요.
- 보관할 때는 안드로이드 키스토어에 있는 키로 암호화해요. 클라우드 백업이나 새 폰으로 옮기는 대상에서도 빠져 있어요.
- 설정에서 끄거나, 기록을 하나씩 지우거나, 앱을 지우면 기록이 없어져요. 끄면 기록이 모두 지워져요.

## 5. 인터넷과 외부 구성요소

- 앱에는 **인터넷 권한이 없어요.** 그래서 비밀번호든 사진이든 사용 정보든, 어떤 정보도 앱 밖으로 보낼 수 없어요.
- 광고, 사용 통계·분석, 오류 수집 도구를 쓰지 않아요.
- 앱이 쓰는 외부 구성요소는 Google ML Kit(글자 인식), AndroidX·CameraX(화면과 카메라), ZXing(QR 만들기)이에요. 모두 폰 안에서만 동작해요.
- ML Kit은 원래 사용량·성능 지표를 Google에 보낼 수 있게 만들어져 있어요. 하지만 이 앱에는 인터넷 권한이 없어서 아무것도 보내지 못해요.

## 6. 앱이 쓰는 권한

| 권한 | 쓰는 이유 |
|---|---|
| 카메라 | 스티커를 비춰서 글자를 읽어요 |
| 진동 | 이름과 비밀번호를 찾으면 짧게 진동으로 알려줘요 |
| 와이파이 상태 보기 | 완료 화면에서 폰의 와이파이가 꺼져 있는지만 확인해요 |
| 네트워크 상태 보기 | ML Kit 라이브러리가 넣는 권한이에요. 연결 상태를 읽기만 해요 |

## 7. 어린이

앱은 어린이를 대상으로 하지 않아요. 그리고 어떤 나이의 이용자 정보도 수집하지 않아요.

## 8. 이 방침이 바뀔 때

내용이 바뀌면 이 페이지에 새 시행일과 함께 올려요.

## 9. 문의

개인정보에 관한 문의는 아래로 보내 주세요.

**{{문의 이메일}}**

---

## English summary

**Wi-Fi Aim (와이파이 비추기)** does not collect, transmit or share any personal data.

- The camera is used only to read Wi-Fi names and passwords from stickers or notices. Images are processed on the device by Google ML Kit (bundled model) and are never saved or sent anywhere.
- The app has **no INTERNET permission**, so nothing can leave the device. No ads, no analytics, no accounts.
- The optional "recent history" feature (off by default) stores saved networks on the device only, encrypted with an Android Keystore key, and is excluded from cloud backup. Turning it off deletes the history.
- Contact: {{CONTACT_EMAIL}}
