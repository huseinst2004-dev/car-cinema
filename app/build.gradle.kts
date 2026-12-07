plugins { id("com.android.application") }

android {
    namespace = "com.carscreen.video"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.carscreen.video"
        minSdk = 26
        targetSdk = 34
        versionCode = 6
        versionName = "1.5"
    }
    buildTypes {
        debug { isDebuggable = false }   // Android Auto يرفض التطبيقات القابلة للتنقيح
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.car.app:app:1.7.0")
    implementation("androidx.media3:media3-exoplayer:1.8.0")
    implementation("androidx.media3:media3-exoplayer-hls:1.8.0")
    implementation("androidx.media3:media3-datasource-okhttp:1.8.0")
}
