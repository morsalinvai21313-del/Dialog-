package com.example.dialogs

import java.util.UUID

object TemplateLibrary {

    val templates: List<DialogTemplate> = listOf(
        DialogTemplate(
            id = "tpl_ios",
            name = "iOS Style",
            subtitle = "Frosted rounded alert with crisp blue action",
            accentHex = "#0A84FF",
            projectFactory = {
                DialogProject(
                    id = UUID.randomUUID().toString(),
                    name = "iOS Frosted Alert",
                    dialogType = DialogType.CONFIRMATION,
                    templateTag = "iOS Style",
                    widthDp = 290,
                    cornerRadiusDp = 24f,
                    alphaPercent = 96,
                    animation = AnimationStyle.SPRING,
                    titleText = "Enable Notifications?",
                    descriptionText = "Stay informed about build completions and exported APK integration bundles.",
                    titleSizeSp = 18f,
                    bodySizeSp = 13.5f,
                    titleColor = "#FFFFFF",
                    descriptionColor = "#AEAEB2",
                    backgroundMode = BackgroundMode.SOLID,
                    bgColor = "#1C1C1E",
                    borderEnabled = true,
                    strokeWidthDp = 1f,
                    strokeColor = "#38383A",
                    imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.INFO, widthDp = 42, heightDp = 42, tintColor = "#0A84FF"),
                    positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Allow", bgColor = "#0A84FF", textColor = "#FFFFFF", cornerRadiusDp = 14f),
                    negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Don't Allow", bgColor = "#2C2C2E", textColor = "#0A84FF", cornerRadiusDp = 14f),
                    exportConfig = ExportTargetConfig(className = "IosAlertDialog", resourcePrefix = "dm_ios_")
                )
            }
        ),
        DialogTemplate(
            id = "tpl_minimal",
            name = "Minimal Style",
            subtitle = "Clean monochrome editorial typography",
            accentHex = "#E2E8F0",
            projectFactory = {
                DialogProject(
                    id = UUID.randomUUID().toString(),
                    name = "Minimal Notice",
                    dialogType = DialogType.SIMPLE,
                    templateTag = "Minimal Style",
                    widthDp = 300,
                    cornerRadiusDp = 14f,
                    paddingHorizontalDp = 24,
                    paddingVerticalDp = 24,
                    animation = AnimationStyle.FADE,
                    titleText = "Session Saved",
                    descriptionText = "Your project snapshot was recorded locally with zero external dependencies.",
                    titleSizeSp = 19f,
                    bodySizeSp = 14f,
                    textAlignment = TextAlignOption.START,
                    titleColor = "#0F172A",
                    descriptionColor = "#475569",
                    backgroundMode = BackgroundMode.SOLID,
                    bgColor = "#FFFFFF",
                    borderEnabled = true,
                    strokeWidthDp = 1f,
                    strokeColor = "#E2E8F0",
                    imageConfig = ImageConfig(visible = false),
                    positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Continue", bgColor = "#0F172A", textColor = "#FFFFFF", cornerRadiusDp = 10f),
                    negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, enabled = false, text = "Close"),
                    exportConfig = ExportTargetConfig(className = "MinimalNoticeDialog", resourcePrefix = "dm_minimal_")
                )
            }
        ),
        DialogTemplate(
            id = "tpl_glass",
            name = "Glass Style",
            subtitle = "Translucent cyan-bordered frosted surface",
            accentHex = "#38BDF8",
            projectFactory = {
                DialogProject(
                    id = UUID.randomUUID().toString(),
                    name = "Glassmorphic Panel",
                    dialogType = DialogType.CUSTOM,
                    templateTag = "Glass Style",
                    widthDp = 315,
                    cornerRadiusDp = 26f,
                    alphaPercent = 88,
                    animation = AnimationStyle.SPRING,
                    badgeText = "GLASS UI",
                    badgeColor = "#38BDF8",
                    showDivider = true,
                    dividerColor = "#33FFFFFF",
                    titleText = "Frosted Glass Modal",
                    descriptionText = "Translucent alpha surface paired with luminous border highlight and gradient pill action.",
                    titleColor = "#F8FAFC",
                    descriptionColor = "#CBD5E1",
                    backgroundMode = BackgroundMode.GRADIENT,
                    bgColor = "#D91E293B",
                    bgGradientEndColor = "#CC0F172A",
                    bgGradientAngle = 135,
                    borderEnabled = true,
                    strokeWidthDp = 1.5f,
                    strokeColor = "#5538BDF8",
                    imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.STUDIO, widthDp = 48, heightDp = 48, tintColor = "#38BDF8"),
                    positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Apply Glass", useGradient = true, bgColor = "#38BDF8", bgGradientEndColor = "#6366F1", cornerRadiusDp = 16f),
                    negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Dismiss", bgColor = "#22FFFFFF", textColor = "#E2E8F0", strokeWidthDp = 1f, strokeColor = "#33FFFFFF", cornerRadiusDp = 16f),
                    exportConfig = ExportTargetConfig(className = "GlassStudioDialog", resourcePrefix = "dm_glass_")
                )
            }
        ),
        DialogTemplate(
            id = "tpl_gradient",
            name = "Gradient Style",
            subtitle = "Vibrant indigo-to-purple studio card",
            accentHex = "#6366F1",
            projectFactory = {
                DialogProject(
                    id = UUID.randomUUID().toString(),
                    name = "Aurora Gradient",
                    dialogType = DialogType.CUSTOM,
                    templateTag = "Gradient Style",
                    widthDp = 310,
                    cornerRadiusDp = 24f,
                    animation = AnimationStyle.SCALE,
                    titleText = "Unlock Pro Themes",
                    descriptionText = "Rich multi-stop background gradients built directly as native Android shape XML.",
                    titleColor = "#FFFFFF",
                    descriptionColor = "#E0E7FF",
                    backgroundMode = BackgroundMode.GRADIENT,
                    bgColor = "#312E81",
                    bgGradientEndColor = "#581C87",
                    bgGradientAngle = 135,
                    borderEnabled = true,
                    strokeWidthDp = 1f,
                    strokeColor = "#66A5B4FC",
                    imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.CODE, widthDp = 48, heightDp = 48, tintColor = "#C4B5FD"),
                    positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Get Started", bgColor = "#FFFFFF", textColor = "#312E81", cornerRadiusDp = 16f),
                    negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Later", bgColor = "#33FFFFFF", textColor = "#FFFFFF", cornerRadiusDp = 16f),
                    exportConfig = ExportTargetConfig(className = "GradientAuroraDialog", resourcePrefix = "dm_gradient_")
                )
            }
        ),
        DialogTemplate(
            id = "tpl_dark_premium",
            name = "Dark Premium",
            subtitle = "Obsidian charcoal with gold-amber accent",
            accentHex = "#F59E0B",
            projectFactory = {
                DialogProject(
                    id = UUID.randomUUID().toString(),
                    name = "Obsidian Executive",
                    dialogType = DialogType.CUSTOM,
                    templateTag = "Dark Premium",
                    widthDp = 315,
                    cornerRadiusDp = 20f,
                    animation = AnimationStyle.SPRING,
                    badgeText = "VIP ACCESS",
                    badgeColor = "#F59E0B",
                    showDivider = true,
                    dividerColor = "#292524",
                    titleText = "Premium Verification",
                    descriptionText = "High-contrast obsidian dialog crafted for luxury dark-mode Android applications.",
                    titleColor = "#FAFAF9",
                    descriptionColor = "#A8A29E",
                    backgroundMode = BackgroundMode.SOLID,
                    bgColor = "#111113",
                    borderEnabled = true,
                    strokeWidthDp = 1f,
                    strokeColor = "#44F59E0B",
                    imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.STUDIO, widthDp = 46, heightDp = 46, tintColor = "#F59E0B"),
                    positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Verify Now", useGradient = true, bgColor = "#F59E0B", bgGradientEndColor = "#D97706", textColor = "#111113", cornerRadiusDp = 12f),
                    negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Cancel", bgColor = "#1C1917", textColor = "#D6D3D1", cornerRadiusDp = 12f),
                    exportConfig = ExportTargetConfig(className = "DarkPremiumDialog", resourcePrefix = "dm_dark_vip_")
                )
            }
        ),
        DialogTemplate(
            id = "tpl_light_premium",
            name = "Light Premium",
            subtitle = "Airy pearl surface with crisp elevation",
            accentHex = "#2563EB",
            projectFactory = {
                DialogProject(
                    id = UUID.randomUUID().toString(),
                    name = "Pearl Light Card",
                    dialogType = DialogType.CONFIRMATION,
                    templateTag = "Light Premium",
                    widthDp = 305,
                    cornerRadiusDp = 22f,
                    elevationDp = 18f,
                    animation = AnimationStyle.SCALE,
                    titleText = "Sync Preferences",
                    descriptionText = "Apply your updated workspace layout and export naming conventions across this project.",
                    titleColor = "#0F172A",
                    descriptionColor = "#64748B",
                    backgroundMode = BackgroundMode.SOLID,
                    bgColor = "#F8FAFC",
                    borderEnabled = true,
                    strokeWidthDp = 1f,
                    strokeColor = "#E2E8F0",
                    imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.INFO, widthDp = 44, heightDp = 44, tintColor = "#2563EB"),
                    positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Save Changes", bgColor = "#2563EB", textColor = "#FFFFFF", cornerRadiusDp = 14f),
                    negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Discard", bgColor = "#E2E8F0", textColor = "#334155", cornerRadiusDp = 14f),
                    exportConfig = ExportTargetConfig(className = "LightPearlDialog", resourcePrefix = "dm_light_pearl_")
                )
            }
        ),
        DialogTemplate(
            id = "tpl_neon",
            name = "Neon Style",
            subtitle = "Cyber glow border with electric cyan & magenta",
            accentHex = "#00F5D4",
            projectFactory = {
                DialogProject(
                    id = UUID.randomUUID().toString(),
                    name = "Cyber Neon Prompt",
                    dialogType = DialogType.INPUT,
                    templateTag = "Neon Style",
                    widthDp = 310,
                    cornerRadiusDp = 18f,
                    animation = AnimationStyle.SCALE,
                    titleText = "ENTER ACCESS TOKEN",
                    descriptionText = "Authenticate module injection for target APK.",
                    inputHint = "token_0x99f2...",
                    titleSizeSp = 17f,
                    fontFamily = FontFamilyOption.JETBRAINS_MONO,
                    titleColor = "#00F5D4",
                    descriptionColor = "#94A3B8",
                    backgroundMode = BackgroundMode.SOLID,
                    bgColor = "#070B14",
                    borderEnabled = true,
                    strokeWidthDp = 2f,
                    strokeColor = "#00F5D4",
                    imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.CODE, widthDp = 40, heightDp = 40, tintColor = "#F72585"),
                    positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "INJECT", useGradient = true, bgColor = "#00F5D4", bgGradientEndColor = "#3A86FF", textColor = "#070B14", cornerRadiusDp = 10f),
                    negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "ABORT", bgColor = "#111827", textColor = "#F72585", strokeWidthDp = 1f, strokeColor = "#F72585", cornerRadiusDp = 10f),
                    exportConfig = ExportTargetConfig(className = "NeonCyberDialog", resourcePrefix = "dm_neon_")
                )
            }
        ),
        DialogTemplate(
            id = "tpl_material",
            name = "Material Style",
            subtitle = "Modern tonal surface with pill buttons",
            accentHex = "#6750A4",
            projectFactory = {
                DialogProject(
                    id = UUID.randomUUID().toString(),
                    name = "Material Tonal Dialog",
                    dialogType = DialogType.SINGLE_CHOICE,
                    templateTag = "Material Style",
                    widthDp = 312,
                    cornerRadiusDp = 28f,
                    paddingHorizontalDp = 24,
                    paddingVerticalDp = 24,
                    animation = AnimationStyle.FADE,
                    titleText = "Choose Theme Mode",
                    descriptionText = "Select default appearance behavior for your app:",
                    textAlignment = TextAlignOption.START,
                    titleColor = "#1D1B20",
                    descriptionColor = "#49454F",
                    backgroundMode = BackgroundMode.SOLID,
                    bgColor = "#ECE6F0",
                    borderEnabled = false,
                    choiceItems = listOf("Follow System", "Always Light", "Always Dark"),
                    selectedIndex = 0,
                    imageConfig = ImageConfig(visible = false),
                    positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Apply", bgColor = "#6750A4", textColor = "#FFFFFF", cornerRadiusDp = 20f),
                    negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Cancel", bgColor = "#00000000", textColor = "#6750A4", cornerRadiusDp = 20f),
                    exportConfig = ExportTargetConfig(className = "MaterialChoiceDialog", resourcePrefix = "dm_m3_")
                )
            }
        ),
        DialogTemplate(
            id = "tpl_warning",
            name = "Modern Warning",
            subtitle = "High-visibility amber caution dialog",
            accentHex = "#FF9F0A",
            projectFactory = {
                DialogProject(
                    id = UUID.randomUUID().toString(),
                    name = "Modern Warning Alert",
                    dialogType = DialogType.WARNING,
                    templateTag = "Modern Warning",
                    widthDp = 308,
                    cornerRadiusDp = 20f,
                    animation = AnimationStyle.SPRING,
                    titleText = "Unsigned APK Detected",
                    descriptionText = "Remember to sign your rebuilt APK in MT Manager or apksigner before installing on Android.",
                    titleColor = "#FEF3C7",
                    descriptionColor = "#FDE68A",
                    backgroundMode = BackgroundMode.GRADIENT,
                    bgColor = "#291D0B",
                    bgGradientEndColor = "#1C140A",
                    borderEnabled = true,
                    strokeWidthDp = 1.5f,
                    strokeColor = "#FF9F0A",
                    imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.WARNING, widthDp = 48, heightDp = 48, tintColor = "#FF9F0A"),
                    positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Understood", bgColor = "#FF9F0A", textColor = "#1C140A", cornerRadiusDp = 14f),
                    negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, text = "Go Back", bgColor = "#3B2B14", textColor = "#FDE68A", cornerRadiusDp = 14f),
                    exportConfig = ExportTargetConfig(className = "ModernWarningDialog", resourcePrefix = "dm_warn_")
                )
            }
        ),
        DialogTemplate(
            id = "tpl_success",
            name = "Modern Success",
            subtitle = "Crisp emerald confirmation dialog",
            accentHex = "#30D158",
            projectFactory = {
                DialogProject(
                    id = UUID.randomUUID().toString(),
                    name = "Modern Success Card",
                    dialogType = DialogType.SUCCESS,
                    templateTag = "Modern Success",
                    widthDp = 304,
                    cornerRadiusDp = 22f,
                    animation = AnimationStyle.SPRING,
                    titleText = "Patch Applied Successfully",
                    descriptionText = "Smali classes and XML drawables were compiled cleanly with zero conflicts.",
                    titleColor = "#ECFDF5",
                    descriptionColor = "#A7F3D0",
                    backgroundMode = BackgroundMode.GRADIENT,
                    bgColor = "#0B291E",
                    bgGradientEndColor = "#081C15",
                    borderEnabled = true,
                    strokeWidthDp = 1.5f,
                    strokeColor = "#30D158",
                    imageConfig = ImageConfig(visible = true, presetIcon = IconPreset.SUCCESS, widthDp = 50, heightDp = 50, tintColor = "#30D158"),
                    positiveButton = ButtonConfig(role = ButtonRole.POSITIVE, text = "Awesome", bgColor = "#30D158", textColor = "#052E16", cornerRadiusDp = 14f),
                    negativeButton = ButtonConfig(role = ButtonRole.NEGATIVE, enabled = false, text = "Close"),
                    exportConfig = ExportTargetConfig(className = "ModernSuccessDialog", resourcePrefix = "dm_success_")
                )
            }
        )
    )
}
