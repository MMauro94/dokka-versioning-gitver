package dev.mmauro.dokkaVersioningGitver

import io.github.z4kn4fein.semver.Version

public fun interface VersionFilter {
    public fun filter(version: Version): Boolean
}
