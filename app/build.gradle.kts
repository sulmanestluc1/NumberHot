plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
val admobAppId = providers.gradleProperty("ADMOB_APP_ID").orNull?.takeIf { it.isNotBlank() }
    ?: "ca-app-pub-2989444836657930~1824844136"
val regularInterstitialId = providers.gradleProperty("ADMOB_REGULAR_INTERSTITIAL_ID").orNull?.takeIf { it.isNotBlank() }
    ?: "ca-app-pub-2989444836657930/3129352795"
val vipInterstitialId = providers.gradleProperty("ADMOB_VIP_INTERSTITIAL_ID").orNull?.takeIf { it.isNotBlank() }
    ?: "ca-app-pub-2989444836657930/3204328237"
val appOpenAdId = providers.gradleProperty("ADMOB_APP_OPEN_AD_ID").orNull?.takeIf { it.isNotBlank() }
    ?: "ca-app-pub-3940256099942544/9257395921"

android {
    namespace = "com.numberhot.app"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.numberhot.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1.1.0"
        manifestPlaceholders["admobAppId"] = admobAppId
        buildConfigField("String", "ADMOB_REGULAR_INTERSTITIAL_ID", "\"$regularInterstitialId\"")
        buildConfigField("String", "ADMOB_VIP_INTERSTITIAL_ID", "\"$vipInterstitialId\"")
        buildConfigField("String", "ADMOB_APP_OPEN_AD_ID", "\"$appOpenAdId\"")
    }
    buildTypes {
        getByName("debug") {
            // Google test ad units: never use live ads while testing/debugging.
            buildConfigField("String", "ADMOB_REGULAR_INTERSTITIAL_ID", "\"ca-app-pub-3940256099942544/1033173712\"")
            buildConfigField("String", "ADMOB_VIP_INTERSTITIAL_ID", "\"ca-app-pub-3940256099942544/1033173712\"")
            buildConfigField("String", "ADMOB_APP_OPEN_AD_ID", "\"ca-app-pub-3940256099942544/9257395921\"")
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.google.android.gms:play-services-ads:23.6.0")
    implementation("com.google.android.ump:user-messaging-platform:4.0.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
