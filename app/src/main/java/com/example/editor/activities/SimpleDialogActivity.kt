package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class SimpleDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.SIMPLE

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(container, sectionTitle = "Content", expanded = true)
        addButtonsSection(container, allowNegative = true, allowNeutral = true, allowCustomButtons = false, expanded = true)
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = true)
        addTypographySection(container, expanded = false)
        addDimensionsSection(container, includeGravity = true, includeWidthAndHeight = true, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, allowAlertWrapper = true, expanded = false)
    }
}
