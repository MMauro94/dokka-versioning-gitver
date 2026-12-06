package dev.mmauro.dokkaVersioningGitver.retention

import dev.mmauro.dokkaVersioningGitver.DokkaStorageRootFolder
import dev.mmauro.dokkaVersioningGitver.dokkaStorageRootFolderName
import io.github.z4kn4fein.semver.Version
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withTests
import io.kotest.matchers.shouldBe

class DokkaStorageRootFolderTest : FunSpec(
    {
        context("dokkaStorageRootFolderName") {
            withTests(
                "0.1.0-alpha.1" to DokkaStorageRootFolder.PRE_RELEASE,
                "0.1.0-beta.2" to DokkaStorageRootFolder.PRE_RELEASE,
                "0.1.0-rc.3" to DokkaStorageRootFolder.PRE_RELEASE,
                "0.999.123" to DokkaStorageRootFolder.DEVELOPMENT,
                "0.1.0" to DokkaStorageRootFolder.DEVELOPMENT,
                "1.0.0" to DokkaStorageRootFolder.STABLE,
                "1.0.0-gamma.4" to DokkaStorageRootFolder.PRE_RELEASE,
                "9.9.9" to DokkaStorageRootFolder.STABLE,
            ) { [version, expected] ->
                Version.parse(version).dokkaStorageRootFolderName() shouldBe expected
            }
        }
    },
)
