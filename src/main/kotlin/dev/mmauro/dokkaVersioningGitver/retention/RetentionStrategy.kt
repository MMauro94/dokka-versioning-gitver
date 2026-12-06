package dev.mmauro.dokkaVersioningGitver.retention

import io.github.z4kn4fein.semver.Version

public enum class RetentionStrategy {
    ALL,
    LATEST,
}

internal fun <P, K : Comparable<K>> List<Version>.retainBy(
    strategy: RetentionStrategy,
    parentKey: (Version) -> P,
    key: (Version) -> K,
): List<Version> {
    return when (strategy) {
        RetentionStrategy.ALL -> this
        RetentionStrategy.LATEST -> groupBy(parentKey)
            .values
            .flatMap { group ->
                val latestKey = group.maxOf { key(it) }
                group.filter { key(it) == latestKey }
            }
    }
}
