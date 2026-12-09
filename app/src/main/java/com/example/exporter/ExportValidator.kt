package com.example.exporter

import com.example.dialogs.BackgroundMode
import com.example.dialogs.DialogProject
import com.example.dialogs.DialogType
import com.example.dialogs.GeneratedArtifact
import com.example.utilities.ColorUtils
import org.xml.sax.InputSource
import java.io.File
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

object ExportValidator {

    private val PACKAGE_REGEX = Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")
    private val CLASS_REGEX = Regex("^[A-Z][A-Za-z0-9_]*$")
    private val RES_PREFIX_REGEX = Regex("^[a-z][a-z0-9_]*$")
    private val COLOR_ENTRY_REGEX = Regex("""<color\s+name="([^"]+)"\s*>""")
    private val DRAWABLE_REF_REGEX = Regex("""@drawable/([A-Za-z0-9_]+)""")
    private val COLOR_REF_REGEX = Regex("""@color/([A-Za-z0-9_]+)""")

    fun validate(project: DialogProject): List<String> {
        val errors = mutableListOf<String>()
        val cfg = project.exportConfig

        if (!PACKAGE_REGEX.matches(cfg.targetPackage.trim())) {
            errors.add("Invalid target package name '${cfg.targetPackage}'. Example: com.target.app")
        }
        val cls = cfg.className.trim()
        if (!CLASS_REGEX.matches(cls)) {
            errors.add("Invalid integration class name '$cls'. Must start with an uppercase letter and contain only letters/digits.")
        }
        if (cls == "DialogManager" || cls == "OnDialogActionListener" || cls == "ClickListener") {
            errors.add("Class name '$cls' conflicts with generated helper classes. Choose another name.")
        }
        if (!RES_PREFIX_REGEX.matches(cfg.resourcePrefix.trim())) {
            errors.add("Invalid resource prefix '${cfg.resourcePrefix}'. Use lowercase letters, digits, and underscores starting with a letter.")
        }
        if (project.dialogType == DialogType.PROFILE) {
            if (project.profileConfig.name.isBlank()) {
                errors.add("Profile Dialog must have a profile name.")
            }
        } else if (project.titleText.isBlank() && project.descriptionText.isBlank()) {
            errors.add("Dialog must have at least a title or description.")
        }
        if (!ColorUtils.isValidHex(project.bgColor) || !ColorUtils.isValidHex(project.titleColor)) {
            errors.add("Invalid hex color value detected in dialog configuration.")
        }
        if (project.backgroundMode == BackgroundMode.PNG_IMAGE) {
            if (project.bgImagePath.isBlank() || !File(project.bgImagePath).exists()) {
                errors.add("Image Background mode is selected, but the background image file is missing.")
            }
        }
        val componentSlots = buildList {
            add("Dialog background image" to project.dialogBgImage)
            add("Title background image" to project.titleBgImage)
            add("Message background image" to project.messageBgImage)
            add("Profile background image" to project.profileBgImage)
            add("Image container background image" to project.imageContainerBgImage)
            add("Custom content background image" to project.customContentBgImage)
            if (project.positiveButton.enabled) add("Positive button background image" to project.positiveButton.bgImage)
            if (project.negativeButton.enabled) add("Negative button background image" to project.negativeButton.bgImage)
            if (project.neutralButton.enabled) add("Neutral button background image" to project.neutralButton.bgImage)
            project.customButtons.filter { it.enabled }.forEachIndexed { idx, btn ->
                add("Custom button #${idx + 1} background image" to btn.bgImage)
            }
        }
        componentSlots.forEach { (label, compImg) ->
            if (compImg.enabled && (compImg.imagePath.isBlank() || !File(compImg.imagePath).exists())) {
                errors.add("$label is enabled, but the image file is missing.")
            }
        }
        if (project.imageConfig.visible && project.imageConfig.customImagePath.isNotBlank()) {
            if (!File(project.imageConfig.customImagePath).exists()) {
                errors.add("Custom icon/image file is missing on storage. Re-select the image or switch to a built-in preset.")
            }
        }
        if (project.dialogType == DialogType.PROFILE && project.profileConfig.avatarPath.isNotBlank()) {
            if (!File(project.profileConfig.avatarPath).exists()) {
                errors.add("Profile avatar image file is missing on storage.")
            }
        }
        return errors
    }

    fun validateExportArtifacts(artifacts: List<GeneratedArtifact>): List<String> {
        val errors = mutableListOf<String>()

        // 1. Check duplicate relative paths & duplicate Android drawable resource names (ignoring extension)
        val seenPaths = mutableSetOf<String>()
        val drawableNames = mutableSetOf<String>()
        val colorNames = mutableSetOf<String>()

        artifacts.forEach { artifact ->
            if (!seenPaths.add(artifact.relativePath)) {
                errors.add("Duplicate export artifact path: ${artifact.relativePath}")
            }
            if (artifact.relativePath.startsWith("res/drawable/")) {
                val baseName = artifact.relativePath
                    .substringAfterLast('/')
                    .substringBeforeLast('.')
                if (!drawableNames.add(baseName)) {
                    errors.add("Duplicate drawable resource name '$baseName' at ${artifact.relativePath}")
                }
            }
            if (artifact.relativePath.startsWith("res/values/") && artifact.relativePath.endsWith(".xml")) {
                COLOR_ENTRY_REGEX.findAll(artifact.content).forEach { match ->
                    val colorName = match.groupValues[1]
                    if (!colorNames.add(colorName)) {
                        errors.add("Duplicate color resource name '$colorName' in ${artifact.relativePath}")
                    }
                }
            }
        }

        // 2. Validate binary files exist & are non-empty
        artifacts.filter { it.isBinary }.forEach { bin ->
            val path = bin.binarySourcePath
            val file = if (!path.isNullOrBlank()) File(path) else null
            if (file == null || !file.exists() || file.length() <= 0L) {
                errors.add("Missing or empty binary image asset for ${bin.relativePath}")
            }
        }

        // 3. Validate all XML files are well-formed and all @drawable/ and @color/ references resolve
        val docFactory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
        }
        artifacts.filter { it.relativePath.endsWith(".xml") }.forEach { xmlArtifact ->
            try {
                docFactory.newDocumentBuilder().parse(InputSource(StringReader(xmlArtifact.content)))
            } catch (e: Exception) {
                errors.add("Malformed XML in ${xmlArtifact.relativePath}: ${e.message ?: "parse failure"}")
            }

            DRAWABLE_REF_REGEX.findAll(xmlArtifact.content).forEach { match ->
                val resName = match.groupValues[1]
                if (!drawableNames.contains(resName)) {
                    errors.add("Unresolved @drawable/$resName referenced in ${xmlArtifact.relativePath}")
                }
            }
            COLOR_REF_REGEX.findAll(xmlArtifact.content).forEach { match ->
                val resName = match.groupValues[1]
                if (!colorNames.contains(resName)) {
                    errors.add("Unresolved @color/$resName referenced in ${xmlArtifact.relativePath}")
                }
            }
        }

        // 4. Validate all Smali files and cross-file references
        errors.addAll(SmaliValidator.validateProjectSmali(artifacts))

        return errors
    }
}
