package com.example.exporter

import com.example.dialogs.AvatarShape
import com.example.dialogs.BackgroundMode
import com.example.dialogs.ButtonConfig
import com.example.dialogs.ComponentImageConfig
import com.example.dialogs.DialogProject
import com.example.dialogs.DialogType
import com.example.dialogs.DimensionMode
import com.example.dialogs.GeneratedArtifact
import com.example.dialogs.IconPreset
import com.example.dialogs.ImagePosition
import com.example.dialogs.InputMode
import com.example.utilities.ColorUtils
import java.io.File

object XmlResourceGenerator {

    fun generate(project: DialogProject): List<GeneratedArtifact> {
        val artifacts = mutableListOf<GeneratedArtifact>()
        val prefix = sanitizePrefix(project.exportConfig.resourcePrefix)

        // 1. Colors XML
        artifacts.add(
            GeneratedArtifact(
                relativePath = "res/values/${prefix}colors.xml",
                content = buildColorsXml(project, prefix)
            )
        )

        // 2. Dialog root background shape & optional border overlay
        artifacts.add(
            GeneratedArtifact(
                relativePath = "res/drawable/${prefix}bg.xml",
                content = buildDialogBackgroundXml(project)
            )
        )
        val effectiveBgImg = project.effectiveDialogBgImage()
        if (effectiveBgImg.enabled && effectiveBgImg.imagePath.isNotBlank()) {
            artifacts.add(binaryArtifact("res/drawable/${prefix}dialog_bg_img", effectiveBgImg.imagePath))
            if (project.borderEnabled && project.strokeWidthDp > 0f) {
                artifacts.add(
                    GeneratedArtifact(
                        relativePath = "res/drawable/${prefix}border_overlay.xml",
                        content = buildShapeXml(
                            solidColor = "#00000000",
                            cornerRadiusDp = project.cornerRadiusDp.toInt(),
                            strokeWidthDp = project.strokeWidthDp.toInt(),
                            strokeColor = normalizeColor(project.strokeColor)
                        )
                    )
                )
            }
        }

        // 3. Per-component background images & rounded clip shapes
        fun addComponentImageArtifacts(slot: String, cfg: ComponentImageConfig) {
            if (cfg.enabled && cfg.imagePath.isNotBlank()) {
                artifacts.add(binaryArtifact("res/drawable/${prefix}${slot}_bg_img", cfg.imagePath))
                artifacts.add(
                    GeneratedArtifact(
                        relativePath = "res/drawable/${prefix}${slot}_clip.xml",
                        content = buildShapeXml(
                            solidColor = "#00000000",
                            cornerRadiusDp = cfg.cornerRadiusDp.toInt(),
                            strokeWidthDp = 0,
                            strokeColor = "#00000000"
                        )
                    )
                )
            }
        }
        val hasHeroImage = project.dialogType != DialogType.PROFILE &&
            project.imageConfig.visible &&
            (project.imageConfig.customImagePath.isNotBlank() || project.imageConfig.presetIcon != IconPreset.NONE)
        addComponentImageArtifacts("title", project.titleBgImage)
        addComponentImageArtifacts("message", project.messageBgImage)
        addComponentImageArtifacts("profile", project.profileBgImage)
        if (hasHeroImage) {
            addComponentImageArtifacts("image_container", project.imageContainerBgImage)
        }
        addComponentImageArtifacts("content", project.customContentBgImage)

        // 4. Button selector drawables & optional button background images
        fun addButtonArtifacts(slot: String, btn: ButtonConfig) {
            if (!btn.enabled) return
            artifacts.add(
                GeneratedArtifact(
                    relativePath = "res/drawable/${prefix}btn_${slot}.xml",
                    content = buildButtonSelectorXml(btn)
                )
            )
            if (btn.bgImage.enabled && btn.bgImage.imagePath.isNotBlank()) {
                artifacts.add(binaryArtifact("res/drawable/${prefix}btn_${slot}_img", btn.bgImage.imagePath))
                if (btn.strokeWidthDp > 0f) {
                    val rad = btn.cornerRadiusDp
                    artifacts.add(
                        GeneratedArtifact(
                            relativePath = "res/drawable/${prefix}btn_${slot}_border.xml",
                            content = buildShapeXml(
                                solidColor = "#00000000",
                                cornerRadiusDp = rad.toInt(),
                                strokeWidthDp = btn.strokeWidthDp.toInt(),
                                strokeColor = normalizeColor(btn.strokeColor)
                            )
                        )
                    )
                }
            }
        }
        addButtonArtifacts("positive", project.positiveButton)
        addButtonArtifacts("negative", project.negativeButton)
        addButtonArtifacts("neutral", project.neutralButton)
        project.customButtons.filter { it.enabled }.forEachIndexed { idx, btn ->
            addButtonArtifacts("custom_$idx", btn)
        }

        // 5. Profile avatar or dialog icon/image
        if (project.dialogType == DialogType.PROFILE) {
            if (project.profileConfig.avatarPath.isNotBlank()) {
                artifacts.add(binaryArtifact("res/drawable/${prefix}avatar", project.profileConfig.avatarPath))
            }
            artifacts.add(
                GeneratedArtifact(
                    relativePath = "res/drawable/${prefix}avatar_frame.xml",
                    content = buildAvatarFrameXml(project)
                )
            )
        } else if (project.imageConfig.visible) {
            if (project.imageConfig.customImagePath.isNotBlank()) {
                artifacts.add(binaryArtifact("res/drawable/${prefix}custom_icon", project.imageConfig.customImagePath))
            } else if (project.imageConfig.presetIcon != IconPreset.NONE) {
                artifacts.add(
                    GeneratedArtifact(
                        relativePath = "res/drawable/${prefix}icon.xml",
                        content = buildIconVectorXml(project.imageConfig.presetIcon, project.imageConfig.tintColor)
                    )
                )
            }
        }

        // 6. Component-based contained Layout XML
        artifacts.add(
            GeneratedArtifact(
                relativePath = "res/layout/${prefix}layout.xml",
                content = buildLayoutXml(project, prefix)
            )
        )

        return artifacts
    }

    private fun binaryArtifact(baseResPath: String, sourcePath: String): GeneratedArtifact {
        val rawExt = File(sourcePath).extension.lowercase()
        val ext = when (rawExt) {
            "png", "jpg", "jpeg", "webp" -> if (rawExt == "jpeg") "jpg" else rawExt
            else -> "png"
        }
        return GeneratedArtifact(
            relativePath = "$baseResPath.$ext",
            content = "[Preserved $ext Image]",
            isBinary = true,
            binarySourcePath = sourcePath
        )
    }

    private fun buildShapeXml(
        solidColor: String,
        cornerRadiusDp: Int,
        strokeWidthDp: Int,
        strokeColor: String
    ): String {
        val sb = StringBuilder()
        sb.appendLine("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
        sb.appendLine("<shape xmlns:android=\"http://schemas.android.com/apk/res/android\"")
        sb.appendLine("    android:shape=\"rectangle\">")
        sb.appendLine("    <solid android:color=\"$solidColor\" />")
        sb.appendLine("    <corners android:radius=\"${cornerRadiusDp.coerceAtLeast(0)}dp\" />")
        if (strokeWidthDp > 0) {
            sb.appendLine("    <stroke android:width=\"${strokeWidthDp}dp\" android:color=\"$strokeColor\" />")
        }
        sb.appendLine("</shape>")
        return sb.toString()
    }

    private fun buildColorsXml(project: DialogProject, prefix: String): String {
        val sb = StringBuilder()
        sb.appendLine("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
        sb.appendLine("<resources>")
        sb.appendLine("    <color name=\"${prefix}bg_start\">${normalizeColorWithAlpha(project.bgColor, project.alphaPercent)}</color>")
        if (project.backgroundMode == BackgroundMode.GRADIENT) {
            sb.appendLine("    <color name=\"${prefix}bg_end\">${normalizeColorWithAlpha(project.bgGradientEndColor, project.alphaPercent)}</color>")
        }
        if (project.borderEnabled) {
            sb.appendLine("    <color name=\"${prefix}stroke\">${normalizeColor(project.strokeColor)}</color>")
        }
        sb.appendLine("    <color name=\"${prefix}title_text\">${normalizeColor(project.titleColor)}</color>")
        sb.appendLine("    <color name=\"${prefix}body_text\">${normalizeColor(project.descriptionColor)}</color>")
        if (project.dialogType == DialogType.PROFILE) {
            sb.appendLine("    <color name=\"${prefix}profile_name\">${normalizeColor(project.profileConfig.nameColor)}</color>")
            sb.appendLine("    <color name=\"${prefix}profile_username\">${normalizeColor(project.profileConfig.usernameColor)}</color>")
            sb.appendLine("    <color name=\"${prefix}profile_bio\">${normalizeColor(project.profileConfig.bioColor)}</color>")
        }
        if (project.positiveButton.enabled) {
            sb.appendLine("    <color name=\"${prefix}btn_pos_text\">${normalizeColor(project.positiveButton.textColor)}</color>")
        }
        if (project.negativeButton.enabled) {
            sb.appendLine("    <color name=\"${prefix}btn_neg_text\">${normalizeColor(project.negativeButton.textColor)}</color>")
        }
        if (project.neutralButton.enabled) {
            sb.appendLine("    <color name=\"${prefix}btn_neu_text\">${normalizeColor(project.neutralButton.textColor)}</color>")
        }
        sb.appendLine("</resources>")
        return sb.toString()
    }

    private fun buildDialogBackgroundXml(project: DialogProject): String {
        val start = normalizeColorWithAlpha(project.bgColor, project.alphaPercent)
        val end = normalizeColorWithAlpha(project.bgGradientEndColor, project.alphaPercent)
        val radius = project.cornerRadiusDp.toInt().coerceAtLeast(0)
        val sb = StringBuilder()
        sb.appendLine("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
        sb.appendLine("<shape xmlns:android=\"http://schemas.android.com/apk/res/android\"")
        sb.appendLine("    android:shape=\"rectangle\">")
        if (project.backgroundMode == BackgroundMode.GRADIENT) {
            val angle = ((project.bgGradientAngle / 45) * 45) % 360
            sb.appendLine("    <gradient")
            sb.appendLine("        android:angle=\"$angle\"")
            sb.appendLine("        android:startColor=\"$start\"")
            sb.appendLine("        android:endColor=\"$end\"")
            sb.appendLine("        android:type=\"linear\" />")
        } else {
            sb.appendLine("    <solid android:color=\"$start\" />")
        }
        sb.appendLine("    <corners android:radius=\"${radius}dp\" />")
        if (project.borderEnabled && project.strokeWidthDp > 0f) {
            sb.appendLine("    <stroke")
            sb.appendLine("        android:width=\"${project.strokeWidthDp.toInt().coerceAtLeast(1)}dp\"")
            sb.appendLine("        android:color=\"${normalizeColor(project.strokeColor)}\" />")
        }
        sb.appendLine("</shape>")
        return sb.toString()
    }

    private fun buildAvatarFrameXml(project: DialogProject): String {
        val prof = project.profileConfig
        val radius = when (prof.avatarShape) {
            AvatarShape.CIRCLE -> (prof.avatarSizeDp / 2).coerceAtLeast(1)
            AvatarShape.ROUNDED -> 18
            AvatarShape.SQUARE -> 2
        }
        return buildShapeXml(
            solidColor = "#FF0F172A",
            cornerRadiusDp = radius,
            strokeWidthDp = prof.avatarBorderWidthDp.toInt().coerceAtLeast(1),
            strokeColor = normalizeColor(prof.avatarBorderColor)
        )
    }

    private fun buildButtonSelectorXml(btn: ButtonConfig): String {
        val startInt = ColorUtils.parseColorSafe(btn.bgColor)
        val endInt = ColorUtils.parseColorSafe(btn.bgGradientEndColor)
        val pressedStart = ColorUtils.toHexArgb(ColorUtils.darken(startInt, 0.78f))
        val pressedEnd = ColorUtils.toHexArgb(ColorUtils.darken(endInt, 0.78f))
        val normalStart = normalizeColor(btn.bgColor)
        val normalEnd = normalizeColor(btn.bgGradientEndColor)
        val radius = btn.cornerRadiusDp.toInt().coerceAtLeast(0)

        fun appendShape(sb: StringBuilder, sCol: String, eCol: String) {
            sb.appendLine("        <shape android:shape=\"rectangle\">")
            if (btn.useGradient) {
                sb.appendLine("            <gradient android:angle=\"${btn.gradientAngle}\" android:startColor=\"$sCol\" android:endColor=\"$eCol\" />")
            } else {
                sb.appendLine("            <solid android:color=\"$sCol\" />")
            }
            sb.appendLine("            <corners android:radius=\"${radius}dp\" />")
            if (btn.strokeWidthDp > 0f) {
                sb.appendLine("            <stroke android:width=\"${btn.strokeWidthDp.toInt().coerceAtLeast(1)}dp\" android:color=\"${normalizeColor(btn.strokeColor)}\" />")
            }
            sb.appendLine("        </shape>")
        }

        val sb = StringBuilder()
        sb.appendLine("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
        sb.appendLine("<selector xmlns:android=\"http://schemas.android.com/apk/res/android\">")
        sb.appendLine("    <item android:state_pressed=\"true\">")
        appendShape(sb, pressedStart, pressedEnd)
        sb.appendLine("    </item>")
        sb.appendLine("    <item>")
        appendShape(sb, normalStart, normalEnd)
        sb.appendLine("    </item>")
        sb.appendLine("</selector>")
        return sb.toString()
    }

    private fun buildIconVectorXml(preset: IconPreset, tintHex: String): String {
        val fill = normalizeColor(tintHex)
        val path = when (preset) {
            IconPreset.INFO -> "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM13,17h-2v-6h2v6zM13,9h-2L11,7h2v2z"
            IconPreset.WARNING -> "M1,21h22L12,2 1,21zM13,18h-2v-2h2v2zM13,14h-2v-4h2v4z"
            IconPreset.SUCCESS -> "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM10,17l-5,-5 1.41,-1.41L10,14.17l7.59,-7.59L19,8l-9,9z"
            IconPreset.ERROR -> "M12,2C6.47,2 2,6.47 2,12s4.47,10 10,10 10,-4.47 10,-10S17.53,2 12,2zM17,15.59L15.59,17 12,13.41 8.41,17 7,15.59 10.59,12 7,8.41 8.41,7 12,10.59 15.59,7 17,8.41 13.41,12 17,15.59z"
            IconPreset.CODE -> "M9.4,16.6L4.8,12l4.6,-4.6L8,6l-6,6 6,6 1.4,-1.4zM14.6,16.6l4.6,-4.6 -4.6,-4.6L16,6l6,6 -6,6 -1.4,-1.4z"
            else -> "M12,2l3.09,6.26L22,9.27l-5,4.87 1.18,6.88L12,17.77l-6.18,3.25L7,14.14 2,9.27l6.91,-1.01L12,2z"
        }
        return """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="48dp"
    android:height="48dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="$fill"
        android:pathData="$path" />
</vector>
"""
    }

    private fun appendContainedImageAndOverlayXml(
        sb: StringBuilder,
        indent: String,
        imgId: String,
        drawableRef: String,
        cfg: ComponentImageConfig
    ) {
        val alphaFloat = (cfg.alphaPercent / 100f).coerceIn(0.05f, 1f)
        val scaleFloat = (cfg.scalePercent / 100f).coerceIn(0.5f, 2f)
        sb.appendLine("${indent}<ImageView")
        sb.appendLine("${indent}    android:id=\"@+id/$imgId\"")
        sb.appendLine("${indent}    android:layout_width=\"match_parent\"")
        sb.appendLine("${indent}    android:layout_height=\"match_parent\"")
        sb.appendLine("${indent}    android:scaleType=\"${cfg.scaleType.xmlScaleType}\"")
        if (alphaFloat < 1f) sb.appendLine("${indent}    android:alpha=\"$alphaFloat\"")
        if (scaleFloat != 1f) {
            sb.appendLine("${indent}    android:scaleX=\"$scaleFloat\"")
            sb.appendLine("${indent}    android:scaleY=\"$scaleFloat\"")
        }
        if (cfg.offsetXdp != 0) sb.appendLine("${indent}    android:translationX=\"${cfg.offsetXdp}dp\"")
        if (cfg.offsetYdp != 0) sb.appendLine("${indent}    android:translationY=\"${cfg.offsetYdp}dp\"")
        sb.appendLine("${indent}    android:src=\"$drawableRef\" />")

        if (cfg.overlayOpacityPercent > 0) {
            val baseCol = ColorUtils.parseColorSafe(cfg.overlayColor)
            val overlayHex = ColorUtils.toHexArgb(ColorUtils.withAlphaPercent(baseCol, cfg.overlayOpacityPercent))
            sb.appendLine("${indent}<View")
            sb.appendLine("${indent}    android:layout_width=\"match_parent\"")
            sb.appendLine("${indent}    android:layout_height=\"match_parent\"")
            sb.appendLine("${indent}    android:background=\"$overlayHex\" />")
        }
    }

    private fun buildLayoutXml(project: DialogProject, prefix: String): String {
        val effectiveBg = project.effectiveDialogBgImage()
        val hasRootBgImg = effectiveBg.enabled && effectiveBg.imagePath.isNotBlank()
        val widthAttr = when (project.widthMode) {
            DimensionMode.WRAP -> "wrap_content"
            DimensionMode.MATCH -> "match_parent"
            DimensionMode.CUSTOM -> "${project.widthDp}dp"
        }
        val heightAttr = when {
            project.dialogType == DialogType.FULL_SCREEN -> "match_parent"
            project.heightMode == DimensionMode.CUSTOM -> "${project.heightDp}dp"
            else -> "wrap_content"
        }
        val iconRef = if (project.imageConfig.customImagePath.isNotBlank()) {
            "@drawable/${prefix}custom_icon"
        } else {
            "@drawable/${prefix}icon"
        }
        val hasIcon = project.imageConfig.visible && (project.imageConfig.customImagePath.isNotBlank() || project.imageConfig.presetIcon != IconPreset.NONE)

        val sb = StringBuilder()
        sb.appendLine("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
        sb.appendLine("<FrameLayout xmlns:android=\"http://schemas.android.com/apk/res/android\"")
        sb.appendLine("    android:id=\"@+id/${prefix}dialog_root\"")
        sb.appendLine("    android:layout_width=\"$widthAttr\"")
        sb.appendLine("    android:layout_height=\"$heightAttr\"")
        sb.appendLine("    android:layout_margin=\"${project.marginDp}dp\"")
        sb.appendLine("    android:background=\"@drawable/${prefix}bg\"")
        sb.appendLine("    android:clipChildren=\"true\"")
        sb.appendLine("    android:clipToPadding=\"true\"")
        if (project.shadowEnabled) {
            sb.appendLine("    android:elevation=\"${project.elevationDp.toInt()}dp\"")
        }
        sb.appendLine("    >")

        if (hasRootBgImg) {
            appendContainedImageAndOverlayXml(
                sb = sb,
                indent = "    ",
                imgId = "${prefix}dialog_background",
                drawableRef = "@drawable/${prefix}dialog_bg_img",
                cfg = effectiveBg
            )
        }

        sb.appendLine("    <LinearLayout")
        sb.appendLine("        android:layout_width=\"match_parent\"")
        sb.appendLine("        android:layout_height=\"wrap_content\"")
        sb.appendLine("        android:orientation=\"vertical\"")
        sb.appendLine("        android:clipChildren=\"true\"")
        sb.appendLine("        android:clipToPadding=\"true\"")
        sb.appendLine("        android:paddingLeft=\"${project.paddingHorizontalDp}dp\"")
        sb.appendLine("        android:paddingRight=\"${project.paddingHorizontalDp}dp\"")
        sb.appendLine("        android:paddingTop=\"${project.paddingVerticalDp}dp\"")
        sb.appendLine("        android:paddingBottom=\"${project.paddingVerticalDp}dp\">")

        if (project.dialogType == DialogType.BOTTOM_SHEET && project.showDragHandle) {
            sb.appendLine("        <View")
            sb.appendLine("            android:layout_width=\"42dp\"")
            sb.appendLine("            android:layout_height=\"5dp\"")
            sb.appendLine("            android:layout_gravity=\"center_horizontal\"")
            sb.appendLine("            android:layout_marginBottom=\"12dp\"")
            sb.appendLine("            android:background=\"#6694A3B8\" />")
        }

        if (project.dialogType == DialogType.PROFILE) {
            val prof = project.profileConfig
            val hasProfileImg = project.profileBgImage.enabled && project.profileBgImage.imagePath.isNotBlank()
            sb.appendLine("        <FrameLayout")
            sb.appendLine("            android:id=\"@+id/${prefix}profile_container\"")
            sb.appendLine("            android:layout_width=\"match_parent\"")
            sb.appendLine("            android:layout_height=\"wrap_content\"")
            sb.appendLine("            android:clipChildren=\"true\"")
            if (hasProfileImg) {
                sb.appendLine("            android:background=\"@drawable/${prefix}profile_clip\"")
            }
            sb.appendLine("            android:clipToPadding=\"true\">")
            if (hasProfileImg) {
                appendContainedImageAndOverlayXml(
                    sb = sb,
                    indent = "            ",
                    imgId = "${prefix}profile_background",
                    drawableRef = "@drawable/${prefix}profile_bg_img",
                    cfg = project.profileBgImage
                )
            }
            sb.appendLine("            <LinearLayout")
            sb.appendLine("                android:layout_width=\"match_parent\"")
            sb.appendLine("                android:layout_height=\"wrap_content\"")
            sb.appendLine("                android:orientation=\"vertical\"")
            if (hasProfileImg) sb.appendLine("                android:padding=\"10dp\"")
            sb.appendLine("                >")
            sb.appendLine("                <ImageView")
            sb.appendLine("                    android:id=\"@+id/${prefix}avatar\"")
            sb.appendLine("                    android:layout_width=\"${prof.avatarSizeDp}dp\"")
            sb.appendLine("                    android:layout_height=\"${prof.avatarSizeDp}dp\"")
            sb.appendLine("                    android:layout_gravity=\"center_horizontal\"")
            sb.appendLine("                    android:layout_marginBottom=\"${prof.spacingDp}dp\"")
            sb.appendLine("                    android:background=\"@drawable/${prefix}avatar_frame\"")
            sb.appendLine("                    android:padding=\"${prof.avatarBorderWidthDp.toInt()}dp\"")
            sb.appendLine("                    android:scaleType=\"centerCrop\"")
            if (prof.avatarPath.isNotBlank()) {
                sb.appendLine("                    android:src=\"@drawable/${prefix}avatar\" />")
            } else {
                sb.appendLine("                    android:src=\"@android:drawable/sym_def_app_icon\" />")
            }
            sb.appendLine("                <TextView")
            sb.appendLine("                    android:id=\"@+id/${prefix}title_text\"")
            sb.appendLine("                    android:layout_width=\"match_parent\"")
            sb.appendLine("                    android:layout_height=\"wrap_content\"")
            sb.appendLine("                    android:gravity=\"${project.textAlignment.xmlGravity}\"")
            sb.appendLine("                    android:text=\"${escapeXml(prof.name)}\"")
            sb.appendLine("                    android:textColor=\"@color/${prefix}profile_name\"")
            sb.appendLine("                    android:textSize=\"${prof.nameSizeSp.toInt()}sp\"")
            sb.appendLine("                    android:textStyle=\"bold\" />")
            if (prof.username.isNotBlank()) {
                sb.appendLine("                <TextView")
                sb.appendLine("                    android:id=\"@+id/${prefix}username\"")
                sb.appendLine("                    android:layout_width=\"match_parent\"")
                sb.appendLine("                    android:layout_height=\"wrap_content\"")
                sb.appendLine("                    android:layout_marginTop=\"4dp\"")
                sb.appendLine("                    android:gravity=\"${project.textAlignment.xmlGravity}\"")
                sb.appendLine("                    android:text=\"${escapeXml(prof.username)}\"")
                sb.appendLine("                    android:textColor=\"@color/${prefix}profile_username\"")
                sb.appendLine("                    android:textSize=\"${prof.usernameSizeSp.toInt()}sp\" />")
            }
            if (prof.description.isNotBlank()) {
                sb.appendLine("                <TextView")
                sb.appendLine("                    android:id=\"@+id/${prefix}message_text\"")
                sb.appendLine("                    android:layout_width=\"match_parent\"")
                sb.appendLine("                    android:layout_height=\"wrap_content\"")
                sb.appendLine("                    android:layout_marginTop=\"${prof.spacingDp}dp\"")
                sb.appendLine("                    android:gravity=\"${project.textAlignment.xmlGravity}\"")
                sb.appendLine("                    android:text=\"${escapeXml(prof.description)}\"")
                sb.appendLine("                    android:textColor=\"@color/${prefix}profile_bio\"")
                sb.appendLine("                    android:textSize=\"${project.bodySizeSp.toInt()}sp\" />")
            }
            sb.appendLine("            </LinearLayout>")
            sb.appendLine("        </FrameLayout>")
        } else {
            val hasImageContainerBg = project.imageContainerBgImage.enabled && project.imageContainerBgImage.imagePath.isNotBlank()
            if (hasIcon && (project.imageConfig.position == ImagePosition.FULL_BANNER || project.imageConfig.position == ImagePosition.TOP_CENTER)) {
                sb.appendLine("        <FrameLayout")
                sb.appendLine("            android:id=\"@+id/${prefix}image_container\"")
                sb.appendLine("            android:layout_width=\"match_parent\"")
                sb.appendLine("            android:layout_height=\"wrap_content\"")
                sb.appendLine("            android:layout_marginBottom=\"10dp\"")
                sb.appendLine("            android:clipChildren=\"true\"")
                if (hasImageContainerBg) {
                    sb.appendLine("            android:background=\"@drawable/${prefix}image_container_clip\"")
                }
                sb.appendLine("            android:clipToPadding=\"true\">")
                if (hasImageContainerBg) {
                    appendContainedImageAndOverlayXml(
                        sb = sb,
                        indent = "            ",
                        imgId = "${prefix}image_container_background",
                        drawableRef = "@drawable/${prefix}image_container_bg_img",
                        cfg = project.imageContainerBgImage
                    )
                }
                val imgW = if (project.imageConfig.position == ImagePosition.FULL_BANNER) "match_parent" else "${project.imageConfig.widthDp}dp"
                val imgAlpha = (project.imageConfig.alphaPercent / 100f).coerceIn(0.1f, 1f)
                sb.appendLine("            <ImageView")
                sb.appendLine("                android:id=\"@+id/${prefix}image\"")
                sb.appendLine("                android:layout_width=\"$imgW\"")
                sb.appendLine("                android:layout_height=\"${project.imageConfig.heightDp}dp\"")
                sb.appendLine("                android:layout_gravity=\"${project.textAlignment.xmlGravity}\"")
                sb.appendLine("                android:scaleType=\"${project.imageConfig.scaleType.xmlScaleType}\"")
                if (imgAlpha < 1f) sb.appendLine("                android:alpha=\"$imgAlpha\"")
                sb.appendLine("                android:src=\"$iconRef\" />")
                sb.appendLine("        </FrameLayout>")
            }

            // Title Container (strict containment)
            val hasTitleBg = project.titleBgImage.enabled && project.titleBgImage.imagePath.isNotBlank()
            sb.appendLine("        <FrameLayout")
            sb.appendLine("            android:id=\"@+id/${prefix}title_container\"")
            sb.appendLine("            android:layout_width=\"match_parent\"")
            sb.appendLine("            android:layout_height=\"wrap_content\"")
            sb.appendLine("            android:clipChildren=\"true\"")
            if (hasTitleBg) {
                sb.appendLine("            android:background=\"@drawable/${prefix}title_clip\"")
            }
            sb.appendLine("            android:clipToPadding=\"true\">")
            if (hasTitleBg) {
                appendContainedImageAndOverlayXml(
                    sb = sb,
                    indent = "            ",
                    imgId = "${prefix}title_background",
                    drawableRef = "@drawable/${prefix}title_bg_img",
                    cfg = project.titleBgImage
                )
            }
            if (hasIcon && project.imageConfig.position == ImagePosition.LEFT_OF_TITLE) {
                val imgAlpha = (project.imageConfig.alphaPercent / 100f).coerceIn(0.1f, 1f)
                sb.appendLine("            <LinearLayout")
                sb.appendLine("                android:layout_width=\"match_parent\"")
                sb.appendLine("                android:layout_height=\"wrap_content\"")
                sb.appendLine("                android:gravity=\"center_vertical\"")
                if (hasTitleBg) sb.appendLine("                android:padding=\"10dp\"")
                sb.appendLine("                android:orientation=\"horizontal\">")
                sb.appendLine("                <ImageView")
                sb.appendLine("                    android:id=\"@+id/${prefix}image\"")
                sb.appendLine("                    android:layout_width=\"${project.imageConfig.widthDp.coerceAtMost(48)}dp\"")
                sb.appendLine("                    android:layout_height=\"${project.imageConfig.heightDp.coerceAtMost(48)}dp\"")
                sb.appendLine("                    android:layout_marginEnd=\"10dp\"")
                sb.appendLine("                    android:scaleType=\"${project.imageConfig.scaleType.xmlScaleType}\"")
                if (imgAlpha < 1f) sb.appendLine("                    android:alpha=\"$imgAlpha\"")
                sb.appendLine("                    android:src=\"$iconRef\" />")
                sb.appendLine("                <TextView")
                sb.appendLine("                    android:id=\"@+id/${prefix}title_text\"")
                sb.appendLine("                    android:layout_width=\"0dp\"")
                sb.appendLine("                    android:layout_height=\"wrap_content\"")
                sb.appendLine("                    android:layout_weight=\"1\"")
                sb.appendLine("                    android:gravity=\"${project.textAlignment.xmlGravity}\"")
                sb.appendLine("                    android:text=\"${escapeXml(project.titleText)}\"")
                sb.appendLine("                    android:textColor=\"@color/${prefix}title_text\"")
                sb.appendLine("                    android:textSize=\"${project.titleSizeSp.toInt()}sp\"")
                sb.appendLine("                    android:textStyle=\"${project.fontWeight.xmlStyle}\"")
                sb.appendLine("                    android:fontFamily=\"${project.fontFamily.xmlFamily}\" />")
                sb.appendLine("            </LinearLayout>")
            } else {
                sb.appendLine("            <TextView")
                sb.appendLine("                android:id=\"@+id/${prefix}title_text\"")
                sb.appendLine("                android:layout_width=\"match_parent\"")
                sb.appendLine("                android:layout_height=\"wrap_content\"")
                if (hasTitleBg) sb.appendLine("                android:padding=\"10dp\"")
                sb.appendLine("                android:gravity=\"${project.textAlignment.xmlGravity}\"")
                sb.appendLine("                android:text=\"${escapeXml(project.titleText)}\"")
                sb.appendLine("                android:textColor=\"@color/${prefix}title_text\"")
                sb.appendLine("                android:textSize=\"${project.titleSizeSp.toInt()}sp\"")
                sb.appendLine("                android:textStyle=\"${project.fontWeight.xmlStyle}\"")
                sb.appendLine("                android:fontFamily=\"${project.fontFamily.xmlFamily}\" />")
            }
            sb.appendLine("        </FrameLayout>")

            if (project.showDivider) {
                sb.appendLine("        <View")
                sb.appendLine("            android:layout_width=\"match_parent\"")
                sb.appendLine("            android:layout_height=\"1dp\"")
                sb.appendLine("            android:layout_marginTop=\"10dp\"")
                sb.appendLine("            android:background=\"${normalizeColor(project.dividerColor)}\" />")
            }

            // Message Container (strict containment)
            if (project.descriptionText.isNotBlank()) {
                val hasMsgBg = project.messageBgImage.enabled && project.messageBgImage.imagePath.isNotBlank()
                sb.appendLine("        <FrameLayout")
                sb.appendLine("            android:id=\"@+id/${prefix}message_container\"")
                sb.appendLine("            android:layout_width=\"match_parent\"")
                sb.appendLine("            android:layout_height=\"wrap_content\"")
                sb.appendLine("            android:layout_marginTop=\"8dp\"")
                sb.appendLine("            android:clipChildren=\"true\"")
                if (hasMsgBg) {
                    sb.appendLine("            android:background=\"@drawable/${prefix}message_clip\"")
                }
                sb.appendLine("            android:clipToPadding=\"true\">")
                if (hasMsgBg) {
                    appendContainedImageAndOverlayXml(
                        sb = sb,
                        indent = "            ",
                        imgId = "${prefix}message_background",
                        drawableRef = "@drawable/${prefix}message_bg_img",
                        cfg = project.messageBgImage
                    )
                }
                sb.appendLine("            <TextView")
                sb.appendLine("                android:id=\"@+id/${prefix}message_text\"")
                sb.appendLine("                android:layout_width=\"match_parent\"")
                sb.appendLine("                android:layout_height=\"wrap_content\"")
                if (hasMsgBg) sb.appendLine("                android:padding=\"10dp\"")
                sb.appendLine("                android:gravity=\"${project.textAlignment.xmlGravity}\"")
                sb.appendLine("                android:lineSpacingMultiplier=\"${project.lineSpacingMultiplier}\"")
                sb.appendLine("                android:text=\"${escapeXml(project.descriptionText)}\"")
                sb.appendLine("                android:textColor=\"@color/${prefix}body_text\"")
                sb.appendLine("                android:textSize=\"${project.bodySizeSp.toInt()}sp\"")
                sb.appendLine("                android:fontFamily=\"${project.fontFamily.xmlFamily}\" />")
                sb.appendLine("        </FrameLayout>")
            }
        }

        // Dynamic / Custom Content Container
        val needsDynamicContent = project.dialogType in listOf(
            DialogType.INPUT, DialogType.LOADING, DialogType.PROGRESS,
            DialogType.SINGLE_CHOICE, DialogType.MULTIPLE_CHOICE
        )
        val hasContentBg = project.customContentBgImage.enabled && project.customContentBgImage.imagePath.isNotBlank()
        if (needsDynamicContent || hasContentBg) {
            sb.appendLine("        <FrameLayout")
            sb.appendLine("            android:id=\"@+id/${prefix}content_container\"")
            sb.appendLine("            android:layout_width=\"match_parent\"")
            sb.appendLine("            android:layout_height=\"wrap_content\"")
            sb.appendLine("            android:layout_marginTop=\"10dp\"")
            sb.appendLine("            android:clipChildren=\"true\"")
            if (hasContentBg) sb.appendLine("            android:background=\"@drawable/${prefix}content_clip\"")
            sb.appendLine("            android:clipToPadding=\"true\">")
            if (hasContentBg) {
                appendContainedImageAndOverlayXml(
                    sb = sb,
                    indent = "            ",
                    imgId = "${prefix}content_background",
                    drawableRef = "@drawable/${prefix}content_bg_img",
                    cfg = project.customContentBgImage
                )
            }
            sb.appendLine("            <LinearLayout")
            sb.appendLine("                android:layout_width=\"match_parent\"")
            sb.appendLine("                android:layout_height=\"wrap_content\"")
            if (hasContentBg) sb.appendLine("                android:padding=\"10dp\"")
            sb.appendLine("                android:orientation=\"vertical\">")

            when (project.dialogType) {
                DialogType.INPUT -> {
                    sb.appendLine("                <EditText")
                    sb.appendLine("                    android:id=\"@+id/${prefix}input\"")
                    sb.appendLine("                    android:layout_width=\"match_parent\"")
                    sb.appendLine("                    android:layout_height=\"wrap_content\"")
                    sb.appendLine("                    android:hint=\"${escapeXml(project.inputHint)}\"")
                    sb.appendLine("                    android:inputType=\"${project.inputMode.xmlInputType}\"")
                    sb.appendLine("                    android:padding=\"12dp\"")
                    sb.appendLine("                    android:textColor=\"@color/${prefix}title_text\"")
                    sb.appendLine("                    android:textSize=\"${project.bodySizeSp.toInt()}sp\" />")
                }
                DialogType.LOADING -> {
                    sb.appendLine("                <ProgressBar")
                    sb.appendLine("                    android:id=\"@+id/${prefix}loading\"")
                    sb.appendLine("                    android:layout_width=\"38dp\"")
                    sb.appendLine("                    android:layout_height=\"38dp\"")
                    sb.appendLine("                    android:layout_gravity=\"center_horizontal\" />")
                }
                DialogType.PROGRESS -> {
                    sb.appendLine("                <ProgressBar")
                    sb.appendLine("                    android:id=\"@+id/${prefix}progress\"")
                    sb.appendLine("                    style=\"?android:attr/progressBarStyleHorizontal\"")
                    sb.appendLine("                    android:layout_width=\"match_parent\"")
                    sb.appendLine("                    android:layout_height=\"wrap_content\"")
                    sb.appendLine("                    android:max=\"${project.progressMax}\"")
                    sb.appendLine("                    android:progress=\"${project.progressValue}\" />")
                }
                DialogType.SINGLE_CHOICE -> {
                    sb.appendLine("                <RadioGroup")
                    sb.appendLine("                    android:id=\"@+id/${prefix}radio_group\"")
                    sb.appendLine("                    android:layout_width=\"match_parent\"")
                    sb.appendLine("                    android:layout_height=\"wrap_content\"")
                    sb.appendLine("                    android:orientation=\"vertical\">")
                    project.choiceItems.forEachIndexed { idx, item ->
                        sb.appendLine("                    <RadioButton")
                        sb.appendLine("                        android:id=\"@+id/${prefix}radio_$idx\"")
                        sb.appendLine("                        android:layout_width=\"match_parent\"")
                        sb.appendLine("                        android:layout_height=\"wrap_content\"")
                        sb.appendLine("                        android:checked=\"${idx == project.selectedIndex}\"")
                        sb.appendLine("                        android:text=\"${escapeXml(item)}\"")
                        sb.appendLine("                        android:textColor=\"@color/${prefix}title_text\" />")
                    }
                    sb.appendLine("                </RadioGroup>")
                }
                DialogType.MULTIPLE_CHOICE -> {
                    project.choiceItems.forEachIndexed { idx, item ->
                        sb.appendLine("                <CheckBox")
                        sb.appendLine("                    android:id=\"@+id/${prefix}check_$idx\"")
                        sb.appendLine("                    android:layout_width=\"match_parent\"")
                        sb.appendLine("                    android:layout_height=\"wrap_content\"")
                        sb.appendLine("                    android:checked=\"${project.selectedIndices.contains(idx)}\"")
                        sb.appendLine("                    android:text=\"${escapeXml(item)}\"")
                        sb.appendLine("                    android:textColor=\"@color/${prefix}title_text\" />")
                    }
                }
                else -> Unit
            }

            sb.appendLine("            </LinearLayout>")
            sb.appendLine("        </FrameLayout>")
        }

        if (project.dialogType != DialogType.PROFILE && hasIcon && project.imageConfig.position == ImagePosition.ABOVE_BUTTONS) {
            val hasImageContainerBg = project.imageContainerBgImage.enabled && project.imageContainerBgImage.imagePath.isNotBlank()
            val imgAlpha = (project.imageConfig.alphaPercent / 100f).coerceIn(0.1f, 1f)
            sb.appendLine("        <FrameLayout")
            sb.appendLine("            android:id=\"@+id/${prefix}image_container\"")
            sb.appendLine("            android:layout_width=\"match_parent\"")
            sb.appendLine("            android:layout_height=\"wrap_content\"")
            sb.appendLine("            android:layout_marginTop=\"10dp\"")
            sb.appendLine("            android:clipChildren=\"true\"")
            if (hasImageContainerBg) {
                sb.appendLine("            android:background=\"@drawable/${prefix}image_container_clip\"")
            }
            sb.appendLine("            android:clipToPadding=\"true\">")
            if (hasImageContainerBg) {
                appendContainedImageAndOverlayXml(
                    sb = sb,
                    indent = "            ",
                    imgId = "${prefix}image_container_background",
                    drawableRef = "@drawable/${prefix}image_container_bg_img",
                    cfg = project.imageContainerBgImage
                )
            }
            sb.appendLine("            <ImageView")
            sb.appendLine("                android:id=\"@+id/${prefix}image\"")
            sb.appendLine("                android:layout_width=\"${project.imageConfig.widthDp}dp\"")
            sb.appendLine("                android:layout_height=\"${project.imageConfig.heightDp}dp\"")
            sb.appendLine("                android:layout_gravity=\"${project.textAlignment.xmlGravity}\"")
            sb.appendLine("                android:scaleType=\"${project.imageConfig.scaleType.xmlScaleType}\"")
            if (imgAlpha < 1f) sb.appendLine("                android:alpha=\"$imgAlpha\"")
            sb.appendLine("                android:src=\"$iconRef\" />")
            sb.appendLine("        </FrameLayout>")
        }

        // Main Button Row (with independent contained button background image!)
        val activeMain = listOf(
            "negative" to project.negativeButton,
            "neutral" to project.neutralButton,
            "positive" to project.positiveButton
        ).filter { it.second.enabled }

        if (activeMain.isNotEmpty()) {
            sb.appendLine("        <LinearLayout")
            sb.appendLine("            android:layout_width=\"match_parent\"")
            sb.appendLine("            android:layout_height=\"wrap_content\"")
            sb.appendLine("            android:layout_marginTop=\"16dp\"")
            sb.appendLine("            android:clipChildren=\"true\"")
            sb.appendLine("            android:orientation=\"horizontal\">")
            activeMain.forEachIndexed { idx, (slot, btn) ->
                val btnId = "${prefix}${slot}_button"
                val hasBtnImg = btn.bgImage.enabled && btn.bgImage.imagePath.isNotBlank()
                if (hasBtnImg) {
                    sb.appendLine("            <FrameLayout")
                    sb.appendLine("                android:id=\"@+id/${btnId}_container\"")
                    sb.appendLine("                android:layout_width=\"0dp\"")
                    sb.appendLine("                android:layout_height=\"${btn.heightDp}dp\"")
                    sb.appendLine("                android:layout_weight=\"1\"")
                    if (idx > 0) sb.appendLine("                android:layout_marginStart=\"8dp\"")
                    sb.appendLine("                android:background=\"@drawable/${prefix}btn_$slot\"")
                    sb.appendLine("                android:clipChildren=\"true\"")
                    sb.appendLine("                android:clipToPadding=\"true\">")
                    appendContainedImageAndOverlayXml(
                        sb = sb,
                        indent = "                ",
                        imgId = "${btnId}_background",
                        drawableRef = "@drawable/${prefix}btn_${slot}_img",
                        cfg = btn.bgImage
                    )
                    sb.appendLine("                <Button")
                    sb.appendLine("                    android:id=\"@+id/$btnId\"")
                    sb.appendLine("                    android:layout_width=\"match_parent\"")
                    sb.appendLine("                    android:layout_height=\"match_parent\"")
                    sb.appendLine("                    android:background=\"@android:color/transparent\"")
                    sb.appendLine("                    android:gravity=\"center\"")
                    sb.appendLine("                    android:text=\"${escapeXml(btn.text)}\"")
                    sb.appendLine("                    android:textAllCaps=\"false\"")
                    sb.appendLine("                    android:textColor=\"${normalizeColor(btn.textColor)}\"")
                    sb.appendLine("                    android:textSize=\"${btn.textSizeSp.toInt()}sp\" />")
                    if (btn.strokeWidthDp > 0f) {
                        sb.appendLine("                <View")
                        sb.appendLine("                    android:layout_width=\"match_parent\"")
                        sb.appendLine("                    android:layout_height=\"match_parent\"")
                        sb.appendLine("                    android:background=\"@drawable/${prefix}btn_${slot}_border\" />")
                    }
                    sb.appendLine("            </FrameLayout>")
                } else {
                    sb.appendLine("            <Button")
                    sb.appendLine("                android:id=\"@+id/$btnId\"")
                    sb.appendLine("                android:layout_width=\"0dp\"")
                    sb.appendLine("                android:layout_height=\"${btn.heightDp}dp\"")
                    sb.appendLine("                android:layout_weight=\"1\"")
                    if (idx > 0) sb.appendLine("                android:layout_marginStart=\"8dp\"")
                    sb.appendLine("                android:background=\"@drawable/${prefix}btn_$slot\"")
                    sb.appendLine("                android:gravity=\"center\"")
                    sb.appendLine("                android:text=\"${escapeXml(btn.text)}\"")
                    sb.appendLine("                android:textAllCaps=\"false\"")
                    sb.appendLine("                android:textColor=\"${normalizeColor(btn.textColor)}\"")
                    sb.appendLine("                android:textSize=\"${btn.textSizeSp.toInt()}sp\" />")
                }
            }
            sb.appendLine("        </LinearLayout>")
        }

        // Custom Additional Buttons
        project.customButtons.filter { it.enabled }.forEachIndexed { idx, btn ->
            val btnId = "${prefix}custom_button_$idx"
            val hasBtnImg = btn.bgImage.enabled && btn.bgImage.imagePath.isNotBlank()
            if (hasBtnImg) {
                sb.appendLine("        <FrameLayout")
                sb.appendLine("            android:id=\"@+id/${btnId}_container\"")
                sb.appendLine("            android:layout_width=\"match_parent\"")
                sb.appendLine("            android:layout_height=\"${btn.heightDp}dp\"")
                sb.appendLine("            android:layout_marginTop=\"8dp\"")
                sb.appendLine("            android:background=\"@drawable/${prefix}btn_custom_$idx\"")
                sb.appendLine("            android:clipChildren=\"true\"")
                sb.appendLine("            android:clipToPadding=\"true\">")
                appendContainedImageAndOverlayXml(
                    sb = sb,
                    indent = "            ",
                    imgId = "${btnId}_background",
                    drawableRef = "@drawable/${prefix}btn_custom_${idx}_img",
                    cfg = btn.bgImage
                )
                sb.appendLine("            <Button")
                sb.appendLine("                android:id=\"@+id/$btnId\"")
                sb.appendLine("                android:layout_width=\"match_parent\"")
                sb.appendLine("                android:layout_height=\"match_parent\"")
                sb.appendLine("                android:background=\"@android:color/transparent\"")
                sb.appendLine("                android:gravity=\"center\"")
                sb.appendLine("                android:text=\"${escapeXml(btn.text)}\"")
                sb.appendLine("                android:textAllCaps=\"false\"")
                sb.appendLine("                android:textColor=\"${normalizeColor(btn.textColor)}\"")
                sb.appendLine("                android:textSize=\"${btn.textSizeSp.toInt()}sp\" />")
                if (btn.strokeWidthDp > 0f) {
                    sb.appendLine("            <View")
                    sb.appendLine("                android:layout_width=\"match_parent\"")
                    sb.appendLine("                android:layout_height=\"match_parent\"")
                    sb.appendLine("                android:background=\"@drawable/${prefix}btn_custom_${idx}_border\" />")
                }
                sb.appendLine("        </FrameLayout>")
            } else {
                sb.appendLine("        <Button")
                sb.appendLine("            android:id=\"@+id/$btnId\"")
                sb.appendLine("            android:layout_width=\"match_parent\"")
                sb.appendLine("            android:layout_height=\"${btn.heightDp}dp\"")
                sb.appendLine("            android:layout_marginTop=\"8dp\"")
                sb.appendLine("            android:background=\"@drawable/${prefix}btn_custom_$idx\"")
                sb.appendLine("            android:gravity=\"center\"")
                sb.appendLine("            android:text=\"${escapeXml(btn.text)}\"")
                sb.appendLine("            android:textAllCaps=\"false\"")
                sb.appendLine("            android:textColor=\"${normalizeColor(btn.textColor)}\"")
                sb.appendLine("            android:textSize=\"${btn.textSizeSp.toInt()}sp\" />")
            }
        }

        sb.appendLine("    </LinearLayout>")

        if (hasRootBgImg && project.borderEnabled && project.strokeWidthDp > 0f) {
            sb.appendLine("    <View")
            sb.appendLine("        android:layout_width=\"match_parent\"")
            sb.appendLine("        android:layout_height=\"match_parent\"")
            sb.appendLine("        android:background=\"@drawable/${prefix}border_overlay\" />")
        }

        sb.appendLine("</FrameLayout>")
        return sb.toString()
    }

    fun sanitizePrefix(raw: String): String {
        val cleaned = raw.trim().lowercase().replace(Regex("[^a-z0-9_]"), "_")
        return if (cleaned.endsWith("_")) cleaned else "${cleaned}_"
    }

    private fun normalizeColor(hex: String): String = ColorUtils.toHexArgb(ColorUtils.parseColorSafe(hex))

    private fun normalizeColorWithAlpha(hex: String, alphaPercent: Int): String =
        ColorUtils.toHexArgb(ColorUtils.withAlphaPercent(ColorUtils.parseColorSafe(hex), alphaPercent))

    private fun escapeXml(input: String): String = input
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
