package com.example.editor

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.R
import com.example.application.DialogeMakareApp
import com.example.dialogs.AnimationStyle
import com.example.dialogs.AvatarShape
import com.example.dialogs.BackgroundMode
import com.example.dialogs.ButtonConfig
import com.example.dialogs.ButtonRole
import com.example.dialogs.ComponentImageConfig
import com.example.dialogs.DialogProject
import com.example.dialogs.DialogType
import com.example.dialogs.DialogTypeRegistry
import com.example.dialogs.DimensionMode
import com.example.dialogs.FontFamilyOption
import com.example.dialogs.FontWeightOption
import com.example.dialogs.GravityOption
import com.example.dialogs.IconPreset
import com.example.dialogs.ImagePosition
import com.example.dialogs.ImageScaleOption
import com.example.dialogs.InputMode
import com.example.dialogs.LiveDialogRenderer
import com.example.dialogs.TextAlignOption
import com.example.dialogs.ThemeSettings
import com.example.exporter.ExportValidator
import com.example.exporter.ZipExporter
import com.example.utilities.ColorUtils
import com.example.utilities.FontHelper
import com.example.utilities.UiHelpers
import java.io.File

abstract class BaseDialogEditorActivity : Activity() {

    enum class ImageTargetSlot {
        DIALOG_BG,
        TITLE_BG,
        MESSAGE_BG,
        PROFILE_AVATAR,
        PROFILE_BG,
        IMAGE_CONTAINER_BG,
        CUSTOM_CONTENT_BG,
        HERO_ICON,
        BUTTON_BG
    }

    abstract val dialogType: DialogType

    protected lateinit var app: DialogeMakareApp
    protected lateinit var ui: EditorUiKit
    protected lateinit var currentProject: DialogProject
    protected var currentTheme: ThemeSettings = ThemeSettings()

    private lateinit var rootLayout: LinearLayout
    private lateinit var topBar: LinearLayout
    private lateinit var tvCategoryTitle: TextView
    private lateinit var tvProjectName: TextView
    private lateinit var btnBack: ImageButton
    private lateinit var btnReset: Button
    private lateinit var btnTest: Button
    private lateinit var btnSave: Button
    private lateinit var btnDownload: Button
    private lateinit var previewStageCard: LinearLayout
    private lateinit var previewHost: FrameLayout
    private lateinit var previewScroll: View
    private lateinit var btnStateToggle: Button
    private lateinit var btnCollapsePreview: Button
    private lateinit var sectionsContainer: LinearLayout
    private lateinit var controlsScroll: View

    private var forcePressedState = false
    private var previewCollapsed = false
    private var dirtyUnsaved = false

    private var pendingImageSlot: ImageTargetSlot = ImageTargetSlot.DIALOG_BG
    private var pendingButtonRole: ButtonRole = ButtonRole.POSITIVE
    private var pendingButtonCustomIndex: Int = -1
    private var pendingZipPath: String? = null

    private val buttonSectionBinder by lazy {
        EditorButtonSectionBinder(ui) { role, customIdx ->
            pendingImageSlot = ImageTargetSlot.BUTTON_BG
            pendingButtonRole = role
            pendingButtonCustomIndex = customIdx
            launchOpenImageDocument()
        }
    }

    abstract fun populateCategorySections(container: LinearLayout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        app = application as DialogeMakareApp
        currentTheme = app.themePreferences.loadTheme()
        ui = EditorUiKit(this) { currentTheme }

        setContentView(R.layout.activity_dialog_editor)
        bindViews()
        setupEdgeToEdgeInsets()
        loadInitialProject()
        applyScreenTheme()
        rebuildControlsAndPreview()
    }

    override fun onPause() {
        super.onPause()
        flushSave()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data?.data == null) return
        val uri = data.data!!

        when (requestCode) {
            REQ_PICK_COMPONENT_IMAGE -> handleImagePicked(uri)
            REQ_SAVE_ZIP -> {
                val srcZip = pendingZipPath
                if (srcZip.isNullOrBlank()) {
                    UiHelpers.showToast(this, "No generated ZIP available")
                    return
                }
                app.zipExporter.copyZipToSafUri(srcZip, uri).onSuccess { bytes ->
                    UiHelpers.showToast(this, "Saved ZIP (${bytes / 1024} KB)")
                }.onFailure {
                    UiHelpers.showToast(this, it.message ?: "ZIP save failed")
                }
            }
        }
    }

    private fun bindViews() {
        rootLayout = findViewById(R.id.editor_activity_root)
        topBar = findViewById(R.id.editor_top_bar)
        tvCategoryTitle = findViewById(R.id.tv_editor_category_title)
        tvProjectName = findViewById(R.id.tv_editor_project_name)
        btnBack = findViewById(R.id.btn_editor_back)
        btnReset = findViewById(R.id.btn_editor_reset)
        btnTest = findViewById(R.id.btn_editor_test)
        btnSave = findViewById(R.id.btn_editor_save)
        btnDownload = findViewById(R.id.btn_editor_download)
        previewStageCard = findViewById(R.id.preview_stage_card)
        previewHost = findViewById(R.id.preview_dialog_host)
        previewScroll = findViewById(R.id.preview_scroll)
        btnStateToggle = findViewById(R.id.btn_preview_state_toggle)
        btnCollapsePreview = findViewById(R.id.btn_preview_collapse)
        sectionsContainer = findViewById(R.id.editor_sections_container)
        controlsScroll = findViewById(R.id.editor_controls_scroll)

        btnBack.setOnClickListener {
            flushSave()
            finish()
        }
        btnReset.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Reset Dialog?")
                .setMessage("Restore default properties for ${dialogType.displayName}?")
                .setPositiveButton("Reset") { _, _ ->
                    val resetProject = DialogTypeRegistry.createDefaultProject(dialogType, currentProject.name)
                        .copy(id = currentProject.id)
                    updateProject(resetProject, rebuildUi = true)
                    UiHelpers.showToast(this, "Reset to defaults")
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
        btnTest.setOnClickListener {
            LiveDialogRenderer.showInteractivePreview(this, currentProject) { feedback ->
                UiHelpers.showToast(this, feedback)
            }
        }
        btnSave.setOnClickListener {
            currentProject = app.projectStorage.saveProject(currentProject)
            dirtyUnsaved = false
            tvProjectName.text = currentProject.name
            UiHelpers.showToast(this, "Saved '${currentProject.name}'")
        }
        btnDownload.setOnClickListener {
            openDownloadAndInspectDialog()
        }
        btnStateToggle.setOnClickListener {
            forcePressedState = !forcePressedState
            btnStateToggle.text = getString(
                if (forcePressedState) R.string.editor_state_pressed else R.string.editor_state_normal
            )
            renderPreview()
        }
        btnCollapsePreview.setOnClickListener {
            previewCollapsed = !previewCollapsed
            previewScroll.visibility = if (previewCollapsed) View.GONE else View.VISIBLE
            btnCollapsePreview.text = if (previewCollapsed) "Show" else "Hide"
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
                val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
                topBar.setPadding(
                    UiHelpers.dpToPx(this, 10f) + bars.left,
                    UiHelpers.dpToPx(this, 8f) + bars.top,
                    UiHelpers.dpToPx(this, 12f) + bars.right,
                    UiHelpers.dpToPx(this, 8f)
                )
                controlsScroll.setPadding(bars.left, 0, bars.right, bars.bottom)
            } else {
                @Suppress("DEPRECATION")
                topBar.setPadding(
                    UiHelpers.dpToPx(this, 10f) + insets.systemWindowInsetLeft,
                    UiHelpers.dpToPx(this, 8f) + insets.systemWindowInsetTop,
                    UiHelpers.dpToPx(this, 12f) + insets.systemWindowInsetRight,
                    UiHelpers.dpToPx(this, 8f)
                )
                @Suppress("DEPRECATION")
                controlsScroll.setPadding(
                    insets.systemWindowInsetLeft,
                    0,
                    insets.systemWindowInsetRight,
                    insets.systemWindowInsetBottom
                )
            }
            insets
        }
    }

    private fun loadInitialProject() {
        val requestedId = intent.getStringExtra(EXTRA_PROJECT_ID)
        val existing = if (!requestedId.isNullOrBlank()) {
            app.projectStorage.loadAllProjects().firstOrNull { it.id == requestedId }
        } else {
            null
        }
        currentProject = if (existing != null && existing.dialogType == dialogType) {
            existing
        } else {
            DialogTypeRegistry.createDefaultProject(dialogType)
        }
        tvCategoryTitle.text = dialogType.displayName
        tvProjectName.text = currentProject.name
    }

    protected fun applyScreenTheme() {
        val bg = ColorUtils.parseColorSafe(currentTheme.backgroundColorHex)
        val primaryText = if (currentTheme.darkMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val secondaryText = if (currentTheme.darkMode) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")
        val btnSurface = if (currentTheme.darkMode) Color.parseColor("#1E293B") else Color.parseColor("#E2E8F0")
        val btnText = if (currentTheme.darkMode) Color.WHITE else Color.parseColor("#0F172A")
        val accent = ColorUtils.parseColorSafe(currentTheme.accentColorHex)

        rootLayout.setBackgroundColor(bg)
        tvCategoryTitle.setTextColor(primaryText)
        tvProjectName.setTextColor(secondaryText)
        btnBack.setColorFilter(primaryText)
        btnReset.background = UiHelpers.buildRoundedDrawable(this, btnSurface, 12f)
        btnReset.setTextColor(btnText)
        btnTest.background = UiHelpers.buildRoundedDrawable(this, btnSurface, 12f)
        btnTest.setTextColor(btnText)
        btnSave.background = UiHelpers.buildRoundedDrawable(this, btnSurface, 12f)
        btnSave.setTextColor(btnText)
        btnDownload.background = UiHelpers.buildRoundedDrawable(this, accent, 12f)
        btnDownload.setTextColor(Color.WHITE)

        btnStateToggle.background = UiHelpers.buildRoundedDrawable(this, Color.parseColor("#1E293B"), 10f)
        btnCollapsePreview.background = UiHelpers.buildRoundedDrawable(this, Color.parseColor("#1E293B"), 10f)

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
    }

    protected fun updateProject(updated: DialogProject, rebuildUi: Boolean = false) {
        currentProject = updated
        dirtyUnsaved = true
        tvProjectName.text = updated.name
        renderPreview()
        if (rebuildUi) {
            rebuildControlsSectionOnly()
        }
    }

    protected fun rebuildControlsAndPreview() {
        rebuildControlsSectionOnly()
        renderPreview()
    }

    protected fun rebuildControlsSectionOnly() {
        sectionsContainer.removeAllViews()
        populateCategorySections(sectionsContainer)
    }

    protected fun renderPreview() {
        LiveDialogRenderer.renderIntoContainer(
            container = previewHost,
            project = currentProject,
            forcePressedState = forcePressedState
        ) { msg ->
            UiHelpers.showToast(this, msg)
        }
    }

    protected fun flushSave() {
        if (dirtyUnsaved && ::currentProject.isInitialized) {
            currentProject = app.projectStorage.saveProject(currentProject)
            dirtyUnsaved = false
        }
    }

    protected fun launchImageImportFor(slot: ImageTargetSlot) {
        pendingImageSlot = slot
        launchOpenImageDocument()
    }

    private fun launchOpenImageDocument() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }
        @Suppress("DEPRECATION")
        startActivityForResult(intent, REQ_PICK_COMPONENT_IMAGE)
    }

    private fun handleImagePicked(uri: Uri) {
        val prefix = pendingImageSlot.name.lowercase()
        app.projectStorage.copyUriToProjectAsset(uri, prefix).onSuccess { path ->
            when (pendingImageSlot) {
                ImageTargetSlot.DIALOG_BG -> {
                    val nextBgImg = currentProject.dialogBgImage.copy(
                        enabled = true,
                        imagePath = path,
                        cornerRadiusDp = currentProject.cornerRadiusDp
                    )
                    updateProject(
                        currentProject.copy(
                            backgroundMode = BackgroundMode.PNG_IMAGE,
                            bgImagePath = path,
                            dialogBgImage = nextBgImg
                        ),
                        rebuildUi = true
                    )
                }
                ImageTargetSlot.TITLE_BG -> {
                    val next = currentProject.titleBgImage.copy(enabled = true, imagePath = path)
                    updateProject(currentProject.copy(titleBgImage = next), rebuildUi = true)
                }
                ImageTargetSlot.MESSAGE_BG -> {
                    val next = currentProject.messageBgImage.copy(enabled = true, imagePath = path)
                    updateProject(currentProject.copy(messageBgImage = next), rebuildUi = true)
                }
                ImageTargetSlot.PROFILE_BG -> {
                    val next = currentProject.profileBgImage.copy(enabled = true, imagePath = path)
                    updateProject(currentProject.copy(profileBgImage = next), rebuildUi = true)
                }
                ImageTargetSlot.IMAGE_CONTAINER_BG -> {
                    val next = currentProject.imageContainerBgImage.copy(enabled = true, imagePath = path)
                    updateProject(currentProject.copy(imageContainerBgImage = next), rebuildUi = true)
                }
                ImageTargetSlot.CUSTOM_CONTENT_BG -> {
                    val next = currentProject.customContentBgImage.copy(enabled = true, imagePath = path)
                    updateProject(currentProject.copy(customContentBgImage = next), rebuildUi = true)
                }
                ImageTargetSlot.PROFILE_AVATAR -> {
                    val nextProf = currentProject.profileConfig.copy(avatarPath = path)
                    updateProject(currentProject.copy(profileConfig = nextProf), rebuildUi = true)
                }
                ImageTargetSlot.HERO_ICON -> {
                    val nextImg = currentProject.imageConfig.copy(visible = true, customImagePath = path)
                    updateProject(currentProject.copy(imageConfig = nextImg), rebuildUi = true)
                }
                ImageTargetSlot.BUTTON_BG -> {
                    fun applyToBtn(btn: ButtonConfig): ButtonConfig = btn.copy(
                        bgImage = btn.bgImage.copy(
                            enabled = true,
                            imagePath = path,
                            cornerRadiusDp = btn.cornerRadiusDp
                        )
                    )
                    val nextProject = when (pendingButtonRole) {
                        ButtonRole.POSITIVE -> currentProject.copy(positiveButton = applyToBtn(currentProject.positiveButton))
                        ButtonRole.NEGATIVE -> currentProject.copy(negativeButton = applyToBtn(currentProject.negativeButton))
                        ButtonRole.NEUTRAL -> currentProject.copy(neutralButton = applyToBtn(currentProject.neutralButton))
                        ButtonRole.CUSTOM -> {
                            val list = currentProject.customButtons.toMutableList()
                            if (pendingButtonCustomIndex in list.indices) {
                                list[pendingButtonCustomIndex] = applyToBtn(list[pendingButtonCustomIndex])
                            }
                            currentProject.copy(customButtons = list)
                        }
                    }
                    updateProject(nextProject, rebuildUi = true)
                }
            }
            UiHelpers.showToast(this, "Image applied to ${pendingImageSlot.name.replace('_', ' ').lowercase()}")
        }.onFailure {
            UiHelpers.showToast(this, it.message ?: "Failed to import image")
        }
    }

    // ==================== REUSABLE CATEGORY SECTION BUILDERS ====================

    protected fun addBasicContentSection(
        container: LinearLayout,
        sectionTitle: String = "Content",
        expanded: Boolean = true,
        includeDividerToggle: Boolean = false,
        includeBadgeControls: Boolean = false,
        extraFields: (LinearLayout) -> Unit = {}
    ) {
        val body = ui.createExpandableSection(container, sectionTitle, expanded)
        ui.addTextInput(body, "Title Text", currentProject.titleText, "Enter title") {
            updateProject(currentProject.copy(titleText = it))
        }
        ui.addTextInput(body, "Message / Description", currentProject.descriptionText, "Enter message", multiline = true) {
            updateProject(currentProject.copy(descriptionText = it))
        }
        if (includeBadgeControls) {
            ui.addTextInput(body, "Header Badge Text", currentProject.badgeText, "STUDIO MODAL") {
                updateProject(currentProject.copy(badgeText = it))
            }
            ui.addColorPickerRow(body, "Badge Color", currentProject.badgeColor) { res ->
                updateProject(currentProject.copy(badgeColor = res.primaryHex))
            }
        }
        if (includeDividerToggle) {
            ui.addSwitch(body, "Show Divider Below Title", currentProject.showDivider) {
                updateProject(currentProject.copy(showDivider = it))
            }
            if (currentProject.showDivider) {
                ui.addColorPickerRow(body, "Divider Color", currentProject.dividerColor) { res ->
                    updateProject(currentProject.copy(dividerColor = res.primaryHex))
                }
            }
        }
        extraFields(body)
    }

    protected fun addProfileContentSection(container: LinearLayout, expanded: Boolean = true) {
        val body = ui.createExpandableSection(container, "Profile Content & Avatar", expanded)
        val prof = currentProject.profileConfig

        // Avatar preview & picker
        val avatarRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            val pad = UiHelpers.dpToPx(this@BaseDialogEditorActivity, 10f)
            setPadding(pad, pad, pad, pad)
            val fillCol = if (currentTheme.darkMode) Color.parseColor("#1A2338") else Color.parseColor("#F1F5F9")
            val borderCol = if (currentTheme.darkMode) Color.parseColor("#2E3D5C") else Color.parseColor("#CBD5E1")
            background = UiHelpers.buildRoundedDrawable(this@BaseDialogEditorActivity, fillCol, 12f, 1f, borderCol)
        }
        val avatarThumb = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            val bmp = if (prof.avatarPath.isNotBlank()) BitmapFactory.decodeFile(prof.avatarPath) else null
            if (bmp != null) setImageBitmap(bmp) else setImageResource(R.drawable.ic_studio_mark)
        }
        avatarRow.addView(avatarThumb, LinearLayout.LayoutParams(
            UiHelpers.dpToPx(this, 50f),
            UiHelpers.dpToPx(this, 50f)
        ).apply { marginEnd = UiHelpers.dpToPx(this@BaseDialogEditorActivity, 10f) })

        val btnImportAvatar = Button(this).apply {
            text = "Select Image"
            maxLines = 1
            gravity = android.view.Gravity.CENTER
            isAllCaps = false
            textSize = 12f
            setTextColor(Color.WHITE)
            background = UiHelpers.buildRoundedDrawable(
                this@BaseDialogEditorActivity,
                ColorUtils.parseColorSafe(currentTheme.accentColorHex),
                10f
            )
            setOnClickListener { launchImageImportFor(ImageTargetSlot.PROFILE_AVATAR) }
        }
        avatarRow.addView(btnImportAvatar, LinearLayout.LayoutParams(0, UiHelpers.dpToPx(this, 38f), 1f))
        if (prof.avatarPath.isNotBlank()) {
            val btnResetAvatar = Button(this).apply {
                text = "Remove Image"
                maxLines = 1
                gravity = android.view.Gravity.CENTER
                isAllCaps = false
                textSize = 11f
                setTextColor(Color.parseColor("#FF453A"))
                background = UiHelpers.buildRoundedDrawable(this@BaseDialogEditorActivity, Color.parseColor("#2A1B24"), 10f)
                setOnClickListener {
                    updateProject(
                        currentProject.copy(profileConfig = currentProject.profileConfig.copy(avatarPath = "")),
                        rebuildUi = true
                    )
                }
            }
            avatarRow.addView(btnResetAvatar, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                UiHelpers.dpToPx(this, 38f)
            ).apply { marginStart = UiHelpers.dpToPx(this@BaseDialogEditorActivity, 6f) })
        }
        body.addView(avatarRow, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = UiHelpers.dpToPx(this@BaseDialogEditorActivity, 10f) })

        ui.addTextInput(body, "Full Name", prof.name, "Alex Rivera") {
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(name = it), titleText = it))
        }
        ui.addTextInput(body, "Username", prof.username, "@alex.studio") {
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(username = it)))
        }
        ui.addTextInput(body, "Bio / Description", prof.description, "Profile bio...", multiline = true) {
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(description = it), descriptionText = it))
        }
        ui.addSpinner(
            body,
            "Profile Image Shape",
            AvatarShape.entries,
            AvatarShape.entries.indexOf(prof.avatarShape),
            { it.label }
        ) { _, shape ->
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(avatarShape = shape)))
        }
        ui.addSlider(body, "Profile Image Size", 48, 140, prof.avatarSizeDp, "dp") {
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(avatarSizeDp = it)))
        }
        ui.addSlider(body, "Profile Image Border Width", 0, 8, prof.avatarBorderWidthDp.toInt(), "dp") {
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(avatarBorderWidthDp = it.toFloat())))
        }
        ui.addColorPickerRow(body, "Profile Image Border Color", prof.avatarBorderColor) { res ->
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(avatarBorderColor = res.primaryHex)))
        }
        ui.addSlider(body, "Profile Section Spacing", 2, 24, prof.spacingDp, "dp") {
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(spacingDp = it)))
        }
        ui.addSlider(body, "Name Font Size", 14, 30, prof.nameSizeSp.toInt(), "sp") {
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(nameSizeSp = it.toFloat())))
        }
        ui.addColorPickerRow(body, "Name Color", prof.nameColor) { res ->
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(nameColor = res.primaryHex)))
        }
        ui.addSlider(body, "Username Font Size", 10, 20, prof.usernameSizeSp.toInt(), "sp") {
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(usernameSizeSp = it.toFloat())))
        }
        ui.addColorPickerRow(body, "Username Color", prof.usernameColor) { res ->
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(usernameColor = res.primaryHex)))
        }
        ui.addColorPickerRow(body, "Bio Text Color", prof.bioColor) { res ->
            updateProject(currentProject.copy(profileConfig = currentProject.profileConfig.copy(bioColor = res.primaryHex)))
        }
        ui.addComponentImageControls(
            body,
            "Profile Section Background Image",
            currentProject.profileBgImage,
            onImportClicked = { launchImageImportFor(ImageTargetSlot.PROFILE_BG) }
        ) { nextImg ->
            val structural = currentProject.profileBgImage.imagePath.isBlank() != nextImg.imagePath.isBlank()
            updateProject(currentProject.copy(profileBgImage = nextImg), rebuildUi = structural)
        }
    }

    protected fun addIconOrHeroSection(
        container: LinearLayout,
        title: String = "Icon & Image",
        expanded: Boolean = false
    ) {
        val body = ui.createExpandableSection(container, title, expanded)
        val img = currentProject.imageConfig
        ui.addSwitch(body, "Show Icon / Image", img.visible) {
            updateProject(currentProject.copy(imageConfig = currentProject.imageConfig.copy(visible = it)))
        }
        ui.addSpinner(
            body,
            "Built-In Icon Preset",
            IconPreset.entries,
            IconPreset.entries.indexOf(img.presetIcon),
            { it.label }
        ) { _, preset ->
            updateProject(currentProject.copy(imageConfig = currentProject.imageConfig.copy(presetIcon = preset)))
        }
        ui.addColorPickerRow(body, "Icon Tint Color", img.tintColor) { res ->
            updateProject(currentProject.copy(imageConfig = currentProject.imageConfig.copy(tintColor = res.primaryHex)))
        }
        ui.addActionButton(body, "Select Image", isPrimary = true) {
            launchImageImportFor(ImageTargetSlot.HERO_ICON)
        }
        if (img.customImagePath.isNotBlank()) {
            ui.addActionButton(body, "Remove Image", isPrimary = false) {
                updateProject(
                    currentProject.copy(imageConfig = currentProject.imageConfig.copy(customImagePath = "")),
                    rebuildUi = true
                )
            }
        }
        ui.addSpinner(
            body,
            "Placement",
            ImagePosition.entries,
            ImagePosition.entries.indexOf(img.position),
            { it.label }
        ) { _, pos ->
            updateProject(currentProject.copy(imageConfig = currentProject.imageConfig.copy(position = pos)))
        }
        ui.addSpinner(
            body,
            "Scale Type",
            ImageScaleOption.entries,
            ImageScaleOption.entries.indexOf(img.scaleType),
            { it.label }
        ) { _, sc ->
            updateProject(currentProject.copy(imageConfig = currentProject.imageConfig.copy(scaleType = sc)))
        }
        ui.addSlider(body, "Image Width", 28, 220, img.widthDp, "dp") {
            updateProject(currentProject.copy(imageConfig = currentProject.imageConfig.copy(widthDp = it)))
        }
        ui.addSlider(body, "Image Height", 28, 220, img.heightDp, "dp") {
            updateProject(currentProject.copy(imageConfig = currentProject.imageConfig.copy(heightDp = it)))
        }
        ui.addSlider(body, "Image Corner Radius", 0, 36, img.cornerRadiusDp.toInt(), "dp") {
            updateProject(currentProject.copy(imageConfig = currentProject.imageConfig.copy(cornerRadiusDp = it.toFloat())))
        }
        ui.addSlider(body, "Image Transparency", 15, 100, img.alphaPercent, "%") {
            updateProject(currentProject.copy(imageConfig = currentProject.imageConfig.copy(alphaPercent = it)))
        }
        ui.addComponentImageControls(
            body,
            "Image Container Background",
            currentProject.imageContainerBgImage,
            onImportClicked = { launchImageImportFor(ImageTargetSlot.IMAGE_CONTAINER_BG) }
        ) { nextBg ->
            val structural = currentProject.imageContainerBgImage.imagePath.isBlank() != nextBg.imagePath.isBlank()
            updateProject(currentProject.copy(imageContainerBgImage = nextBg), rebuildUi = structural)
        }
    }

    protected fun addBackgroundSection(
        container: LinearLayout,
        expanded: Boolean = false,
        includeTitleMsgBgImages: Boolean = true,
        includeCustomContentBgImage: Boolean = false
    ) {
        val body = ui.createExpandableSection(container, "Background", expanded)
        ui.addSpinner(
            body,
            "Background Mode",
            BackgroundMode.entries,
            BackgroundMode.entries.indexOf(currentProject.backgroundMode),
            { it.label }
        ) { _, mode ->
            updateProject(currentProject.copy(backgroundMode = mode))
        }
        ui.addColorPickerRow(
            parent = body,
            label = "Dialog Background Color / Gradient",
            currentHex = currentProject.bgColor,
            allowGradient = true,
            isGradient = currentProject.backgroundMode == BackgroundMode.GRADIENT,
            endHex = currentProject.bgGradientEndColor,
            gradientAngle = currentProject.bgGradientAngle
        ) { res ->
            val nextMode = if (res.isGradient) BackgroundMode.GRADIENT else {
                if (currentProject.backgroundMode == BackgroundMode.GRADIENT) BackgroundMode.SOLID else currentProject.backgroundMode
            }
            updateProject(
                currentProject.copy(
                    backgroundMode = nextMode,
                    bgColor = res.primaryHex,
                    bgGradientEndColor = res.gradientEndHex,
                    bgGradientAngle = res.gradientAngle
                )
            )
        }
        ui.addSlider(body, "Dialog Transparency", 20, 100, currentProject.alphaPercent, "%") {
            updateProject(currentProject.copy(alphaPercent = it))
        }
        ui.addComponentImageControls(
            body,
            "Entire Dialog Background Image",
            currentProject.effectiveDialogBgImage(),
            onImportClicked = { launchImageImportFor(ImageTargetSlot.DIALOG_BG) }
        ) { nextImg ->
            val structural = currentProject.dialogBgImage.imagePath.isBlank() != nextImg.imagePath.isBlank()
            updateProject(
                currentProject.copy(
                    dialogBgImage = nextImg,
                    bgImagePath = nextImg.imagePath,
                    backgroundMode = if (nextImg.enabled && nextImg.imagePath.isNotBlank()) {
                        BackgroundMode.PNG_IMAGE
                    } else if (currentProject.backgroundMode == BackgroundMode.PNG_IMAGE) {
                        BackgroundMode.SOLID
                    } else {
                        currentProject.backgroundMode
                    }
                ),
                rebuildUi = structural
            )
        }
        if (includeTitleMsgBgImages) {
            ui.addComponentImageControls(
                body,
                "Title Section Background Image",
                currentProject.titleBgImage,
                onImportClicked = { launchImageImportFor(ImageTargetSlot.TITLE_BG) }
            ) { nextImg ->
                val structural = currentProject.titleBgImage.imagePath.isBlank() != nextImg.imagePath.isBlank()
                updateProject(currentProject.copy(titleBgImage = nextImg), rebuildUi = structural)
            }
            ui.addComponentImageControls(
                body,
                "Message Section Background Image",
                currentProject.messageBgImage,
                onImportClicked = { launchImageImportFor(ImageTargetSlot.MESSAGE_BG) }
            ) { nextImg ->
                val structural = currentProject.messageBgImage.imagePath.isBlank() != nextImg.imagePath.isBlank()
                updateProject(currentProject.copy(messageBgImage = nextImg), rebuildUi = structural)
            }
        }
        if (includeCustomContentBgImage) {
            ui.addComponentImageControls(
                body,
                "Custom Content Background Image",
                currentProject.customContentBgImage,
                onImportClicked = { launchImageImportFor(ImageTargetSlot.CUSTOM_CONTENT_BG) }
            ) { nextImg ->
                val structural = currentProject.customContentBgImage.imagePath.isBlank() != nextImg.imagePath.isBlank()
                updateProject(currentProject.copy(customContentBgImage = nextImg), rebuildUi = structural)
            }
        }
    }

    protected fun addTypographySection(
        container: LinearLayout,
        expanded: Boolean = false,
        includeTitleSizeAndColor: Boolean = true
    ) {
        val body = ui.createExpandableSection(container, "Typography", expanded)
        if (includeTitleSizeAndColor) {
            ui.addSlider(body, "Title Font Size", 14, 32, currentProject.titleSizeSp.toInt(), "sp") {
                updateProject(currentProject.copy(titleSizeSp = it.toFloat()))
            }
            ui.addColorPickerRow(body, "Title Text Color", currentProject.titleColor) { res ->
                updateProject(currentProject.copy(titleColor = res.primaryHex))
            }
        }
        ui.addSlider(body, "Body / Message Font Size", 11, 24, currentProject.bodySizeSp.toInt(), "sp") {
            updateProject(currentProject.copy(bodySizeSp = it.toFloat()))
        }
        if (includeTitleSizeAndColor) {
            ui.addColorPickerRow(body, "Body Text Color", currentProject.descriptionColor) { res ->
                updateProject(currentProject.copy(descriptionColor = res.primaryHex))
            }
        }
        ui.addSpinner(
            body,
            "Font Family",
            FontFamilyOption.entries,
            FontFamilyOption.entries.indexOf(currentProject.fontFamily),
            { it.label }
        ) { _, fam ->
            updateProject(currentProject.copy(fontFamily = fam))
        }
        ui.addSpinner(
            body,
            "Title Font Weight",
            FontWeightOption.entries,
            FontWeightOption.entries.indexOf(currentProject.fontWeight),
            { it.label }
        ) { _, weight ->
            updateProject(currentProject.copy(fontWeight = weight))
        }
        ui.addSpinner(
            body,
            "Text Alignment",
            TextAlignOption.entries,
            TextAlignOption.entries.indexOf(currentProject.textAlignment),
            { it.label }
        ) { _, align ->
            updateProject(currentProject.copy(textAlignment = align))
        }
        ui.addSlider(body, "Line Spacing", 10, 18, (currentProject.lineSpacingMultiplier * 10).toInt(), "x/10") {
            updateProject(currentProject.copy(lineSpacingMultiplier = it / 10f))
        }
    }

    protected fun addButtonsSection(
        container: LinearLayout,
        allowNegative: Boolean = true,
        allowNeutral: Boolean = true,
        allowCustomButtons: Boolean = true,
        expanded: Boolean = false
    ) {
        buttonSectionBinder.buildButtonsSection(
            container = container,
            projectProvider = { currentProject },
            allowNegative = allowNegative,
            allowNeutral = allowNeutral,
            allowCustomButtons = allowCustomButtons,
            initiallyExpanded = expanded,
            onUpdate = { updateProject(it) },
            onRebuild = { rebuildControlsSectionOnly() }
        )
    }

    protected fun addDimensionsSection(
        container: LinearLayout,
        includeGravity: Boolean = true,
        includeWidthAndHeight: Boolean = true,
        expanded: Boolean = false
    ) {
        val body = ui.createExpandableSection(container, "Dimensions", expanded)
        if (includeWidthAndHeight) {
            ui.addSpinner(
                body,
                "Dialog Width Mode",
                DimensionMode.entries,
                DimensionMode.entries.indexOf(currentProject.widthMode),
                { it.label }
            ) { _, mode ->
                updateProject(currentProject.copy(widthMode = mode))
            }
            ui.addSlider(body, "Dialog Width (Custom)", 220, 420, currentProject.widthDp, "dp") {
                updateProject(currentProject.copy(widthDp = it))
            }
            ui.addSpinner(
                body,
                "Dialog Height Mode",
                DimensionMode.entries,
                DimensionMode.entries.indexOf(currentProject.heightMode),
                { it.label }
            ) { _, mode ->
                updateProject(currentProject.copy(heightMode = mode))
            }
            ui.addSlider(body, "Dialog Height (Custom)", 140, 560, currentProject.heightDp, "dp") {
                updateProject(currentProject.copy(heightDp = it))
            }
        }
        if (includeGravity) {
            ui.addSpinner(
                body,
                "Screen Gravity",
                GravityOption.entries,
                GravityOption.entries.indexOf(currentProject.gravity),
                { it.label }
            ) { _, g ->
                updateProject(currentProject.copy(gravity = g))
            }
        }
        ui.addSlider(body, "Horizontal Offset X", -80, 80, currentProject.offsetX, "dp") {
            updateProject(currentProject.copy(offsetX = it))
        }
        ui.addSlider(body, "Vertical Offset Y", -120, 120, currentProject.offsetY, "dp") {
            updateProject(currentProject.copy(offsetY = it))
        }
        ui.addSlider(body, "Inner Padding Horizontal", 8, 40, currentProject.paddingHorizontalDp, "dp") {
            updateProject(currentProject.copy(paddingHorizontalDp = it))
        }
        ui.addSlider(body, "Inner Padding Vertical", 8, 40, currentProject.paddingVerticalDp, "dp") {
            updateProject(currentProject.copy(paddingVerticalDp = it))
        }
        ui.addSlider(body, "Outer Margin", 0, 32, currentProject.marginDp, "dp") {
            updateProject(currentProject.copy(marginDp = it))
        }
        ui.addSpinner(
            body,
            "Dialog Animation",
            AnimationStyle.entries,
            AnimationStyle.entries.indexOf(currentProject.animation),
            { it.label }
        ) { _, anim ->
            updateProject(currentProject.copy(animation = anim))
        }
    }

    protected fun addBorderSection(container: LinearLayout, expanded: Boolean = false) {
        val body = ui.createExpandableSection(container, "Border", expanded)
        ui.addSlider(body, "Corner Radius", 0, 40, currentProject.cornerRadiusDp.toInt(), "dp") {
            updateProject(currentProject.copy(cornerRadiusDp = it.toFloat()))
        }
        ui.addSwitch(body, "Border Stroke Enabled", currentProject.borderEnabled) {
            updateProject(currentProject.copy(borderEnabled = it))
        }
        ui.addSlider(body, "Border Width", 1, 8, currentProject.strokeWidthDp.toInt().coerceAtLeast(1), "dp") {
            updateProject(currentProject.copy(strokeWidthDp = it.toFloat()))
        }
        ui.addColorPickerRow(body, "Border Color", currentProject.strokeColor) { res ->
            updateProject(currentProject.copy(strokeColor = res.primaryHex))
        }
    }

    protected fun addShadowSection(container: LinearLayout, expanded: Boolean = false) {
        val body = ui.createExpandableSection(container, "Shadow", expanded)
        ui.addSwitch(body, "Shadow / Elevation Enabled", currentProject.shadowEnabled) {
            updateProject(currentProject.copy(shadowEnabled = it))
        }
        ui.addSlider(body, "Elevation Depth", 0, 28, currentProject.elevationDp.toInt(), "dp") {
            updateProject(currentProject.copy(elevationDp = it.toFloat()))
        }
    }

    protected fun addBorderAndShadowSection(container: LinearLayout, expanded: Boolean = false) {
        addBorderSection(container, expanded)
        addShadowSection(container, expanded)
    }

    protected fun addAdvancedSettingsSection(
        container: LinearLayout,
        allowAlertWrapper: Boolean = false,
        expanded: Boolean = false
    ) {
        val body = ui.createExpandableSection(container, "Advanced", expanded)
        ui.addTextInput(body, "Draft Project Name", currentProject.name, "Project Name") {
            updateProject(currentProject.copy(name = it))
        }
        ui.addSwitch(body, "Cancelable", currentProject.cancelable) {
            updateProject(currentProject.copy(cancelable = it))
        }
        if (allowAlertWrapper) {
            ui.addSwitch(body, "Native AlertDialog Wrapper", currentProject.exportConfig.useAlertDialogWrapper) {
                updateProject(currentProject.copy(exportConfig = currentProject.exportConfig.copy(useAlertDialogWrapper = it)))
            }
        }
        ui.addTextInput(body, "Target Package Name", currentProject.exportConfig.targetPackage, "com.target.app") {
            updateProject(currentProject.copy(exportConfig = currentProject.exportConfig.copy(targetPackage = it.trim())))
        }
        ui.addTextInput(body, "Generated Class Name", currentProject.exportConfig.className, "CustomDialog") {
            updateProject(currentProject.copy(exportConfig = currentProject.exportConfig.copy(className = it.trim())))
        }
        ui.addTextInput(body, "Resource Prefix", currentProject.exportConfig.resourcePrefix, "dm_dialog_") {
            updateProject(currentProject.copy(exportConfig = currentProject.exportConfig.copy(resourcePrefix = it.trim())))
        }
    }

    // ==================== CATEGORY-SPECIFIC EXPORT / DOWNLOAD DIALOG ====================

    private fun openDownloadAndInspectDialog() {
        flushSave()
        val theme = currentTheme
        val bgSurface = if (theme.darkMode) Color.parseColor("#131A2A") else Color.parseColor("#FFFFFF")
        val borderCol = if (theme.darkMode) Color.parseColor("#2A3754") else Color.parseColor("#DCE3EF")
        val primaryText = if (theme.darkMode) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val secondaryText = if (theme.darkMode) Color.parseColor("#94A3B8") else Color.parseColor("#64748B")
        val inputBg = if (theme.darkMode) Color.parseColor("#1A2338") else Color.parseColor("#F1F5F9")
        val accent = ColorUtils.parseColorSafe(theme.accentColorHex)

        val view = LayoutInflater.from(this).inflate(R.layout.dialog_export_target, null, false)
        view.background = UiHelpers.buildRoundedDrawable(this, bgSurface, 24f, 1f, borderCol)

        view.findViewById<TextView>(R.id.tv_export_modal_title).setTextColor(primaryText)
        view.findViewById<TextView>(R.id.tv_export_modal_sub).setTextColor(secondaryText)

        val etPkg = view.findViewById<EditText>(R.id.et_modal_package).apply {
            setText(currentProject.exportConfig.targetPackage)
            setTextColor(primaryText)
            background = UiHelpers.buildRoundedDrawable(this@BaseDialogEditorActivity, inputBg, 10f, 1f, borderCol)
        }
        val etCls = view.findViewById<EditText>(R.id.et_modal_class).apply {
            setText(currentProject.exportConfig.className)
            setTextColor(primaryText)
            background = UiHelpers.buildRoundedDrawable(this@BaseDialogEditorActivity, inputBg, 10f, 1f, borderCol)
        }
        val etPrefix = view.findViewById<EditText>(R.id.et_modal_prefix).apply {
            setText(currentProject.exportConfig.resourcePrefix)
            setTextColor(primaryText)
            background = UiHelpers.buildRoundedDrawable(this@BaseDialogEditorActivity, inputBg, 10f, 1f, borderCol)
        }

        val tvStatus = view.findViewById<TextView>(R.id.tv_modal_status).apply {
            background = UiHelpers.buildRoundedDrawable(this@BaseDialogEditorActivity, inputBg, 10f, 1f, borderCol)
        }
        val chipRow = view.findViewById<LinearLayout>(R.id.container_modal_file_chips)
        val tvCode = view.findViewById<TextView>(R.id.tv_modal_code_preview).apply {
            typeface = FontHelper.loadMonoFont(this@BaseDialogEditorActivity)
        }

        fun generateAndPreview(): com.example.dialogs.ExportResult {
            val updated = currentProject.copy(
                exportConfig = currentProject.exportConfig.copy(
                    targetPackage = etPkg.text.toString().trim(),
                    className = etCls.text.toString().trim(),
                    resourcePrefix = etPrefix.text.toString().trim()
                )
            )
            currentProject = app.projectStorage.saveProject(updated)
            dirtyUnsaved = false

            val result = app.zipExporter.generateExportBundle(currentProject)
            chipRow.removeAllViews()

            if (result.success) {
                val kb = File(result.zipFilePath).length() / 1024.0
                tvStatus.setTextColor(Color.parseColor("#30D158"))
                tvStatus.text = String.format(
                    "Verified %d files (Smali, XML, Drawables, Integration Guide) • ZIP %.1f KB",
                    result.artifacts.size,
                    kb
                )
                result.artifacts.forEachIndexed { idx, artifact ->
                    val chip = Button(this).apply {
                        text = artifact.relativePath.substringAfterLast('/')
                        isAllCaps = false
                        textSize = 11f
                        setTextColor(Color.WHITE)
                        background = UiHelpers.buildRoundedDrawable(this@BaseDialogEditorActivity, Color.parseColor("#1E293B"), 10f)
                        val pH = UiHelpers.dpToPx(this@BaseDialogEditorActivity, 10f)
                        setPadding(pH, 0, pH, 0)
                        setOnClickListener {
                            tvCode.text = if (artifact.isBinary) {
                                "[Preserved Binary Image: ${artifact.relativePath}]\nSource: ${artifact.binarySourcePath}"
                            } else {
                                "// ${artifact.relativePath}\n${artifact.content}"
                            }
                        }
                        setOnLongClickListener {
                            if (!artifact.isBinary) {
                                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText(artifact.relativePath, artifact.content))
                                UiHelpers.showToast(this@BaseDialogEditorActivity, "Copied ${artifact.relativePath}")
                            }
                            true
                        }
                    }
                    chipRow.addView(chip, LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        UiHelpers.dpToPx(this, 32f)
                    ).apply { marginEnd = UiHelpers.dpToPx(this@BaseDialogEditorActivity, 6f) })
                    if (idx == 0) {
                        tvCode.text = "// ${artifact.relativePath}\n${artifact.content}"
                    }
                }
            } else {
                tvStatus.setTextColor(Color.parseColor("#FF453A"))
                tvStatus.text = result.errorMessage ?: "Validation failed."
                tvCode.text = "// Fix the configuration errors above and try again."
            }
            return result
        }

        val dialog = Dialog(this, R.style.Theme_DialogeMakare_PreviewDialog)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(view)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout((resources.displayMetrics.widthPixels * 0.92f).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        view.findViewById<Button>(R.id.btn_modal_close).apply {
            background = UiHelpers.buildRoundedDrawable(this@BaseDialogEditorActivity, inputBg, 14f)
            setTextColor(primaryText)
            setOnClickListener { dialog.dismiss() }
        }
        view.findViewById<Button>(R.id.btn_modal_download_zip).apply {
            background = UiHelpers.buildRoundedDrawable(this@BaseDialogEditorActivity, accent, 14f)
            setOnClickListener {
                val res = generateAndPreview()
                if (res.success && res.zipFilePath.isNotBlank() && File(res.zipFilePath).exists()) {
                    pendingZipPath = res.zipFilePath
                    val createIntent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "application/zip"
                        putExtra(Intent.EXTRA_TITLE, File(res.zipFilePath).name)
                    }
                    @Suppress("DEPRECATION")
                    startActivityForResult(createIntent, REQ_SAVE_ZIP)
                    dialog.dismiss()
                } else {
                    UiHelpers.showToast(this@BaseDialogEditorActivity, res.errorMessage ?: "Validation failed")
                }
            }
        }

        generateAndPreview()
        dialog.show()
    }

    companion object {
        const val EXTRA_PROJECT_ID = "extra_project_id"
        private const val REQ_PICK_COMPONENT_IMAGE = 2001
        private const val REQ_SAVE_ZIP = 2002
    }
}
