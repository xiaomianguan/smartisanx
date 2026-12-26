plugins {
    // AGP 9 起 Kotlin 编译由 AGP 内置支持（built-in Kotlin），不需要 org.jetbrains.kotlin.android。
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    id("maven-publish")
}

android {
    namespace = "cc.wuersan008.smartisanx.core"
    compileSdk { version = release(37) { minorApiLevel = 2 } }

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    lint {
        // 版本由仓库统一锁定；升级建议与代码检查分开，避免远程版本变化影响 lint 门槛。
        disable += setOf("AndroidGradlePluginVersion", "GradleDependency")
    }

    // 允许发布到本地或私有 Maven 仓库：./gradlew publishToMavenLocal
    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

// 内置 Kotlin 不需要单独设 kotlin.compilerOptions.jvmTarget：
// 它默认跟随 android.compileOptions.targetCompatibility（这里保持 Java 11）。

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
    api(libs.androidx.compose.ui.text)
    api(libs.androidx.compose.ui.unit)
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.animation)
    implementation(libs.androidx.core.ktx)

    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = "cc.wuersan008.smartisanx"
                artifactId = "smartisanx-core"
                version = "0.1.0"
            }
        }
    }
}
