package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class MultipleChoiceDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.MULTIPLE_CHOICE

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(container, sectionTitle = "Checkbox Options & Title", expanded = true, includeDividerToggle = true) { body ->
            ui.addTextInput(
                body,
                "Choice Items (One per line)",
                currentProject.choiceItems.joinToString("\n"),
                "Option 1\nOption 2\nOption 3",
                multiline = true
            ) { raw ->
                val list = raw.lines().map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("Option 1") }
                updateProject(currentProject.copy(choiceItems = list))
            }
            ui.addTextInput(
                body,
                "Checked Row Indices (Comma separated, 0-based)",
                currentProject.selectedIndices.joinToString(","),
                "0,2"
            ) { raw ->
                val parsed = raw.split(",").mapNotNull { it.trim().toIntOrNull() }
                updateProject(currentProject.copy(selectedIndices = parsed))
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
