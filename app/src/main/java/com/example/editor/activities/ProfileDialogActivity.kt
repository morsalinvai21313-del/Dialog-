package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class ProfileDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.PROFILE

    override fun populateCategorySections(container: LinearLayout) {
        addProfileContentSection(container, expanded = true)
        addButtonsSection(container, allowNegative = true, allowNeutral = true, allowCustomButtons = true, expanded = false)
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = false)
        addTypographySection(container, expanded = false, includeTitleSizeAndColor = false)
        addDimensionsSection(container, includeGravity = true, includeWidthAndHeight = true, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, expanded = false)
    }
}
