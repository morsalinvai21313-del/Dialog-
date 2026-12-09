package com.example.utilities

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.util.TypedValue
import android.view.View
import android.widget.Toast

object UiHelpers {

    fun dpToPx(context: Context, dp: Float): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            context.resources.displayMetrics
        ).toInt()
    }

    fun dpToPxFloat(context: Context, dp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            context.resources.displayMetrics
        )
    }

    fun buildRoundedDrawable(
        context: Context,
        fillColor: Int,
        cornerRadiusDp: Float,
        strokeWidthDp: Float = 0f,
        strokeColor: Int = Color.TRANSPARENT
    ): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fillColor)
            cornerRadius = dpToPxFloat(context, cornerRadiusDp)
            if (strokeWidthDp > 0f) {
                setStroke(dpToPx(context, strokeWidthDp).coerceAtLeast(1), strokeColor)
            }
        }
    }

    fun buildGradientDrawable(
        context: Context,
        startColor: Int,
        endColor: Int,
        orientation: GradientDrawable.Orientation,
        cornerRadiusDp: Float,
        strokeWidthDp: Float = 0f,
        strokeColor: Int = Color.TRANSPARENT
    ): GradientDrawable {
        return GradientDrawable(orientation, intArrayOf(startColor, endColor)).apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpToPxFloat(context, cornerRadiusDp)
            if (strokeWidthDp > 0f) {
                setStroke(dpToPx(context, strokeWidthDp).coerceAtLeast(1), strokeColor)
            }
        }
    }

    fun buildInteractiveButtonDrawable(
        context: Context,
        isGradient: Boolean,
        startColor: Int,
        endColor: Int,
        cornerRadiusDp: Float,
        strokeWidthDp: Float,
        strokeColor: Int,
        forcePressedState: Boolean = false
    ): StateListDrawable {
        val normalDrawable = if (isGradient) {
            buildGradientDrawable(
                context,
                startColor,
                endColor,
                GradientDrawable.Orientation.LEFT_RIGHT,
                cornerRadiusDp,
                strokeWidthDp,
                strokeColor
            )
        } else {
            buildRoundedDrawable(context, startColor, cornerRadiusDp, strokeWidthDp, strokeColor)
        }

        val pressedStart = ColorUtils.darken(startColor, 0.78f)
        val pressedEnd = ColorUtils.darken(endColor, 0.78f)
        val pressedDrawable = if (isGradient) {
            buildGradientDrawable(
                context,
                pressedStart,
                pressedEnd,
                GradientDrawable.Orientation.LEFT_RIGHT,
                cornerRadiusDp,
                strokeWidthDp,
                strokeColor
            )
        } else {
            buildRoundedDrawable(context, pressedStart, cornerRadiusDp, strokeWidthDp, strokeColor)
        }

        return StateListDrawable().apply {
            if (forcePressedState) {
                addState(intArrayOf(), pressedDrawable)
            } else {
                addState(intArrayOf(android.R.attr.state_pressed), pressedDrawable)
                addState(intArrayOf(), normalDrawable)
            }
        }
    }

    fun orientationFromAngle(angle: Int): GradientDrawable.Orientation {
        return when (((angle % 360) + 360) % 360) {
            45 -> GradientDrawable.Orientation.BL_TR
            90 -> GradientDrawable.Orientation.BOTTOM_TOP
            135 -> GradientDrawable.Orientation.BR_TL
            180 -> GradientDrawable.Orientation.RIGHT_LEFT
            225 -> GradientDrawable.Orientation.TR_BL
            270 -> GradientDrawable.Orientation.TOP_BOTTOM
            315 -> GradientDrawable.Orientation.TL_BR
            else -> GradientDrawable.Orientation.LEFT_RIGHT
        }
    }

    fun showToast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun View.setVisible(visible: Boolean) {
        visibility = if (visible) View.VISIBLE else View.GONE
    }
}
