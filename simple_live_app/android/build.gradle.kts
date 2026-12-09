allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

val newBuildDir: Directory =
    rootProject.layout.buildDirectory
        .dir("../../build")
        .get()
rootProject.layout.buildDirectory.value(newBuildDir)

subprojects {
    val newSubprojectBuildDir: Directory = newBuildDir.dir(project.name)
    project.layout.buildDirectory.value(newSubprojectBuildDir)
}
subprojects {
    project.evaluationDependsOn(":app")
}

// 部分 Flutter 插件（如 dynamic_color）的构建脚本使用了 Kotlin DSL 的
// `kotlin {}` 配置块，却只声明了 com.android.library 插件，导致 Gradle
// 求值时报 "Unresolved reference: kotlin"。在 Android 库插件应用时统一
// 补上 Kotlin Android 插件，避免逐个锁定插件版本。
subprojects {
    pluginManager.withPlugin("com.android.library") {
        if (!plugins.hasPlugin("org.jetbrains.kotlin.android")) {
            apply(plugin = "org.jetbrains.kotlin.android")
        }
    }
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}
