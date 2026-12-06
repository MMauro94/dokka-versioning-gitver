import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
    kotlin("jvm") version "2.5.0"
    // TODO add once plugin supports Ktlint 2.0+
    // https://github.com/JLLeitschuh/ktlint-gradle/issues/1151
    // alias(libs.plugins.ktlint)
    id("java-gradle-plugin")
    alias(libs.plugins.mavenPublish)
    id("dev.mmauro.gitver") version "0.3.0"
}

group = "dev.mmauro"
version = gitver.currentVersion.get()

repositories {
    mavenCentral()
}

gradlePlugin {
    plugins {
        create("dokka-versioning-gitver") {
            id = "dev.mmauro.dokka-versioning-gitver"
            implementationClass = "dev.mmauro.dokkaVersioningGitver.DokkaVersioningGitVerPlugin"
            displayName = "Dokka Versioning Gitver Plugin"
            description = "Small Gradle pluign integrating the Dokka versioning plugin with gitver"
        }
    }
}

dependencies {
    implementation(libs.gitver)
    implementation(libs.dokka)
    implementation(libs.dokka.versioning)
    api(libs.semver)

    testImplementation(libs.kotest.runner.junit6)
    testImplementation(libs.mockk)
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        allWarningsAsErrors = true
    }
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
    explicitApi()
}

tasks.test {
    useJUnitPlatform()
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    coordinates("dev.mmauro", project.name, project.version.toString())

    pom {
        name = "dokka-versioning-gitver"
        description = "Small Gradle pluign integrating the Dokka versioning plugin with gitver"
        inceptionYear = "2026"
        url = "https://github.com/MMauro94/dokka-versioning-gitver/"
        licenses {
            license {
                name = "GNU General Public License v3.0"
                url = "https://www.gnu.org/licenses/gpl-3.0.html"
                distribution = "https://www.gnu.org/licenses/gpl-3.0.html"
            }
        }
        developers {
            developer {
                id = "MMauro94"
                name = "Mauro Molin"
                email = "molin.mauro@gmail.com"
                url = "https://github.com/MMauro94"
                organization = "Mauro94"
                organizationUrl = "https://github.com/Mauro94"
            }
        }
        scm {
            url = "https://github.com/MMauro94/dokka-versioning-gitver"
            connection = "scm:git:git://github.com/MMauro94/dokka-versioning-gitver.git"
            developerConnection = "scm:git:ssh://github.com:MMauro94/dokka-versioning-gitver.git"
        }
    }
}
