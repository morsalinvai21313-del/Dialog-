package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.dialogs.InputMode
import com.example.editor.BaseDialogEditorActivity

class InputDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.INPUT

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(container, sectionTitle = "Input Field & Prompt", expanded = true) { body ->
            ui.addTextInput(body, "Input Hint", currentProject.inputHint, "Enter text...") {
                updateProject(currentProject.copy(inputHint = it))
            }
            ui.addTextInput(body, "Default Input Text", currentProject.inputDefaultValue, "Optional pre-fill") {
                updateProject(currentProject.copy(inputDefaultValue = it))
            }
            ui.addSpinner(
                body,
                "Input Keyboard Type",
                InputMode.entries,
                InputMode.entries.indexOf(currentProject.inputMode),
                { it.label }
            ) { _, mode ->
                updateProject(currentProject.copy(inputMode = mode))
            }
            ui.addSwitch(body, "Require Non-Empty Input", currentProject.inputRequired) {
                updateProject(currentProject.copy(inputRequired = it))
            }
        }
        addButtonsSection(container, allowNegative = true, allowNeutral = true, allowCustomButtons = false, expanded = false)
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = true, includeCustomContentBgImage = true)
        addTypographySection(container, expanded = false)
        addDimensionsSection(container, includeGravity = true, includeWidthAndHeight = true, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, expanded = false)
    }
}
