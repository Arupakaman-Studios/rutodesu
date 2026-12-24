import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

// Release signing is only configured when secure.properties exists, so debug builds
// and CI work on a fresh clone. The file is never committed.
val signingProperties = Properties().apply {
    val file = rootProject.file("secure.properties")
    if (file.exists()) file.inputStream().use(::load)
}

android {
    namespace = "com.arupakaman.rutodesu"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.arupakaman.rutodesu"
        minSdk = 24
        targetSdk = 30
        versionCode = 1
        versionName = "1.0.0"

        multiDexEnabled = true
    }

    signingConfigs {
        if (signingProperties.isNotEmpty()) {
            create("release") {
                storeFile = file(signingProperties.getProperty("storeFilePath"))
                storePassword = signingProperties.getProperty("storePassword")
                keyAlias = signingProperties.getProperty("keyAlias")
                keyPassword = signingProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
        debug {
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
        }
    }

    flavorDimensions += "variant"
    productFlavors {
        create("adsGPlay") {
            dimension = "variant"
            manifestPlaceholders["appLabel"] = "rutodesu"
            buildConfigField("boolean", "isFDroid", "false")
            buildConfigField("boolean", "isAdsOn", "true")
        }
        create("proGPlay") {
            dimension = "variant"
            applicationId = "com.arupakaman.rutodesu.pro"
            manifestPlaceholders["appLabel"] = "rutodesu pro"
            buildConfigField("boolean", "isFDroid", "false")
            buildConfigField("boolean", "isAdsOn", "false")
        }
        create("fDroid") {
            dimension = "variant"
            manifestPlaceholders["appLabel"] = "rutodesu"
            buildConfigField("boolean", "isFDroid", "true")
            buildConfigField("boolean", "isAdsOn", "false")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":rootbeerlib"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.multidex)
    implementation(libs.material)

    "adsGPlayImplementation"(platform(libs.firebase.bom))
    "adsGPlayImplementation"(libs.firebase.crashlytics.ktx)
    "adsGPlayImplementation"(libs.firebase.ads)
    "adsGPlayImplementation"(libs.firebase.messaging)
    "adsGPlayImplementation"(libs.play.core)

    "proGPlayImplementation"(platform(libs.firebase.bom))
    "proGPlayImplementation"(libs.firebase.crashlytics.ktx)
    "proGPlayImplementation"(libs.firebase.messaging)
    "proGPlayImplementation"(libs.play.core)
}
