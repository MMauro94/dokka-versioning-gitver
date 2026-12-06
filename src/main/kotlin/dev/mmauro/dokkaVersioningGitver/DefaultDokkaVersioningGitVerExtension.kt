package dev.mmauro.dokkaVersioningGitver

import dev.mmauro.dokkaVersioningGitver.retention.VersionRetentionConfig
import dev.mmauro.gitver.GitVerExtension
import org.gradle.api.file.Directory
import org.gradle.api.file.ProjectLayout
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import javax.inject.Inject

public open class DefaultDokkaVersioningGitVerExtension @Inject constructor(
    objects: ObjectFactory,
    layout: ProjectLayout,
    gitver: GitVerExtension,
) : DokkaVersioningGitVerExtension {

    override val dokkaStorage: Property<Directory> = objects
        .directoryProperty()
        .convention(layout.projectDirectory.dir("dokka"))

    override val versionFilter: Property<VersionFilter> = objects
        .property(VersionFilter::class.java)
        .convention(VersionRetentionConfig().asVersionFilter(gitver.taggedVersions))
}
