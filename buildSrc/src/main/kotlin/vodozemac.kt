import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.FileSystemOperations
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFile
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.property
import org.jetbrains.kotlin.konan.target.KonanTarget
import java.net.URI
import java.net.URL
import java.security.DigestOutputStream
import java.security.MessageDigest
import javax.inject.Inject

abstract class WriteDefFile @Inject constructor(
) : DefaultTask() {

    @get:Input
    abstract val targets: ListProperty<KonanTarget>

    @get:InputDirectory
    abstract val nativeLibDir: DirectoryProperty

    @get:OutputFile
    abstract val defFile: RegularFileProperty

    @TaskAction
    fun run() {
        val input = nativeLibDir.get()
        val output = defFile.get().asFile

        val targetNames = targets.get().map { it.name }

        val libPaths = targetNames.joinToString("\n") { target ->
            "libraryPaths.$target = $input/$target"
        }

        val libNames = targetNames.joinToString("\n") { target ->
            "staticLibraries.$target = libvodozemac.a"
        }

        output.parentFile.mkdirs()
        output.writeText("""
            package = net.folivo.trixnity.libvodozemac
            
            $libPaths
            $libNames
            
            linkerOpts.mingw = -lkernel32 -luser32 -lntdll
        """.trimIndent())
    }
}


abstract class OutputDirProvider : DefaultTask() {
    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty
}

abstract class DownloadAndUnpack @Inject constructor(
    objects: ObjectFactory,
    private val layout: ProjectLayout,
    private val fileSystemOperations: FileSystemOperations,
) : OutputDirProvider() {

    @get:Input
    val url: Property<String> = objects.property<String>()

    @get:Input
    val sha256: Property<String> = objects.property<String>()


    @TaskAction
    fun run() {
        val url = url.get()
        val outputDirectory = outputDir.get()
        val tmpFile = layout.buildDirectory
            .file("tmp/archives/${url.split("/").last()}")
            .get()
            .asFile
        val sha256 = sha256.get()

        tmpFile.parentFile.mkdirs()

        val sha256Instance = MessageDigest.getInstance("SHA-256")

        URI(url).toURL().openStream().use { input ->
            DigestOutputStream(tmpFile.outputStream(), sha256Instance).use { output ->
                input.copyTo(output)
            }
        }

        val actualHash = sha256Instance.digest()
            .joinToString("") { "%02x".format(it) }

        if (!sha256.equals(actualHash, ignoreCase = true)) {
            throw GradleException(
                """
                ❌ SHA-256 checksum verification failed!
                ▶ File: file://${tmpFile.absoluteFile.path}
                ▶ Expected: '$sha256'
                ▶ Actual  : '$actualHash'
                """.trimIndent()
            )
        }

        fileSystemOperations.copy {
            from(project.tarTree(tmpFile))
            into(outputDirectory)
        }
    }
}

abstract class CopyTar @Inject constructor(
    objects: ObjectFactory,
    private val fileSystemOperations: FileSystemOperations,
) : OutputDirProvider() {

    @get:InputFile
    val file: RegularFileProperty = objects.fileProperty()

    @TaskAction
    fun run() {
        fileSystemOperations.copy {
            from(project.tarTree(file))
            into(outputDir)
        }
    }
}
