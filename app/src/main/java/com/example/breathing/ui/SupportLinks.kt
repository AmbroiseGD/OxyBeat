package com.example.breathing.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * External links used by the Support card in Settings.
 * Update these before publishing (see docs/RELEASE_CHECKLIST.md).
 */
object SupportLinks {
    const val TIP_URL = "https://github.com/sponsors/AmbroiseGD"
    const val SOURCE_URL = "https://github.com/AmbroiseGD/OxyBeat"

    fun open(context: Context, url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No browser available to open $url", Toast.LENGTH_LONG).show()
        }
    }
}
