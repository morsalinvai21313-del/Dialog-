package com.example.dialogs

import android.view.Gravity
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class DialogType(
    val displayName: String,
    val shortDesc: String,
    val badge: String,
    val accentHex: String
) {
    SIMPLE("Simple Dialog", "Title, message, buttons & card styling", "Simple", "#0A84FF"),
    CUSTOM("Custom Dialog", "Flexible XML card with badge & extra actions", "Custom", "#6366F1"),
    PROFILE("Profile Dialog", "Avatar, name, username, bio & profile actions", "Profile", "#BF5AF2"),
    INPUT("Input Dialog", "Editable text/password/email field & validation", "Input", "#38BDF8"),
    CONFIRMATION("Confirmation Dialog", "Decision prompt with primary & cancel actions", "Confirm", "#14B8A6"),
    WARNING("Warning Dialog", "High-visibility amber caution modal", "Warning", "#FF9F0A"),
    SUCCESS("Success Dialog", "Emerald completion & confirmation modal", "Success", "#30D158"),
    ERROR("Error Dialog", "Failure alert with retry & dismiss actions", "Error", "#FF453A"),
    LOADING("Loading Dialog", "Indeterminate spinner & status indicator", "Loading", "#60A5FA"),
    PROGRESS("Progress Dialog", "Horizontal progress bar & live percentage", "Progress", "#06B6D4"),
    SINGLE_CHOICE("Single Choice Dialog", "Radio list for single option selection", "Single", "#818CF8"),
    MULTIPLE_CHOICE("Multiple Choice Dialog", "Checkbox list for multi-option selection", "Multi", "#A78BFA"),
    IMAGE("Image Dialog", "Hero PNG/JPG/WebP artwork & caption", "Image", "#F472B6"),
    BOTTOM_SHEET("Bottom Sheet Dialog", "Bottom-docked sheet with slide animation", "Sheet", "#2DD4BF"),
    FULL_SCREEN("Full Screen Dialog", "Edge-to-edge full-height modal experience", "Full", "#3B82F6"),
    NOTIFICATION("Notification Dialog", "Top-anchored banner alert notification", "Notify", "#FB923C")
}

enum class DimensionMode(val label: String) {
    WRAP("Wrap Content"),
    MATCH("Match Width"),
    CUSTOM("Custom (dp)")
}

enum class GravityOption(val label: String, val androidGravity: Int, val xmlValue: String) {
    CENTER("Center", Gravity.CENTER, "center"),
    TOP("Top", Gravity.TOP or Gravity.CENTER_HORIZONTAL, "top|center_horizontal"),
    BOTTOM("Bottom", Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, "bottom|center_horizontal")
}

enum class AnimationStyle(val label: String) {
    NONE("None"),
    FADE("Fade"),
    SCALE("Scale Pop"),
    SLIDE_UP("Slide Up"),
    SPRING("iOS Spring")
}

enum class FontFamilyOption(val label: String, val xmlFamily: String) {
    PLUS_JAKARTA("Plus Jakarta Sans", "sans-serif"),
    SANS("System Sans", "sans-serif"),
    SERIF("Classic Serif", "serif"),
    MONOSPACE("Monospace", "monospace"),
    JETBRAINS_MONO("JetBrains Mono", "monospace")
}

enum class FontWeightOption(val label: String, val xmlStyle: String) {
    NORMAL("Regular", "normal"),
    MEDIUM("Medium", "normal"),
    BOLD("Bold", "bold")
}

enum class TextAlignOption(val label: String, val androidGravity: Int, val xmlGravity: String) {
    START("Start", Gravity.START, "start"),
    CENTER("Center", Gravity.CENTER_HORIZONTAL, "center"),
    END("End", Gravity.END, "end")
}

enum class BackgroundMode(val label: String) {
    SOLID("Solid Color"),
    GRADIENT("Gradient"),
    CUSTOM_DRAWABLE("Custom Drawable XML"),
    PNG_IMAGE("Image Background")
}

enum class IconPreset(val label: String) {
    NONE("None"),
    INFO("Info"),
    WARNING("Warning"),
    SUCCESS("Success"),
    ERROR("Error"),
    CODE("Code Brackets"),
    STUDIO("Studio Mark")
}

enum class ImagePosition(val label: String) {
    TOP_CENTER("Top Center"),
    LEFT_OF_TITLE("Left of Title"),
    ABOVE_BUTTONS("Above Buttons"),
    FULL_BANNER("Top Banner")
}

enum class ImageScaleOption(val label: String, val xmlScaleType: String) {
    CENTER_CROP("Center Crop", "centerCrop"),
    FIT_CENTER("Fit Center", "fitCenter"),
    FIT_XY("Fit XY", "fitXY"),
    CENTER_INSIDE("Center Inside", "centerInside")
}

enum class BgImagePosition(val label: String, val gravity: Int) {
    CENTER("Center", Gravity.CENTER),
    TOP("Top", Gravity.TOP or Gravity.CENTER_HORIZONTAL),
    BOTTOM("Bottom", Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL),
    START("Start", Gravity.START or Gravity.CENTER_VERTICAL),
    END("End", Gravity.END or Gravity.CENTER_VERTICAL)
}

enum class AvatarShape(val label: String) {
    CIRCLE("Circle"),
    ROUNDED("Rounded Square"),
    SQUARE("Square")
}

enum class ButtonRole {
    POSITIVE, NEGATIVE, NEUTRAL, CUSTOM
}

enum class ButtonWidthMode(val label: String) {
    WEIGHTED("Equal Fill"),
    WRAP("Wrap Text"),
    MATCH("Full Width"),
    CUSTOM("Custom (dp)")
}

enum class ButtonClickAction(val label: String) {
    DISMISS("Dismiss Dialog"),
    TOAST("Show Toast & Dismiss"),
    OPEN_URL("Open URL"),
    CALLBACK("Trigger Listener Callback")
}

enum class InputMode(val label: String, val xmlInputType: String) {
    TEXT("Text", "text"),
    NUMBER("Number", "number"),
    PASSWORD("Password", "textPassword"),
    EMAIL("Email", "textEmailAddress")
}

data class ComponentImageConfig(
    val enabled: Boolean = false,
    val imagePath: String = "",
    val scaleType: ImageScaleOption = ImageScaleOption.CENTER_CROP,
    val scalePercent: Int = 100,
    val position: BgImagePosition = BgImagePosition.CENTER,
    val offsetXdp: Int = 0,
    val offsetYdp: Int = 0,
    val alphaPercent: Int = 100,
    val cornerRadiusDp: Float = 16f,
    val overlayColor: String = "#FF000000",
    val overlayOpacityPercent: Int = 0
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("enabled", enabled)
        put("imagePath", imagePath)
        put("scaleType", scaleType.name)
        put("scalePercent", scalePercent)
        put("position", position.name)
        put("offsetXdp", offsetXdp)
        put("offsetYdp", offsetYdp)
        put("alphaPercent", alphaPercent)
        put("cornerRadiusDp", cornerRadiusDp.toDouble())
        put("overlayColor", overlayColor)
        put("overlayOpacityPercent", overlayOpacityPercent)
    }

    companion object {
        fun fromJson(obj: JSONObject?): ComponentImageConfig {
            if (obj == null) return ComponentImageConfig()
            return ComponentImageConfig(
                enabled = obj.optBoolean("enabled", false),
                imagePath = obj.optString("imagePath", ""),
                scaleType = enumOrDefault(obj.optString("scaleType"), ImageScaleOption.CENTER_CROP),
                scalePercent = obj.optInt("scalePercent", 100),
                position = enumOrDefault(obj.optString("position"), BgImagePosition.CENTER),
                offsetXdp = obj.optInt("offsetXdp", 0),
                offsetYdp = obj.optInt("offsetYdp", 0),
                alphaPercent = obj.optInt("alphaPercent", 100),
                cornerRadiusDp = obj.optDouble("cornerRadiusDp", 16.0).toFloat(),
                overlayColor = obj.optString("overlayColor", "#FF000000"),
                overlayOpacityPercent = obj.optInt("overlayOpacityPercent", 0)
            )
        }
    }
}

data class ProfileConfig(
    val avatarPath: String = "",
    val name: String = "Alex Rivera",
    val username: String = "@alex.studio",
    val description: String = "Android UI & Smali Architect crafting modular custom dialogs.",
    val avatarSizeDp: Int = 84,
    val avatarShape: AvatarShape = AvatarShape.CIRCLE,
    val avatarBorderWidthDp: Float = 3f,
    val avatarBorderColor: String = "#FF38BDF8",
    val spacingDp: Int = 10,
    val nameColor: String = "#FFF8FAFC",
    val usernameColor: String = "#FF38BDF8",
    val bioColor: String = "#FF94A3B8",
    val nameSizeSp: Float = 20f,
    val usernameSizeSp: Float = 13f
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("avatarPath", avatarPath)
        put("name", name)
        put("username", username)
        put("description", description)
        put("avatarSizeDp", avatarSizeDp)
        put("avatarShape", avatarShape.name)
        put("avatarBorderWidthDp", avatarBorderWidthDp.toDouble())
        put("avatarBorderColor", avatarBorderColor)
        put("spacingDp", spacingDp)
        put("nameColor", nameColor)
        put("usernameColor", usernameColor)
        put("bioColor", bioColor)
        put("nameSizeSp", nameSizeSp.toDouble())
        put("usernameSizeSp", usernameSizeSp.toDouble())
    }

    companion object {
        fun fromJson(obj: JSONObject?): ProfileConfig {
            if (obj == null) return ProfileConfig()
            return ProfileConfig(
                avatarPath = obj.optString("avatarPath", ""),
                name = obj.optString("name", "Alex Rivera"),
                username = obj.optString("username", "@alex.studio"),
                description = obj.optString("description", "Android UI & Smali Architect"),
                avatarSizeDp = obj.optInt("avatarSizeDp", 84),
                avatarShape = enumOrDefault(obj.optString("avatarShape"), AvatarShape.CIRCLE),
                avatarBorderWidthDp = obj.optDouble("avatarBorderWidthDp", 3.0).toFloat(),
                avatarBorderColor = obj.optString("avatarBorderColor", "#FF38BDF8"),
                spacingDp = obj.optInt("spacingDp", 10),
                nameColor = obj.optString("nameColor", "#FFF8FAFC"),
                usernameColor = obj.optString("usernameColor", "#FF38BDF8"),
                bioColor = obj.optString("bioColor", "#FF94A3B8"),
                nameSizeSp = obj.optDouble("nameSizeSp", 20.0).toFloat(),
                usernameSizeSp = obj.optDouble("usernameSizeSp", 13.0).toFloat()
            )
        }
    }
}

data class ImageConfig(
    val visible: Boolean = true,
    val presetIcon: IconPreset = IconPreset.INFO,
    val customImagePath: String = "",
    val widthDp: Int = 48,
    val heightDp: Int = 48,
    val position: ImagePosition = ImagePosition.TOP_CENTER,
    val scaleType: ImageScaleOption = ImageScaleOption.FIT_CENTER,
    val tintColor: String = "#FF0A84FF",
    val cornerRadiusDp: Float = 14f,
    val alphaPercent: Int = 100
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("visible", visible)
        put("presetIcon", presetIcon.name)
        put("customImagePath", customImagePath)
        put("widthDp", widthDp)
        put("heightDp", heightDp)
        put("position", position.name)
        put("scaleType", scaleType.name)
        put("tintColor", tintColor)
        put("cornerRadiusDp", cornerRadiusDp.toDouble())
        put("alphaPercent", alphaPercent)
    }

    companion object {
        fun fromJson(obj: JSONObject?): ImageConfig {
            if (obj == null) return ImageConfig()
            return ImageConfig(
                visible = obj.optBoolean("visible", true),
                presetIcon = enumOrDefault(obj.optString("presetIcon"), IconPreset.INFO),
                customImagePath = obj.optString("customImagePath", ""),
                widthDp = obj.optInt("widthDp", 48),
                heightDp = obj.optInt("heightDp", 48),
                position = enumOrDefault(obj.optString("position"), ImagePosition.TOP_CENTER),
                scaleType = enumOrDefault(obj.optString("scaleType"), ImageScaleOption.FIT_CENTER),
                tintColor = obj.optString("tintColor", "#FF0A84FF"),
                cornerRadiusDp = obj.optDouble("cornerRadiusDp", 14.0).toFloat(),
                alphaPercent = obj.optInt("alphaPercent", 100)
            )
        }
    }
}

data class ButtonConfig(
    val id: String = UUID.randomUUID().toString(),
    val role: ButtonRole = ButtonRole.POSITIVE,
    val enabled: Boolean = true,
    val text: String = "Confirm",
    val textSizeSp: Float = 14f,
    val textColor: String = "#FFFFFFFF",
    val useGradient: Boolean = false,
    val bgColor: String = "#FF0A84FF",
    val bgGradientEndColor: String = "#FF6366F1",
    val gradientAngle: Int = 0,
    val cornerRadiusDp: Float = 12f,
    val strokeWidthDp: Float = 0f,
    val strokeColor: String = "#FF334155",
    val heightDp: Int = 44,
    val widthMode: ButtonWidthMode = ButtonWidthMode.WEIGHTED,
    val widthDp: Int = 120,
    val paddingHorizontalDp: Int = 14,
    val paddingVerticalDp: Int = 8,
    val iconPreset: IconPreset = IconPreset.NONE,
    val clickAction: ButtonClickAction = ButtonClickAction.DISMISS,
    val actionPayload: String = "Action triggered",
    val bgImage: ComponentImageConfig = ComponentImageConfig()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("role", role.name)
        put("enabled", enabled)
        put("text", text)
        put("textSizeSp", textSizeSp.toDouble())
        put("textColor", textColor)
        put("useGradient", useGradient)
        put("bgColor", bgColor)
        put("bgGradientEndColor", bgGradientEndColor)
        put("gradientAngle", gradientAngle)
        put("cornerRadiusDp", cornerRadiusDp.toDouble())
        put("strokeWidthDp", strokeWidthDp.toDouble())
        put("strokeColor", strokeColor)
        put("heightDp", heightDp)
        put("widthMode", widthMode.name)
        put("widthDp", widthDp)
        put("paddingHorizontalDp", paddingHorizontalDp)
        put("paddingVerticalDp", paddingVerticalDp)
        put("iconPreset", iconPreset.name)
        put("clickAction", clickAction.name)
        put("actionPayload", actionPayload)
        put("bgImage", bgImage.toJson())
    }

    companion object {
        fun fromJson(obj: JSONObject?): ButtonConfig {
            if (obj == null) return ButtonConfig()
            return ButtonConfig(
                id = obj.optString("id", UUID.randomUUID().toString()),
                role = enumOrDefault(obj.optString("role"), ButtonRole.POSITIVE),
                enabled = obj.optBoolean("enabled", true),
                text = obj.optString("text", "Confirm"),
                textSizeSp = obj.optDouble("textSizeSp", 14.0).toFloat(),
                textColor = obj.optString("textColor", "#FFFFFFFF"),
                useGradient = obj.optBoolean("useGradient", false),
                bgColor = obj.optString("bgColor", "#FF0A84FF"),
                bgGradientEndColor = obj.optString("bgGradientEndColor", "#FF6366F1"),
                gradientAngle = obj.optInt("gradientAngle", 0),
                cornerRadiusDp = obj.optDouble("cornerRadiusDp", 12.0).toFloat(),
                strokeWidthDp = obj.optDouble("strokeWidthDp", 0.0).toFloat(),
                strokeColor = obj.optString("strokeColor", "#FF334155"),
                heightDp = obj.optInt("heightDp", 44),
                widthMode = enumOrDefault(obj.optString("widthMode"), ButtonWidthMode.WEIGHTED),
                widthDp = obj.optInt("widthDp", 120),
                paddingHorizontalDp = obj.optInt("paddingHorizontalDp", 14),
                paddingVerticalDp = obj.optInt("paddingVerticalDp", 8),
                iconPreset = enumOrDefault(obj.optString("iconPreset"), IconPreset.NONE),
                clickAction = enumOrDefault(obj.optString("clickAction"), ButtonClickAction.DISMISS),
                actionPayload = obj.optString("actionPayload", "Action triggered"),
                bgImage = ComponentImageConfig.fromJson(obj.optJSONObject("bgImage"))
            )
        }
    }
}

data class ExportTargetConfig(
    val targetPackage: String = "com.target.app",
    val className: String = "CustomStudioDialog",
    val resourcePrefix: String = "dm_dialog_",
    val useAlertDialogWrapper: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("targetPackage", targetPackage)
        put("className", className)
        put("resourcePrefix", resourcePrefix)
        put("useAlertDialogWrapper", useAlertDialogWrapper)
    }

    companion object {
        fun fromJson(obj: JSONObject?): ExportTargetConfig {
            if (obj == null) return ExportTargetConfig()
            return ExportTargetConfig(
                targetPackage = obj.optString("targetPackage", "com.target.app"),
                className = obj.optString("className", "CustomStudioDialog"),
                resourcePrefix = obj.optString("resourcePrefix", "dm_dialog_"),
                useAlertDialogWrapper = obj.optBoolean("useAlertDialogWrapper", false)
            )
        }
    }
}

data class DialogProject(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Untitled Dialog",
    val dialogType: DialogType = DialogType.SIMPLE,
    val templateTag: String = "Studio",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),

    // Dimensions & Positioning
    val widthMode: DimensionMode = DimensionMode.CUSTOM,
    val widthDp: Int = 310,
    val heightMode: DimensionMode = DimensionMode.WRAP,
    val heightDp: Int = 280,
    val gravity: GravityOption = GravityOption.CENTER,
    val offsetX: Int = 0,
    val offsetY: Int = 0,
    val cornerRadiusDp: Float = 22f,
    val elevationDp: Float = 14f,
    val paddingHorizontalDp: Int = 20,
    val paddingVerticalDp: Int = 20,
    val marginDp: Int = 16,
    val alphaPercent: Int = 100,
    val animation: AnimationStyle = AnimationStyle.SPRING,
    val cancelable: Boolean = true,

    // Typography & Content
    val titleText: String = "Dialog Title",
    val descriptionText: String = "Customize colors, images, typography, and buttons before exporting to Smali & XML.",
    val titleSizeSp: Float = 19f,
    val bodySizeSp: Float = 14f,
    val fontFamily: FontFamilyOption = FontFamilyOption.PLUS_JAKARTA,
    val fontWeight: FontWeightOption = FontWeightOption.BOLD,
    val textAlignment: TextAlignOption = TextAlignOption.CENTER,
    val titleColor: String = "#FFF8FAFC",
    val descriptionColor: String = "#FF94A3B8",
    val lineSpacingMultiplier: Float = 1.2f,

    // Background & Border
    val backgroundMode: BackgroundMode = BackgroundMode.SOLID,
    val bgColor: String = "#FF161F33",
    val bgGradientEndColor: String = "#FF0F172A",
    val bgGradientAngle: Int = 135,
    val bgImagePath: String = "",
    val borderEnabled: Boolean = true,
    val strokeWidthDp: Float = 1f,
    val strokeColor: String = "#FF2E3D5C",
    val shadowEnabled: Boolean = true,

    // Per-Component Background Images (Section F)
    val dialogBgImage: ComponentImageConfig = ComponentImageConfig(),
    val titleBgImage: ComponentImageConfig = ComponentImageConfig(cornerRadiusDp = 12f),
    val messageBgImage: ComponentImageConfig = ComponentImageConfig(cornerRadiusDp = 12f),
    val profileBgImage: ComponentImageConfig = ComponentImageConfig(cornerRadiusDp = 16f),
    val imageContainerBgImage: ComponentImageConfig = ComponentImageConfig(cornerRadiusDp = 14f),
    val customContentBgImage: ComponentImageConfig = ComponentImageConfig(cornerRadiusDp = 14f),

    // Icons & Images
    val imageConfig: ImageConfig = ImageConfig(),

    // Profile Dialog Config (Section D)
    val profileConfig: ProfileConfig = ProfileConfig(),

    // Type-Specific Props
    val inputHint: String = "Enter value...",
    val inputDefaultValue: String = "",
    val inputMode: InputMode = InputMode.TEXT,
    val inputRequired: Boolean = false,
    val progressValue: Int = 64,
    val progressMax: Int = 100,
    val showPercentage: Boolean = true,
    val progressBarColor: String = "#FF0A84FF",
    val choiceItems: List<String> = listOf("Option Alpha", "Option Beta", "Option Gamma"),
    val selectedIndex: Int = 0,
    val selectedIndices: List<Int> = listOf(0),
    val badgeText: String = "STUDIO MODAL",
    val badgeColor: String = "#FF38BDF8",
    val showDivider: Boolean = false,
    val dividerColor: String = "#FF26334D",
    val showDragHandle: Boolean = true,
    val notificationTag: String = "SYSTEM ALERT",
    val autoDismissSeconds: Int = 0,

    // Buttons
    val positiveButton: ButtonConfig = ButtonConfig(
        role = ButtonRole.POSITIVE,
        enabled = true,
        text = "Confirm",
        bgColor = "#FF0A84FF",
        textColor = "#FFFFFFFF"
    ),
    val negativeButton: ButtonConfig = ButtonConfig(
        role = ButtonRole.NEGATIVE,
        enabled = true,
        text = "Cancel",
        bgColor = "#FF243047",
        textColor = "#FFCBD5E1"
    ),
    val neutralButton: ButtonConfig = ButtonConfig(
        role = ButtonRole.NEUTRAL,
        enabled = false,
        text = "Learn More",
        bgColor = "#00000000",
        textColor = "#FF38BDF8",
        strokeWidthDp = 1f,
        strokeColor = "#FF334155"
    ),
    val customButtons: List<ButtonConfig> = emptyList(),

    // Export config
    val exportConfig: ExportTargetConfig = ExportTargetConfig()
) {
    fun effectiveDialogBgImage(): ComponentImageConfig {
        return if (dialogBgImage.enabled && dialogBgImage.imagePath.isNotBlank()) {
            dialogBgImage
        } else if (backgroundMode == BackgroundMode.PNG_IMAGE && bgImagePath.isNotBlank()) {
            dialogBgImage.copy(enabled = true, imagePath = bgImagePath, cornerRadiusDp = cornerRadiusDp)
        } else {
            dialogBgImage
        }
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("dialogType", dialogType.name)
        put("templateTag", templateTag)
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)

        put("widthMode", widthMode.name)
        put("widthDp", widthDp)
        put("heightMode", heightMode.name)
        put("heightDp", heightDp)
        put("gravity", gravity.name)
        put("offsetX", offsetX)
        put("offsetY", offsetY)
        put("cornerRadiusDp", cornerRadiusDp.toDouble())
        put("elevationDp", elevationDp.toDouble())
        put("paddingHorizontalDp", paddingHorizontalDp)
        put("paddingVerticalDp", paddingVerticalDp)
        put("marginDp", marginDp)
        put("alphaPercent", alphaPercent)
        put("animation", animation.name)
        put("cancelable", cancelable)

        put("titleText", titleText)
        put("descriptionText", descriptionText)
        put("titleSizeSp", titleSizeSp.toDouble())
        put("bodySizeSp", bodySizeSp.toDouble())
        put("fontFamily", fontFamily.name)
        put("fontWeight", fontWeight.name)
        put("textAlignment", textAlignment.name)
        put("titleColor", titleColor)
        put("descriptionColor", descriptionColor)
        put("lineSpacingMultiplier", lineSpacingMultiplier.toDouble())

        put("backgroundMode", backgroundMode.name)
        put("bgColor", bgColor)
        put("bgGradientEndColor", bgGradientEndColor)
        put("bgGradientAngle", bgGradientAngle)
        put("bgImagePath", bgImagePath)
        put("borderEnabled", borderEnabled)
        put("strokeWidthDp", strokeWidthDp.toDouble())
        put("strokeColor", strokeColor)
        put("shadowEnabled", shadowEnabled)

        put("dialogBgImage", dialogBgImage.toJson())
        put("titleBgImage", titleBgImage.toJson())
        put("messageBgImage", messageBgImage.toJson())
        put("profileBgImage", profileBgImage.toJson())
        put("imageContainerBgImage", imageContainerBgImage.toJson())
        put("customContentBgImage", customContentBgImage.toJson())

        put("imageConfig", imageConfig.toJson())
        put("profileConfig", profileConfig.toJson())

        put("inputHint", inputHint)
        put("inputDefaultValue", inputDefaultValue)
        put("inputMode", inputMode.name)
        put("inputRequired", inputRequired)
        put("progressValue", progressValue)
        put("progressMax", progressMax)
        put("showPercentage", showPercentage)
        put("progressBarColor", progressBarColor)
        put("choiceItems", JSONArray(choiceItems))
        put("selectedIndex", selectedIndex)
        put("selectedIndices", JSONArray(selectedIndices))
        put("badgeText", badgeText)
        put("badgeColor", badgeColor)
        put("showDivider", showDivider)
        put("dividerColor", dividerColor)
        put("showDragHandle", showDragHandle)
        put("notificationTag", notificationTag)
        put("autoDismissSeconds", autoDismissSeconds)

        put("positiveButton", positiveButton.toJson())
        put("negativeButton", negativeButton.toJson())
        put("neutralButton", neutralButton.toJson())
        put("customButtons", JSONArray().apply { customButtons.forEach { put(it.toJson()) } })
        put("exportConfig", exportConfig.toJson())
    }

    companion object {
        fun fromJson(obj: JSONObject): DialogProject {
            val choicesArray = obj.optJSONArray("choiceItems")
            val choices = mutableListOf<String>()
            if (choicesArray != null) {
                for (i in 0 until choicesArray.length()) {
                    choices.add(choicesArray.optString(i))
                }
            }
            if (choices.isEmpty()) choices.addAll(listOf("Option Alpha", "Option Beta", "Option Gamma"))

            val indicesArray = obj.optJSONArray("selectedIndices")
            val indices = mutableListOf<Int>()
            if (indicesArray != null) {
                for (i in 0 until indicesArray.length()) {
                    indices.add(indicesArray.optInt(i))
                }
            }

            val customBtnArray = obj.optJSONArray("customButtons")
            val customBtns = mutableListOf<ButtonConfig>()
            if (customBtnArray != null) {
                for (i in 0 until customBtnArray.length()) {
                    customBtnArray.optJSONObject(i)?.let { customBtns.add(ButtonConfig.fromJson(it)) }
                }
            }

            val mappedType = when (val rawType = obj.optString("dialogType")) {
                "STANDARD_ALERT" -> DialogType.SIMPLE
                "CUSTOM_XML", "CUSTOM_BUTTON", "FULL_CUSTOM" -> DialogType.CUSTOM
                "INFORMATION" -> DialogType.SIMPLE
                "CUSTOM_IMAGE" -> DialogType.IMAGE
                else -> enumOrDefault(rawType, DialogType.SIMPLE)
            }

            return DialogProject(
                id = obj.optString("id", UUID.randomUUID().toString()),
                name = obj.optString("name", "Imported Dialog"),
                dialogType = mappedType,
                templateTag = obj.optString("templateTag", "Studio"),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                widthMode = enumOrDefault(obj.optString("widthMode"), DimensionMode.CUSTOM),
                widthDp = obj.optInt("widthDp", 310),
                heightMode = enumOrDefault(obj.optString("heightMode"), DimensionMode.WRAP),
                heightDp = obj.optInt("heightDp", 280),
                gravity = enumOrDefault(obj.optString("gravity"), GravityOption.CENTER),
                offsetX = obj.optInt("offsetX", 0),
                offsetY = obj.optInt("offsetY", 0),
                cornerRadiusDp = obj.optDouble("cornerRadiusDp", 22.0).toFloat(),
                elevationDp = obj.optDouble("elevationDp", 14.0).toFloat(),
                paddingHorizontalDp = obj.optInt("paddingHorizontalDp", 20),
                paddingVerticalDp = obj.optInt("paddingVerticalDp", 20),
                marginDp = obj.optInt("marginDp", 16),
                alphaPercent = obj.optInt("alphaPercent", 100),
                animation = enumOrDefault(obj.optString("animation"), AnimationStyle.SPRING),
                cancelable = obj.optBoolean("cancelable", true),
                titleText = obj.optString("titleText", "Dialog Title"),
                descriptionText = obj.optString("descriptionText", ""),
                titleSizeSp = obj.optDouble("titleSizeSp", 19.0).toFloat(),
                bodySizeSp = obj.optDouble("bodySizeSp", 14.0).toFloat(),
                fontFamily = enumOrDefault(obj.optString("fontFamily"), FontFamilyOption.PLUS_JAKARTA),
                fontWeight = enumOrDefault(obj.optString("fontWeight"), FontWeightOption.BOLD),
                textAlignment = enumOrDefault(obj.optString("textAlignment"), TextAlignOption.CENTER),
                titleColor = obj.optString("titleColor", "#FFF8FAFC"),
                descriptionColor = obj.optString("descriptionColor", "#FF94A3B8"),
                lineSpacingMultiplier = obj.optDouble("lineSpacingMultiplier", 1.2).toFloat(),
                backgroundMode = enumOrDefault(obj.optString("backgroundMode"), BackgroundMode.SOLID),
                bgColor = obj.optString("bgColor", "#FF161F33"),
                bgGradientEndColor = obj.optString("bgGradientEndColor", "#FF0F172A"),
                bgGradientAngle = obj.optInt("bgGradientAngle", 135),
                bgImagePath = obj.optString("bgImagePath", ""),
                borderEnabled = obj.optBoolean("borderEnabled", true),
                strokeWidthDp = obj.optDouble("strokeWidthDp", 1.0).toFloat(),
                strokeColor = obj.optString("strokeColor", "#FF2E3D5C"),
                shadowEnabled = obj.optBoolean("shadowEnabled", true),
                dialogBgImage = ComponentImageConfig.fromJson(obj.optJSONObject("dialogBgImage")),
                titleBgImage = ComponentImageConfig.fromJson(obj.optJSONObject("titleBgImage")),
                messageBgImage = ComponentImageConfig.fromJson(obj.optJSONObject("messageBgImage")),
                profileBgImage = ComponentImageConfig.fromJson(obj.optJSONObject("profileBgImage")),
                imageContainerBgImage = ComponentImageConfig.fromJson(obj.optJSONObject("imageContainerBgImage")),
                customContentBgImage = ComponentImageConfig.fromJson(obj.optJSONObject("customContentBgImage")),
                imageConfig = ImageConfig.fromJson(obj.optJSONObject("imageConfig")),
                profileConfig = ProfileConfig.fromJson(obj.optJSONObject("profileConfig")),
                inputHint = obj.optString("inputHint", "Enter value..."),
                inputDefaultValue = obj.optString("inputDefaultValue", ""),
                inputMode = enumOrDefault(obj.optString("inputMode"), InputMode.TEXT),
                inputRequired = obj.optBoolean("inputRequired", false),
                progressValue = obj.optInt("progressValue", 64),
                progressMax = obj.optInt("progressMax", 100),
                showPercentage = obj.optBoolean("showPercentage", true),
                progressBarColor = obj.optString("progressBarColor", "#FF0A84FF"),
                choiceItems = choices,
                selectedIndex = obj.optInt("selectedIndex", 0),
                selectedIndices = indices,
                badgeText = obj.optString("badgeText", "STUDIO MODAL"),
                badgeColor = obj.optString("badgeColor", "#FF38BDF8"),
                showDivider = obj.optBoolean("showDivider", false),
                dividerColor = obj.optString("dividerColor", "#FF26334D"),
                showDragHandle = obj.optBoolean("showDragHandle", true),
                notificationTag = obj.optString("notificationTag", "SYSTEM ALERT"),
                autoDismissSeconds = obj.optInt("autoDismissSeconds", 0),
                positiveButton = ButtonConfig.fromJson(obj.optJSONObject("positiveButton")),
                negativeButton = ButtonConfig.fromJson(obj.optJSONObject("negativeButton")),
                neutralButton = ButtonConfig.fromJson(obj.optJSONObject("neutralButton")),
                customButtons = customBtns,
                exportConfig = ExportTargetConfig.fromJson(obj.optJSONObject("exportConfig"))
            )
        }
    }
}

data class DialogTemplate(
    val id: String,
    val name: String,
    val subtitle: String,
    val accentHex: String,
    val projectFactory: () -> DialogProject
)

data class ThemeSettings(
    val darkMode: Boolean = true,
    val accentColorHex: String = "#FF0A84FF",
    val backgroundColorHex: String = "#FF070B14",
    val cardCornerRadiusDp: Int = 20,
    val glassOpacityPercent: Int = 85
)

data class GeneratedArtifact(
    val relativePath: String,
    val content: String,
    val isBinary: Boolean = false,
    val binarySourcePath: String? = null
)

data class ExportResult(
    val success: Boolean,
    val exportDirectoryPath: String = "",
    val zipFilePath: String = "",
    val artifacts: List<GeneratedArtifact> = emptyList(),
    val errorMessage: String? = null
)

inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, fallback: T): T {
    if (raw.isNullOrBlank()) return fallback
    return try {
        enumValueOf<T>(raw)
    } catch (_: IllegalArgumentException) {
        fallback
    }
}
