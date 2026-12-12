/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 3/12/2025.
 */

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "com.adyen.checkout.buildlogic"

// build-logic is a separate build, so nothing the main build configures reaches it and it has to pin the version here.
java {
    sourceCompatibility = JavaVersion.toVersion(libs.versions.jvm.target.get())
    targetCompatibility = JavaVersion.toVersion(libs.versions.jvm.target.get())
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget(libs.versions.jvm.target.get())
    }
}

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.compose.compiler.gradle.plugin)
    compileOnly(libs.detekt.gradle.plugin)
    compileOnly(libs.dokka.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.kover.gradle.plugin)
    compileOnly(libs.library.api.watchdog.plugin)
    compileOnly(libs.sonarqube.gradle.plugin)
    compileOnly(libs.binary.compatibility.validator.gradle.plugin)

    // Workaround to make libs available in the project
    // This error can be safely ignored
    compileOnly(files(libs.javaClass.superclass.protectionDomain.codeSource.location))
}

tasks {
    validatePlugins {
        enableStricterValidation = true
        failOnWarning = true
    }
}

gradlePlugin {
    plugins {
        register("checkoutAndroidLibrary") {
            id = libs.plugins.checkout.android.library.get().pluginId
            implementationClass = "CheckoutAndroidLibraryPlugin"
        }

        register("checkoutDetekt") {
            id = libs.plugins.checkout.detekt.get().pluginId
            implementationClass = "DetektConventionPlugin"
        }

        register("checkoutDokka") {
            id = libs.plugins.checkout.dokka.get().pluginId
            implementationClass = "DokkaConventionPlugin"
        }

        register("checkoutJava") {
            id = libs.plugins.checkout.java.get().pluginId
            implementationClass = "JavaConventionPlugin"
        }

        register("checkoutKover") {
            id = libs.plugins.checkout.kover.get().pluginId
            implementationClass = "KoverConventionPlugin"
        }

        register("checkoutKtlint") {
            id = libs.plugins.checkout.ktlint.get().pluginId
            implementationClass = "KtlintConventionPlugin"
        }

        register("checkoutPublish") {
            id = libs.plugins.checkout.publish.get().pluginId
            implementationClass = "PublishConventionPlugin"
        }

        register("checkoutSonar") {
            id = libs.plugins.checkout.sonar.get().pluginId
            implementationClass = "SonarConventionPlugin"
        }

        register("generateDependencyList") {
            id = libs.plugins.dependency.list.generate.get().pluginId
            implementationClass = "GenerateDependencyListPlugin"
        }

        register("aggregateDependencyLists") {
            id = libs.plugins.dependency.list.aggregate.get().pluginId
            implementationClass = "AggregateDependencyListsPlugin"
        }

        register("resolveDependencies") {
            id = libs.plugins.dependency.resolve.get().pluginId
            implementationClass = "ResolveDependenciesPlugin"
        }
    }
}
