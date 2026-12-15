plugins {
    id("com.android.application")
}

// Signing secrets live in ~/.gradle/gradle.properties, never in the repository.
val signingProperties = listOf(
    "PIXELS_STORE_FILE",
    "PIXELS_STORE_PASSWORD",
    "PIXELS_KEY_ALIAS",
    "PIXELS_KEY_PASSWORD"
).associateWith { providers.gradleProperty(it).orNull }
val hasReleaseSigning = signingProperties.values.all { it != null }

android {
    namespace = "fr.gatienh.pixelsmemories"
    compileSdk = 36

    defaultConfig {
        applicationId = "fr.gatienh.pixelsmemories"
        minSdk = 24
        targetSdk = 35
        versionCode = 7
        versionName = "2.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(signingProperties.getValue("PIXELS_STORE_FILE")!!)
                storePassword = signingProperties.getValue("PIXELS_STORE_PASSWORD")
                keyAlias = signingProperties.getValue("PIXELS_KEY_ALIAS")
                keyPassword = signingProperties.getValue("PIXELS_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            } else {
                logger.warn("Release signing properties are missing: the release APK will be unsigned (see DOCS.md).")
            }
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {

    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.2")
    implementation("com.google.code.gson:gson:2.15.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
}