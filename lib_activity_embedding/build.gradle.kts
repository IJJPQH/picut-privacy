plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("kotlin-android")
    id("kotlin-kapt")
    id("kotlin-parcelize")
    id("maven-publish")
}

extra.apply {
    // artifactId
    set("aarId", "activity-embedding")
    set("aarDescription", "Activity嵌入通用库")
    // snapshot version use x.x.x-snapshot, release version use x.x.x
    set("versionName", "1.0.0")
    // 默认 false, true 代表推远程maven仓
    set("publishToServer", true)
    // 基础组件为GROUP_LIB UI组件为GROUP_UI 模块组件为GROUP_MODULE
    set("groupID", rootProject.extra["GROUP_LIB"].toString())
    // aar local path
    set("localPath", "../repo")
}

val isUpgradeToMaven = true
if (isUpgradeToMaven) {
    apply(from = "../nexus_maven_push.gradle")
}

val androidMap = rootProject.extra["android"] as Map<*, *>
val libraryMap = rootProject.extra["library"] as Map<*, *>
val ajjLibsMap = rootProject.extra["ajjLibs"] as Map<*, *>
val ajjLibVersionMap = rootProject.extra["ajjLibVersion"] as Map<*, *>

android {
    namespace = "com.sy.lib_activity_embedding"
    compileSdk = androidMap["compileSdkVersion"] as Int

    defaultConfig {
        minSdk = androidMap["minSdkVersion"] as Int

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        all {
            when (name) {
                "release" -> {
                    isMinifyEnabled = false
                    isShrinkResources = false
                    proguardFiles(
                        getDefaultProguardFile("proguard-android-optimize.txt"),
                        "proguard-rules.pro"
                    )
                }

                "debug" -> {
                    isMinifyEnabled = false
                    isShrinkResources = false
                    proguardFiles(
                        getDefaultProguardFile("proguard-android-optimize.txt"),
                        "proguard-rules.pro"
                    )
                }
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")

    api("androidx.window:window:1.4.0")
    api("androidx.work:work-runtime-ktx:2.9.0")
}
