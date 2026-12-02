import java.util.Properties

plugins {
    alias(libs.plugins.morningup.android.application)
    alias(libs.plugins.morningup.android.compose)
    alias(libs.plugins.morningup.hilt)
    alias(libs.plugins.kotlin.serialization)
}

// 출시 서명 설정 파일(저장소 밖). 키: storeFile, storePassword, keyAlias, keyPassword
val releaseSigningProps: Properties? =
    File(System.getProperty("user.home"), ".irna-signing/keystore.properties")
        .takeIf { it.isFile }
        ?.let { f -> Properties().apply { f.inputStream().use { load(it) } } }

android {
    namespace = "com.lumian.morningup"

    defaultConfig {
        applicationId = "com.lumian.irnaclock"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // 수면 라운지(잠들기 탭 Z1, Z2) 스위치. MVP에서는 꺼요(결정 140, 141). 코드는 지우지 않고 숨겨요.
        // 되살릴 때: 이 값을 true로, app/src/main/AndroidManifest.xml의 tools:node="remove" 두 줄을 지워요.
        buildConfigField("boolean", "SLEEP_LOUNGE", "false")
    }

    if (releaseSigningProps != null) {
        signingConfigs {
            create("release") {
                storeFile = file(releaseSigningProps.getProperty("storeFile"))
                storePassword = releaseSigningProps.getProperty("storePassword")
                keyAlias = releaseSigningProps.getProperty("keyAlias")
                keyPassword = releaseSigningProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            // 앱 아이콘(11-21 사용자 확정 "앱 아이콘 모닝업 앱 1개에만 적용"): 원래 앱(debug, release)만 앱 아이콘(11-29 번개 모양 1, TSK-343).
            manifestPlaceholders["appIcon"] = "@mipmap/ic_launcher_app"
            manifestPlaceholders["appRoundIcon"] = "@mipmap/ic_launcher_app_round"
            buildConfigField("boolean", "ONBOARDING_ONLY", "false")
            buildConfigField("boolean", "MISSION_ONLY", "false")
        }
        // 온보딩만 보는 확인용 앱(11-19 사용자 지시). 디버그 앱 옆에 따로 깔리고, 켤 때마다 온보딩을 처음부터 다 보여요.
        create("onboarding") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".onboarding"
            versionNameSuffix = "-onboarding"
            // 확인용 앱은 아이콘을 바꾸지 않고 예전 임시 아이콘을 그대로 써요(11-21).
            manifestPlaceholders["appIcon"] = "@drawable/ic_launcher"
            manifestPlaceholders["appRoundIcon"] = "@drawable/ic_launcher"
            matchingFallbacks += "debug"
            buildConfigField("boolean", "ONBOARDING_ONLY", "true")
            buildConfigField("boolean", "MISSION_ONLY", "false")
        }
        // 미션만 해 보는 확인용 앱(11-20 사용자 지시). 디버그 앱, 온보딩 앱 옆에 따로 깔리고, 켜면 미션 목록부터 보여요.
        create("mission") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".mission"
            versionNameSuffix = "-mission"
            // 확인용 앱은 아이콘을 바꾸지 않고 예전 임시 아이콘을 그대로 써요(11-21).
            manifestPlaceholders["appIcon"] = "@drawable/ic_launcher"
            manifestPlaceholders["appRoundIcon"] = "@drawable/ic_launcher"
            matchingFallbacks += "debug"
            buildConfigField("boolean", "ONBOARDING_ONLY", "false")
            buildConfigField("boolean", "MISSION_ONLY", "true")
        }
        release {
            // 앱 아이콘(11-21 사용자 확정 "앱 아이콘 모닝업 앱 1개에만 적용"): 원래 앱(debug, release)만 앱 아이콘(11-29 번개 모양 1, TSK-343).
            manifestPlaceholders["appIcon"] = "@mipmap/ic_launcher_app"
            manifestPlaceholders["appRoundIcon"] = "@mipmap/ic_launcher_app_round"
            buildConfigField("boolean", "ONBOARDING_ONLY", "false")
            buildConfigField("boolean", "MISSION_ONLY", "false")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // 출시 서명(TSK-442): 저장소 밖 ~/.irna-signing/keystore.properties가 있을 때만 서명해요.
            // 키 파일과 비밀번호는 저장소에 넣지 않아요. 파일이 없으면 서명 없는 AAB가 나와요.
            if (releaseSigningProps != null) signingConfig = signingConfigs.getByName("release")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.designsystem)
    implementation(projects.core.data)
    implementation(projects.core.alarm)
    implementation(projects.feature.home)
    implementation(projects.feature.edit)
    implementation(projects.feature.ring)
    implementation(projects.feature.mission)
    implementation(projects.feature.settings)
    implementation(projects.feature.sleep)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
    testImplementation(libs.androidx.test.core)
}
