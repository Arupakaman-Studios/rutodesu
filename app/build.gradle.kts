import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.roborazzi)
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
}

// The Firebase plugins are only applied when google-services.json is present. The F-Droid
// build server and CI don't have that file, and the fDroid flavour never uses Firebase.
val hasFirebaseConfig = file("google-services.json").exists()
if (hasFirebaseConfig) {
    pluginManager.apply(libs.plugins.google.services.get().pluginId)
    pluginManager.apply(libs.plugins.firebase.crashlytics.get().pluginId)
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
        targetSdk = 37
        // major * 10000 + minor * 100 + patch. Play already has 1.0.1.
        versionCode = 20000
        versionName = "2.0.0"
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
            buildConfigField("String", "STORE_URL", "\"https://play.google.com/store/apps/details?id=\"")
            buildConfigField("boolean", "isAdsOn", "true")
        }
        create("proGPlay") {
            dimension = "variant"
            applicationId = "com.arupakaman.rutodesu.pro"
            manifestPlaceholders["appLabel"] = "rutodesu pro"
            buildConfigField("String", "STORE_URL", "\"https://play.google.com/store/apps/details?id=\"")
            buildConfigField("boolean", "isAdsOn", "false")
        }
        create("fDroid") {
            dimension = "variant"
            manifestPlaceholders["appLabel"] = "rutodesu"
            buildConfigField("String", "STORE_URL", "\"https://f-droid.org/packages/\"")
            buildConfigField("boolean", "isAdsOn", "false")
        }
    }

    // Code shared by two of the three flavours:
    // gplay = Google Play services, adFree = no ads, full = the detailed root report.
    sourceSets {
        named("adsGPlay") { kotlin.directories.add("src/gplay/java") }
        named("proGPlay") {
            kotlin.directories.addAll(listOf("src/gplay/java", "src/adFree/java", "src/full/java"))
        }
        named("fDroid") {
            kotlin.directories.addAll(listOf("src/adFree/java", "src/full/java"))
        }
    }

    // Lists the app's languages in the Android 13+ system settings.
    androidResources {
        generateLocaleConfig = true
    }

    // Ship every language to every device, because the language can be changed inside the app.
    bundle {
        language {
            enableSplit = false
        }
    }

    // F-Droid rejects APKs carrying this block, which is encrypted for Google Play.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// Turns every @Preview into a screenshot test. Record and verify with the fDroidDebug variant.
roborazzi {
    outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))
    generateComposePreviewRobolectricTests {
        enable.set(true)
        includePrivatePreviews.set(true)
        packages.set(listOf("com.arupakaman.rutodesu"))
        robolectricConfig.set(mapOf("sdk" to "[36]", "qualifiers" to "RobolectricDeviceQualifiers.Pixel7"))
    }
}

dependencies {
    implementation(libs.rootbeer)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.compose.preview.scanner.support)
    testImplementation(libs.composable.preview.scanner)

    "adsGPlayImplementation"(platform(libs.firebase.bom))
    "adsGPlayImplementation"(libs.firebase.crashlytics)
    "adsGPlayImplementation"(libs.play.services.ads)
    "adsGPlayImplementation"(libs.ump)

    "proGPlayImplementation"(platform(libs.firebase.bom))
    "proGPlayImplementation"(libs.firebase.crashlytics)
}

// Keep every Firebase step out of the F-Droid build, even when google-services.json is present.
tasks.configureEach {
    val isFirebaseTask = name.contains("GoogleServices") || name.contains("Crashlytics")
    if (isFirebaseTask && name.contains("FDroid")) enabled = false
}

// A Play release without Firebase config would ship without crash reporting, so stop it early.
androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        if (!hasFirebaseConfig && variant.flavorName != "fDroid") {
            val variantName = variant.name
            tasks.matching { it.name == "pre${variantName.replaceFirstChar(Char::uppercase)}Build" }.configureEach {
                doFirst { throw GradleException("$variantName needs app/google-services.json") }
            }
        }
    }
}
