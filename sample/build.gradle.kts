import com.android.build.api.dsl.androidLibrary
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.composeHotReload)
}

val isMacOs = System.getProperty("os.name").startsWith("Mac", ignoreCase = true)

kotlin {
    @Suppress("UnstableApiUsage")
    androidLibrary {
        namespace = "com.github.xingray.compose.audioplayer"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        // https://stackoverflow.com/questions/79714512/compose-multiplatform-project-android-target-resources-not-working-in-module
        experimentalProperties["android.experimental.kmp.enableAndroidResources"] = true

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_25)
        }
    }

//    if (isMacOs) {
        listOf(
            iosArm64(),
            iosSimulatorArm64()
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = "Sample"
                isStatic = true
            }
        }
//    }


    jvm {
        tasks.withType<JavaExec>().configureEach {
            mainClass.set("com.github.xingray.compose.audioplayer.MainKt")

            // 设置控制台编码为 UTF-8，解决中文乱码问题
//            systemProperty("file.encoding", "UTF-8")
//            systemProperty("console.encoding", "UTF-8")

            // 设置输出的编码
            systemProperty("sun.stdout.encoding", "UTF-8")
            systemProperty("sun.stderr.encoding", "UTF-8")
        }
    }

    js {
        browser()
        binaries.executable()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.preview)
            implementation(libs.androidx.activity.compose)
        }
        commonMain.dependencies {
            implementation(projects.composeAudioplayerCore)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.preview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.github.xingray.compose.audioplayer.MainKt"

        // 添加 JVM 参数，确保打包后的应用也能获取 profile 配置
//        jvmArgs += listOf(
//            "-Dfile.encoding=UTF-8",
//            "-Dconsole.encoding=UTF-8",
//            "-Dsun.stdout.encoding=UTF-8",
//            "-Dsun.stderr.encoding=UTF-8",
//        )

        nativeDistributions {
            // 打包后的程序也需要配置编码
//            jvmArgs("-Dfile.encoding=UTF-8")

            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.github.xingray.compose.audioplayer"
            packageVersion = "1.0.0"
        }
    }
}
