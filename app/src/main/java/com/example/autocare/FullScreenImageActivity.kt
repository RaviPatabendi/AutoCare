package com.example.autocare

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions

class FullScreenImageActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Make full screen
        try {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.insetsController?.let {
                    it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                    it.systemBarsBehavior =
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            } else {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = (
                        View.SYSTEM_UI_FLAG_FULLSCREEN
                                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Create fullscreen ImageView
        val imageView = ImageView(this)
        imageView.layoutParams =
            android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT
            )
        imageView.scaleType = ImageView.ScaleType.FIT_CENTER
        setContentView(imageView)

        // Get imageUrl passed from chat
        val imageUrl = intent.getStringExtra("imageUrl")

        if (imageUrl.isNullOrEmpty()) {
            Toast.makeText(this, "Image URL is empty", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        Log.d("FullScreenImage", "Image URL: $imageUrl")

        // Fix http → https
        val fixedUrl =
            if (imageUrl.startsWith("http://"))
                imageUrl.replace("http://", "https://")
            else imageUrl

        try {
            Glide.with(this)
                .load(fixedUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .transition(DrawableTransitionOptions.withCrossFade())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(imageView)
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("FullScreenImage", "Error loading image", e)
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_LONG).show()
        }

        // Tap to close screen
        imageView.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()

        // Keep full screen on resume
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.hide(
                WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars()
            )
        }
    }
}