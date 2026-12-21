package com.kukurodev.mykukuroaquarium.managers

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.google.android.play.core.review.ReviewManagerFactory

// Ask for a rating only after this many daily gifts were claimed.
private const val RATING_MIN_GIFT_DAY = 3

object RatingManager {
    private const val TAG = "RatingManager"

    /**
     * Asks Google Play to show its in-app review dialog, only to players who came back on several days.
     * Play limits how often the dialog appears and never tells the app whether it was shown.
     */
    fun requestReview(activity: Activity) {
        if (GameManager.state.welcomeGiftDay < RATING_MIN_GIFT_DAY) return

        AnalyticsManager.ratingRequested()
        val reviewManager = ReviewManagerFactory.create(activity)
        reviewManager.requestReviewFlow()
            .addOnSuccessListener { reviewInfo ->
                if (activity.isFinishing || activity.isDestroyed) return@addOnSuccessListener
                reviewManager.launchReviewFlow(activity, reviewInfo)
                    .addOnCompleteListener { Log.d(TAG, "Review flow finished") }
            }
            .addOnFailureListener { Log.w(TAG, "Review flow unavailable", it) }
    }

    /** For the settings button: the in-app dialog may show nothing, the store page always opens. */
    fun openStorePage(context: Context) {
        val id = context.packageName
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$id")))
        } catch (e: ActivityNotFoundException) {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$id"))
            )
        }
    }
}
