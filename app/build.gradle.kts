    import java.util.Properties
    import java.io.FileInputStream

    val keystorePropertiesFile = rootProject.file("keystore.properties")
    val keystoreProperties = Properties()
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))


    plugins {
        alias(libs.plugins.android.application)
        id("com.google.gms.google-services")
        id("com.google.firebase.crashlytics")
        id("androidx.navigation.safeargs")
    }

    android {
        namespace = "com.fastscan.qrcode"
        compileSdk = 34

        defaultConfig {
            applicationId = "com.fastscan.qrcode"
            minSdk = 24
            targetSdk = 34
            versionCode = 1
            versionName = "1.0"
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            ndk {
                abiFilters += setOf("arm64-v8a", "armeabi-v7a")
            }

        }

        signingConfigs {
            create("release") {
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
        testOptions {
            unitTests.all {
                it.enabled = false
            }
        }
        buildTypes {
            release {
                isMinifyEnabled = true // true để tối ưu dụng lượng
                proguardFiles(
                    getDefaultProguardFile("proguard-android-optimize.txt"),
                    "proguard-rules.pro"
                )
                signingConfig = signingConfigs.getByName("release")
            }

            debug {
                    // Enable Crashlytics in debug builds
                    // bật crash khi debug xem có nhận thư viện hay chưa
                    isDebuggable = true
                    manifestPlaceholders["crashlyticsEnabled"] = true
                    manifestPlaceholders["crashlyticsCollectionEnabled"] = true
            }
        }

        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_11
            targetCompatibility = JavaVersion.VERSION_11
        }

        buildFeatures {
            viewBinding = true
        }
    }



    dependencies {
        implementation(libs.appcompat)
        implementation(libs.material)
        implementation(libs.constraintlayout)
        implementation(libs.lifecycle.livedata.ktx)
        implementation(libs.lifecycle.viewmodel.ktx)
        implementation(libs.navigation.fragment)
        implementation(libs.navigation.ui)
        testImplementation(libs.junit)
        androidTestImplementation(libs.ext.junit)
        androidTestImplementation(libs.espresso.core)

        implementation("androidx.recyclerview:recyclerview:1.3.0")
        implementation("com.google.code.gson:gson:2.10.1")

        implementation ("com.google.android.play:app-update:2.1.0") // cập nhật phiên bản
        implementation ("com.google.android.material:material:1.5.0")  // cho Snackbar


        // các import cho firebase
        implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
        implementation ("com.google.firebase:firebase-analytics")
        implementation ("com.google.firebase:firebase-crashlytics")
        implementation ("com.google.firebase:firebase-messaging")
        implementation ("com.google.firebase:firebase-config")


        implementation("com.google.guava:guava:31.1-android")
        implementation("androidx.camera:camera-core:1.2.0-beta02")
        implementation("androidx.camera:camera-camera2:1.2.0-beta02")
        implementation("androidx.camera:camera-lifecycle:1.2.0-beta02")
        implementation("androidx.camera:camera-view:1.2.0-beta02")

        implementation ("com.google.zxing:core:3.4.1")
        implementation ("com.google.mlkit:barcode-scanning:17.1.0")
        implementation("androidx.navigation:navigation-fragment-ktx:2.7.6")
        implementation("androidx.navigation:navigation-ui-ktx:2.7.6")

    }

