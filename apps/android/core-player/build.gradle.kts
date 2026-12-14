plugins { id("com.android.library"); kotlin("android") }
android { namespace = "com.cartube.player"; compileSdk = 36
    defaultConfig { minSdk = 28 }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { jvmToolchain(17) }
dependencies {
    api(project(":core-model")); api(project(":core-safety"))
    implementation("androidx.webkit:webkit:1.14.0")
    api("androidx.media3:media3-exoplayer:1.8.0")
    api("androidx.media3:media3-ui:1.8.0")
}
