package dev.mmauro.dokkaVersioningGitver

import dev.mmauro.gitver.GitVerExtension
import dev.mmauro.gitver.GitVerPlugin
import io.github.z4kn4fein.semver.Version
import io.github.z4kn4fein.semver.VersionFormatException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.Copy
import org.gradle.internal.cc.base.logger
import org.jetbrains.dokka.gradle.DokkaExtension
import org.jetbrains.dokka.gradle.engine.plugins.DokkaVersioningPluginParameters
import kotlin.collections.flatMap
import kotlin.collections.orEmpty
import kotlin.collections.toList

public class DokkaVersioningGitVerPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        // Ensure gitver plugin is applied
        project.pluginManager.apply(GitVerPlugin::class.java)
        val gitver = project.extensions.getByType(GitVerExtension::class.java)

        // Create plugin extension
        val extension = project.extensions.create(
            "dokkaVersioningGitver",
            DefaultDokkaVersioningGitVerExtension::class.java,
            gitver,
        )

        // Register tasks
        project.registerDokkaStoreTask(extension, gitver)

        // Configure Dokka
        project.extensions.configure(DokkaExtension::class.java) { dokka ->
            dokka.pluginsConfiguration.named("versioning", DokkaVersioningPluginParameters::class.java) {
                it.configure(extension)
            }
        }
    }

    private fun DokkaVersioningPluginParameters.configure(extension: DokkaVersioningGitVerExtension) {
        olderVersions.from(
            extension.dokkaStorage.map { dokkaStorage ->
                extension.versionFilter.map { versionFilter ->
                    DokkaStorageRootFolder.entries.flatMap { rootFolder ->
                        dokkaStorage
                            .dir(rootFolder.dirName)
                            .asFile
                            .listFiles { file ->
                                val version = try {
                                    Version.parse(file.name)
                                } catch (e: VersionFormatException) {
                                    logger.warn("Skipping invalid older version directory $file from dokka versions: ${e.message}")
                                    return@listFiles false
                                }
                                (file.isDirectory && versionFilter.filter(version)).also {
                                    logger.info((if (it) "Keeping" else "Skipping") + " version $version from Dokka documentation")
                                }
                            }
                            .orEmpty()
                            .toList()
                    }
                }
            },
        )

        // Do not store older version inside subdirectory when copying them over for final build
        olderVersionsDirName.set("")
    }

    private fun Project.registerDokkaStoreTask(
        extension: DokkaVersioningGitVerExtension,
        gitver: GitVerExtension,
    ) {
        tasks.register("storeDokkaHtml", Copy::class.java) {
            description = "Moves the Dokka documentation to the Dokka storage folder"
            group = "dokka"

            it.from("build/dokka/html")

            it.into(
                extension.dokkaStorage.flatMap { dokkaStorage ->
                    gitver.currentVersion.map { currentVersion ->
                        dokkaStorage.dir(currentVersion.dokkaStorageRootFolderName().dirName).dir(version.toString())
                    }
                },
            )
        }
    }
}
