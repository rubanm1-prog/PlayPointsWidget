package com.example.playpointswidget

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle

class OpenPointsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Google documents the in-app path (Profile > Play Points > Perks),
        // but does not publish a stable deep link directly to the Perks screen.
        val deepLink = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/points"))
            .setPackage("com.android.vending")
        try {
            startActivity(deepLink)
        } catch (_: Exception) {
            val launch = packageManager.getLaunchIntentForPackage("com.android.vending")
            if (launch != null) startActivity(launch)
        }
        finish()
    }
}
