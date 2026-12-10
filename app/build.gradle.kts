plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose") // Kotlin itself is built into AGP 9
}

android {
    namespace = "lt.vilniustech.gsk.mkdfu_23.business_card"
    compileSdk = 36
    defaultConfig {
        applicationId = "lt.vilniustech.gsk.mkdfu_23.business_card"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    implementation("io.coil-kt:coil-compose:2.7.0")
}
