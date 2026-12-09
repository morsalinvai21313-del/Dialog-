package com.example.editor

import android.widget.LinearLayout
import com.example.dialogs.ButtonClickAction
import com.example.dialogs.ButtonConfig
import com.example.dialogs.ButtonRole
import com.example.dialogs.ButtonWidthMode
import com.example.dialogs.DialogProject
import com.example.dialogs.IconPreset

class EditorButtonSectionBinder(
    private val ui: EditorUiKit,
    private val onRequestImportButtonImage: (ButtonRole, Int) -> Unit
) {
    private var selectedSlotIndex: Int = 0

    private data class ButtonSlot(
        val label: String,
        val role: ButtonRole,
        val customIndex: Int,
        val config: ButtonConfig
    )

    fun buildButtonsSection(
        container: LinearLayout,
        projectProvider: () -> DialogProject,
        allowNegative: Boolean = true,
        allowNeutral: Boolean = true,
        allowCustomButtons: Boolean = true,
        initiallyExpanded: Boolean = false,
        onUpdate: (DialogProject) -> Unit,
        onRebuild: () -> Unit
    ) {
        val sectionBody = ui.createExpandableSection(container, "Buttons", initiallyExpanded)
        val project = projectProvider()

        val slots = mutableListOf<ButtonSlot>()
        slots.add(ButtonSlot("Positive Button", ButtonRole.POSITIVE, -1, project.positiveButton))
        if (allowNegative) {
            slots.add(ButtonSlot("Negative Button", ButtonRole.NEGATIVE, -1, project.negativeButton))
        }
        if (allowNeutral) {
            slots.add(ButtonSlot("Neutral Button", ButtonRole.NEUTRAL, -1, project.neutralButton))
        }
        if (allowCustomButtons) {
            project.customButtons.forEachIndexed { idx, btn ->
                slots.add(ButtonSlot("Custom Button #${idx + 1}", ButtonRole.CUSTOM, idx, btn))
            }
        }

        selectedSlotIndex = selectedSlotIndex.coerceIn(0, (slots.size - 1).coerceAtLeast(0))

        ui.addSpinner(
            parent = sectionBody,
            label = "Selected Button",
            items = slots,
            selectedIndex = selectedSlotIndex,
            labelMapper = { it.label }
        ) { pos, _ ->
            selectedSlotIndex = pos
            onRebuild()
        }

        val activeSlot = slots[selectedSlotIndex]
        val activeContainer = LinearLayout(sectionBody.context).apply {
            orientation = LinearLayout.VERTICAL
        }
        sectionBody.addView(activeContainer)

        renderSingleButtonControls(
            container = activeContainer,
            cfg = activeSlot.config,
            customIndex = activeSlot.customIndex,
            canDelete = activeSlot.role == ButtonRole.CUSTOM,
            onButtonChanged = { updated ->
                val cur = projectProvider()
                val nextProj = when (activeSlot.role) {
                    ButtonRole.POSITIVE -> cur.copy(positiveButton = updated)
                    ButtonRole.NEGATIVE -> cur.copy(negativeButton = updated)
                    ButtonRole.NEUTRAL -> cur.copy(neutralButton = updated)
                    ButtonRole.CUSTOM -> {
                        val list = cur.customButtons.toMutableList()
                        if (activeSlot.customIndex in list.indices) {
                            list[activeSlot.customIndex] = updated
                        }
                        cur.copy(customButtons = list)
                    }
                }
                onUpdate(nextProj)
            },
            onDelete = {
                val cur = projectProvider()
                val list = cur.customButtons.toMutableList()
                if (activeSlot.customIndex in list.indices) {
                    list.removeAt(activeSlot.customIndex)
                    selectedSlotIndex = 0
                    onUpdate(cur.copy(customButtons = list))
                    onRebuild()
                }
            },
            onImageStateChanged = onRebuild
        )

        if (allowCustomButtons) {
            ui.addActionButton(sectionBody, "Add Button", isPrimary = true) {
                val current = projectProvider()
                val nextIdx = current.customButtons.size + 1
                val newBtn = ButtonConfig(
                    role = ButtonRole.CUSTOM,
                    enabled = true,
                    text = "Action $nextIdx",
                    bgColor = "#FF1E293B",
                    textColor = "#FF38BDF8",
                    strokeWidthDp = 1f,
                    strokeColor = "#FF38BDF8"
                )
                onUpdate(current.copy(customButtons = current.customButtons + newBtn))
                selectedSlotIndex = slots.size
                onRebuild()
            }
        }
    }

    private fun renderSingleButtonControls(
        container: LinearLayout,
        cfg: ButtonConfig,
        customIndex: Int,
        canDelete: Boolean,
        onButtonChanged: (ButtonConfig) -> Unit,
        onDelete: () -> Unit,
        onImageStateChanged: () -> Unit
    ) {
        var latest = cfg
        fun commit(next: ButtonConfig) {
            latest = next
            onButtonChanged(next)
        }

        ui.addSwitch(container, "Button Visible", latest.enabled) {
            commit(latest.copy(enabled = it))
        }
        ui.addTextInput(container, "Button Text", latest.text, "Enter button text") {
            commit(latest.copy(text = it))
        }
        ui.addSlider(container, "Button Text Size", 10, 22, latest.textSizeSp.toInt(), "sp") {
            commit(latest.copy(textSizeSp = it.toFloat()))
        }
        ui.addColorPickerRow(
            parent = container,
            label = "Button Text Color",
            currentHex = latest.textColor
        ) { result ->
            commit(latest.copy(textColor = result.primaryHex))
        }
        ui.addColorPickerRow(
            parent = container,
            label = "Button Background Color",
            currentHex = latest.bgColor,
            allowGradient = true,
            isGradient = latest.useGradient,
            endHex = latest.bgGradientEndColor,
            gradientAngle = latest.gradientAngle
        ) { result ->
            commit(
                latest.copy(
                    bgColor = result.primaryHex,
                    useGradient = result.isGradient,
                    bgGradientEndColor = result.gradientEndHex,
                    gradientAngle = result.gradientAngle
                )
            )
        }
        ui.addComponentImageControls(
            parent = container,
            label = "Button Background Image",
            current = latest.bgImage,
            onImportClicked = { onRequestImportButtonImage(latest.role, customIndex) }
        ) { updatedImg ->
            val wasBlank = latest.bgImage.imagePath.isBlank()
            commit(latest.copy(bgImage = updatedImg))
            if (wasBlank != updatedImg.imagePath.isBlank()) {
                onImageStateChanged()
            }
        }
        ui.addSlider(container, "Button Corner Radius", 0, 32, latest.cornerRadiusDp.toInt(), "dp") {
            commit(latest.copy(cornerRadiusDp = it.toFloat()))
        }
        ui.addSlider(container, "Button Border Width", 0, 6, latest.strokeWidthDp.toInt(), "dp") {
            commit(latest.copy(strokeWidthDp = it.toFloat()))
        }
        ui.addColorPickerRow(
            parent = container,
            label = "Button Border Color",
            currentHex = latest.strokeColor
        ) { result ->
            commit(latest.copy(strokeColor = result.primaryHex))
        }
        ui.addSlider(container, "Button Height", 34, 68, latest.heightDp, "dp") {
            commit(latest.copy(heightDp = it))
        }
        ui.addSpinner(
            container,
            "Width Mode",
            ButtonWidthMode.entries,
            ButtonWidthMode.entries.indexOf(latest.widthMode),
            { it.label }
        ) { _, mode ->
            commit(latest.copy(widthMode = mode))
        }
        ui.addSlider(container, "Custom Width", 72, 260, latest.widthDp, "dp") {
            commit(latest.copy(widthDp = it))
        }
        ui.addSlider(container, "Horizontal Padding", 4, 32, latest.paddingHorizontalDp, "dp") {
            commit(latest.copy(paddingHorizontalDp = it))
        }
        ui.addSpinner(
            container,
            "Button Icon",
            IconPreset.entries,
            IconPreset.entries.indexOf(latest.iconPreset),
            { it.label }
        ) { _, preset ->
            commit(latest.copy(iconPreset = preset))
        }
        ui.addSpinner(
            container,
            "Click Action",
            ButtonClickAction.entries,
            ButtonClickAction.entries.indexOf(latest.clickAction),
            { it.label }
        ) { _, action ->
            commit(latest.copy(clickAction = action))
        }
        ui.addTextInput(container, "Action Payload", latest.actionPayload, "Message or URL") {
            commit(latest.copy(actionPayload = it))
        }
        if (canDelete) {
            ui.addActionButton(container, "Remove Button", isPrimary = false) {
                onDelete()
            }
        }
    }
}
