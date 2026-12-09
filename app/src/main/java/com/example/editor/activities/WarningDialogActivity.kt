package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class WarningDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.WARNING

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(container, sectionTitle = "Warning Message", expanded = true)
        addIconOrHeroSection(container, title = "Warning Badge & Icon", expanded = false)
        addButtonsSection(container, allowNegative = true, allowNeutral = true, allowCustomButtons = false, expanded = false)
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = true)
        addTypographySection(container, expanded = false)
        addDimensionsSection(container, includeGravity = true, includeWidthAndHeight = true, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, expanded = false)
    }
}
