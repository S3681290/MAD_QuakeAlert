plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.quakealert"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.quakealert"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // Retrofit gets data from the internet
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    // Gson changes the JSON text into Kotlin objects
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    // Navigation moves between screens
    implementation("androidx.navigation:navigation-compose:2.8.5")
    // ViewModel keeps the data when the screen changes
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // Room saves the earthquakes on the phone
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    // KSP builds the Room code while the app is built
    ksp("androidx.room:room-compiler:2.6.1")

    // Room saves the earthquakes on the phone
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // osmdroid shows the map (OpenStreetMap), it needs no key
    implementation("org.osmdroid:osmdroid-android:6.1.20")

    // osmdroid shows the map (OpenStreetMap), it needs no key
    implementation("org.osmdroid:osmdroid-android:6.1.20")

    // WorkManager runs the background checks
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    // Google location gets the approximate location of the phone
    implementation("com.google.android.gms:play-services-location:21.3.0")
}