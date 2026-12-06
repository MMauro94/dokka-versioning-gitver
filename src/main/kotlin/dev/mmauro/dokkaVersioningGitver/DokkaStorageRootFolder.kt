package dev.mmauro.dokkaVersioningGitver

import io.github.z4kn4fein.semver.Version

internal enum class DokkaStorageRootFolder(val dirName: String) {
    PRE_RELEASE("preRelease"),
    DEVELOPMENT("development"),
    STABLE("stable"),
}

internal fun Version.dokkaStorageRootFolderName(): DokkaStorageRootFolder {
    return when {
        isStable -> DokkaStorageRootFolder.STABLE
        isPreRelease -> DokkaStorageRootFolder.PRE_RELEASE
        else -> DokkaStorageRootFolder.DEVELOPMENT
    }
}
