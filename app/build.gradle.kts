plugins {
    id("com.android.application")
    id("com.google.gms.google-services") // Connects to the JSON file
}

android {
    namespace = "com.example.mobile_app_project" // Matches your new package name
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.mobile_app_project"
        minSdk = 24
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    // Standard Android UI Libraries
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // --- FIREBASE SETUP ---
    // 1. The BoM (Bill of Materials) manages versions for you
    implementation(platform("com.google.firebase:firebase-bom:32.7.1"))

    // 2. The Database (Firestore)
    implementation("com.google.firebase:firebase-firestore")

    // 3. The Login System (Auth) - Optional if you aren't doing login yet
    implementation("com.google.firebase:firebase-auth")

    // 4. Analytics (Optional - you can remove this line if you don't want it)
    implementation("com.google.firebase:firebase-analytics")

    // Testing Libraries
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}