package com.example.editor

import android.app.Activity
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import com.example.R
import com.example.dialogs.BgImagePosition
import com.example.dialogs.ComponentImageConfig
import com.example.dialogs.ImageScaleOption
import com.example.dialogs.ThemeSettings
import com.example.utilities.ColorUtils
import com.example.utilities.UiHelpers
import java.io.File

class EditorUiKit(
    private val activity: Activity,
    private val themeProvider: () -> ThemeSettings
) {

    fun createExpandableSection(
        parent: LinearLayout,
        title: String,
        initiallyExpanded: Boolean = false
    ): LinearLayout {
        val theme = themeProvider()
        val headerBg = if (theme.darkMode) Color.parseColor("#131A2A") else Color.parseColor("#FFFFFF")
        val borderCol = if (theme.darkMode) Color.parseColor("#24314B") else Color.parseColor("#DCE3EF")
        val titleCol = if (theme.darkMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val accentCol = ColorUtils.parseColorSafe(theme.accentColorHex)

        val sectionWrap = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = UiHelpers.dpToPx(activity, 8f)
            }
        }

        val chevron = TextView(activity).apply {
            text = if (initiallyExpanded) "▾" else "▸"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTextColor(accentCol)
        }

        val headerRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = UiHelpers.dpToPx(activity, 48f)
            val pH = UiHelpers.dpToPx(activity, 14f)
            val pV = UiHelpers.dpToPx(activity, 10f)
            setPadding(pH, pV, pH, pV)
            background = UiHelpers.buildRoundedDrawable(activity, headerBg, 14f, 1f, borderCol)
        }
        headerRow.addView(TextView(activity).apply {
            text = title
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(titleCol)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        headerRow.addView(chevron)

        val body = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (initiallyExpanded) View.VISIBLE else View.GONE
            setPadding(
                UiHelpers.dpToPx(activity, 4f),
                UiHelpers.dpToPx(activity, 10f),
                UiHelpers.dpToPx(activity, 4f),
                UiHelpers.dpToPx(activity, 6f)
            )
        }

        headerRow.setOnClickListener {
            val next = body.visibility != View.VISIBLE
            body.visibility = if (next) View.VISIBLE else View.GONE
            chevron.text = if (next) "▾" else "▸"
        }

        sectionWrap.addView(headerRow)
        sectionWrap.addView(body)
        parent.addView(sectionWrap)
        return body
    }

    fun addTextInput(
        parent: LinearLayout,
        label: String,
        initialValue: String,
        hint: String = "",
        multiline: Boolean = false,
        onChanged: (String) -> Unit
    ): EditText {
        addFieldLabel(parent, label)
        val theme = themeProvider()
        val fillCol = if (theme.darkMode) Color.parseColor("#161F33") else Color.parseColor("#FFFFFF")
        val borderCol = if (theme.darkMode) Color.parseColor("#2A3754") else Color.parseColor("#CBD5E1")
        val textCol = if (theme.darkMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val hintCol = if (theme.darkMode) Color.parseColor("#64748B") else Color.parseColor("#94A3B8")

        val edit = EditText(activity).apply {
            setText(initialValue)
            this.hint = hint
            setTextColor(textCol)
            setHintTextColor(hintCol)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            minimumHeight = UiHelpers.dpToPx(activity, 46f)
            isSingleLine = !multiline
            if (multiline) {
                minLines = 2
                maxLines = 4
            }
            val pH = UiHelpers.dpToPx(activity, 12f)
            val pV = UiHelpers.dpToPx(activity, 10f)
            setPadding(pH, pV, pH, pV)
            background = UiHelpers.buildRoundedDrawable(activity, fillCol, 12f, 1f, borderCol)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) {
                    onChanged(s?.toString().orEmpty())
                }
            })
        }
        parent.addView(edit, fullWidthRowParams(10f))
        return edit
    }

    fun <T> addSpinner(
        parent: LinearLayout,
        label: String,
        items: List<T>,
        selectedIndex: Int,
        labelMapper: (T) -> String,
        onSelected: (Int, T) -> Unit
    ) {
        addFieldLabel(parent, label)
        val theme = themeProvider()
        val fillCol = if (theme.darkMode) Color.parseColor("#161F33") else Color.parseColor("#FFFFFF")
        val borderCol = if (theme.darkMode) Color.parseColor("#2A3754") else Color.parseColor("#CBD5E1")
        val textCol = if (theme.darkMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")

        val labels = items.map(labelMapper)
        val spinner = Spinner(activity).apply {
            background = UiHelpers.buildRoundedDrawable(activity, fillCol, 12f, 1f, borderCol)
            adapter = object : ArrayAdapter<String>(activity, android.R.layout.simple_spinner_item, labels) {
                override fun getView(position: Int, convertView: View?, parentView: ViewGroup): View {
                    val v = super.getView(position, convertView, parentView) as TextView
                    v.setTextColor(textCol)
                    v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                    v.setPadding(UiHelpers.dpToPx(activity, 12f), 0, UiHelpers.dpToPx(activity, 12f), 0)
                    return v
                }

                override fun getDropDownView(position: Int, convertView: View?, parentView: ViewGroup): View {
                    val v = super.getDropDownView(position, convertView, parentView) as TextView
                    v.setTextColor(if (theme.darkMode) Color.WHITE else Color.BLACK)
                    v.setBackgroundColor(if (theme.darkMode) Color.parseColor("#161F33") else Color.WHITE)
                    val p = UiHelpers.dpToPx(activity, 12f)
                    v.setPadding(p, p, p, p)
                    return v
                }
            }
            val safeIdx = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
            setSelection(safeIdx, false)
            var initialized = false
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                    if (!initialized) {
                        initialized = true
                        return
                    }
                    if (pos in items.indices) onSelected(pos, items[pos])
                }

                override fun onNothingSelected(p: AdapterView<*>?) = Unit
            }
        }
        parent.addView(spinner, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            UiHelpers.dpToPx(activity, 46f)
        ).apply {
            bottomMargin = UiHelpers.dpToPx(activity, 10f)
        })
    }

    fun addSlider(
        parent: LinearLayout,
        label: String,
        min: Int,
        max: Int,
        current: Int,
        unit: String,
        onChanged: (Int) -> Unit
    ) {
        val theme = themeProvider()
        val labelCol = if (theme.darkMode) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")
        val valueCol = if (theme.darkMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val fillCol = if (theme.darkMode) Color.parseColor("#161F33") else Color.parseColor("#FFFFFF")
        val borderCol = if (theme.darkMode) Color.parseColor("#2A3754") else Color.parseColor("#CBD5E1")

        val headerRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, UiHelpers.dpToPx(activity, 4f))
        }
        headerRow.addView(TextView(activity).apply {
            text = label.uppercase()
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(labelCol)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        val valueTv = TextView(activity).apply {
            text = "$current$unit"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(valueCol)
        }
        headerRow.addView(valueTv)
        parent.addView(headerRow)

        val seekWrap = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val pH = UiHelpers.dpToPx(activity, 8f)
            setPadding(pH, UiHelpers.dpToPx(activity, 4f), pH, UiHelpers.dpToPx(activity, 4f))
            background = UiHelpers.buildRoundedDrawable(activity, fillCol, 12f, 1f, borderCol)
            minimumHeight = UiHelpers.dpToPx(activity, 42f)
        }
        val seek = SeekBar(activity).apply {
            this.max = (max - min).coerceAtLeast(1)
            progress = (current - min).coerceIn(0, this.max)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, p: Int, fromUser: Boolean) {
                    val actual = min + p
                    valueTv.text = "$actual$unit"
                    if (fromUser) onChanged(actual)
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }
        seekWrap.addView(seek, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        parent.addView(seekWrap, fullWidthRowParams(10f))
    }

    fun addSwitch(
        parent: LinearLayout,
        label: String,
        checked: Boolean,
        onChanged: (Boolean) -> Unit
    ) {
        val theme = themeProvider()
        val fillCol = if (theme.darkMode) Color.parseColor("#161F33") else Color.parseColor("#FFFFFF")
        val borderCol = if (theme.darkMode) Color.parseColor("#2A3754") else Color.parseColor("#CBD5E1")
        val textCol = if (theme.darkMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")

        val row = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val pH = UiHelpers.dpToPx(activity, 12f)
            setPadding(pH, UiHelpers.dpToPx(activity, 4f), pH, UiHelpers.dpToPx(activity, 4f))
            background = UiHelpers.buildRoundedDrawable(activity, fillCol, 12f, 1f, borderCol)
            minimumHeight = UiHelpers.dpToPx(activity, 46f)
        }
        row.addView(TextView(activity).apply {
            text = label
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(textCol)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        val sw = Switch(activity).apply {
            isChecked = checked
            setOnCheckedChangeListener { _, isChecked -> onChanged(isChecked) }
        }
        row.addView(sw)
        row.setOnClickListener { sw.toggle() }
        parent.addView(row, fullWidthRowParams(10f))
    }

    fun addColorPickerRow(
        parent: LinearLayout,
        label: String,
        currentHex: String,
        allowGradient: Boolean = false,
        isGradient: Boolean = false,
        endHex: String = "#FF0F172A",
        gradientAngle: Int = 135,
        onApplied: (ColorPickerResult) -> Unit
    ) {
        addFieldLabel(parent, label)
        val theme = themeProvider()
        val fillCol = if (theme.darkMode) Color.parseColor("#161F33") else Color.parseColor("#FFFFFF")
        val borderCol = if (theme.darkMode) Color.parseColor("#2A3754") else Color.parseColor("#CBD5E1")
        val textCol = if (theme.darkMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val accentCol = ColorUtils.parseColorSafe(theme.accentColorHex)

        var liveHex = currentHex
        var liveGrad = isGradient
        var liveEnd = endHex
        var liveAngle = gradientAngle

        val swatch = View(activity)
        val hexTv = TextView(activity).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(textCol)
        }

        fun refreshRowVisual() {
            val startInt = ColorUtils.parseColorSafe(liveHex)
            val endInt = ColorUtils.parseColorSafe(liveEnd)
            swatch.background = if (liveGrad && allowGradient) {
                GradientDrawable(UiHelpers.orientationFromAngle(liveAngle), intArrayOf(startInt, endInt)).apply {
                    shape = GradientDrawable.OVAL
                    setStroke(UiHelpers.dpToPx(activity, 1.5f), Color.WHITE)
                }
            } else {
                UiHelpers.buildRoundedDrawable(activity, startInt, 14f, 1.5f, Color.WHITE)
            }
            hexTv.text = if (liveGrad && allowGradient) "Gradient • ${liveAngle}°" else liveHex
        }
        refreshRowVisual()

        val row = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val pH = UiHelpers.dpToPx(activity, 12f)
            val pV = UiHelpers.dpToPx(activity, 8f)
            setPadding(pH, pV, pH, pV)
            background = UiHelpers.buildRoundedDrawable(activity, fillCol, 12f, 1f, borderCol)
            minimumHeight = UiHelpers.dpToPx(activity, 48f)
        }

        row.addView(swatch, LinearLayout.LayoutParams(
            UiHelpers.dpToPx(activity, 26f),
            UiHelpers.dpToPx(activity, 26f)
        ).apply { marginEnd = UiHelpers.dpToPx(this@EditorUiKit.activity, 10f) })
        hexTv.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        row.addView(hexTv)

        val pickBtn = TextView(activity).apply {
            text = "Pick Color"
            maxLines = 1
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(Color.WHITE)
            val bPh = UiHelpers.dpToPx(activity, 12f)
            val bPv = UiHelpers.dpToPx(activity, 6f)
            setPadding(bPh, bPv, bPh, bPv)
            background = UiHelpers.buildRoundedDrawable(activity, accentCol, 10f)
        }
        row.addView(pickBtn)

        val launchPicker = {
            AdvancedColorPickerDialog.show(
                activity = activity,
                componentTitle = label,
                initialHex = liveHex,
                theme = themeProvider(),
                allowGradient = allowGradient,
                initialIsGradient = liveGrad,
                initialEndHex = liveEnd,
                initialAngle = liveAngle
            ) { result ->
                liveHex = result.primaryHex
                liveGrad = result.isGradient
                liveEnd = result.gradientEndHex
                liveAngle = result.gradientAngle
                refreshRowVisual()
                onApplied(result)
            }
        }
        row.setOnClickListener { launchPicker() }
        pickBtn.setOnClickListener { launchPicker() }

        parent.addView(row, fullWidthRowParams(10f))
    }

    fun addComponentImageControls(
        parent: LinearLayout,
        label: String,
        current: ComponentImageConfig,
        onImportClicked: () -> Unit,
        onChanged: (ComponentImageConfig) -> Unit
    ) {
        val theme = themeProvider()
        val fillCol = if (theme.darkMode) Color.parseColor("#161F33") else Color.parseColor("#FFFFFF")
        val borderCol = if (theme.darkMode) Color.parseColor("#2A3754") else Color.parseColor("#CBD5E1")
        val textCol = if (theme.darkMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val accentCol = ColorUtils.parseColorSafe(theme.accentColorHex)

        var state = current
        addFieldLabel(parent, label)

        val row = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val pH = UiHelpers.dpToPx(activity, 10f)
            val pV = UiHelpers.dpToPx(activity, 8f)
            setPadding(pH, pV, pH, pV)
            background = UiHelpers.buildRoundedDrawable(activity, fillCol, 12f, 1f, borderCol)
            minimumHeight = UiHelpers.dpToPx(activity, 48f)
        }

        val hasImg = state.imagePath.isNotBlank() && File(state.imagePath).exists()
        val thumb = ImageView(activity).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = UiHelpers.buildRoundedDrawable(activity, Color.parseColor("#0F172A"), 8f)
            if (hasImg) {
                val bmp = BitmapFactory.decodeFile(state.imagePath)
                if (bmp != null) setImageBitmap(bmp) else setImageResource(R.drawable.ic_image)
            } else {
                setImageResource(R.drawable.ic_image)
            }
        }
        row.addView(thumb, LinearLayout.LayoutParams(
            UiHelpers.dpToPx(activity, 38f),
            UiHelpers.dpToPx(activity, 38f)
        ).apply { marginEnd = UiHelpers.dpToPx(activity, 10f) })

        val statusTv = TextView(activity).apply {
            text = if (hasImg) File(state.imagePath).name else "None"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTextColor(textCol)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.MIDDLE
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = UiHelpers.dpToPx(activity, 8f)
            }
        }
        row.addView(statusTv)

        val btnSelect = Button(activity).apply {
            text = "Select Image"
            maxLines = 1
            isAllCaps = false
            gravity = Gravity.CENTER
            textSize = 11f
            setTextColor(Color.WHITE)
            val bPh = UiHelpers.dpToPx(activity, 10f)
            setPadding(bPh, 0, bPh, 0)
            background = UiHelpers.buildRoundedDrawable(activity, accentCol, 10f)
            setOnClickListener { onImportClicked() }
        }
        row.addView(btnSelect, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            UiHelpers.dpToPx(activity, 34f)
        ))

        if (state.imagePath.isNotBlank()) {
            val btnRemove = Button(activity).apply {
                text = "Remove Image"
                maxLines = 1
                isAllCaps = false
                gravity = Gravity.CENTER
                textSize = 11f
                setTextColor(Color.parseColor("#FF453A"))
                val bPh = UiHelpers.dpToPx(activity, 10f)
                setPadding(bPh, 0, bPh, 0)
                background = UiHelpers.buildRoundedDrawable(activity, Color.parseColor("#2A1B24"), 10f)
                setOnClickListener {
                    state = state.copy(enabled = false, imagePath = "")
                    onChanged(state)
                }
            }
            row.addView(btnRemove, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                UiHelpers.dpToPx(activity, 34f)
            ).apply { marginStart = UiHelpers.dpToPx(activity, 6f) })
        }

        parent.addView(row, fullWidthRowParams(10f))

        if (state.imagePath.isNotBlank()) {
            addSwitch(parent, "Enable Background Image", state.enabled) {
                state = state.copy(enabled = it)
                onChanged(state)
            }
            addSpinner(
                parent,
                "Image Scale Type",
                ImageScaleOption.entries,
                ImageScaleOption.entries.indexOf(state.scaleType),
                { it.label }
            ) { _, sc ->
                state = state.copy(scaleType = sc)
                onChanged(state)
            }
            addSlider(parent, "Image Opacity", 10, 100, state.alphaPercent, "%") {
                state = state.copy(alphaPercent = it)
                onChanged(state)
            }
            addSlider(parent, "Image Scale", 50, 200, state.scalePercent, "%") {
                state = state.copy(scalePercent = it)
                onChanged(state)
            }
            addSpinner(
                parent,
                "Image Alignment",
                BgImagePosition.entries,
                BgImagePosition.entries.indexOf(state.position),
                { it.label }
            ) { _, pos ->
                state = state.copy(position = pos)
                onChanged(state)
            }
            addSlider(parent, "Horizontal Offset", -60, 60, state.offsetXdp, "dp") {
                state = state.copy(offsetXdp = it)
                onChanged(state)
            }
            addSlider(parent, "Vertical Offset", -60, 60, state.offsetYdp, "dp") {
                state = state.copy(offsetYdp = it)
                onChanged(state)
            }
            addSlider(parent, "Image Corner Radius", 0, 40, state.cornerRadiusDp.toInt(), "dp") {
                state = state.copy(cornerRadiusDp = it.toFloat())
                onChanged(state)
            }
            addColorPickerRow(parent, "Overlay Color", state.overlayColor) { res ->
                state = state.copy(overlayColor = res.primaryHex)
                onChanged(state)
            }
            addSlider(parent, "Overlay Opacity", 0, 90, state.overlayOpacityPercent, "%") {
                state = state.copy(overlayOpacityPercent = it)
                onChanged(state)
            }
        }
    }

    fun addActionButton(
        parent: LinearLayout,
        label: String,
        isPrimary: Boolean = false,
        onClick: () -> Unit
    ): Button {
        val btn = Button(activity).apply {
            text = label
            maxLines = 1
            isAllCaps = false
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = if (isPrimary) {
                UiHelpers.buildRoundedDrawable(activity, ColorUtils.parseColorSafe(themeProvider().accentColorHex), 12f)
            } else {
                UiHelpers.buildRoundedDrawable(activity, Color.parseColor("#1E293B"), 12f)
            }
            setOnClickListener { onClick() }
        }
        parent.addView(btn, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            UiHelpers.dpToPx(activity, 44f)
        ).apply {
            bottomMargin = UiHelpers.dpToPx(activity, 10f)
        })
        return btn
    }

    private fun fullWidthRowParams(bottomMarginDp: Float): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = UiHelpers.dpToPx(activity, bottomMarginDp)
        }
    }

    private fun addFieldLabel(parent: LinearLayout, label: String) {
        val theme = themeProvider()
        val labelCol = if (theme.darkMode) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")
        parent.addView(TextView(activity).apply {
            text = label.uppercase()
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(labelCol)
            setPadding(0, 0, 0, UiHelpers.dpToPx(activity, 4f))
        })
    }
}
