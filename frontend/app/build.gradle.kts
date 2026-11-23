import java.util.Properties

plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
val localConfig = Properties().apply {
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) localFile.inputStream().use { load(it) }
}
fun configured(name: String, fallback: String): String = project.findProperty(name)?.toString() ?: localConfig.getProperty(name) ?: fallback
android { namespace="br.com.concierge.viagens"; compileSdk=35
 defaultConfig { applicationId="br.com.concierge.viagens"; minSdk=26; targetSdk=35; versionCode=1; versionName="1.0"; buildConfigField("String","GOOGLE_CLIENT_ID","\"${configured("googleClientId", "") }\"") }
 buildTypes {
  debug { buildConfigField("String","API_BASE_URL","\"${configured("apiBaseUrl", "http://10.0.2.2:8080/")}\""); manifestPlaceholders["usesCleartextTraffic"] = "true" }
  release { buildConfigField("String","API_BASE_URL","\"${configured("apiBaseUrl", "https://api.configure-me/")}\""); manifestPlaceholders["usesCleartextTraffic"] = "false"; isMinifyEnabled=false }
 }
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 buildFeatures { compose=true; buildConfig=true }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
 implementation(platform("androidx.compose:compose-bom:2024.06.00")); implementation("androidx.activity:activity-compose:1.9.2"); implementation("androidx.compose.ui:ui"); implementation("androidx.compose.ui:ui-tooling-preview"); implementation("androidx.compose.material3:material3"); implementation("androidx.compose.material:material-icons-extended"); implementation("androidx.navigation:navigation-compose:2.8.0"); implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4"); implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.4")
 implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1"); implementation("androidx.datastore:datastore-preferences:1.1.1"); implementation("com.squareup.retrofit2:retrofit:2.11.0"); implementation("com.squareup.retrofit2:converter-gson:2.11.0"); implementation("com.squareup.okhttp3:logging-interceptor:4.12.0"); implementation("androidx.credentials:credentials:1.3.0"); implementation("androidx.credentials:credentials-play-services-auth:1.3.0"); implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
 testImplementation("junit:junit:4.13.2"); testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
}
