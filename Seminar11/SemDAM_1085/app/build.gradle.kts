plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "ro.ase.semdam_1085"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ro.ase.semdam_1085"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    //astea am adaugat pt BD
    implementation("androidx.room:room-runtime:2.4.0-alpha03")
    annotationProcessor("androidx.room:room-compiler:2.4.0-alpha03")
}