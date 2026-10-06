// AGP 9부터 Kotlin이 내장돼서 org.jetbrains.kotlin.android 플러그인은 필요 없어요.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// GitHub Actions에서 빌드하면 빌드 번호가 버전에 들어가요. (설정 탭의 버전으로 최신 빌드인지 확인할 수 있어요)
// 직접 빌드하면 번호 대신 local이 붙어요.
val ciBuildNumber: Int? = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull()

android {
    namespace = "io.github.sgh1101.wifiscan"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.github.sgh1101.wifiscan"
        // 시스템 "네트워크 저장" 창(Settings.ACTION_WIFI_ADD_NETWORKS)이 안드로이드 11(API 30)부터라서 30 이상만 지원해요.
        minSdk = 30
        targetSdk = 37
        versionCode = ciBuildNumber ?: 1
        versionName = if (ciBuildNumber != null) "0.2.$ciBuildNumber" else "0.2.0-local"
    }

    signingConfigs {
        // CI와 내 PC 어디서 빌드해도 같은 서명이 되도록 저장소에 디버그 키를 같이 둬요.
        // (그래야 새 APK를 지우지 않고 덮어 설치할 수 있어요. 배포용 키가 아니에요.)
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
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
}
