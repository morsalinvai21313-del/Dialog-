package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class ProgressDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.PROGRESS

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(container, sectionTitle = "Progress Bar & Labels", expanded = true) { body ->
            ui.addSlider(body, "Progress Max", 10, 1000, currentProject.progressMax, "") {
                updateProject(currentProject.copy(progressMax = it))
            }
            ui.addSlider(body, "Current Progress", 0, currentProject.progressMax.coerceAtLeast(10), currentProject.progressValue, "") {
                updateProject(currentProject.copy(progressValue = it))
            }
            ui.addSwitch(body, "Show Percentage Label", currentProject.showPercentage) {
                updateProject(currentProject.copy(showPercentage = it))
            }
            ui.addColorPickerRow(body, "Progress Bar Color", currentProject.progressBarColor) { res ->
                updateProject(currentProject.copy(progressBarColor = res.primaryHex))
            }
        }
        addButtonsSection(container, allowNegative = true, allowNeutral = false, allowCustomButtons = false, expanded = false)
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = true, includeCustomContentBgImage = true)
        addTypographySection(container, expanded = false)
        addDimensionsSection(container, includeGravity = true, includeWidthAndHeight = true, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, expanded = false)
    }
}
