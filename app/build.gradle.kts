plugins {
    id("com.android.application")
}

android {
    namespace = "com.shnoodi.game"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.shnoodi.game"
        minSdk = 26
        targetSdk = 34
        versionCode = 2
        versionName = "1.0.0.2"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android.txt"),
                "proguard-rules.pro"
            )
        }
    }

    sourceSets["main"].java.setSrcDirs(listOf("src/main/java"))
    sourceSets["main"].java.exclude(
        "**/back/**",
        "**/convertedCode/**",
        "**/GLESCodeSkeleton/**",
        "**/EventSkeleton/**"
    )

    lint {
        abortOnError = false
    }
}

dependencies {
    implementation(files("libs/simple-xml-2.6.6.jar"))
}
