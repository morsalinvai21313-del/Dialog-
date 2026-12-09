package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class SuccessDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.SUCCESS

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(container, sectionTitle = "Success Message", expanded = true)
        addIconOrHeroSection(container, title = "Success Icon & Color", expanded = false)
        addButtonsSection(container, allowNegative = true, allowNeutral = false, allowCustomButtons = false, expanded = false)
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = true)
        addTypographySection(container, expanded = false)
        addDimensionsSection(container, includeGravity = true, includeWidthAndHeight = true, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, expanded = false)
    }
}
