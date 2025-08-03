plugins {
    alias(libs.plugins.android.application)
    // Add the Google services Gradle plugin
    id("com.google.gms.google-services")
}

android {
    namespace = "dev.frilly.locket"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.frilly.locket"
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        multiDexEnabled = true
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        javaCompileOptions {
            annotationProcessorOptions {
                arguments += "room.schemaLocation" to "$projectDir/schemas"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
    implementation(libs.androidx.camera.video)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.security.crypto)
    implementation(libs.firebase.database)
    implementation(libs.firebase.storage)
    implementation(libs.androidx.room.runtime)
    implementation(libs.firebase.analytics)

    implementation(libs.camera.core)
    implementation(libs.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.okhttp3.okhttp)
    implementation(libs.glide)
    implementation(libs.androidx.rules)
    annotationProcessor(libs.androidx.room.compiler)
    implementation(libs.androidx.room.guava)

    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.play.services.auth)
    implementation(libs.googleid)

    implementation(libs.guava)
    //scale size unit (support for different screen size)
    implementation(libs.sdp.android)
    implementation(libs.ssp.android)
    //Rounded ImageView
    implementation(libs.roundedimageview)
    // Import the Firebase BoM
    implementation(platform(libs.firebase.bom))
    //Firebase
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.ui.firestore)
    implementation(libs.picasso) // Thư viện load ảnh

    //MultiDex
    implementation(libs.androidx.multidex)

    //Glide
    implementation(libs.glide)
    annotationProcessor(libs.compiler)

    // Google Play Service Location
    implementation(libs.play.services.location)

    // Espresso Framework to test the app
    //androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    //testImplementation("junit:junit:4.13.2")
    //androidTestImplementation("androidx.test.ext:junit:1.2.1")
    //androidTestImplementation("androidx.test.espresso:espresso-contrib:3.6.1")

    //androidTestImplementation(platform("com.google.firebase:firebase-bom:33.10.0"))
    //androidTestImplementation("com.google.firebase:firebase-auth")
    //androidTestImplementation ("org.hamcrest:hamcrest-library:2.2")

    androidTestImplementation(libs.espresso.core);
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.androidx.espresso.contrib)

    androidTestImplementation(platform(libs.firebase.bom))
    androidTestImplementation(libs.google.firebase.auth)
    androidTestImplementation(libs.hamcrest)

    constraints {
        implementation("com.google.protobuf:protobuf-javalite:3.25.1")
    }

    androidTestImplementation("com.google.protobuf:protobuf-javalite") {
        version { strictly("3.25.1") }
    }
}

configurations
    .matching { it.name.endsWith("AndroidTestRuntimeClasspath") ||
            it.name.endsWith("AndroidTestCompileClasspath") }
    .configureEach {
        exclude(group = "com.google.protobuf", module = "protobuf-lite")
    }
