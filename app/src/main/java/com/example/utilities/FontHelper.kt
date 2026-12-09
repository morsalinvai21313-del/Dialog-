package com.example.utilities

import android.content.Context
import android.graphics.Typeface
import android.os.Build
import com.example.R
import com.example.dialogs.FontFamilyOption
import com.example.dialogs.FontWeightOption

object FontHelper {

    fun loadDisplayFont(context: Context): Typeface {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                context.resources.getFont(R.font.plus_jakarta_sans)
            } catch (_: Exception) {
                Typeface.SANS_SERIF
            }
        } else {
            Typeface.SANS_SERIF
        }
    }

    fun loadMonoFont(context: Context): Typeface {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                context.resources.getFont(R.font.jetbrains_mono)
            } catch (_: Exception) {
                Typeface.MONOSPACE
            }
        } else {
            Typeface.MONOSPACE
        }
    }

    fun resolveDialogTypeface(
        context: Context,
        family: FontFamilyOption,
        weight: FontWeightOption
    ): Typeface {
        val base = when (family) {
            FontFamilyOption.SANS -> Typeface.SANS_SERIF
            FontFamilyOption.SERIF -> Typeface.SERIF
            FontFamilyOption.MONOSPACE -> Typeface.MONOSPACE
            FontFamilyOption.PLUS_JAKARTA -> loadDisplayFont(context)
            FontFamilyOption.JETBRAINS_MONO -> loadMonoFont(context)
        }
        val style = when (weight) {
            FontWeightOption.NORMAL -> Typeface.NORMAL
            FontWeightOption.MEDIUM -> Typeface.NORMAL
            FontWeightOption.BOLD -> Typeface.BOLD
        }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && weight == FontWeightOption.MEDIUM) {
            Typeface.create(base, 500, false)
        } else {
            Typeface.create(base, style)
        }
    }
}
