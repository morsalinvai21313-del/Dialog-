package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class BottomSheetDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.BOTTOM_SHEET

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(container, sectionTitle = "Bottom Sheet Content", expanded = true, includeDividerToggle = true) { body ->
            ui.addSwitch(body, "Show Top Drag Handle", currentProject.showDragHandle) {
                updateProject(currentProject.copy(showDragHandle = it))
            }
        }
        addButtonsSection(container, allowNegative = true, allowNeutral = true, allowCustomButtons = true, expanded = true)
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = true)
        addTypographySection(container, expanded = false)
        addDimensionsSection(container, includeGravity = false, includeWidthAndHeight = true, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, expanded = false)
    }
}
