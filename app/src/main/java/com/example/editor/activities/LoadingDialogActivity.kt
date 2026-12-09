package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class LoadingDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.LOADING

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(container, sectionTitle = "Loading Status & Spinner", expanded = true) { body ->
            ui.addColorPickerRow(body, "Spinner Indicator Color", currentProject.progressBarColor) { res ->
                updateProject(currentProject.copy(progressBarColor = res.primaryHex))
            }
            ui.addSwitch(body, "Allow Outside Tap / Back Dismiss", currentProject.cancelable) {
                updateProject(currentProject.copy(cancelable = it))
            }
        }
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = true, includeCustomContentBgImage = true)
        addTypographySection(container, expanded = false)
        addButtonsSection(container, allowNegative = true, allowNeutral = false, allowCustomButtons = false, expanded = false)
        addDimensionsSection(container, includeGravity = true, includeWidthAndHeight = false, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, expanded = false)
    }
}
