package com.example.editor.activities

import android.widget.LinearLayout
import com.example.dialogs.DialogType
import com.example.editor.BaseDialogEditorActivity

class ImageDialogActivity : BaseDialogEditorActivity() {
    override val dialogType = DialogType.IMAGE

    override fun populateCategorySections(container: LinearLayout) {
        addIconOrHeroSection(container, title = "Hero Image & Artwork", expanded = true)
        addBasicContentSection(container, sectionTitle = "Caption & Description", expanded = true)
        addButtonsSection(container, allowNegative = true, allowNeutral = true, allowCustomButtons = false, expanded = false)
        addBackgroundSection(container, expanded = false, includeTitleMsgBgImages = true)
        addTypographySection(container, expanded = false)
        addDimensionsSection(container, includeGravity = true, includeWidthAndHeight = true, expanded = false)
        addBorderAndShadowSection(container, expanded = false)
        addAdvancedSettingsSection(container, expanded = false)
    }
}
