plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val pythonAbis = listOf("arm64-v8a", "x86_64")
val generatedPythonAssets = layout.buildDirectory.dir("generated/pythonAssets")
val generatedPythonJniLibs = layout.buildDirectory.dir("generated/pythonJniLibs")

val preparePythonRuntimeAssets by tasks.registering(Sync::class) {
    into(generatedPythonAssets)
    for (abi in pythonAbis) {
        from(file("$buildDir/python-prefixes/$abi/prefix/lib/python3.14")) {
            into("python-runtime/$abi/lib/python3.14")
        }
        from(file("src/main/python")) {
            into("python-runtime/$abi/lib/python3.14/site-packages")
        }
        from(file("$buildDir/python-packages")) {
            into("python-runtime/$abi/lib/python3.14/site-packages")
        }
        from(fileTree("$buildDir/python-wheels") { include("pip.whl") }) {
            into("python-runtime/$abi/bootstrap")
        }
    }
}

val preparePythonNativeLibraries by tasks.registering(Sync::class) {
    into(generatedPythonJniLibs)
    for (abi in pythonAbis) {
        from(file("$buildDir/python-prefixes/$abi/prefix/lib")) {
            include("libpython*.so")
            include("lib*_python.so")
            into(abi)
        }
    }
}

android {
    namespace = "com.pythonstudio"
    compileSdk = 36
    ndkVersion = "27.3.13750724"

    defaultConfig {
        applicationId = "com.pythonstudio"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0"

        ndk {
            abiFilters += pythonAbis
        }

        externalNativeBuild {
            cmake {
                arguments += listOf("-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/c/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    sourceSets.getByName("main").assets.srcDir(generatedPythonAssets)
    sourceSets.getByName("main").jniLibs.srcDir(generatedPythonJniLibs)
}

tasks.named("preBuild").configure {
    dependsOn(preparePythonRuntimeAssets, preparePythonNativeLibraries)
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.00"))
    implementation("androidx.activity:activity-compose:1.12.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-text")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
}
