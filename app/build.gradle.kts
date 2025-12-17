plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.qemi.itenglishquiz"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.qemi.itenglishquiz"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Добавьте это для поддержки векторных иконок
        vectorDrawables.useSupportLibrary = true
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
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2") // Для ViewModel
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.6.2") // Для LiveData
    implementation("androidx.activity:activity-ktx:1.8.0") // Для корутин в Activity
    implementation("androidx.fragment:fragment-ktx:1.6.1") // Для корутин во Fragment
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3") // Корутины
    implementation("androidx.cardview:cardview:1.0.0")  // Для CardView
    implementation("androidx.recyclerview:recyclerview:1.3.1")  // Для RecyclerView

    // для ExifInterface
    implementation("androidx.exifinterface:exifinterface:1.3.6")

    // Для иконок в SearchView
    implementation("androidx.vectordrawable:vectordrawable:1.1.0")
    implementation("androidx.vectordrawable:vectordrawable-animated:1.1.0")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}