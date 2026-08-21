import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.apply

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.terminalmanager.sdk.demo"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.terminalmanager.sdk.demo"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = libs.versions.versionCode.get().toInt()
        versionName = libs.versions.versionName.get()

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        resValue("string", "app_version", libs.versions.versionName.get())
    }

    signingConfigs {
        create("Demo") {
            storeFile = file("../signature/demo/demo.jks")
            storePassword = "123456"
            keyAlias = "demo"
            keyPassword = "123456"
        }
    }

    buildFeatures {
        buildConfig = true
    }

    flavorDimensions += "version"

    buildTypes {
        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("Demo")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("Demo")
        }
    }

    applicationVariants.all {
        val variant = this
        outputs.all {
            if (this is com.android.build.gradle.internal.api.ApkVariantOutputImpl) {
                val compileTime = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US)
                    .apply { timeZone = TimeZone.getTimeZone("UTC") }
                    .format(Date())
                val md = MessageDigest.getInstance("MD5")
                val digest = md.digest(compileTime.toByteArray(StandardCharsets.UTF_8))
                val hash = BigInteger(1, digest)
                    .toString(16)
                    .padStart(32, '0')
                    .substring(0, 6)
                    .uppercase()

                buildConfigField("String", "BUILD_HASH", "\"$hash\"")

                val versionName = defaultConfig.versionName
                val formatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")
                val createTime = LocalDateTime.now().format(formatter)
//                this.outputFileName =
//                    "TerminalManagerTestDemo_${versionName}_${createTime}_${buildType.name}.apk"
                this.outputFileName =
                    "TerminalManagerServiceDemo_${versionName}_${buildType.name}.apk"
            }
        }
    }

    buildFeatures {
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // import navigation
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    implementation("com.blankj:utilcodex:1.31.1")

    // 导入terminal-manager sdk
    implementation(files("libs/TerminalManagerLib_${libs.versions.versionName.get()}_release.aar"))
}