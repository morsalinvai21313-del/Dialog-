package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class CustomDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.CUSTOM

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(
            container,
            sectionTitle = "Custom Card Content",
            expanded = true,
            includeDividerToggle = true,
            includeBadgeControls = true
        )
        addIconOrHeroSection(container, title = "Badge & Icon Media", expanded = false)
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = true, includeCustomContentBgImage = true)
        addTypographySection(container, expanded = false)
        addButtonsSection(container, allowNegative = true, allowNeutral = true, allowCustomButtons = true, expanded = false)
        addDimensionsSection(container, includeGravity = true, includeWidthAndHeight = true, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, expanded = false)
    }
}
