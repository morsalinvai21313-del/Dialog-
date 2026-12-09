package com.example.storage

import android.content.Context
import android.net.Uri
import com.example.dialogs.DialogProject
import com.example.dialogs.DialogType
import com.example.dialogs.DialogTypeRegistry
import com.example.dialogs.TemplateLibrary
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

enum class ProjectSortOrder(val label: String) {
    RECENT("Recently Updated"),
    NAME_ASC("Name (A–Z)"),
    TYPE("Dialog Type")
}

class ProjectStorageManager(private val context: Context) {

    private val projectsDir: File by lazy {
        File(context.filesDir, "projects").apply { mkdirs() }
    }

    private val assetsDir: File by lazy {
        File(context.filesDir, "project_assets").apply { mkdirs() }
    }

    private val metaPrefs by lazy {
        context.getSharedPreferences("dialoge_makare_storage_meta", Context.MODE_PRIVATE)
    }

    fun ensureSeededIfEmpty(): List<DialogProject> {
        val existing = loadAllProjects()
        if (existing.isNotEmpty() || metaPrefs.getBoolean("seeded_once", false)) {
            return existing
        }
        val starterOne = TemplateLibrary.templates[0].projectFactory().copy(
            name = "iOS Welcome Alert",
            updatedAt = System.currentTimeMillis()
        )
        val starterTwo = TemplateLibrary.templates[2].projectFactory().copy(
            name = "Glass Pro Unlock",
            updatedAt = System.currentTimeMillis() - 60_000L
        )
        val starterThree = DialogTypeRegistry.createDefaultProject(DialogType.INPUT, "License Key Prompt").copy(
            updatedAt = System.currentTimeMillis() - 120_000L
        )
        listOf(starterOne, starterTwo, starterThree).forEach { saveProject(it) }
        metaPrefs.edit().putBoolean("seeded_once", true).apply()
        return loadAllProjects()
    }

    fun loadAllProjects(): List<DialogProject> {
        val files = projectsDir.listFiles { file -> file.isFile && file.extension == "json" } ?: return emptyList()
        return files.mapNotNull { file ->
            try {
                val json = JSONObject(file.readText(Charsets.UTF_8))
                DialogProject.fromJson(json)
            } catch (_: Exception) {
                null
            }
        }.sortedByDescending { it.updatedAt }
    }

    fun queryProjects(
        searchQuery: String,
        sortOrder: ProjectSortOrder,
        typeFilter: DialogType? = null
    ): List<DialogProject> {
        val q = searchQuery.trim().lowercase()
        val filtered = loadAllProjects().filter { project ->
            val matchesQuery = q.isEmpty() ||
                project.name.lowercase().contains(q) ||
                project.dialogType.displayName.lowercase().contains(q) ||
                project.titleText.lowercase().contains(q) ||
                project.templateTag.lowercase().contains(q)
            val matchesType = typeFilter == null || project.dialogType == typeFilter
            matchesQuery && matchesType
        }
        return when (sortOrder) {
            ProjectSortOrder.RECENT -> filtered.sortedByDescending { it.updatedAt }
            ProjectSortOrder.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
            ProjectSortOrder.TYPE -> filtered.sortedBy { it.dialogType.displayName }
        }
    }

    fun saveProject(project: DialogProject): DialogProject {
        val updated = project.copy(updatedAt = System.currentTimeMillis())
        val file = File(projectsDir, "${updated.id}.json")
        file.writeText(updated.toJson().toString(2), Charsets.UTF_8)
        return updated
    }

    fun duplicateProject(project: DialogProject): DialogProject {
        val newId = UUID.randomUUID().toString()
        val copy = project.copy(
            id = newId,
            name = "${project.name} Copy",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            exportConfig = project.exportConfig.copy(
                className = "${project.exportConfig.className}Copy"
            )
        )
        return saveProject(copy)
    }

    fun renameProject(project: DialogProject, newName: String): DialogProject {
        val clean = newName.trim().ifEmpty { project.name }
        return saveProject(project.copy(name = clean))
    }

    fun deleteProject(projectId: String): Boolean {
        val file = File(projectsDir, "$projectId.json")
        return if (file.exists()) file.delete() else false
    }

    fun exportProjectJsonString(project: DialogProject): String {
        return JSONObject().apply {
            put("format", "dialoge_makare_project_v1")
            put("project", project.toJson())
        }.toString(2)
    }

    fun importProjectFromJsonString(rawJson: String): Result<DialogProject> {
        return try {
            val root = JSONObject(rawJson)
            val projectObj = if (root.has("project")) root.getJSONObject("project") else root
            val parsed = DialogProject.fromJson(projectObj)
            val saved = saveProject(
                parsed.copy(
                    id = UUID.randomUUID().toString(),
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            Result.success(saved)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Invalid project JSON format: ${e.message}"))
        }
    }

    fun createFullBackupJson(): String {
        val all = loadAllProjects()
        return JSONObject().apply {
            put("format", "dialoge_makare_backup_v1")
            put("exportedAt", System.currentTimeMillis())
            put("count", all.size)
            put("projects", JSONArray().apply {
                all.forEach { put(it.toJson()) }
            })
        }.toString(2)
    }

    fun restoreFullBackupJson(rawJson: String): Result<Int> {
        return try {
            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("projects")
                ?: return importProjectFromJsonString(rawJson).map { 1 }
            var count = 0
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val parsed = DialogProject.fromJson(obj)
                saveProject(
                    parsed.copy(
                        id = UUID.randomUUID().toString(),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                count++
            }
            if (count == 0) {
                return Result.failure(IllegalArgumentException("Backup file contains no valid dialog projects."))
            }
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Could not parse backup file: ${e.message}"))
        }
    }

    fun copyUriToProjectAsset(uri: Uri, prefix: String): Result<String> {
        return try {
            val mime = context.contentResolver.getType(uri)?.lowercase().orEmpty()
            val ext = when {
                mime.contains("webp") -> "webp"
                mime.contains("jpeg") || mime.contains("jpg") -> "jpg"
                else -> "png"
            }
            val input = context.contentResolver.openInputStream(uri)
                ?: return Result.failure(IllegalStateException("Unable to read selected image stream."))
            val target = File(assetsDir, "${prefix}_${System.currentTimeMillis()}.$ext")
            input.use { stream ->
                target.outputStream().use { out ->
                    stream.copyTo(out)
                }
            }
            if (!target.exists() || target.length() == 0L) {
                return Result.failure(IllegalStateException("Imported image file is empty."))
            }
            Result.success(target.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
