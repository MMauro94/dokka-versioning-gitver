package dev.mmauro.dokkaVersioningGitver.retention

import dev.mmauro.dokkaVersioningGitver.VersionFilter
import dev.mmauro.gitver.GitVerExtension
import io.github.z4kn4fein.semver.Version
import org.gradle.api.Project
import org.gradle.api.provider.Provider

public data class VersionRetentionConfig(
    val major: RetentionStrategy = RetentionStrategy.ALL,
    val minor: RetentionStrategy = RetentionStrategy.ALL,
    val patch: RetentionStrategy = RetentionStrategy.LATEST,
    val preReleases: PreReleaseConfig = PreReleaseConfig(),
    val developmentReleases: DevelopmentConfig = DevelopmentConfig(),
) {

    public fun asVersionFilter(versions: List<Version>): VersionFilter {
        val filtered = versions.filter(this).toSet()
        return VersionFilter { it in filtered }
    }

    public fun asVersionFilter(versions: Provider<List<Version>>): Provider<VersionFilter> {
        return versions.map(::asVersionFilter)
    }

    context(project: Project)
    public fun asVersionFilter(): Provider<VersionFilter> {
        return asVersionFilter(project.extensions.getByType(GitVerExtension::class.java).taggedVersions)
    }
}

public data class PreReleaseConfig(
    val retention: RetentionStrategy = RetentionStrategy.ALL,
    val afterRelease: AfterReleaseStrategy = AfterReleaseStrategy.REMOVE_ALL,
)

public data class DevelopmentConfig(
    val afterFirstStableRelease: AfterReleaseStrategy = AfterReleaseStrategy.KEEP_LATEST,
)
