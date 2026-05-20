package com.bateas.almacore.utils

import android.app.Activity
import android.os.Build
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

object WindowUtils {

    fun aplicarInsets(activity: Activity, rootView: View) {
        WindowCompat.setDecorFitsSystemWindows(activity.window, true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            activity.window.statusBarColor =
                activity.getColor(com.bateas.almacore.R.color.almacore_primary_dark)

            activity.window.navigationBarColor =
                activity.getColor(com.bateas.almacore.R.color.almacore_background)
        }

        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            view.setPadding(
                view.paddingLeft,
                systemBars.top,
                view.paddingRight,
                systemBars.bottom
            )

            insets
        }
    }
}