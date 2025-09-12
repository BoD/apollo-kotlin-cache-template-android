@file:OptIn(ApolloExperimental::class)

import com.apollographql.apollo.annotations.ApolloExperimental

plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.android")
  id("org.jetbrains.kotlin.plugin.compose")
  id("com.apollographql.apollo").version("4.3.1")
}

android {
  namespace = "com.example.apollokotlincache"
  compileSdk = 36

  defaultConfig {
    applicationId = "com.example.apollokotlincache"
    minSdk = 24
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    vectorDrawables {
      useSupportLibrary = true
    }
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
    compose = true
    buildConfig = true
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

apollo {
  service("main") {
    packageName.set("com.example.apollokotlincache.graphql")

    plugin("com.apollographql.cache:normalized-cache-apollo-compiler-plugin:1.0.0-alpha.7-SNAPSHOT") {
      argument("packageName", packageName.get())
    }
  }
}

dependencies {
  implementation("androidx.core:core-ktx:1.17.0")
  implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.3")
  implementation("androidx.activity:activity-compose:1.11.0")
  implementation(platform("androidx.compose:compose-bom:2025.09.00"))
  implementation("androidx.compose.ui:ui")
  implementation("androidx.compose.ui:ui-graphics")
  implementation("androidx.compose.ui:ui-tooling-preview")
  implementation("androidx.compose.material3:material3")

  implementation("com.apollographql.apollo:apollo-runtime")
  implementation("com.apollographql.cache:normalized-cache-sqlite:1.0.0-alpha.7-SNAPSHOT")
  implementation("com.apollographql.apollo:apollo-debug-server")
  implementation("com.apollographql.apollo:apollo-testing-support")

  debugImplementation("androidx.compose.ui:ui-tooling")
  debugImplementation("androidx.compose.ui:ui-test-manifest")

  androidTestImplementation(platform("androidx.compose:compose-bom:2025.09.00"))
  androidTestImplementation("androidx.compose.ui:ui-test-junit4")
}
