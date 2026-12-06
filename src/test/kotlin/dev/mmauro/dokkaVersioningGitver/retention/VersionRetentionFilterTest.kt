package dev.mmauro.dokkaVersioningGitver.retention

import io.github.z4kn4fein.semver.Version
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.spec.style.scopes.FunSpecContainerScope
import io.kotest.matchers.shouldBe

private val VERSIONS = listOf(
    "0.1.0",
    "0.1.1",
    "0.2.0",
    "0.3.0-beta.1",
    "0.3.0-beta.2",
    "0.3.0",
    "0.4.0",

    "1.0.0-alpha.1",
    "1.0.0-beta.1",
    "1.0.0-beta.2",
    "1.0.0-rc.1",
    "1.0.0",
    "1.0.1",
    "1.0.2",

    "1.1.0-beta.1",
    "1.1.0-rc.1",
    "1.1.0",

    "2.0.0-alpha.1",
    "2.0.0-alpha.2",
    "2.0.0-beta.1",
    "2.0.0-rc.1",
    "2.0.0",
    "2.0.1",
    "2.0.2",
    "2.0.3",

    "2.1.0",
    "2.1.1",
).map { Version.parse(it) }

class VersionRetentionFilterTest : FunSpec(
    {
        context("default filtering config") {
            val config = VersionRetentionConfig()
            testFilter(
                latestVersion = null,
                config = config,
                expectedVersions = listOf("0.4.0", "1.0.2", "1.1.0", "2.0.3", "2.1.1"),
            )
            testFilter(
                latestVersion = "0.3.0",
                config = config,
                expectedVersions = listOf("0.1.1", "0.2.0", "0.3.0"),
            )
            testFilter(
                latestVersion = "2.0.0-rc.1",
                config = config,
                expectedVersions = listOf("0.4.0", "1.0.2", "1.1.0", "2.0.0-alpha.1", "2.0.0-alpha.2", "2.0.0-beta.1", "2.0.0-rc.1"),
            )
            testFilter(
                latestVersion = "2.0.0",
                config = config,
                expectedVersions = listOf("0.4.0", "1.0.2", "1.1.0", "2.0.0"),
            )
        }

        context("major=LATEST keeps only latest major version") {
            val config = VersionRetentionConfig(major = RetentionStrategy.LATEST)

            testFilter(
                latestVersion = "2.1.0",
                config = config,
                expectedVersions = listOf("2.0.3", "2.1.0"),
            )
        }

        context("major=ALL, minor=LATEST keeps only latest minor version for each major") {
            val config = VersionRetentionConfig(
                major = RetentionStrategy.ALL,
                minor = RetentionStrategy.LATEST,
            )

            testFilter(
                latestVersion = "1.1.0",
                config = config,
                expectedVersions = listOf("0.4.0", "1.1.0"),
            )
            testFilter(
                latestVersion = "2.1.1",
                config = config,
                expectedVersions = listOf("0.4.0", "1.1.0", "2.1.1"),
            )
        }

        context("major=ALL, minor=ALL, patch=ALL keeps all versions") {
            val config = VersionRetentionConfig(
                major = RetentionStrategy.ALL,
                minor = RetentionStrategy.ALL,
                patch = RetentionStrategy.ALL,
            )

            testFilter(
                latestVersion = "1.0.2",
                config = config,
                expectedVersions = listOf("0.4.0", "1.0.0", "1.0.1", "1.0.2"),
            )

            testFilter(
                latestVersion = "2.1.1",
                config = config,
                expectedVersions = listOf(
                    "0.4.0",
                    "1.0.0",
                    "1.0.1",
                    "1.0.2",
                    "1.1.0",
                    "2.0.0",
                    "2.0.1",
                    "2.0.2",
                    "2.0.3",
                    "2.1.0",
                    "2.1.1",
                ),
            )
        }

        context("preRelease config") {
            context("retention=KEEP_LATEST keeps only latest pre-release version") {
                val config = VersionRetentionConfig(
                    preReleases = PreReleaseConfig(
                        retention = RetentionStrategy.LATEST,
                    ),
                )

                testFilter(
                    latestVersion = "0.3.0-beta.1",
                    config = config,
                    expectedVersions = listOf("0.1.1", "0.2.0", "0.3.0-beta.1"),
                )
                testFilter(
                    latestVersion = "1.0.0-beta.2",
                    config = config,
                    expectedVersions = listOf("0.1.1", "0.2.0", "0.3.0", "0.4.0", "1.0.0-beta.2"),
                )
            }

            context("afterRelease=KEEP_ALL keeps all pre-release versions") {
                val config = VersionRetentionConfig(
                    patch = RetentionStrategy.ALL,
                    preReleases = PreReleaseConfig(
                        afterRelease = AfterReleaseStrategy.KEEP_ALL,
                    ),
                )
                testFilter(
                    latestVersion = "2.1.1",
                    config = config,
                    expectedVersions = listOf(
                        // All the 0.x versions are gone due to developmentReleases config
                        "0.4.0",
                        "1.0.0-alpha.1",
                        "1.0.0-beta.1",
                        "1.0.0-beta.2",
                        "1.0.0-rc.1",
                        "1.0.0",
                        "1.0.1",
                        "1.0.2",
                        "1.1.0-beta.1",
                        "1.1.0-rc.1",
                        "1.1.0",
                        "2.0.0-alpha.1",
                        "2.0.0-alpha.2",
                        "2.0.0-beta.1",
                        "2.0.0-rc.1",
                        "2.0.0",
                        "2.0.1",
                        "2.0.2",
                        "2.0.3",
                        "2.1.0",
                        "2.1.1",
                    ),
                )
            }
        }

        context("development config") {
            context("afterFirstStableRelease=KEEP_ALL keeps all development release versions") {
                val config = VersionRetentionConfig(
                    developmentReleases = DevelopmentConfig(
                        afterFirstStableRelease = AfterReleaseStrategy.KEEP_ALL,
                    ),
                )
                testFilter(
                    latestVersion = "1.0.0",
                    config = config,
                    expectedVersions = listOf("0.1.1", "0.2.0", "0.3.0", "0.4.0", "1.0.0"),
                )
            }
            context("afterFirstStableRelease=KEEP_LATEST keeps only latest dev version as soon as one stable release is available") {
                val config = VersionRetentionConfig(
                    developmentReleases = DevelopmentConfig(
                        afterFirstStableRelease = AfterReleaseStrategy.KEEP_LATEST,
                    ),
                )
                testFilter(
                    latestVersion = "0.4.0",
                    config = config,
                    expectedVersions = listOf("0.1.1", "0.2.0", "0.3.0", "0.4.0"),
                )
                testFilter(
                    latestVersion = "1.0.0",
                    config = config,
                    expectedVersions = listOf("0.4.0", "1.0.0"),
                )
            }
            context("afterFirstStableRelease=REMOVE_ALL filters out all development versions as soon as one stable release is available") {
                val config = VersionRetentionConfig(
                    developmentReleases = DevelopmentConfig(
                        afterFirstStableRelease = AfterReleaseStrategy.REMOVE_ALL,
                    ),
                )
                testFilter(
                    latestVersion = "0.4.0",
                    config = config,
                    expectedVersions = listOf("0.1.1", "0.2.0", "0.3.0", "0.4.0"),
                )
                testFilter(
                    latestVersion = "1.0.0",
                    config = config,
                    expectedVersions = listOf("1.0.0"),
                )
            }
        }

        context("config to keep all versions") {
            val config = VersionRetentionConfig(
                major = RetentionStrategy.ALL,
                minor = RetentionStrategy.ALL,
                patch = RetentionStrategy.ALL,
                preReleases = PreReleaseConfig(
                    retention = RetentionStrategy.ALL,
                    afterRelease = AfterReleaseStrategy.KEEP_ALL,
                ),
                developmentReleases = DevelopmentConfig(
                    afterFirstStableRelease = AfterReleaseStrategy.KEEP_ALL,
                ),
            )

            testFilter(
                latestVersion = VERSIONS.last(),
                config = config,
                expectedVersions = VERSIONS,
            )
        }
    },
)

private fun List<Version>.until(version: Version): List<Version> {
    val index = indexOf(version).takeIf { it >= 0 } ?: error("Version $version not found in list")
    return take(index + 1)
}

private suspend fun FunSpecContainerScope.testFilter(
    latestVersion: Version?,
    config: VersionRetentionConfig,
    expectedVersions: List<Version>,
) {
    test("with " + (if (latestVersion == null) "all versions" else "latest version $latestVersion")) {
        val versions = if (latestVersion == null) VERSIONS else VERSIONS.until(latestVersion)

        versions.filter(config) shouldBe expectedVersions
    }
}

private suspend fun FunSpecContainerScope.testFilter(
    latestVersion: String?,
    config: VersionRetentionConfig,
    expectedVersions: List<String>,
) = testFilter(latestVersion?.let(Version::parse), config, expectedVersions.map(Version::parse))
