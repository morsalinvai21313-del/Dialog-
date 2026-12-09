package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class SingleChoiceDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.SINGLE_CHOICE

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(container, sectionTitle = "Radio List & Title", expanded = true, includeDividerToggle = true) { body ->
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
            val maxIdx = (currentProject.choiceItems.size - 1).coerceAtLeast(0)
            ui.addSlider(body, "Default Selected Row", 0, maxIdx.coerceAtLeast(1), currentProject.selectedIndex.coerceIn(0, maxIdx), "") {
                updateProject(currentProject.copy(selectedIndex = it.coerceIn(0, (currentProject.choiceItems.size - 1).coerceAtLeast(0))))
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
