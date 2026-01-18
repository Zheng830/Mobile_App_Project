// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // These versions (8.2.2) manage your Android Studio build tools.
    // If you get an error, you can try changing version "8.2.2" to "8.1.0" or "8.3.0"
    id("com.android.application") version "8.2.2" apply false
    id("com.android.library") version "8.2.2" apply false

    // THIS LINE IS CRITICAL FOR FIREBASE:
    id("com.google.gms.google-services") version "4.4.0" apply false
}