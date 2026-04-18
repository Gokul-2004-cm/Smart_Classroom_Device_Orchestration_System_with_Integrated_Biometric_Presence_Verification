plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.activeclassroom.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.activeclassroom.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Firebase BOM
    implementation(platform(
        "com.google.firebase:firebase-bom:33.7.0"))
    implementation(
        "com.google.firebase:firebase-auth")
    implementation(
        "com.google.firebase:firebase-firestore")
    implementation(
        "com.google.firebase:firebase-database")
    implementation(
        "com.google.firebase:firebase-storage")
    implementation(
        "com.google.firebase:firebase-messaging")

    // TFLite — remove support-api to fix conflict
    implementation(
        "org.tensorflow:tensorflow-lite:2.16.1")
    implementation(
        "org.tensorflow:tensorflow-lite-support:0.4.4"){
        exclude(group = "org.tensorflow",
            module = "tensorflow-lite-support-api")
    }
    implementation(
        "org.tensorflow:tensorflow-lite-select-tf-ops:2.16.1")

    // MLKit
    implementation(
        "com.google.mlkit:face-detection:16.1.7")

    // CameraX
    implementation(
        "androidx.camera:camera-core:1.4.1")
    implementation(
        "androidx.camera:camera-camera2:1.4.1")
    implementation(
        "androidx.camera:camera-lifecycle:1.4.1")
    implementation(
        "androidx.camera:camera-view:1.4.1")

    // Glide
    implementation(
        "com.github.bumptech.glide:glide:4.16.0")
    implementation(
        "com.google.code.gson:gson:2.10.1")


    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
