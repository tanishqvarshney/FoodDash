package com.fooddash.common

import android.content.Context
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.fooddash.R
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// ─── View Visibility ─────────────────────────────────────────────────────────

fun View.show() { visibility = View.VISIBLE }
fun View.hide() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

fun View.showIf(condition: Boolean) {
    visibility = if (condition) View.VISIBLE else View.GONE
}

// ─── Snackbar ─────────────────────────────────────────────────────────────────

fun View.snack(message: String, duration: Int = Snackbar.LENGTH_SHORT) {
    Snackbar.make(this, message, duration).show()
}

fun View.snackAction(message: String, action: String, block: () -> Unit) {
    Snackbar.make(this, message, Snackbar.LENGTH_LONG)
        .setAction(action) { block() }
        .show()
}

// ─── Toast ────────────────────────────────────────────────────────────────────

fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

// ─── Glide Image Loading ──────────────────────────────────────────────────────

/**
 * Loads an image URL into an ImageView using Glide.
 * Falls back to a placeholder on error.
 */
fun ImageView.loadImage(url: String?) {
    Glide.with(this.context)
        .load(url)
        .placeholder(R.drawable.ic_food_placeholder)
        .error(R.drawable.ic_food_placeholder)
        .transition(DrawableTransitionOptions.withCrossFade())
        .into(this)
}

// ─── Flow + Lifecycle ─────────────────────────────────────────────────────────

/**
 * Collects a Flow in a lifecycle-aware manner.
 * Automatically cancels collection when the lifecycle drops below STARTED.
 * Prevents memory leaks — use instead of lifecycleScope.launch { flow.collect {} }
 */
fun <T> Fragment.collectFlow(flow: Flow<T>, action: suspend (T) -> Unit) {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            flow.collect { action(it) }
        }
    }
}

// ─── Price Formatting ─────────────────────────────────────────────────────────

/** Formats a Double as ₹XX.XX */
fun Double.toRupees(): String = "₹%.2f".format(this)

/** Formats an Int price (stored as paise or rupees) as ₹XX */
fun Int.toRupees(): String = "₹$this"
