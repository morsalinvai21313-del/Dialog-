package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class ConfirmationDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.CONFIRMATION

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(container, sectionTitle = "Confirmation Prompt", expanded = true, includeDividerToggle = true)
        addIconOrHeroSection(container, title = "Header Icon", expanded = false)
        addButtonsSection(container, allowNegative = true, allowNeutral = false, allowCustomButtons = false, expanded = true)
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = true)
        addTypographySection(container, expanded = false)
        addDimensionsSection(container, includeGravity = true, includeWidthAndHeight = true, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, expanded = false)
    }
}
