package com.example.dialogs

import java.util.UUID

object DialogTypeRegistry {

    fun createDefaultProject(type: DialogType, customName: String? = null): DialogProject {
        val baseName = customName ?: type.displayName
        val safeClassName = toValidClassName(baseName)
        val safePrefix = toValidResourcePrefix(baseName)
        val baseExport = ExportTargetConfig(
            targetPackage = "com.target.app",
            className = safeClassName,
            resourcePrefix = safePrefix,
            useAlertDialogWrapper = false
        )

        return when (type) {
            DialogType.SIMPLE -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Update Ready",
                descriptionText = "A cleaner, faster Dialoge Makare experience is ready to preview and export.",
                imageConfig = ImageConfig(visible = false),
                positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Continue", bgColor = "#FF0A84FF"),
                negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Cancel", bgColor = "#FF243047", textColor = "#FFCBD5E1"),
                neutralButton = ButtonConfig(role = ButtonRole.NEUTRAL, enabled = false, text = "Details"),
                exportConfig = baseExport
            )

            DialogType.CUSTOM -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Studio Pro Card",
                descriptionText = "Customize badges, dividers, per-section background images, gradients, and multi-button rows.",
                badgeText = "CUSTOM XML",
                badgeColor = "#FF6366F1",
                showDivider = true,
                backgroundMode = BackgroundMode.GRADIENT,
                bgColor = "#FF1B2542",
                bgGradientEndColor = "#FF0F172A",
                imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.CODE, tintColor = "#FF818CF8"),
                exportConfig = baseExport
            )

            DialogType.PROFILE -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Alex Rivera",
                descriptionText = "Android UI & Smali Architect",
                widthDp = 315,
                cornerRadiusDp = 24f,
                profileConfig = ProfileConfig(
                    name = "Alex Rivera",
                    username = "@alex.studio",
                    description = "Android Framework & Smali Engineer. Designing modular native dialogs.",
                    avatarSizeDp = 86,
                    avatarShape = AvatarShape.CIRCLE,
                    avatarBorderWidthDp = 3f,
                    avatarBorderColor = "#FFBF5AF2"
                ),
                imageConfig = ImageConfig(visible = false),
                positiveButton = ButtonConfig(
                    role = ButtonRole.POSITIVE,
                    text = "Follow",
                    useGradient = true,
                    bgColor = "#FF0A84FF",
                    bgGradientEndColor = "#FFBF5AF2"
                ),
                negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Message", bgColor = "#FF243047", textColor = "#FFE2E8F0"),
                exportConfig = baseExport
            )

            DialogType.INPUT -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Enter License Key",
                descriptionText = "Provide your activation key or account handle below.",
                inputHint = "XXXX-XXXX-XXXX",
                inputRequired = true,
                imageConfig = ImageConfig(visible = false),
                positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Submit", bgColor = "#FF38BDF8", textColor = "#FF090D16"),
                exportConfig = baseExport
            )

            DialogType.CONFIRMATION -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Confirm Action",
                descriptionText = "Are you sure you want to apply these changes? This action cannot be undone.",
                imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.INFO, tintColor = "#FF14B8A6"),
                positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Confirm", bgColor = "#FF14B8A6", textColor = "#FF042F2E"),
                negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Not Now", bgColor = "#FF243047", textColor = "#FFCBD5E1"),
                exportConfig = baseExport
            )

            DialogType.WARNING -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Unsigned APK Detected",
                descriptionText = "Sign your rebuilt APK before installing on an Android device.",
                strokeColor = "#FFFF9F0A",
                imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.WARNING, tintColor = "#FFFF9F0A"),
                positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Understood", bgColor = "#FFFF9F0A", textColor = "#FF1C140A"),
                exportConfig = baseExport
            )

            DialogType.SUCCESS -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Export Complete",
                descriptionText = "Smali classes, XML layouts, and drawables were packaged cleanly.",
                strokeColor = "#FF30D158",
                imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.SUCCESS, tintColor = "#FF30D158"),
                negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, enabled = false, text = "Close"),
                positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Done", bgColor = "#FF30D158", textColor = "#FF052E16"),
                exportConfig = baseExport
            )

            DialogType.ERROR -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Connection Failed",
                descriptionText = "Could not verify package signature. Check configuration and try again.",
                strokeColor = "#FFFF453A",
                imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.ERROR, tintColor = "#FFFF453A"),
                positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Retry", bgColor = "#FFFF453A"),
                negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Dismiss", bgColor = "#FF243047", textColor = "#FFE2E8F0"),
                exportConfig = baseExport
            )

            DialogType.LOADING -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Compiling Smali...",
                descriptionText = "Preparing Dalvik classes and XML resources. Please wait.",
                cancelable = false,
                progressBarColor = "#FF60A5FA",
                imageConfig = ImageConfig(visible = false),
                positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, enabled = false, text = "OK"),
                negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, enabled = true, text = "Cancel", bgColor = "#FF243047", textColor = "#FFCBD5E1"),
                exportConfig = baseExport
            )

            DialogType.PROGRESS -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Packing Resources",
                descriptionText = "Building XML layouts and Smali integration archive.",
                progressValue = 72,
                progressMax = 100,
                showPercentage = true,
                progressBarColor = "#FF06B6D4",
                imageConfig = ImageConfig(visible = false),
                positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, enabled = false, text = "Hide"),
                negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, enabled = true, text = "Cancel", bgColor = "#FF243047", textColor = "#FFCBD5E1"),
                exportConfig = baseExport
            )

            DialogType.SINGLE_CHOICE -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Select Build Profile",
                descriptionText = "Choose one target profile:",
                choiceItems = listOf("APKTool Standard", "MT Manager Quick Patch", "Standalone Dex Module"),
                selectedIndex = 0,
                textAlignment = TextAlignOption.START,
                imageConfig = ImageConfig(visible = false),
                exportConfig = baseExport
            )

            DialogType.MULTIPLE_CHOICE -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Select Export Modules",
                descriptionText = "Include the following items in your bundle:",
                choiceItems = listOf("Smali Classes", "XML Layouts & Drawables", "Integration Guide"),
                selectedIndices = listOf(0, 1, 2),
                textAlignment = TextAlignOption.START,
                imageConfig = ImageConfig(visible = false),
                exportConfig = baseExport
            )

            DialogType.IMAGE -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Featured Showcase",
                descriptionText = "Import high-resolution PNG, JPG, or WebP artwork with custom scale and corner radius.",
                imageConfig = ImageConfig(
                    visible = true,
                    presetIcon = IconPreset.STUDIO,
                    widthDp = 260,
                    heightDp = 135,
                    position = ImagePosition.FULL_BANNER,
                    scaleType = ImageScaleOption.CENTER_CROP,
                    cornerRadiusDp = 16f
                ),
                positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Explore", useGradient = true, bgColor = "#FFF472B6", bgGradientEndColor = "#FF6366F1"),
                exportConfig = baseExport
            )

            DialogType.BOTTOM_SHEET -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Share & Export Options",
                descriptionText = "Bottom-docked modal sheet with drag handle, smooth slide-up entry, and full-width actions.",
                widthMode = DimensionMode.MATCH,
                gravity = GravityOption.BOTTOM,
                marginDp = 8,
                cornerRadiusDp = 26f,
                animation = AnimationStyle.SLIDE_UP,
                showDragHandle = true,
                imageConfig = ImageConfig(visible = false),
                positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Save Bundle", bgColor = "#FF2DD4BF", textColor = "#FF042F2E", widthMode = ButtonWidthMode.MATCH),
                negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Dismiss", bgColor = "#FF1E293B", textColor = "#FFCBD5E1", widthMode = ButtonWidthMode.MATCH),
                exportConfig = baseExport
            )

            DialogType.FULL_SCREEN -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Full Screen Modal",
                descriptionText = "Edge-to-edge full-screen dialog container ideal for onboarding, rich forms, or multi-step workflows.",
                widthMode = DimensionMode.MATCH,
                heightMode = DimensionMode.CUSTOM,
                heightDp = 520,
                marginDp = 0,
                cornerRadiusDp = 20f,
                animation = AnimationStyle.SLIDE_UP,
                badgeText = "FULL SCREEN",
                badgeColor = "#FF3B82F6",
                showDivider = true,
                imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.STUDIO, widthDp = 64, heightDp = 64),
                positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Get Started", bgColor = "#FF3B82F6", widthMode = ButtonWidthMode.MATCH),
                exportConfig = baseExport
            )

            DialogType.NOTIFICATION -> DialogProject(
                id = UUID.randomUUID().toString(),
                name = baseName,
                dialogType = type,
                titleText = "Build Complete",
                descriptionText = "Tap View to open the generated Smali & XML export bundle.",
                gravity = GravityOption.TOP,
                offsetY = 18,
                widthDp = 325,
                cornerRadiusDp = 20f,
                paddingHorizontalDp = 16,
                paddingVerticalDp = 14,
                animation = AnimationStyle.FADE,
                notificationTag = "NEW NOTIFICATION",
                autoDismissSeconds = 4,
                textAlignment = TextAlignOption.START,
                imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.INFO, position = ImagePosition.LEFT_OF_TITLE, widthDp = 34, heightDp = 34, tintColor = "#FFFB923C"),
                positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "View", bgColor = "#FFFB923C", textColor = "#FF1F1206", heightDp = 38),
                negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Dismiss", bgColor = "#FF243047", textColor = "#FFCBD5E1", heightDp = 38),
                exportConfig = baseExport
            )
        }
    }

    fun toValidClassName(raw: String): String {
        val cleaned = raw.split(Regex("[^A-Za-z0-9]+"))
            .filter { it.isNotBlank() }
            .joinToString("") { part -> part.replaceFirstChar { it.uppercaseChar() } }
        val candidate = if (cleaned.isEmpty()) "CustomDialog" else cleaned
        return if (candidate.first().isDigit()) "D$candidate" else candidate
    }

    fun toValidResourcePrefix(raw: String): String {
        val cleaned = raw.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
        val candidate = if (cleaned.isEmpty()) "dm_custom" else cleaned
        val prefixed = if (candidate.startsWith("dm_")) candidate else "dm_$candidate"
        return "${prefixed.take(20)}_"
    }
}
