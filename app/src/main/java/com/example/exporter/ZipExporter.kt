package com.example.exporter

import android.content.Context
import android.net.Uri
import com.example.dialogs.DialogProject
import com.example.dialogs.ExportResult
import com.example.dialogs.GeneratedArtifact
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class ZipExporter(private val context: Context) {

    fun generateExportBundle(project: DialogProject): ExportResult {
        val validationErrors = ExportValidator.validate(project)
        if (validationErrors.isNotEmpty()) {
            return ExportResult(
                success = false,
                errorMessage = validationErrors.joinToString("\n• ", prefix = "• ")
            )
        }

        val smaliArtifacts = SmaliGenerator.generate(project)
        val xmlArtifacts = XmlResourceGenerator.generate(project)
        val guideArtifact = GeneratedArtifact(
            relativePath = "integration/INTEGRATION.txt",
            content = IntegrationGuideGenerator.generate(project)
        )
        val jsonArtifact = GeneratedArtifact(
            relativePath = "dialog_project.json",
            content = project.toJson().toString(2)
        )
        val assetsArtifact = GeneratedArtifact(
            relativePath = "assets/README.txt",
            content = "Optional font or custom runtime assets folder for ${project.exportConfig.className}.\n"
        )

        val allArtifacts = smaliArtifacts + xmlArtifacts + listOf(assetsArtifact, guideArtifact, jsonArtifact)

        val artifactErrors = ExportValidator.validateExportArtifacts(allArtifacts)
        if (artifactErrors.isNotEmpty()) {
            return ExportResult(
                success = false,
                errorMessage = "Pre-export validation failed:\n• " + artifactErrors.joinToString("\n• ")
            )
        }

        val projectExportRoot = File(context.filesDir, "exports/${project.id}").apply {
            if (exists()) deleteRecursively()
            mkdirs()
        }
        val exportFolder = File(projectExportRoot, "Dialog_Export").apply { mkdirs() }
        val zipFile = File(projectExportRoot, "${safeFileName(project.exportConfig.className)}_Dialog_Export.zip")

        return try {
            // Write unpacked Dialog_Export directory
            allArtifacts.forEach { artifact ->
                val outFile = File(exportFolder, artifact.relativePath)
                outFile.parentFile?.mkdirs()
                if (artifact.isBinary && !artifact.binarySourcePath.isNullOrBlank()) {
                    val src = File(artifact.binarySourcePath)
                    if (!src.exists()) {
                        return ExportResult(
                            success = false,
                            errorMessage = "Missing binary asset: ${artifact.binarySourcePath}"
                        )
                    }
                    src.copyTo(outFile, overwrite = true)
                } else {
                    outFile.writeText(artifact.content, Charsets.UTF_8)
                }
            }

            // Write verified ZIP file
            var entryCount = 0
            ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
                allArtifacts.forEach { artifact ->
                    val entryPath = "Dialog_Export/${artifact.relativePath}"
                    zos.putNextEntry(ZipEntry(entryPath))
                    if (artifact.isBinary && !artifact.binarySourcePath.isNullOrBlank()) {
                        FileInputStream(File(artifact.binarySourcePath)).use { fis ->
                            fis.copyTo(zos)
                        }
                    } else {
                        zos.write(artifact.content.toByteArray(Charsets.UTF_8))
                    }
                    zos.closeEntry()
                    entryCount++
                }
            }

            // Verify generated ZIP integrity
            var verifiedZipEntries = 0
            ZipFile(zipFile).use { zf ->
                val entries = zf.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    if (!entry.isDirectory) verifiedZipEntries++
                }
            }

            if (!zipFile.exists() || zipFile.length() <= 0L || entryCount != allArtifacts.size || verifiedZipEntries != allArtifacts.size) {
                return ExportResult(
                    success = false,
                    errorMessage = "ZIP archive verification failed: archive empty or incomplete."
                )
            }

            ExportResult(
                success = true,
                exportDirectoryPath = exportFolder.absolutePath,
                zipFilePath = zipFile.absolutePath,
                artifacts = allArtifacts
            )
        } catch (e: Exception) {
            ExportResult(
                success = false,
                errorMessage = "Export failed: ${e.message ?: "Unknown I/O error"}"
            )
        }
    }

    fun copyZipToSafUri(sourceZipPath: String, targetUri: Uri): Result<Long> {
        val src = File(sourceZipPath)
        if (!src.exists() || src.length() == 0L) {
            return Result.failure(IllegalStateException("Export ZIP does not exist yet. Generate the dialog first."))
        }
        return try {
            val out = context.contentResolver.openOutputStream(targetUri)
                ?: return Result.failure(IllegalStateException("Could not open destination output stream."))
            var bytes = 0L
            out.use { outputStream ->
                FileInputStream(src).use { inputStream ->
                    bytes = inputStream.copyTo(outputStream)
                }
            }
            if (bytes <= 0L) {
                Result.failure(IllegalStateException("0 bytes written to destination ZIP."))
            } else {
                Result.success(bytes)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun safeFileName(raw: String): String {
        return raw.replace(Regex("[^A-Za-z0-9_]+"), "_").ifBlank { "Dialog" }
    }
}
