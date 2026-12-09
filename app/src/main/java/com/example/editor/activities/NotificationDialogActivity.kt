package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class NotificationDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.NOTIFICATION

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(container, sectionTitle = "Notification Banner", expanded = true) { body ->
            ui.addTextInput(body, "Notification Tag", currentProject.notificationTag, "SYSTEM ALERT") {
                updateProject(currentProject.copy(notificationTag = it))
            }
            ui.addSlider(body, "Auto-Dismiss Timer (0 = Manual)", 0, 15, currentProject.autoDismissSeconds, "s") {
                updateProject(currentProject.copy(autoDismissSeconds = it))
            }
        }
        addIconOrHeroSection(container, title = "Notification Icon", expanded = false)
        addButtonsSection(container, allowNegative = true, allowNeutral = false, allowCustomButtons = false, expanded = false)
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = true)
        addTypographySection(container, expanded = false)
        addDimensionsSection(container, includeGravity = false, includeWidthAndHeight = true, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, expanded = false)
    }
}
