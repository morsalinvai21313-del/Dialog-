package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class FullScreenDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.FULL_SCREEN

    override fun populateCategorySections(container: LinearLayout) {
        addBasicContentSection(
            container,
            sectionTitle = "Full Screen Content",
            expanded = true,
            includeDividerToggle = true,
            includeBadgeControls = true
        )
        addIconOrHeroSection(container, title = "Hero Media", expanded = false)
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = true, includeCustomContentBgImage = true)
        addTypographySection(container, expanded = false)
        addButtonsSection(container, allowNegative = true, allowNeutral = true, allowCustomButtons = true, expanded = false)
        addDimensionsSection(container, includeGravity = false, includeWidthAndHeight = false, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, expanded = false)
    }
}
