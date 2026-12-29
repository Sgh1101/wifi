// AGP 9부터 Kotlin이 내장돼서 org.jetbrains.kotlin.android 플러그인은 필요 없어요.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// GitHub Actions에서 빌드하면 빌드 번호가 버전에 들어가요. (설정 탭의 버전으로 최신 빌드인지 확인할 수 있어요)
// 직접 빌드하면 번호 대신 local이 붙어요. 플레이스토어는 올릴 때마다 versionCode가 커져야 해서 빌드 번호를 그대로 써요.
val ciBuildNumber: Int? = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull()

// 플레이스토어에 올릴 때 쓰는 "업로드 키"는 환경변수로만 받아요. (키 파일과 비밀번호는 저장소에 두지 않아요. store/README.md 참고)
// 네 값이 모두 있을 때만 release 빌드를 이 키로 서명해요.
val uploadKeystorePath: String? = System.getenv("UPLOAD_KEYSTORE_FILE")?.takeIf { it.isNotBlank() }
val uploadStorePassword: String? = System.getenv("UPLOAD_KEYSTORE_PASSWORD")?.takeIf { it.isNotBlank() }
val uploadKeyAlias: String? = System.getenv("UPLOAD_KEY_ALIAS")?.takeIf { it.isNotBlank() }
val uploadKeyPassword: String? = System.getenv("UPLOAD_KEY_PASSWORD")?.takeIf { it.isNotBlank() }
val hasUploadKey = uploadKeystorePath != null && uploadStorePassword != null &&
    uploadKeyAlias != null && uploadKeyPassword != null

// 광고(Google AdMob) ID.
// 구글이 개발용으로 공개한 테스트 ID예요. 진짜 AdMob ID가 없을 때, 그리고 디버그·시험용 빌드에서는 늘 이걸 써요.
// (내 폰에서 진짜 광고를 누르면 AdMob 계정이 제재될 수 있어서, 플레이스토어용이 아닌 빌드에는 테스트 광고만 나오게 해요.)
val admobTestAppId = "ca-app-pub-3940256099942544~3347511713"
val admobTestBannerId = "ca-app-pub-3940256099942544/6300978111"
val admobAppId: String? = System.getenv("ADMOB_APP_ID")?.trim()?.takeIf { it.isNotEmpty() }
val admobBannerId: String? = System.getenv("ADMOB_BANNER_UNIT_ID")?.trim()?.takeIf { it.isNotEmpty() }
// 진짜 광고 ID는 "업로드 키로 서명하는 플레이스토어용 빌드"에서, 두 값이 모두 있을 때만 써요.
val useRealAds = hasUploadKey && admobAppId != null && admobBannerId != null
if (useRealAds) {
    // 형식이 틀리면 광고 SDK가 앱을 켜자마자 종료시키니까, 빌드 단계에서 미리 막아요.
    check(Regex("""ca-app-pub-\d{16}~\d{10}""").matches(admobAppId!!)) {
        "ADMOB_APP_ID 형식이 맞지 않아요 (예: ca-app-pub-1234567890123456~1234567890)"
    }
    check(Regex("""ca-app-pub-\d{16}/\d{10}""").matches(admobBannerId!!)) {
        "ADMOB_BANNER_UNIT_ID 형식이 맞지 않아요 (예: ca-app-pub-1234567890123456/1234567890)"
    }
}

android {
    namespace = "io.github.sgh1101.wifiscan"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.github.sgh1101.wifiscan"
        // 시스템 "네트워크 저장" 창(Settings.ACTION_WIFI_ADD_NETWORKS)이 안드로이드 11(API 30)부터라서 30 이상만 지원해요.
        minSdk = 30
        targetSdk = 36
        versionCode = ciBuildNumber ?: 1
        versionName = if (ciBuildNumber != null) "1.0.$ciBuildNumber" else "1.0.0-local"

        // AndroidManifest.xml의 AdMob 앱 ID 자리, 그리고 코드에서 쓰는 배너 광고 단위 ID
        manifestPlaceholders["admobAppId"] = if (useRealAds) admobAppId!! else admobTestAppId
        buildConfigField(
            "String",
            "ADMOB_BANNER_UNIT_ID",
            "\"${if (useRealAds) admobBannerId!! else admobTestBannerId}\"",
        )
        buildConfigField("boolean", "ADS_USE_TEST_IDS", (!useRealAds).toString())
    }

    signingConfigs {
        // CI와 내 PC 어디서 빌드해도 같은 서명이 되도록 저장소에 디버그 키를 같이 둬요.
        // (그래야 새 APK를 지우지 않고 덮어 설치할 수 있어요. 시험용 키라서 플레이스토어에는 절대 쓰지 않아요.)
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        // 플레이스토어 업로드용 키. 환경변수가 다 있을 때만 만들어져요.
        if (hasUploadKey) {
            create("upload") {
                storeFile = file(uploadKeystorePath!!)
                storePassword = uploadStorePassword
                keyAlias = uploadKeyAlias
                keyPassword = uploadKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = when {
                hasUploadKey -> signingConfigs.getByName("upload")
                // 서명이 없는 APK는 폰에 설치할 수 없어요. -PreleaseTestSigning을 주면 줄이기(R8)가 잘 됐는지
                // 폰에서 시험해 볼 수 있게 디버그 키로 서명해요. 이렇게 만든 파일은 플레이스토어에 올릴 수 없어요.
                project.hasProperty("releaseTestSigning") -> signingConfigs.getByName("debug")
                else -> null
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(project(":core"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    implementation(libs.mlkit.text.recognition.korean)

    implementation(libs.play.services.ads)
    implementation(libs.androidx.work.runtime)
}
