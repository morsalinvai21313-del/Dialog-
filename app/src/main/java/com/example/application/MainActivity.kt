package com.example.application

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Outline
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.R
import com.example.dialogs.DialogProject
import com.example.dialogs.ThemeSettings
import com.example.editor.BaseDialogEditorActivity
import com.example.utilities.ColorUtils
import com.example.utilities.UiHelpers

class MainActivity : Activity() {

    private lateinit var app: DialogeMakareApp
    private lateinit var rootLayout: LinearLayout
    private lateinit var homeHeader: LinearLayout
    private lateinit var homeScroll: ScrollView
    private lateinit var gridContainer: LinearLayout
    private lateinit var tvHomeTitle: TextView
    private lateinit var tvHomeSubtitle: TextView
    private lateinit var ivHomeLogo: ImageView
    private lateinit var btnDrafts: Button
    private lateinit var btnThemeToggle: ImageButton

    private var currentTheme: ThemeSettings = ThemeSettings()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        app = application as DialogeMakareApp
        currentTheme = app.themePreferences.loadTheme()

        setContentView(R.layout.activity_main)
        bindViews()
        setupEdgeToEdgeInsets()
        applyThemeAndRenderGrid()
    }

    override fun onResume() {
        super.onResume()
        currentTheme = app.themePreferences.loadTheme()
        applyThemeAndRenderGrid()
    }

    private fun bindViews() {
        rootLayout = findViewById(R.id.root_layout)
        homeHeader = findViewById(R.id.home_header)
        homeScroll = findViewById(R.id.home_scroll)
        gridContainer = findViewById(R.id.category_grid_container)
        tvHomeTitle = findViewById(R.id.tv_home_title)
        tvHomeSubtitle = findViewById(R.id.tv_home_subtitle)
        ivHomeLogo = findViewById(R.id.iv_home_logo)
        btnDrafts = findViewById(R.id.btn_home_drafts)
        btnThemeToggle = findViewById(R.id.btn_home_theme_toggle)

        ivHomeLogo.clipToOutline = true
        ivHomeLogo.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(v: View, outline: Outline) {
                outline.setRoundRect(0, 0, v.width, v.height, UiHelpers.dpToPxFloat(this@MainActivity, 10f))
            }
        }

        btnThemeToggle.setOnClickListener {
            val nextDark = !currentTheme.darkMode
            val nextBg = if (nextDark) "#FF090D16" else "#FFF2F4F8"
            val updated = currentTheme.copy(darkMode = nextDark, backgroundColorHex = nextBg)
            app.themePreferences.saveTheme(updated)
            currentTheme = updated
            applyThemeAndRenderGrid()
        }

        btnDrafts.setOnClickListener {
            openSavedDraftsDialog()
        }
    }

    private fun setupEdgeToEdgeInsets() {
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                )
        }
        rootLayout.setOnApplyWindowInsetsListener { _, insets ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val bars = insets.getInsets(WindowInsets.Type.systemBars())
                homeHeader.setPadding(
                    UiHelpers.dpToPx(this, 18f) + bars.left,
                    UiHelpers.dpToPx(this, 14f) + bars.top,
                    UiHelpers.dpToPx(this, 18f) + bars.right,
                    UiHelpers.dpToPx(this, 10f)
                )
                homeScroll.setPadding(bars.left, 0, bars.right, bars.bottom)
            } else {
                @Suppress("DEPRECATION")
                homeHeader.setPadding(
                    UiHelpers.dpToPx(this, 18f) + insets.systemWindowInsetLeft,
                    UiHelpers.dpToPx(this, 14f) + insets.systemWindowInsetTop,
                    UiHelpers.dpToPx(this, 18f) + insets.systemWindowInsetRight,
                    UiHelpers.dpToPx(this, 10f)
                )
                @Suppress("DEPRECATION")
                homeScroll.setPadding(
                    insets.systemWindowInsetLeft,
                    0,
                    insets.systemWindowInsetRight,
                    insets.systemWindowInsetBottom
                )
            }
            insets
        }
    }

    private fun applyThemeAndRenderGrid() {
        val bgColor = ColorUtils.parseColorSafe(currentTheme.backgroundColorHex)
        val primaryText = if (currentTheme.darkMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val secondaryText = if (currentTheme.darkMode) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")
        val pillBg = if (currentTheme.darkMode) Color.parseColor("#1A2338") else Color.parseColor("#FFFFFF")
        val borderCol = if (currentTheme.darkMode) Color.parseColor("#2A3754") else Color.parseColor("#DCE3EF")
        val accent = ColorUtils.parseColorSafe(currentTheme.accentColorHex)

        rootLayout.setBackgroundColor(bgColor)
        tvHomeTitle.setTextColor(primaryText)
        tvHomeSubtitle.setTextColor(secondaryText)

        val savedCount = app.projectStorage.loadAllProjects().size
        btnDrafts.text = "Drafts ($savedCount)"
        btnDrafts.background = UiHelpers.buildRoundedDrawable(this, pillBg, 14f, 1f, borderCol)
        btnDrafts.setTextColor(primaryText)

        btnThemeToggle.background = UiHelpers.buildRoundedDrawable(this, pillBg, 14f, 1f, borderCol)
        btnThemeToggle.setColorFilter(accent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val appearance = if (currentTheme.darkMode) 0 else (
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                )
            window.insetsController?.setSystemBarsAppearance(
                appearance,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            )
        }

        renderCategoryGrid()
    }

    private fun renderCategoryGrid() {
        gridContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        val categories = CategoryRegistry.categories
        val isDark = currentTheme.darkMode
        val cardFill = if (isDark) Color.parseColor("#131A2A") else Color.parseColor("#FFFFFF")
        val borderCol = if (isDark) Color.parseColor("#26334D") else Color.parseColor("#DCE3EF")
        val titleCol = if (isDark) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val descCol = if (isDark) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")

        val rowGap = UiHelpers.dpToPx(this, 10f)
        val colGap = UiHelpers.dpToPx(this, 10f)

        var idx = 0
        while (idx < categories.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = rowGap }
            }

            val leftItem = categories[idx]
            val rightItem = categories.getOrNull(idx + 1)

            val leftCard = buildCategoryCardView(inflater, row, leftItem, cardFill, borderCol, titleCol, descCol)
            (leftCard.layoutParams as LinearLayout.LayoutParams).marginEnd = colGap / 2
            row.addView(leftCard)

            if (rightItem != null) {
                val rightCard = buildCategoryCardView(inflater, row, rightItem, cardFill, borderCol, titleCol, descCol)
                (rightCard.layoutParams as LinearLayout.LayoutParams).marginStart = colGap / 2
                row.addView(rightCard)
            } else {
                val spacer = View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, 1, 1f).apply { marginStart = colGap / 2 }
                }
                row.addView(spacer)
            }

            gridContainer.addView(row)
            idx += 2
        }
    }

    private fun buildCategoryCardView(
        inflater: LayoutInflater,
        parent: ViewGroup,
        item: DialogCategoryItem,
        cardFill: Int,
        borderCol: Int,
        titleCol: Int,
        descCol: Int
    ): View {
        val card = inflater.inflate(R.layout.item_category_card, parent, false)
        val accent = ColorUtils.parseColorSafe(item.type.accentHex)

        card.background = UiHelpers.buildRoundedDrawable(this, cardFill, 20f, 1f, borderCol)
        card.elevation = UiHelpers.dpToPxFloat(this, 4f)

        val iconBg = card.findViewById<FrameLayout>(R.id.badge_category_icon_bg)
        iconBg.background = UiHelpers.buildRoundedDrawable(this, ColorUtils.withAlphaPercent(accent, 18), 13f)

        val ivIcon = card.findViewById<ImageView>(R.id.iv_category_icon)
        ivIcon.setImageResource(item.iconRes)
        ivIcon.setColorFilter(accent)

        val tvBadge = card.findViewById<TextView>(R.id.tv_category_badge)
        tvBadge.text = item.type.badge.uppercase()
        tvBadge.setTextColor(accent)
        tvBadge.background = UiHelpers.buildRoundedDrawable(this, ColorUtils.withAlphaPercent(accent, 15), 8f)

        val tvTitle = card.findViewById<TextView>(R.id.tv_category_title)
        tvTitle.text = item.type.displayName
        tvTitle.setTextColor(titleCol)

        val tvDesc = card.findViewById<TextView>(R.id.tv_category_desc)
        tvDesc.text = item.type.shortDesc
        tvDesc.setTextColor(descCol)

        card.setOnClickListener {
            card.animate().scaleX(0.96f).scaleY(0.96f).setDuration(70L).withEndAction {
                card.scaleX = 1f
                card.scaleY = 1f
                startActivity(Intent(this, item.activityClass))
            }.start()
        }
        return card
    }

    private fun openSavedDraftsDialog() {
        val drafts = app.projectStorage.loadAllProjects()
        val isDark = currentTheme.darkMode
        val cardFill = if (isDark) Color.parseColor("#131A2A") else Color.parseColor("#FFFFFF")
        val rowFill = if (isDark) Color.parseColor("#1A2338") else Color.parseColor("#F1F5F9")
        val borderCol = if (isDark) Color.parseColor("#2A3754") else Color.parseColor("#DCE3EF")
        val primaryText = if (isDark) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val secondaryText = if (isDark) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")
        val accent = ColorUtils.parseColorSafe(currentTheme.accentColorHex)

        val dialog = Dialog(this, R.style.Theme_DialogeMakare_PreviewDialog)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = UiHelpers.dpToPx(this@MainActivity, 18f)
            setPadding(pad, pad, pad, pad)
            background = UiHelpers.buildRoundedDrawable(this@MainActivity, cardFill, 24f, 1f, borderCol)
        }

        root.addView(TextView(this).apply {
            text = "Saved Dialog Drafts (${drafts.size})"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(primaryText)
        })
        root.addView(TextView(this).apply {
            text = "Tap any saved draft to resume editing in its category workspace."
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTextColor(secondaryText)
            setPadding(0, UiHelpers.dpToPx(this@MainActivity, 4f), 0, UiHelpers.dpToPx(this@MainActivity, 12f))
        })

        val listScroll = ScrollView(this).apply { isVerticalScrollBarEnabled = false }
        val listHost = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        if (drafts.isEmpty()) {
            listHost.addView(TextView(this).apply {
                text = "No saved drafts yet. Pick any category card to design & save a dialog."
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setTextColor(secondaryText)
                setPadding(0, UiHelpers.dpToPx(this@MainActivity, 16f), 0, UiHelpers.dpToPx(this@MainActivity, 16f))
            })
        } else {
            drafts.forEach { proj ->
                val itemRow = buildDraftRow(proj, rowFill, borderCol, primaryText, secondaryText, accent, dialog)
                listHost.addView(itemRow)
            }
        }
        listScroll.addView(listHost)
        root.addView(listScroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            UiHelpers.dpToPx(this, 340f)
        ))

        val closeBtn = Button(this).apply {
            text = "Close"
            isAllCaps = false
            textSize = 13f
            setTextColor(primaryText)
            background = UiHelpers.buildRoundedDrawable(this@MainActivity, rowFill, 14f)
            setOnClickListener { dialog.dismiss() }
        }
        root.addView(closeBtn, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            UiHelpers.dpToPx(this, 44f)
        ).apply { topMargin = UiHelpers.dpToPx(this@MainActivity, 12f) })

        dialog.setContentView(root)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout((resources.displayMetrics.widthPixels * 0.90f).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        dialog.show()
    }

    private fun buildDraftRow(
        project: DialogProject,
        rowFill: Int,
        borderCol: Int,
        primaryText: Int,
        secondaryText: Int,
        accent: Int,
        parentDialog: Dialog
    ): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val pad = UiHelpers.dpToPx(this@MainActivity, 12f)
            setPadding(pad, pad, pad, pad)
            background = UiHelpers.buildRoundedDrawable(this@MainActivity, rowFill, 14f, 1f, borderCol)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = UiHelpers.dpToPx(this@MainActivity, 8f) }
        }

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        info.addView(TextView(this).apply {
            text = project.name
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(primaryText)
        })
        info.addView(TextView(this).apply {
            text = "${project.dialogType.displayName} • ${project.exportConfig.className}"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setTextColor(secondaryText)
        })
        row.addView(info)

        val openBtn = Button(this).apply {
            text = "Open"
            isAllCaps = false
            textSize = 11f
            setTextColor(Color.WHITE)
            background = UiHelpers.buildRoundedDrawable(this@MainActivity, accent, 10f)
            setOnClickListener {
                parentDialog.dismiss()
                val intent = Intent(this@MainActivity, CategoryRegistry.activityFor(project.dialogType)).apply {
                    putExtra(BaseDialogEditorActivity.EXTRA_PROJECT_ID, project.id)
                }
                startActivity(intent)
            }
        }
        row.addView(openBtn, LinearLayout.LayoutParams(
            UiHelpers.dpToPx(this, 64f),
            UiHelpers.dpToPx(this, 34f)
        ).apply { marginEnd = UiHelpers.dpToPx(this@MainActivity, 6f) })

        val delBtn = Button(this).apply {
            text = "Del"
            isAllCaps = false
            textSize = 11f
            setTextColor(Color.parseColor("#FF453A"))
            background = UiHelpers.buildRoundedDrawable(this@MainActivity, Color.parseColor("#2A1B24"), 10f)
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Delete Draft?")
                    .setMessage("Remove '${project.name}' permanently?")
                    .setPositiveButton("Delete") { _, _ ->
                        app.projectStorage.deleteProject(project.id)
                        parentDialog.dismiss()
                        applyThemeAndRenderGrid()
                        openSavedDraftsDialog()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
        row.addView(delBtn, LinearLayout.LayoutParams(
            UiHelpers.dpToPx(this, 54f),
            UiHelpers.dpToPx(this, 34f)
        ))

        return row
    }
}
