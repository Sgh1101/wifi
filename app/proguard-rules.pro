# 사용하는 라이브러리(CameraX, ML Kit, Compose)는 자체 consumer 규칙을 갖고 있어서 대부분 추가 규칙이 필요 없어요.

# 오류 보고서(Play Console)에 줄 번호가 나오도록 남겨요. 이름은 mapping.txt로 되돌려져요.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ScanViewModel은 안드로이드가 리플렉션으로 만들어요. (lifecycle 라이브러리 규칙에도 있지만,
# 줄이기에서 생성자가 지워지면 앱이 켜지자마자 죽어서 한 번 더 못 박아 둬요.)
-keepclassmembers class io.github.sgh1101.wifiscan.ui.scan.ScanViewModel {
    <init>(android.app.Application);
}
