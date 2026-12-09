package com.example.dialogs

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Outline
import android.graphics.PorterDuff
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import com.example.R
import com.example.utilities.ColorUtils
import com.example.utilities.FontHelper
import com.example.utilities.UiHelpers

object LiveDialogRenderer {

    fun renderIntoContainer(
        container: ViewGroup,
        project: DialogProject,
        forcePressedState: Boolean = false,
        onActionFeedback: ((String) -> Unit)? = null
    ) {
        container.removeAllViews()
        val context = container.context
        val cardView = buildDialogCardView(
            context = context,
            project = project,
            forcePressedState = forcePressedState,
            isLiveWindow = false,
            onDismiss = {},
            onActionFeedback = onActionFeedback
        )

        val wrapper = FrameLayout(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            val pad = UiHelpers.dpToPx(context, 4f)
            setPadding(pad, pad, pad, pad)
        }
        val cardLp = FrameLayout.LayoutParams(
            resolveDialogWidthPx(context, project, isEmbeddedPreview = true),
            resolveDialogHeightPx(context, project, isEmbeddedPreview = true)
        ).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        }
        wrapper.addView(cardView, cardLp)
        container.addView(wrapper)
    }

    fun showInteractivePreview(
        activity: Activity,
        project: DialogProject,
        onActionFeedback: ((String) -> Unit)? = null
    ) {
        if (project.exportConfig.useAlertDialogWrapper && project.dialogType == DialogType.SIMPLE) {
            val builder = AlertDialog.Builder(activity)
            val customView = buildDialogCardView(
                context = activity,
                project = project,
                forcePressedState = false,
                isLiveWindow = true,
                onDismiss = {},
                onActionFeedback = onActionFeedback
            )
            val alert = builder.setView(customView).setCancelable(project.cancelable).create()
            alert.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            applyWindowStyle(activity, alert.window, project)
            alert.show()
            return
        }

        val dialog = Dialog(activity, R.style.Theme_DialogeMakare_PreviewDialog)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(project.cancelable)

        val scrollWrapper = ScrollView(activity).apply {
            isFillViewport = (project.dialogType == DialogType.FULL_SCREEN)
            setBackgroundColor(Color.TRANSPARENT)
        }
        val cardView = buildDialogCardView(
            context = activity,
            project = project,
            forcePressedState = false,
            isLiveWindow = true,
            onDismiss = { dialog.dismiss() },
            onActionFeedback = onActionFeedback
        )
        scrollWrapper.addView(
            cardView,
            ViewGroup.LayoutParams(
                resolveDialogWidthPx(activity, project, isEmbeddedPreview = false),
                resolveDialogHeightPx(activity, project, isEmbeddedPreview = false)
            )
        )
        dialog.setContentView(scrollWrapper)
        applyWindowStyle(activity, dialog.window, project)
        dialog.show()

        if (project.dialogType == DialogType.NOTIFICATION && project.autoDismissSeconds > 0) {
            Handler(Looper.getMainLooper()).postDelayed({
                if (dialog.isShowing) dialog.dismiss()
            }, project.autoDismissSeconds * 1000L)
        }
    }

    private fun applyWindowStyle(context: Context, window: Window?, project: DialogProject) {
        if (window == null) return
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val animRes = when (project.animation) {
            AnimationStyle.NONE -> 0
            AnimationStyle.FADE -> R.style.DialogAnimFade
            AnimationStyle.SCALE -> R.style.DialogAnimScale
            AnimationStyle.SLIDE_UP -> R.style.DialogAnimSlideUp
            AnimationStyle.SPRING -> R.style.DialogAnimSpring
        }
        if (animRes != 0) window.setWindowAnimations(animRes)
        val params = window.attributes
        params.gravity = when (project.dialogType) {
            DialogType.BOTTOM_SHEET -> Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            DialogType.NOTIFICATION -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
            DialogType.FULL_SCREEN -> Gravity.CENTER
            else -> project.gravity.androidGravity
        }
        params.x = UiHelpers.dpToPx(context, project.offsetX.toFloat())
        params.y = UiHelpers.dpToPx(context, project.offsetY.toFloat())
        params.width = resolveDialogWidthPx(context, project, isEmbeddedPreview = false)
        params.height = if (project.dialogType == DialogType.FULL_SCREEN) {
            WindowManager.LayoutParams.MATCH_PARENT
        } else {
            WindowManager.LayoutParams.WRAP_CONTENT
        }
        window.attributes = params
    }

    private fun resolveDialogWidthPx(
        context: Context,
        project: DialogProject,
        isEmbeddedPreview: Boolean
    ): Int {
        val ratio = when {
            project.dialogType == DialogType.FULL_SCREEN && !isEmbeddedPreview -> 0.96f
            project.dialogType == DialogType.BOTTOM_SHEET && !isEmbeddedPreview -> 0.96f
            isEmbeddedPreview -> 0.88f
            else -> 0.90f
        }
        val maxSafe = (context.resources.displayMetrics.widthPixels * ratio).toInt()
        return when (project.widthMode) {
            DimensionMode.WRAP -> ViewGroup.LayoutParams.WRAP_CONTENT
            DimensionMode.MATCH -> maxSafe
            DimensionMode.CUSTOM -> UiHelpers.dpToPx(context, project.widthDp.toFloat()).coerceAtMost(maxSafe)
        }
    }

    private fun resolveDialogHeightPx(
        context: Context,
        project: DialogProject,
        isEmbeddedPreview: Boolean
    ): Int {
        if (project.dialogType == DialogType.FULL_SCREEN && !isEmbeddedPreview) {
            return (context.resources.displayMetrics.heightPixels * 0.86f).toInt()
        }
        return when (project.heightMode) {
            DimensionMode.WRAP, DimensionMode.MATCH -> ViewGroup.LayoutParams.WRAP_CONTENT
            DimensionMode.CUSTOM -> {
                val capped = if (isEmbeddedPreview) project.heightDp.coerceAtMost(320) else project.heightDp
                UiHelpers.dpToPx(context, capped.coerceAtLeast(120).toFloat())
            }
        }
    }

    private fun buildDialogCardView(
        context: Context,
        project: DialogProject,
        forcePressedState: Boolean,
        isLiveWindow: Boolean,
        onDismiss: () -> Unit,
        onActionFeedback: ((String) -> Unit)?
    ): View {
        val outerFrame = FrameLayout(context).apply {
            clipChildren = true
            clipToPadding = true
            elevation = if (project.shadowEnabled) UiHelpers.dpToPxFloat(context, project.elevationDp) else 0f
            applyOutlineRadius(this, UiHelpers.dpToPxFloat(context, project.cornerRadiusDp))
        }
        applyDialogSurfaceBackground(context, outerFrame, project)

        // Entire dialog background image layer (strictly contained in outerFrame only)
        val effectiveDialogBg = project.effectiveDialogBgImage()
        if (effectiveDialogBg.enabled && effectiveDialogBg.imagePath.isNotBlank()) {
            addComponentImageLayer(context, outerFrame, effectiveDialogBg, project.cornerRadiusDp)
        }

        // Preserve crisp border stroke on top of background image without leaking
        if (project.borderEnabled && project.strokeWidthDp > 0f && effectiveDialogBg.enabled && effectiveDialogBg.imagePath.isNotBlank()) {
            outerFrame.foreground = UiHelpers.buildRoundedDrawable(
                context,
                Color.TRANSPARENT,
                project.cornerRadiusDp,
                project.strokeWidthDp,
                ColorUtils.parseColorSafe(project.strokeColor, Color.parseColor("#FF2E3D5C"))
            )
        }

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            clipChildren = true
            clipToPadding = true
            val padH = UiHelpers.dpToPx(context, project.paddingHorizontalDp.toFloat())
            val padV = UiHelpers.dpToPx(context, project.paddingVerticalDp.toFloat())
            setPadding(padH, padV, padH, padV)
        }
        outerFrame.addView(root, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        val typeface = FontHelper.resolveDialogTypeface(context, project.fontFamily, project.fontWeight)
        val bodyTypeface = FontHelper.resolveDialogTypeface(context, project.fontFamily, FontWeightOption.NORMAL)

        // Bottom Sheet Drag Handle
        if (project.dialogType == DialogType.BOTTOM_SHEET && project.showDragHandle) {
            val handle = View(context).apply {
                background = UiHelpers.buildRoundedDrawable(
                    context,
                    ColorUtils.withAlphaPercent(ColorUtils.parseColorSafe(project.descriptionColor), 45),
                    4f
                )
            }
            root.addView(handle, LinearLayout.LayoutParams(
                UiHelpers.dpToPx(context, 42f),
                UiHelpers.dpToPx(context, 5f)
            ).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                bottomMargin = UiHelpers.dpToPx(context, 12f)
            })
        }

        // Notification Tag
        if (project.dialogType == DialogType.NOTIFICATION && project.notificationTag.isNotBlank()) {
            val tagColor = ColorUtils.parseColorSafe(project.imageConfig.tintColor, Color.parseColor("#FFFB923C"))
            val tagTv = TextView(context).apply {
                text = project.notificationTag
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                setTextColor(tagColor)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding(UiHelpers.dpToPx(context, 8f), UiHelpers.dpToPx(context, 3f), UiHelpers.dpToPx(context, 8f), UiHelpers.dpToPx(context, 3f))
                background = UiHelpers.buildRoundedDrawable(context, ColorUtils.withAlphaPercent(tagColor, 18), 8f)
            }
            root.addView(tagTv, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = UiHelpers.dpToPx(context, 8f) })
        }

        // PROFILE DIALOG LAYOUT (Section D)
        if (project.dialogType == DialogType.PROFILE) {
            buildProfileSection(context, root, project, typeface, bodyTypeface)
        } else {
            // Optional Top Full-Banner Image Container
            if (project.imageConfig.visible && project.imageConfig.position == ImagePosition.FULL_BANNER) {
                val banner = buildImageView(context, project.imageConfig, fullBanner = true)
                if (banner != null) {
                    val imgHost = wrapWithComponentImage(context, project.imageContainerBgImage) { inner ->
                        val lp = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            UiHelpers.dpToPx(context, project.imageConfig.heightDp.coerceIn(60, 240).toFloat())
                        )
                        inner.addView(banner, lp)
                    }
                    root.addView(imgHost, LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = UiHelpers.dpToPx(context, 12f) })
                }
            }

            // Custom / FullScreen Badge
            if ((project.dialogType == DialogType.CUSTOM || project.dialogType == DialogType.FULL_SCREEN) && project.badgeText.isNotBlank()) {
                val badgeColor = ColorUtils.parseColorSafe(project.badgeColor, Color.parseColor("#FF38BDF8"))
                val badge = TextView(context).apply {
                    text = project.badgeText
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                    setTextColor(badgeColor)
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    setPadding(
                        UiHelpers.dpToPx(context, 10f),
                        UiHelpers.dpToPx(context, 4f),
                        UiHelpers.dpToPx(context, 10f),
                        UiHelpers.dpToPx(context, 4f)
                    )
                    background = UiHelpers.buildRoundedDrawable(
                        context,
                        ColorUtils.withAlphaPercent(badgeColor, 18),
                        12f,
                        1f,
                        ColorUtils.withAlphaPercent(badgeColor, 55)
                    )
                }
                root.addView(badge, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = project.textAlignment.androidGravity
                    bottomMargin = UiHelpers.dpToPx(context, 10f)
                })
            }

            // Top Center Icon / Image Container
            if (project.imageConfig.visible && project.imageConfig.position == ImagePosition.TOP_CENTER) {
                val img = buildImageView(context, project.imageConfig, fullBanner = false)
                if (img != null) {
                    val imgHost = wrapWithComponentImage(context, project.imageContainerBgImage) { inner ->
                        inner.addView(img, LinearLayout.LayoutParams(
                            UiHelpers.dpToPx(context, project.imageConfig.widthDp.toFloat()),
                            UiHelpers.dpToPx(context, project.imageConfig.heightDp.toFloat())
                        ).apply {
                            gravity = project.textAlignment.androidGravity
                        })
                    }
                    root.addView(imgHost, LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = UiHelpers.dpToPx(context, 10f) })
                }
            }

            // Title Section (supports Title Section Background Image!)
            val titleSection = wrapWithComponentImage(context, project.titleBgImage) { inner ->
                if (project.imageConfig.visible && project.imageConfig.position == ImagePosition.LEFT_OF_TITLE) {
                    val row = LinearLayout(context).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                    }
                    val img = buildImageView(context, project.imageConfig, fullBanner = false)
                    if (img != null) {
                        row.addView(img, LinearLayout.LayoutParams(
                            UiHelpers.dpToPx(context, project.imageConfig.widthDp.coerceAtMost(48).toFloat()),
                            UiHelpers.dpToPx(context, project.imageConfig.heightDp.coerceAtMost(48).toFloat())
                        ).apply { marginEnd = UiHelpers.dpToPx(context, 10f) })
                    }
                    row.addView(buildTitleView(context, project, typeface), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                    inner.addView(row)
                } else {
                    inner.addView(buildTitleView(context, project, typeface))
                }
            }
            root.addView(titleSection, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

            // Divider if enabled
            if (project.showDivider) {
                val divider = View(context).apply {
                    setBackgroundColor(ColorUtils.parseColorSafe(project.dividerColor, Color.parseColor("#FF26334D")))
                }
                root.addView(divider, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiHelpers.dpToPx(context, 1f)).apply {
                    topMargin = UiHelpers.dpToPx(context, 10f)
                })
            }

            // Message Section (supports Message Section Background Image!)
            if (project.descriptionText.isNotBlank()) {
                val msgSection = wrapWithComponentImage(context, project.messageBgImage) { inner ->
                    val descView = TextView(context).apply {
                        text = project.descriptionText
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, project.bodySizeSp)
                        setTextColor(ColorUtils.parseColorSafe(project.descriptionColor, Color.parseColor("#FF94A3B8")))
                        gravity = project.textAlignment.androidGravity
                        setLineSpacing(0f, project.lineSpacingMultiplier)
                        setTypeface(bodyTypeface)
                    }
                    inner.addView(descView)
                }
                root.addView(msgSection, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = UiHelpers.dpToPx(context, 8f)
                })
            }
        }

        // Type-specific dynamic content section (supports Custom Content Section Background Image!)
        var inputField: EditText? = null
        val customContentHost = wrapWithComponentImage(context, project.customContentBgImage) { inner ->
            when (project.dialogType) {
                DialogType.INPUT -> {
                    inputField = EditText(context).apply {
                        hint = project.inputHint
                        setText(project.inputDefaultValue)
                        setTextColor(ColorUtils.parseColorSafe(project.titleColor, Color.WHITE))
                        setHintTextColor(ColorUtils.withAlphaPercent(ColorUtils.parseColorSafe(project.descriptionColor, Color.GRAY), 70))
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, project.bodySizeSp)
                        setTypeface(bodyTypeface)
                        inputType = when (project.inputMode) {
                            InputMode.TEXT -> InputType.TYPE_CLASS_TEXT
                            InputMode.NUMBER -> InputType.TYPE_CLASS_NUMBER
                            InputMode.PASSWORD -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                            InputMode.EMAIL -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                        }
                        val p = UiHelpers.dpToPx(context, 12f)
                        setPadding(p, p, p, p)
                        background = UiHelpers.buildRoundedDrawable(
                            context,
                            ColorUtils.withAlphaPercent(ColorUtils.parseColorSafe(project.titleColor, Color.WHITE), 8),
                            12f,
                            1f,
                            ColorUtils.parseColorSafe(project.strokeColor, Color.GRAY)
                        )
                    }
                    inner.addView(inputField)
                }

                DialogType.LOADING -> {
                    val spinner = ProgressBar(context).apply {
                        isIndeterminate = true
                        indeterminateDrawable?.setColorFilter(
                            ColorUtils.parseColorSafe(project.progressBarColor, Color.parseColor("#FF0A84FF")),
                            PorterDuff.Mode.SRC_IN
                        )
                    }
                    inner.addView(spinner, LinearLayout.LayoutParams(
                        UiHelpers.dpToPx(context, 40f),
                        UiHelpers.dpToPx(context, 40f)
                    ).apply { gravity = Gravity.CENTER_HORIZONTAL })
                }

                DialogType.PROGRESS -> {
                    val bar = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
                        max = project.progressMax.coerceAtLeast(1)
                        progress = project.progressValue.coerceIn(0, max)
                        progressDrawable?.setColorFilter(
                            ColorUtils.parseColorSafe(project.progressBarColor, Color.parseColor("#FF0A84FF")),
                            PorterDuff.Mode.SRC_IN
                        )
                    }
                    inner.addView(bar)
                    if (project.showPercentage) {
                        val pct = (project.progressValue * 100) / project.progressMax.coerceAtLeast(1)
                        inner.addView(TextView(context).apply {
                            text = "$pct%"
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                            setTextColor(ColorUtils.parseColorSafe(project.progressBarColor, Color.parseColor("#FF38BDF8")))
                            gravity = Gravity.END
                            setTypeface(typeface)
                            setPadding(0, UiHelpers.dpToPx(context, 4f), 0, 0)
                        })
                    }
                }

                DialogType.SINGLE_CHOICE -> {
                    val group = RadioGroup(context).apply { orientation = RadioGroup.VERTICAL }
                    val textCol = ColorUtils.parseColorSafe(project.titleColor, Color.WHITE)
                    project.choiceItems.forEachIndexed { index, item ->
                        group.addView(RadioButton(context).apply {
                            text = item
                            id = View.generateViewId()
                            isChecked = index == project.selectedIndex
                            setTextColor(textCol)
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, project.bodySizeSp)
                            setTypeface(bodyTypeface)
                        })
                    }
                    inner.addView(group)
                }

                DialogType.MULTIPLE_CHOICE -> {
                    val textCol = ColorUtils.parseColorSafe(project.titleColor, Color.WHITE)
                    project.choiceItems.forEachIndexed { index, item ->
                        inner.addView(CheckBox(context).apply {
                            text = item
                            isChecked = project.selectedIndices.contains(index)
                            setTextColor(textCol)
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, project.bodySizeSp)
                            setTypeface(bodyTypeface)
                        })
                    }
                }

                else -> Unit
            }
        }
        if (project.dialogType in listOf(
                DialogType.INPUT, DialogType.LOADING, DialogType.PROGRESS,
                DialogType.SINGLE_CHOICE, DialogType.MULTIPLE_CHOICE
            ) || project.customContentBgImage.enabled
        ) {
            root.addView(customContentHost, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = UiHelpers.dpToPx(context, 10f) })
        }

        // AboveButtons Image Container
        if (project.dialogType != DialogType.PROFILE &&
            project.imageConfig.visible &&
            project.imageConfig.position == ImagePosition.ABOVE_BUTTONS
        ) {
            val img = buildImageView(context, project.imageConfig, fullBanner = false)
            if (img != null) {
                val imgHost = wrapWithComponentImage(context, project.imageContainerBgImage) { inner ->
                    inner.addView(img, LinearLayout.LayoutParams(
                        UiHelpers.dpToPx(context, project.imageConfig.widthDp.toFloat()),
                        UiHelpers.dpToPx(context, project.imageConfig.heightDp.toFloat())
                    ).apply {
                        gravity = project.textAlignment.androidGravity
                    })
                }
                root.addView(imgHost, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = UiHelpers.dpToPx(context, 10f) })
            }
        }

        // Buttons Row(s)
        val mainButtons = listOf(project.negativeButton, project.neutralButton, project.positiveButton).filter { it.enabled }
        if (mainButtons.isNotEmpty()) {
            val btnRow = LinearLayout(context).apply {
                orientation = if (mainButtons.any { it.widthMode == ButtonWidthMode.MATCH } || mainButtons.size > 2) {
                    LinearLayout.VERTICAL
                } else {
                    LinearLayout.HORIZONTAL
                }
                gravity = Gravity.CENTER_VERTICAL
            }
            mainButtons.forEachIndexed { idx, btnCfg ->
                val btnView = buildButtonView(
                    context = context,
                    cfg = btnCfg,
                    fontFamily = project.fontFamily,
                    forcePressedState = forcePressedState,
                    onClick = {
                        if (btnCfg.role == ButtonRole.POSITIVE && project.dialogType == DialogType.INPUT && project.inputRequired) {
                            val entered = inputField?.text?.toString()?.trim().orEmpty()
                            if (entered.isEmpty()) {
                                inputField?.error = "Required"
                                return@buildButtonView
                            }
                        }
                        handleButtonClick(context, btnCfg, inputField?.text?.toString(), isLiveWindow, onDismiss, onActionFeedback)
                    }
                )
                val lp = if (btnRow.orientation == LinearLayout.HORIZONTAL) {
                    val widthPx = when (btnCfg.widthMode) {
                        ButtonWidthMode.WEIGHTED -> 0
                        ButtonWidthMode.WRAP -> ViewGroup.LayoutParams.WRAP_CONTENT
                        ButtonWidthMode.MATCH -> ViewGroup.LayoutParams.MATCH_PARENT
                        ButtonWidthMode.CUSTOM -> UiHelpers.dpToPx(context, btnCfg.widthDp.toFloat())
                    }
                    val weight = if (btnCfg.widthMode == ButtonWidthMode.WEIGHTED) 1f else 0f
                    LinearLayout.LayoutParams(widthPx, UiHelpers.dpToPx(context, btnCfg.heightDp.toFloat()), weight).apply {
                        if (idx > 0) marginStart = UiHelpers.dpToPx(context, 8f)
                    }
                } else {
                    val widthPx = when (btnCfg.widthMode) {
                        ButtonWidthMode.WRAP -> ViewGroup.LayoutParams.WRAP_CONTENT
                        ButtonWidthMode.CUSTOM -> UiHelpers.dpToPx(context, btnCfg.widthDp.toFloat())
                        else -> ViewGroup.LayoutParams.MATCH_PARENT
                    }
                    LinearLayout.LayoutParams(widthPx, UiHelpers.dpToPx(context, btnCfg.heightDp.toFloat())).apply {
                        gravity = Gravity.CENTER_HORIZONTAL
                        if (idx > 0) topMargin = UiHelpers.dpToPx(context, 8f)
                    }
                }
                btnRow.addView(btnView, lp)
            }
            root.addView(btnRow, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = UiHelpers.dpToPx(context, 16f)
            })
        }

        // Custom Additional Buttons
        project.customButtons.filter { it.enabled }.forEach { customBtn ->
            val btnView = buildButtonView(
                context = context,
                cfg = customBtn,
                fontFamily = project.fontFamily,
                forcePressedState = forcePressedState,
                onClick = {
                    handleButtonClick(context, customBtn, inputField?.text?.toString(), isLiveWindow, onDismiss, onActionFeedback)
                }
            )
            val widthPx = when (customBtn.widthMode) {
                ButtonWidthMode.WRAP -> ViewGroup.LayoutParams.WRAP_CONTENT
                ButtonWidthMode.CUSTOM -> UiHelpers.dpToPx(context, customBtn.widthDp.toFloat())
                else -> ViewGroup.LayoutParams.MATCH_PARENT
            }
            root.addView(btnView, LinearLayout.LayoutParams(widthPx, UiHelpers.dpToPx(context, customBtn.heightDp.toFloat())).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = UiHelpers.dpToPx(context, 8f)
            })
        }

        return outerFrame
    }

    private fun buildProfileSection(
        context: Context,
        root: LinearLayout,
        project: DialogProject,
        titleTypeface: android.graphics.Typeface,
        bodyTypeface: android.graphics.Typeface
    ) {
        val prof = project.profileConfig
        val spacingPx = UiHelpers.dpToPx(context, prof.spacingDp.toFloat())

        val profileSection = wrapWithComponentImage(context, project.profileBgImage) { inner ->
            inner.gravity = Gravity.CENTER_HORIZONTAL

            val avatarSizePx = UiHelpers.dpToPx(context, prof.avatarSizeDp.toFloat())
            val radiusDp = when (prof.avatarShape) {
                AvatarShape.CIRCLE -> prof.avatarSizeDp / 2f
                AvatarShape.ROUNDED -> 18f
                AvatarShape.SQUARE -> 2f
            }
            val borderPx = UiHelpers.dpToPx(context, prof.avatarBorderWidthDp)
            val borderColor = ColorUtils.parseColorSafe(prof.avatarBorderColor)

            val avatarContainer = FrameLayout(context).apply {
                setPadding(borderPx, borderPx, borderPx, borderPx)
                background = UiHelpers.buildRoundedDrawable(
                    context,
                    Color.parseColor("#FF0F172A"),
                    radiusDp,
                    prof.avatarBorderWidthDp,
                    borderColor
                )
            }
            val avatarImg = ImageView(context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                applyOutlineRadius(this, UiHelpers.dpToPxFloat(context, radiusDp))
                val bmp = if (prof.avatarPath.isNotBlank()) BitmapFactory.decodeFile(prof.avatarPath) else null
                if (bmp != null) {
                    setImageBitmap(bmp)
                } else {
                    setImageResource(R.drawable.ic_studio_mark)
                }
            }
            avatarContainer.addView(avatarImg, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ))
            inner.addView(avatarContainer, LinearLayout.LayoutParams(avatarSizePx, avatarSizePx).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                bottomMargin = spacingPx
            })

            inner.addView(TextView(context).apply {
                text = prof.name
                setTextSize(TypedValue.COMPLEX_UNIT_SP, prof.nameSizeSp)
                setTextColor(ColorUtils.parseColorSafe(prof.nameColor, Color.WHITE))
                gravity = project.textAlignment.androidGravity
                setTypeface(titleTypeface)
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

            if (prof.username.isNotBlank()) {
                inner.addView(TextView(context).apply {
                    text = prof.username
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, prof.usernameSizeSp)
                    setTextColor(ColorUtils.parseColorSafe(prof.usernameColor, Color.parseColor("#FF38BDF8")))
                    gravity = project.textAlignment.androidGravity
                    setTypeface(bodyTypeface)
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = (spacingPx * 0.35f).toInt()
                })
            }

            if (prof.description.isNotBlank()) {
                inner.addView(TextView(context).apply {
                    text = prof.description
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, project.bodySizeSp)
                    setTextColor(ColorUtils.parseColorSafe(prof.bioColor, Color.parseColor("#FF94A3B8")))
                    gravity = project.textAlignment.androidGravity
                    setLineSpacing(0f, project.lineSpacingMultiplier)
                    setTypeface(bodyTypeface)
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = spacingPx
                })
            }
        }
        root.addView(profileSection, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }

    private fun wrapWithComponentImage(
        context: Context,
        bgImage: ComponentImageConfig,
        populate: (LinearLayout) -> Unit
    ): View {
        if (!bgImage.enabled || bgImage.imagePath.isBlank()) {
            return LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                clipChildren = true
                clipToPadding = true
                populate(this)
            }
        }
        val frame = FrameLayout(context).apply {
            clipChildren = true
            clipToPadding = true
            applyOutlineRadius(this, UiHelpers.dpToPxFloat(context, bgImage.cornerRadiusDp))
        }
        addComponentImageLayer(context, frame, bgImage, bgImage.cornerRadiusDp)
        val inner = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            clipChildren = true
            clipToPadding = true
            val pad = UiHelpers.dpToPx(context, 10f)
            setPadding(pad, pad, pad, pad)
        }
        populate(inner)
        frame.addView(inner, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        return frame
    }

    private fun addComponentImageLayer(
        context: Context,
        container: FrameLayout,
        cfg: ComponentImageConfig,
        cornerRadiusDp: Float
    ) {
        val bmp = BitmapFactory.decodeFile(cfg.imagePath) ?: return
        val img = ImageView(context).apply {
            setImageBitmap(bmp)
            adjustViewBounds = false
            minimumWidth = 0
            minimumHeight = 0
            scaleType = when (cfg.scaleType) {
                ImageScaleOption.CENTER_CROP -> ImageView.ScaleType.CENTER_CROP
                ImageScaleOption.FIT_CENTER -> ImageView.ScaleType.FIT_CENTER
                ImageScaleOption.FIT_XY -> ImageView.ScaleType.FIT_XY
                ImageScaleOption.CENTER_INSIDE -> ImageView.ScaleType.CENTER_INSIDE
            }
            alpha = (cfg.alphaPercent / 100f).coerceIn(0.05f, 1f)
            val scaleFactor = (cfg.scalePercent / 100f).coerceIn(0.5f, 2.0f)
            scaleX = scaleFactor
            scaleY = scaleFactor
            translationX = UiHelpers.dpToPxFloat(context, cfg.offsetXdp.toFloat())
            translationY = UiHelpers.dpToPxFloat(context, cfg.offsetYdp.toFloat())
            applyOutlineRadius(this, UiHelpers.dpToPxFloat(context, cornerRadiusDp))
        }
        val lp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ).apply {
            gravity = cfg.position.gravity
        }
        // Layer image at index 0 inside strictly clipped container
        container.addView(img, 0, lp)

        // Optional overlay tint layer strictly clipped above image and below text/buttons
        if (cfg.overlayOpacityPercent > 0) {
            val baseOverlay = ColorUtils.parseColorSafe(cfg.overlayColor, Color.BLACK)
            val scrim = ColorUtils.withAlphaPercent(baseOverlay, cfg.overlayOpacityPercent.coerceIn(0, 95))
            val overlayView = View(context).apply {
                setBackgroundColor(scrim)
                applyOutlineRadius(this, UiHelpers.dpToPxFloat(context, cornerRadiusDp))
            }
            container.addView(
                overlayView,
                1,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        }
    }

    private fun buildTitleView(context: Context, project: DialogProject, typeface: android.graphics.Typeface): TextView {
        return TextView(context).apply {
            text = project.titleText
            setTextSize(TypedValue.COMPLEX_UNIT_SP, project.titleSizeSp)
            setTextColor(ColorUtils.parseColorSafe(project.titleColor, Color.WHITE))
            gravity = project.textAlignment.androidGravity
            setTypeface(typeface)
        }
    }

    private fun buildImageView(context: Context, cfg: ImageConfig, fullBanner: Boolean): ImageView? {
        if (!cfg.visible) return null
        val customPath = cfg.customImagePath.trim()
        val imgView = ImageView(context).apply {
            adjustViewBounds = false
            scaleType = when (cfg.scaleType) {
                ImageScaleOption.CENTER_CROP -> ImageView.ScaleType.CENTER_CROP
                ImageScaleOption.FIT_CENTER -> ImageView.ScaleType.FIT_CENTER
                ImageScaleOption.FIT_XY -> ImageView.ScaleType.FIT_XY
                ImageScaleOption.CENTER_INSIDE -> ImageView.ScaleType.CENTER_INSIDE
            }
            alpha = (cfg.alphaPercent / 100f).coerceIn(0.1f, 1f)
            if (cfg.cornerRadiusDp > 0f) {
                applyOutlineRadius(this, UiHelpers.dpToPxFloat(context, cfg.cornerRadiusDp))
            }
        }
        if (customPath.isNotEmpty()) {
            val bmp = BitmapFactory.decodeFile(customPath)
            if (bmp != null) {
                imgView.setImageBitmap(bmp)
                return imgView
            }
        }
        val resId = when (cfg.presetIcon) {
            IconPreset.NONE -> return null
            IconPreset.INFO -> R.drawable.ic_dialog_info
            IconPreset.WARNING -> R.drawable.ic_dialog_warning
            IconPreset.SUCCESS -> R.drawable.ic_dialog_success
            IconPreset.ERROR -> R.drawable.ic_dialog_error
            IconPreset.CODE -> R.drawable.ic_code
            IconPreset.STUDIO -> if (fullBanner) R.drawable.img_hero_studio else R.drawable.ic_studio_mark
        }
        imgView.setImageResource(resId)
        if (cfg.presetIcon != IconPreset.STUDIO) {
            imgView.setColorFilter(ColorUtils.parseColorSafe(cfg.tintColor, Color.parseColor("#FF0A84FF")), PorterDuff.Mode.SRC_IN)
        }
        return imgView
    }

    private fun buildButtonView(
        context: Context,
        cfg: ButtonConfig,
        fontFamily: FontFamilyOption,
        forcePressedState: Boolean,
        onClick: () -> Unit
    ): View {
        val startCol = ColorUtils.parseColorSafe(cfg.bgColor, Color.parseColor("#FF0A84FF"))
        val endCol = ColorUtils.parseColorSafe(cfg.bgGradientEndColor, Color.parseColor("#FF6366F1"))
        val strokeCol = ColorUtils.parseColorSafe(cfg.strokeColor, Color.TRANSPARENT)

        val btn = Button(context).apply {
            text = when (cfg.iconPreset) {
                IconPreset.NONE -> cfg.text
                IconPreset.INFO -> "ⓘ  ${cfg.text}"
                IconPreset.WARNING -> "⚠  ${cfg.text}"
                IconPreset.SUCCESS -> "✓  ${cfg.text}"
                IconPreset.ERROR -> "✕  ${cfg.text}"
                IconPreset.CODE -> "{ } ${cfg.text}"
                IconPreset.STUDIO -> "✦  ${cfg.text}"
            }
            isAllCaps = false
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, cfg.textSizeSp)
            setTextColor(ColorUtils.parseColorSafe(cfg.textColor, Color.WHITE))
            typeface = FontHelper.resolveDialogTypeface(context, fontFamily, FontWeightOption.BOLD)
            setPadding(
                UiHelpers.dpToPx(context, cfg.paddingHorizontalDp.toFloat()),
                UiHelpers.dpToPx(context, cfg.paddingVerticalDp.toFloat()),
                UiHelpers.dpToPx(context, cfg.paddingHorizontalDp.toFloat()),
                UiHelpers.dpToPx(context, cfg.paddingVerticalDp.toFloat())
            )
            if (cfg.bgImage.enabled && cfg.bgImage.imagePath.isNotBlank()) {
                setBackgroundColor(Color.TRANSPARENT)
            } else {
                background = UiHelpers.buildInteractiveButtonDrawable(
                    context = context,
                    isGradient = cfg.useGradient,
                    startColor = startCol,
                    endColor = endCol,
                    cornerRadiusDp = cfg.cornerRadiusDp,
                    strokeWidthDp = cfg.strokeWidthDp,
                    strokeColor = strokeCol,
                    forcePressedState = forcePressedState
                )
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                stateListAnimator = null
            }
            setOnClickListener { onClick() }
        }

        if (cfg.bgImage.enabled && cfg.bgImage.imagePath.isNotBlank()) {
            val effectiveRadius = if (cfg.bgImage.cornerRadiusDp > 0f) cfg.bgImage.cornerRadiusDp else cfg.cornerRadiusDp
            val frame = FrameLayout(context).apply {
                clipChildren = true
                clipToPadding = true
                applyOutlineRadius(this, UiHelpers.dpToPxFloat(context, effectiveRadius))
                background = UiHelpers.buildRoundedDrawable(
                    context,
                    startCol,
                    effectiveRadius,
                    cfg.strokeWidthDp,
                    strokeCol
                )
                if (cfg.strokeWidthDp > 0f) {
                    foreground = UiHelpers.buildRoundedDrawable(
                        context,
                        Color.TRANSPARENT,
                        effectiveRadius,
                        cfg.strokeWidthDp,
                        strokeCol
                    )
                }
            }
            addComponentImageLayer(context, frame, cfg.bgImage, effectiveRadius)
            frame.addView(btn, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ))
            return frame
        }
        return btn
    }

    private fun applyDialogSurfaceBackground(context: Context, view: View, project: DialogProject) {
        val startCol = ColorUtils.withAlphaPercent(
            ColorUtils.parseColorSafe(project.bgColor, Color.parseColor("#FF161F33")),
            project.alphaPercent
        )
        val endCol = ColorUtils.withAlphaPercent(
            ColorUtils.parseColorSafe(project.bgGradientEndColor, Color.parseColor("#FF0F172A")),
            project.alphaPercent
        )
        val strokeW = if (project.borderEnabled) project.strokeWidthDp else 0f
        val strokeCol = ColorUtils.parseColorSafe(project.strokeColor, Color.parseColor("#FF2E3D5C"))

        view.background = when (project.backgroundMode) {
            BackgroundMode.GRADIENT -> UiHelpers.buildGradientDrawable(
                context,
                startCol,
                endCol,
                UiHelpers.orientationFromAngle(project.bgGradientAngle),
                project.cornerRadiusDp,
                strokeW,
                strokeCol
            )
            BackgroundMode.CUSTOM_DRAWABLE -> UiHelpers.buildGradientDrawable(
                context,
                startCol,
                ColorUtils.lighten(startCol, 0.14f),
                GradientDrawable.Orientation.TL_BR,
                project.cornerRadiusDp,
                strokeW.coerceAtLeast(1.5f),
                strokeCol
            )
            else -> UiHelpers.buildRoundedDrawable(context, startCol, project.cornerRadiusDp, strokeW, strokeCol)
        }
    }

    private fun applyOutlineRadius(view: View, radiusPx: Float) {
        view.clipToOutline = true
        view.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(v: View, outline: Outline) {
                outline.setRoundRect(0, 0, v.width, v.height, radiusPx)
            }
        }
    }

    private fun handleButtonClick(
        context: Context,
        cfg: ButtonConfig,
        inputValue: String?,
        isLiveWindow: Boolean,
        onDismiss: () -> Unit,
        onActionFeedback: ((String) -> Unit)?
    ) {
        val suffix = if (!inputValue.isNullOrBlank()) " (input: $inputValue)" else ""
        when (cfg.clickAction) {
            ButtonClickAction.DISMISS -> {
                onActionFeedback?.invoke("${cfg.text} clicked$suffix")
                if (isLiveWindow) onDismiss()
            }
            ButtonClickAction.TOAST -> {
                val msg = cfg.actionPayload.ifBlank { "${cfg.text} activated" } + suffix
                UiHelpers.showToast(context, msg)
                onActionFeedback?.invoke(msg)
                if (isLiveWindow) onDismiss()
            }
            ButtonClickAction.OPEN_URL -> {
                val rawUrl = cfg.actionPayload.trim()
                val validUrl = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) rawUrl else "https://developer.android.com"
                onActionFeedback?.invoke("Open URL: $validUrl")
                if (isLiveWindow) {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(validUrl)))
                    } catch (_: Exception) {
                        UiHelpers.showToast(context, "Preview URL: $validUrl")
                    }
                    onDismiss()
                }
            }
            ButtonClickAction.CALLBACK -> {
                val msg = "Callback [${cfg.role.name}]: ${cfg.actionPayload}$suffix"
                UiHelpers.showToast(context, msg)
                onActionFeedback?.invoke(msg)
                if (isLiveWindow) onDismiss()
            }
        }
    }
}
