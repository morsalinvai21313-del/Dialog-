package com.example.exporter

import com.example.dialogs.GeneratedArtifact

object SmaliValidator {

    private val TYPE_DESC_REGEX = Regex("^L[A-Za-z0-9_$/]+;$")
    private val CONST4_REGEX = Regex("^const/4\\s+([vp]\\d+)\\s*,\\s*(-?(?:0x[0-9a-fA-F]+|\\d+))$")
    private val NEW_INSTANCE_REGEX = Regex("^new-instance\\s+([vp]\\d+)\\s*,\\s*(L[A-Za-z0-9_$/]+;)$")
    private val INVOKE_REGEX = Regex("^invoke-(?:virtual|direct|static|interface|super)\\s+\\{[^}]*\\}\\s*,\\s*(L[A-Za-z0-9_$/]+;->[^\\s(]+\\([^)]*\\)(?:V|Z|B|S|C|I|J|F|D|\\[*L[A-Za-z0-9_$/]+;|\\[[VZBSCIFJD]))$")

    fun validate(smaliSource: String, fileName: String): List<String> {
        val errors = mutableListOf<String>()
        val lines = smaliSource.lines().map { it.trim() }

        val classLine = lines.firstOrNull { it.startsWith(".class ") }
        val classDesc = classLine?.substringAfterLast(' ')
        if (classLine == null || classDesc == null || !TYPE_DESC_REGEX.matches(classDesc)) {
            errors.add("$fileName: Missing or malformed '.class' descriptor.")
        }

        val superLine = lines.firstOrNull { it.startsWith(".super ") }
        val superDesc = superLine?.substringAfterLast(' ')
        if (superLine == null || superDesc == null || !TYPE_DESC_REGEX.matches(superDesc)) {
            errors.add("$fileName: Missing or malformed '.super' descriptor.")
        }

        lines.filter { it.startsWith(".implements ") }.forEach { implLine ->
            val implDesc = implLine.substringAfterLast(' ')
            if (!TYPE_DESC_REGEX.matches(implDesc)) {
                errors.add("$fileName: Malformed '.implements' descriptor '$implLine'.")
            }
        }

        var insideMethod = false
        var hasLocalsOrRegisters = false
        var currentMethodSig = ""

        lines.forEachIndexed { idx, line ->
            val lineNum = idx + 1
            when {
                line.isEmpty() || line.startsWith("#") -> Unit
                line.startsWith(".method ") -> {
                    if (insideMethod) {
                        errors.add("$fileName:$lineNum: Nested '.method' without closing '.end method'.")
                    }
                    insideMethod = true
                    currentMethodSig = line
                    hasLocalsOrRegisters = line.contains(" abstract ")
                    if (!line.contains("(") || !line.contains(")")) {
                        errors.add("$fileName:$lineNum: Malformed method signature '$line'.")
                    }
                }
                line.startsWith(".locals ") || line.startsWith(".registers ") -> {
                    if (!insideMethod) {
                        errors.add("$fileName:$lineNum: '$line' found outside a method.")
                    }
                    val count = line.substringAfter(' ').trim().toIntOrNull()
                    if (count == null || count < 0) {
                        errors.add("$fileName:$lineNum: Invalid register/locals count in '$line'.")
                    }
                    hasLocalsOrRegisters = true
                }
                line == ".end method" -> {
                    if (!insideMethod) {
                        errors.add("$fileName:$lineNum: Unexpected '.end method'.")
                    }
                    if (!hasLocalsOrRegisters) {
                        errors.add("$fileName: Method '$currentMethodSig' is missing '.locals' or '.registers'.")
                    }
                    insideMethod = false
                }
                insideMethod && line.startsWith("const/4 ") -> {
                    val m = CONST4_REGEX.matchEntire(line)
                    if (m == null) {
                        errors.add("$fileName:$lineNum: Malformed const/4 instruction '$line'.")
                    } else {
                        val literal = parseSmaliIntLiteral(m.groupValues[2])
                        if (literal == null || literal !in -8..7) {
                            errors.add("$fileName:$lineNum: const/4 literal out of range (-8..7): '${m.groupValues[2]}'.")
                        }
                    }
                }
                insideMethod && line.startsWith("new-instance ") -> {
                    if (!NEW_INSTANCE_REGEX.matches(line)) {
                        errors.add("$fileName:$lineNum: Malformed new-instance descriptor '$line'.")
                    }
                }
                insideMethod && line.startsWith("invoke-") -> {
                    if (!INVOKE_REGEX.matches(line)) {
                        errors.add("$fileName:$lineNum: Malformed invoke descriptor '$line'.")
                    }
                }
            }
        }

        if (insideMethod) {
            errors.add("$fileName: Unclosed method '$currentMethodSig'.")
        }

        return errors
    }

    fun validateProjectSmali(artifacts: List<GeneratedArtifact>): List<String> {
        val errors = mutableListOf<String>()
        val smaliFiles = artifacts.filter { it.relativePath.endsWith(".smali") }
        smaliFiles.forEach { file ->
            errors.addAll(validate(file.content, file.relativePath))
        }

        val declaredClasses = smaliFiles.mapNotNull { file ->
            file.content.lines()
                .map { it.trim() }
                .firstOrNull { it.startsWith(".class ") }
                ?.substringAfterLast(' ')
        }.toSet()

        val clickListenerFile = smaliFiles.firstOrNull { it.relativePath.endsWith("/ClickListener.smali") }
        if (clickListenerFile == null) {
            errors.add("Missing standalone ClickListener.smali helper class.")
        } else {
            val clickDesc = clickListenerFile.content.lines()
                .map { it.trim() }
                .firstOrNull { it.startsWith(".class ") }
                ?.substringAfterLast(' ')
            val ctorSignature = clickListenerFile.content.lines()
                .map { it.trim() }
                .firstOrNull { it.startsWith(".method public constructor <init>") }
                ?.substringAfter("<init>")
            if (clickDesc.isNullOrBlank() || ctorSignature.isNullOrBlank()) {
                errors.add("ClickListener.smali is missing class descriptor or <init> constructor.")
            } else {
                val expectedInvoke = "$clickDesc-><init>$ctorSignature"
                smaliFiles.forEach { file ->
                    file.content.lines().forEachIndexed { idx, raw ->
                        val line = raw.trim()
                        if (line.contains("ClickListener;-><init>") && !line.contains(expectedInvoke)) {
                            errors.add("${file.relativePath}:${idx + 1}: ClickListener.<init> signature mismatch. Expected '$expectedInvoke'.")
                        }
                    }
                }
            }
        }

        if (declaredClasses.none { it.endsWith("/DialogManager;") }) {
            errors.add("Missing DialogManager.smali entry point.")
        }
        if (declaredClasses.none { it.endsWith("/OnDialogActionListener;") }) {
            errors.add("Missing OnDialogActionListener.smali interface.")
        }

        return errors
    }

    private fun parseSmaliIntLiteral(raw: String): Int? {
        val trimmed = raw.trim()
        return try {
            when {
                trimmed.startsWith("-0x", ignoreCase = true) -> -trimmed.substring(3).toInt(16)
                trimmed.startsWith("0x", ignoreCase = true) -> trimmed.substring(2).toInt(16)
                else -> trimmed.toInt()
            }
        } catch (_: NumberFormatException) {
            null
        }
    }
}
