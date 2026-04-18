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

    lint {
        abortOnError = false
    }
}

dependencies {
    implementation(files("libs/simple-xml-2.6.6.jar"))
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:5.11.0")
}
