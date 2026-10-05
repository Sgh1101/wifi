import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// 안드로이드에 의존하지 않는 순수 Kotlin 모듈: 글자 인식 결과에서 와이파이 이름/비밀번호를 찾는 로직.
// 폰 없이 PC에서 바로 테스트할 수 있어요.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.zxing.core)
    testImplementation(libs.junit)
}
