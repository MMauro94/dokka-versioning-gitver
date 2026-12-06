package dev.mmauro.dokkaVersioningGitver.retention

import io.github.z4kn4fein.semver.Version
import io.github.z4kn4fein.semver.withoutSuffixes
import kotlin.collections.filter
import kotlin.collections.orEmpty

internal fun List<Version>.filter(config: VersionRetentionConfig): List<Version> {
    val versions = this.toSet()

    context(config) {
        // Stable releases, e.g. 1.0.0, 1.2.3
        val filteredReleases = versions
            .filterNot { it.isPreRelease }
            .filterMajorMinorPatch()

        // Pre-releases, including 0.x pre-releases, e.g. 0.1.0-alpha.1, 1.2.3-rc.2
        val filteredPreReleases = versions
            .filter { it.isPreRelease }
            .filterMajorMinorPatch()
            .filterPreReleases(versions)

        val filteredVersions = (filteredReleases + filteredPreReleases)
            .filterDevelopmentVersions()
            .toSet()

        return filter { it in filteredVersions }
    }
}

context(config: VersionRetentionConfig)
private fun List<Version>.filterMajorMinorPatch(): List<Version> {
    return this
        .retainBy(
            strategy = config.major,
            parentKey = { Unit },
            key = { it.major },
        )
        .retainBy(
            strategy = config.minor,
            parentKey = { it.major },
            key = { it.minor },
        )
        .retainBy(
            strategy = config.patch,
            parentKey = { it.major to it.minor },
            key = { it.patch },
        )
}

context(config: VersionRetentionConfig)
private fun List<Version>.filterPreReleases(versions: Set<Version>): List<Version> {
    val candidates = retainBy(
        strategy = config.preReleases.retention,
        parentKey = { it.withoutSuffixes() },
        key = { checkNotNull(it.preRelease) },
    )
    val truncatedReleaseVersions = versions
        .filterNot { it.isPreRelease }
        .map { it.withoutSuffixes() }
        .toSet()

    return when (config.preReleases.afterRelease) {
        AfterReleaseStrategy.KEEP_ALL -> candidates
        AfterReleaseStrategy.KEEP_LATEST ->
            candidates
                .filter { it.withoutSuffixes() !in truncatedReleaseVersions }
                .groupBy { it.withoutSuffixes() }
                .values
                .map { it.max() }
        AfterReleaseStrategy.REMOVE_ALL -> candidates.filter {
            it.withoutSuffixes() !in truncatedReleaseVersions
        }
    }
}

context(config: VersionRetentionConfig)
private fun List<Version>.filterDevelopmentVersions(): List<Version> {
    if (!any { it.isStable }) {
        // If there's no stable release yet, we do not filter anything
        return this
    }

    val development = filter { it.major == 0 }

    val retainedDevelopment = when (config.developmentReleases.afterFirstStableRelease) {
        AfterReleaseStrategy.KEEP_ALL -> development
        AfterReleaseStrategy.KEEP_LATEST -> development.maxOrNull()?.let(::listOf).orEmpty()
        AfterReleaseStrategy.REMOVE_ALL -> emptyList()
    }

    return filter { it !in development || it in retainedDevelopment }
}
