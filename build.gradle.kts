import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType.AndroidStudio
import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType.IntellijIdea
import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.intellij.platform")
    id("org.jetbrains.changelog")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

intellijPlatform {
    pluginConfiguration {
        name = "Gradle Project Paths"
    }
}

val ideTarget = providers.gradleProperty("ideTarget")
    .map(IntelliJPlatformType::valueOf)
    .orElse(IntellijIdea)

dependencies {
    testImplementation(libs.junit)
    intellijPlatform {
        when (val target = ideTarget.get()) {
            // https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-dependencies-extension.html
            IntellijIdea -> intellijIdea(libs.versions.intellijIdea.get())
            // https://plugins.jetbrains.com/docs/intellij/android-studio-releases-list.html
            AndroidStudio -> androidStudio(libs.versions.androidStudio.get())
            else -> throw GradleException("Unsupported ideTarget: $target")
        }
        testFramework(TestFrameworkType.Platform)
        bundledPlugins(
            "org.jetbrains.kotlin",
            "com.intellij.gradle",
        )
    }
}
