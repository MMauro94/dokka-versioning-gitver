package dev.mmauro.dokkaVersioningGitver

import dev.mmauro.dokkaVersioningGitver.retention.VersionRetentionConfig
import dev.mmauro.gitver.GitVerExtension
import org.gradle.api.Project
import org.gradle.api.file.Directory
import org.gradle.api.provider.Property

public interface DokkaVersioningGitVerExtension {
    public val dokkaStorage: Property<Directory>
    public val versionFilter: Property<VersionFilter>
}

context(project: Project)
public fun Property<VersionFilter>.set(config: VersionRetentionConfig) {
    val gitver = project.extensions.getByType(GitVerExtension::class.java)
    this.set(
        gitver.taggedVersions.map { taggedVersions ->
            config.asVersionFilter(taggedVersions)
        },
    )
}
