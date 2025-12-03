plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")

}

android {
    namespace = "com.example.rentaloapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.rentaloapp"
        minSdk = 24
        targetSdk = 36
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

    // --- CORRECCIÓN CLAVE: HABILITAR DESUGARING PARA JAVA 8 Y java.time ---
    compileOptions {
        // Se recomienda usar Java 8 para el desugaring.
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8

        // CORRECCIÓN DE SINTAXIS: Habilita el uso de APIs modernas de Java (java.time.*) en minSdk 24
        isCoreLibraryDesugaringEnabled = true
    }

}

dependencies {
    implementation(platform("com.google.firebase:firebase-bom:34.6.0"))

    implementation("com.google.firebase:firebase-analytics")




    implementation(platform("com.google.firebase:firebase-bom:34.6.0"))

    implementation("com.google.firebase:firebase-analytics")

    implementation("com.google.firebase:firebase-analytics")
    // --- LIBRERÍA DE DESUGARING (Necesaria para java.time.*) ---
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    // -----------------------------------------------------------

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")


    implementation("com.google.android.material:material:1.11.0")
    implementation("com.google.android.gms:play-services-auth:20.7.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.github.prolificinteractive:material-calendarview:2.0.1")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("com.airbnb.android:lottie:6.4.0")

    implementation("com.google.firebase:firebase-auth")

    implementation("com.google.firebase:firebase-firestore")


    implementation("com.github.prolificinteractive:material-calendarview:2.0.1")
    // Dependencia de Google Maps SDK para Android
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    // Si necesitas usar la ubicación actual del usuario, añade también esta (ya la tienes):
    implementation("com.google.android.gms:play-services-location:21.3.0")
    //firebase.google.com/docs/android/setup#available-libraries

    implementation("androidx.cardview:cardview:1.0.0")
    

}