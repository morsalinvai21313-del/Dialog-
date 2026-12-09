package com.example.application

import android.app.Activity
import com.example.R
import com.example.dialogs.DialogType
import com.example.editor.activities.BottomSheetDialogActivity
import com.example.editor.activities.ConfirmationDialogActivity
import com.example.editor.activities.CustomDialogActivity
import com.example.editor.activities.ErrorDialogActivity
import com.example.editor.activities.FullScreenDialogActivity
import com.example.editor.activities.ImageDialogActivity
import com.example.editor.activities.InputDialogActivity
import com.example.editor.activities.LoadingDialogActivity
import com.example.editor.activities.MultipleChoiceDialogActivity
import com.example.editor.activities.NotificationDialogActivity
import com.example.editor.activities.ProfileDialogActivity
import com.example.editor.activities.ProgressDialogActivity
import com.example.editor.activities.SimpleDialogActivity
import com.example.editor.activities.SingleChoiceDialogActivity
import com.example.editor.activities.SuccessDialogActivity
import com.example.editor.activities.WarningDialogActivity

data class DialogCategoryItem(
    val type: DialogType,
    val iconRes: Int,
    val activityClass: Class<out Activity>
)

object CategoryRegistry {

    val categories: List<DialogCategoryItem> = listOf(
        DialogCategoryItem(DialogType.SIMPLE, R.drawable.ic_cat_simple, SimpleDialogActivity::class.java),
        DialogCategoryItem(DialogType.CUSTOM, R.drawable.ic_code, CustomDialogActivity::class.java),
        DialogCategoryItem(DialogType.PROFILE, R.drawable.ic_cat_profile, ProfileDialogActivity::class.java),
        DialogCategoryItem(DialogType.INPUT, R.drawable.ic_cat_input, InputDialogActivity::class.java),
        DialogCategoryItem(DialogType.CONFIRMATION, R.drawable.ic_cat_confirm, ConfirmationDialogActivity::class.java),
        DialogCategoryItem(DialogType.WARNING, R.drawable.ic_dialog_warning, WarningDialogActivity::class.java),
        DialogCategoryItem(DialogType.SUCCESS, R.drawable.ic_dialog_success, SuccessDialogActivity::class.java),
        DialogCategoryItem(DialogType.ERROR, R.drawable.ic_dialog_error, ErrorDialogActivity::class.java),
        DialogCategoryItem(DialogType.LOADING, R.drawable.ic_cat_loading, LoadingDialogActivity::class.java),
        DialogCategoryItem(DialogType.PROGRESS, R.drawable.ic_cat_progress, ProgressDialogActivity::class.java),
        DialogCategoryItem(DialogType.SINGLE_CHOICE, R.drawable.ic_cat_single, SingleChoiceDialogActivity::class.java),
        DialogCategoryItem(DialogType.MULTIPLE_CHOICE, R.drawable.ic_cat_multi, MultipleChoiceDialogActivity::class.java),
        DialogCategoryItem(DialogType.IMAGE, R.drawable.ic_image, ImageDialogActivity::class.java),
        DialogCategoryItem(DialogType.BOTTOM_SHEET, R.drawable.ic_cat_bottom_sheet, BottomSheetDialogActivity::class.java),
        DialogCategoryItem(DialogType.FULL_SCREEN, R.drawable.ic_cat_fullscreen, FullScreenDialogActivity::class.java),
        DialogCategoryItem(DialogType.NOTIFICATION, R.drawable.ic_cat_notification, NotificationDialogActivity::class.java)
    )

    fun activityFor(type: DialogType): Class<out Activity> {
        return categories.first { it.type == type }.activityClass
    }
}
