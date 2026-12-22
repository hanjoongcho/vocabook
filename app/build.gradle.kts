import com.android.build.api.dsl.ApplicationExtension

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Release version. Defaults match the current app version and can be overridden from the
// command line or CI, e.g. ./gradlew assembleRelease -PversionCode=9 -PversionName=0.8.0
val appVersionCode = findProperty("versionCode")?.toString()?.toIntOrNull() ?: 11
val appVersionName = findProperty("versionName")?.toString()?.takeIf { it.isNotBlank() } ?: "v0.10.0"

// Release signing is enabled only when every keystore environment variable is present, so a
// local build without a keystore keeps working (it just produces an unsigned release APK).
val releaseSigningEnvironmentVariables = listOf(
    "ANDROID_KEYSTORE_PATH",
    "ANDROID_KEYSTORE_PASSWORD",
    "ANDROID_KEY_ALIAS",
    "ANDROID_KEY_PASSWORD",
)
val hasReleaseSigning = releaseSigningEnvironmentVariables.all {
    !System.getenv(it).isNullOrBlank()
}

configure<ApplicationExtension> {
    namespace = "me.blog.korn123.vocabook"
    compileSdk = 37

    defaultConfig {
        applicationId = "me.blog.korn123.vocabook"
        minSdk = 26
        targetSdk = 37
        versionCode = appVersionCode
        versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(System.getenv("ANDROID_KEYSTORE_PATH"))
                storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ANDROID_KEY_ALIAS")
                keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        // Robolectric 테스트가 values/·values-en/ 문자열 리소스를 실제로 읽도록 패키징된 리소스를 넣습니다.
        // (로캘별 문구 선택 검증: LocalizedResourcesTest)
        unitTests.isIncludeAndroidResources = true
        unitTests.all { test ->
            // Robolectric이 임시 파일을 쓰는 위치를 빌드 디렉터리로 옮겨
            // 작은 /tmp 볼륨에서 실패하지 않게 합니다.
            test.systemProperty("java.io.tmpdir", layout.buildDirectory.get().asFile.path)
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}

ksp {
    // Room 스키마를 app/schemas 아래에 내보내 마이그레이션 이력을 남깁니다.
    arg("room.schemaLocation", "$projectDir/schemas")
}
