plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    kotlin("kapt")
}

android {
    namespace = "com.comkan.truck119"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.comkan.truck119"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField(
            "String",
            "BASE_URL",
            "\"https://kan000.mycafe24.com/truck119_server_2604/public/\""
        )

        buildConfigField(
            "String",
            "KAKAO_NATIVE_APP_KEY",
            "\"afaf6c17dd49728f43a528931e48dbd8\""
        )

        buildConfigField(
            "String",
            "KAKAO_REST_API_KEY",
            "\"357dcb6b9a62d5a73c84bf73535d55c3\""
        )
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

    implementation(
        "com.google.android.gms:play-services-location:21.0.1"
    )

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)

    implementation(libs.androidx.constraintlayout)

    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)

    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.kakao.user)
    implementation(libs.kakao.common)

    implementation(
        "androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.2"
    )

    implementation(
        "androidx.lifecycle:lifecycle-runtime-ktx:2.8.2"
    )

    implementation(
        "com.github.bumptech.glide:glide:4.16.0"
    )

    kapt(
        "com.github.bumptech.glide:compiler:4.16.0"
    )

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)

    androidTestImplementation(
        libs.androidx.espresso.core
    )
}