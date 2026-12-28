# 사용하는 라이브러리(CameraX, ML Kit, Compose)는 자체 consumer 규칙을 갖고 있어서 대부분 추가 규칙이 필요 없어요.

# 오류 보고서(Play Console)에 줄 번호가 나오도록 남겨요. 이름은 mapping.txt로 되돌려져요.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ScanViewModel은 안드로이드가 리플렉션으로 만들어요. (lifecycle 라이브러리 규칙에도 있지만,
# 줄이기에서 생성자가 지워지면 앱이 켜지자마자 죽어서 한 번 더 못 박아 둬요.)
-keepclassmembers class io.github.sgh1101.wifiscan.ui.scan.ScanViewModel {
    <init>(android.app.Application);
}

# AdMob SDK가 내부적으로 쓰는 WorkManager의 Room DB는 앱 시작 시 리플렉션으로 생성돼요.
# R8이 기본 생성자를 지우면 앱이 켜지자마자 InitializationProvider에서 죽어서 명시적으로 지켜요.
-keep class androidx.work.impl.WorkDatabase { *; }
-keep class androidx.work.impl.WorkDatabase_Impl { *; }

# ML Kit이 끌고 오는 firebase-components(16.1.0) 규칙에는 생성자 보존이 빠져 있어서,
# AGP 9 R8 full mode에서 CommonComponentRegistrar·VisionCommonRegistrar·TextRegistrar의
# 기본 생성자가 지워지고 MlKitInitProvider에서 앱이 켜지자마자 죽어요.
-keep class * implements com.google.firebase.components.ComponentRegistrar {
    <init>();
}
