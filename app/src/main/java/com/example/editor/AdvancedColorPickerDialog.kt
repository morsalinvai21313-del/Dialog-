package com.example.editor

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import com.example.R
import com.example.dialogs.ThemeSettings
import com.example.storage.ColorPresetStore
import com.example.utilities.ColorUtils
import com.example.utilities.UiHelpers

data class ColorPickerResult(
    val primaryHex: String,
    val isGradient: Boolean,
    val gradientEndHex: String,
    val gradientAngle: Int
)

object AdvancedColorPickerDialog {

    fun show(
        activity: Activity,
        componentTitle: String,
        initialHex: String,
        theme: ThemeSettings,
        allowGradient: Boolean = false,
        initialIsGradient: Boolean = false,
        initialEndHex: String = "#FF0F172A",
        initialAngle: Int = 135,
        onColorApplied: (ColorPickerResult) -> Unit
    ) {
        val dialog = Dialog(activity, R.style.Theme_DialogeMakare_PreviewDialog)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val root = LayoutInflater.from(activity).inflate(R.layout.dialog_color_picker, null)
        val cpRoot = root.findViewById<LinearLayout>(R.id.cp_root)
        val tvTitle = root.findViewById<TextView>(R.id.cp_title)
        val tvSub = root.findViewById<TextView>(R.id.cp_subtitle)
        val previewCircle = root.findViewById<View>(R.id.cp_preview_circle)

        val gradientPanel = root.findViewById<LinearLayout>(R.id.cp_gradient_panel)
        val switchGradient = root.findViewById<Switch>(R.id.cp_switch_gradient)
        val gradientControls = root.findViewById<LinearLayout>(R.id.cp_gradient_controls)
        val btnStopStart = root.findViewById<Button>(R.id.cp_btn_stop_start)
        val btnStopEnd = root.findViewById<Button>(R.id.cp_btn_stop_end)
        val tvAngle = root.findViewById<TextView>(R.id.cp_angle_label)
        val seekAngle = root.findViewById<SeekBar>(R.id.cp_seek_angle)

        val seekA = root.findViewById<SeekBar>(R.id.cp_seek_alpha)
        val seekR = root.findViewById<SeekBar>(R.id.cp_seek_red)
        val seekG = root.findViewById<SeekBar>(R.id.cp_seek_green)
        val seekB = root.findViewById<SeekBar>(R.id.cp_seek_blue)

        val valA = root.findViewById<TextView>(R.id.cp_val_alpha)
        val valR = root.findViewById<TextView>(R.id.cp_val_red)
        val valG = root.findViewById<TextView>(R.id.cp_val_green)
        val valB = root.findViewById<TextView>(R.id.cp_val_blue)

        val etHex = root.findViewById<EditText>(R.id.cp_et_hex)
        val btnSaveCustom = root.findViewById<Button>(R.id.cp_btn_save_custom)
        val presetsRow = root.findViewById<LinearLayout>(R.id.cp_presets_row)
        val customScroll = root.findViewById<HorizontalScrollView>(R.id.cp_custom_scroll)
        val customRow = root.findViewById<LinearLayout>(R.id.cp_custom_row)
        val btnSetColor = root.findViewById<Button>(R.id.cp_btn_set_color)
        val btnCancel = root.findViewById<Button>(R.id.cp_btn_cancel)

        val presetStore = ColorPresetStore(activity)
        val accent = ColorUtils.parseColorSafe(theme.accentColorHex)

        // Apply Dark/Light theme to picker surface
        val bgCol = if (theme.darkMode) Color.parseColor("#2B2B30") else Color.parseColor("#FFFFFF")
        val borderCol = if (theme.darkMode) Color.parseColor("#3F3F46") else Color.parseColor("#DCE3EF")
        val textPrimary = if (theme.darkMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val textSecondary = if (theme.darkMode) Color.parseColor("#CBD5E1") else Color.parseColor("#475569")
        val inputFill = if (theme.darkMode) Color.parseColor("#1E1E24") else Color.parseColor("#F1F5F9")

        cpRoot.background = UiHelpers.buildRoundedDrawable(activity, bgCol, 24f, 1f, borderCol)
        tvTitle.setTextColor(textPrimary)
        tvSub.text = componentTitle
        tvSub.setTextColor(textSecondary)
        etHex.setTextColor(textPrimary)
        etHex.background = UiHelpers.buildRoundedDrawable(activity, inputFill, 12f, 1f, borderCol)
        btnSetColor.background = UiHelpers.buildRoundedDrawable(activity, accent, 22f)

        listOf(
            R.id.cp_label_alpha, R.id.cp_label_red, R.id.cp_label_green, R.id.cp_label_blue,
            R.id.cp_val_alpha, R.id.cp_val_red, R.id.cp_val_green, R.id.cp_val_blue,
            R.id.cp_minus_alpha, R.id.cp_plus_alpha,
            R.id.cp_minus_red, R.id.cp_plus_red,
            R.id.cp_minus_green, R.id.cp_plus_green,
            R.id.cp_minus_blue, R.id.cp_plus_blue
        ).forEach { id ->
            root.findViewById<TextView>(id)?.setTextColor(textPrimary)
        }

        var startColorInt = ColorUtils.parseColorSafe(initialHex)
        var endColorInt = ColorUtils.parseColorSafe(initialEndHex)
        var isGradient = allowGradient && initialIsGradient
        var editingEndStop = false
        var gradientAngle = initialAngle
        var suppressSync = false

        fun activeColor(): Int = if (editingEndStop) endColorInt else startColorInt

        fun setActiveColor(newColor: Int) {
            if (editingEndStop) {
                endColorInt = newColor
            } else {
                startColorInt = newColor
            }
        }

        fun refreshPreviewCircle() {
            val circleRadius = UiHelpers.dpToPxFloat(activity, 38f)
            val drawable = if (isGradient) {
                GradientDrawable(
                    UiHelpers.orientationFromAngle(gradientAngle),
                    intArrayOf(startColorInt, endColorInt)
                ).apply {
                    shape = GradientDrawable.OVAL
                    setStroke(UiHelpers.dpToPx(activity, 2f), Color.parseColor("#80FFFFFF"))
                }
            } else {
                GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(startColorInt)
                    cornerRadius = circleRadius
                    setStroke(UiHelpers.dpToPx(activity, 2f), Color.parseColor("#80FFFFFF"))
                }
            }
            previewCircle.background = drawable
        }

        fun syncUiFromColor(color: Int, updateHexField: Boolean = true) {
            suppressSync = true
            val a = ColorUtils.alphaOf(color)
            val r = ColorUtils.redOf(color)
            val g = ColorUtils.greenOf(color)
            val b = ColorUtils.blueOf(color)

            seekA.progress = a
            seekR.progress = r
            seekG.progress = g
            seekB.progress = b
            valA.text = a.toString()
            valR.text = r.toString()
            valG.text = g.toString()
            valB.text = b.toString()

            if (updateHexField) {
                etHex.setText(ColorUtils.toHexArgb(color))
            }
            refreshPreviewCircle()
            suppressSync = false
        }

        fun updateFromSliders() {
            if (suppressSync) return
            val next = ColorUtils.fromArgb(seekA.progress, seekR.progress, seekG.progress, seekB.progress)
            setActiveColor(next)
            valA.text = seekA.progress.toString()
            valR.text = seekR.progress.toString()
            valG.text = seekG.progress.toString()
            valB.text = seekB.progress.toString()
            suppressSync = true
            etHex.setText(ColorUtils.toHexArgb(next))
            suppressSync = false
            refreshPreviewCircle()
        }

        fun wireChannel(
            seek: SeekBar,
            minusBtnId: Int,
            plusBtnId: Int
        ) {
            seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                    if (fromUser) updateFromSliders()
                }

                override fun onStartTrackingTouch(s: SeekBar?) = Unit
                override fun onStopTrackingTouch(s: SeekBar?) = Unit
            })
            root.findViewById<Button>(minusBtnId).setOnClickListener {
                seek.progress = (seek.progress - 5).coerceAtLeast(0)
                updateFromSliders()
            }
            root.findViewById<Button>(plusBtnId).setOnClickListener {
                seek.progress = (seek.progress + 5).coerceAtMost(255)
                updateFromSliders()
            }
        }

        wireChannel(seekA, R.id.cp_minus_alpha, R.id.cp_plus_alpha)
        wireChannel(seekR, R.id.cp_minus_red, R.id.cp_plus_red)
        wireChannel(seekG, R.id.cp_minus_green, R.id.cp_plus_green)
        wireChannel(seekB, R.id.cp_minus_blue, R.id.cp_plus_blue)

        etHex.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                if (suppressSync) return
                val raw = s?.toString()?.trim().orEmpty()
                if (ColorUtils.isValidHex(raw)) {
                    val parsed = ColorUtils.parseColorSafe(raw)
                    setActiveColor(parsed)
                    syncUiFromColor(parsed, updateHexField = false)
                }
            }
        })

        // Gradient setup
        if (allowGradient) {
            gradientPanel.visibility = View.VISIBLE
            switchGradient.isChecked = isGradient
            gradientControls.visibility = if (isGradient) View.VISIBLE else View.GONE
            seekAngle.progress = ((gradientAngle / 45) % 8).coerceIn(0, 7)
            tvAngle.text = "Direction: ${gradientAngle}°"

            fun refreshStopButtons() {
                val idleBg = Color.parseColor("#334155")
                btnStopStart.background = UiHelpers.buildRoundedDrawable(activity, if (!editingEndStop) accent else idleBg, 12f)
                btnStopEnd.background = UiHelpers.buildRoundedDrawable(activity, if (editingEndStop) accent else idleBg, 12f)
            }
            refreshStopButtons()

            switchGradient.setOnCheckedChangeListener { _, checked ->
                isGradient = checked
                gradientControls.visibility = if (checked) View.VISIBLE else View.GONE
                if (!checked) editingEndStop = false
                refreshStopButtons()
                syncUiFromColor(activeColor())
            }
            btnStopStart.setOnClickListener {
                editingEndStop = false
                refreshStopButtons()
                syncUiFromColor(activeColor())
            }
            btnStopEnd.setOnClickListener {
                editingEndStop = true
                refreshStopButtons()
                syncUiFromColor(activeColor())
            }
            seekAngle.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                    gradientAngle = p * 45
                    tvAngle.text = "Direction: ${gradientAngle}°"
                    if (fromUser) refreshPreviewCircle()
                }

                override fun onStartTrackingTouch(s: SeekBar?) = Unit
                override fun onStopTrackingTouch(s: SeekBar?) = Unit
            })
        }

        fun populateSwatchStrip(container: LinearLayout, hexes: List<String>) {
            container.removeAllViews()
            hexes.forEach { hex ->
                val v = View(activity).apply {
                    background = UiHelpers.buildRoundedDrawable(
                        activity,
                        ColorUtils.parseColorSafe(hex),
                        14f,
                        1.5f,
                        Color.parseColor("#80FFFFFF")
                    )
                    setOnClickListener {
                        val c = ColorUtils.parseColorSafe(hex)
                        setActiveColor(c)
                        syncUiFromColor(c)
                    }
                }
                container.addView(v, LinearLayout.LayoutParams(
                    UiHelpers.dpToPx(activity, 30f),
                    UiHelpers.dpToPx(activity, 30f)
                ).apply {
                    marginEnd = UiHelpers.dpToPx(activity, 8f)
                })
            }
        }

        populateSwatchStrip(presetsRow, ColorUtils.studioPresetColors)

        fun refreshCustomColorsStrip() {
            val saved = presetStore.loadCustomColors()
            if (saved.isEmpty()) {
                customScroll.visibility = View.GONE
            } else {
                customScroll.visibility = View.VISIBLE
                populateSwatchStrip(customRow, saved)
            }
        }
        refreshCustomColorsStrip()

        btnSaveCustom.setOnClickListener {
            val hex = ColorUtils.toHexArgb(activeColor())
            presetStore.saveCustomColor(hex)
            refreshCustomColorsStrip()
            UiHelpers.showToast(activity, "Saved custom color $hex")
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnSetColor.setOnClickListener {
            onColorApplied(
                ColorPickerResult(
                    primaryHex = ColorUtils.toHexArgb(startColorInt),
                    isGradient = isGradient,
                    gradientEndHex = ColorUtils.toHexArgb(endColorInt),
                    gradientAngle = gradientAngle
                )
            )
            dialog.dismiss()
        }

        syncUiFromColor(activeColor())

        dialog.setContentView(root)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val widthPx = (activity.resources.displayMetrics.widthPixels * 0.90f).toInt()
            setLayout(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        dialog.show()
    }
}
