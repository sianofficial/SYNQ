package com.synq.player

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {
    private lateinit var videoHistory: VideoHistory
    private val videoPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let { uri ->
            val persisted = try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                true
            } catch (_: SecurityException) {
                false
            }
            val name = displayName(uri)
            if (persisted) {
                videoHistory.add(VideoEntry(uri, name))
                renderHistory()
            } else {
                Toast.makeText(this, "This video provider did not allow saving it to history.", Toast.LENGTH_LONG).show()
            }
            openPlayer(uri)
            findViewById<TextView>(R.id.selectedVideoText).text = name
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        videoHistory = VideoHistory(this)
        setContentView(R.layout.activity_main)
        findViewById<MaterialButton>(R.id.openVideoButton).setOnClickListener {
            videoPicker.launch(arrayOf("video/*"))
        }
        findViewById<TextView>(R.id.clearHistoryButton).setOnClickListener {
            videoHistory.clear()
            renderHistory()
        }
        renderHistory()
    }

    override fun onResume() {
        super.onResume()
        if (::videoHistory.isInitialized) renderHistory()
    }

    private fun renderHistory() {
        val container = findViewById<LinearLayout>(R.id.historyContainer)
        val emptyMessage = findViewById<TextView>(R.id.historyEmptyText)
        val entries = videoHistory.getAll()
        container.removeAllViews()
        emptyMessage.visibility = if (entries.isEmpty()) View.VISIBLE else View.GONE
        findViewById<TextView>(R.id.clearHistoryButton).visibility =
            if (entries.isEmpty()) View.GONE else View.VISIBLE

        entries.forEach { entry ->
            val card = MaterialCardView(this).apply {
                radius = dp(14).toFloat()
                setCardBackgroundColor(android.graphics.Color.rgb(21, 20, 29))
                strokeWidth = dp(1)
                setStrokeColor(android.graphics.Color.rgb(41, 38, 53))
                isClickable = true
                isFocusable = true
                contentDescription = "Play ${entry.displayName}"
                setOnClickListener { openPlayer(entry.uri) }
            }
            val title = TextView(this).apply {
                text = entry.displayName
                setTextColor(android.graphics.Color.rgb(245, 243, 255))
                textSize = 15f
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }
            val subtitle = TextView(this).apply {
                text = "Tap to play"
                setTextColor(android.graphics.Color.rgb(146, 144, 159))
                textSize = 12f
                setPadding(0, dp(4), 0, 0)
            }
            val textColumn = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                addView(title, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ))
                addView(subtitle)
                setPadding(dp(16), dp(12), dp(16), dp(12))
            }
            card.addView(textColumn)
            val cardParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(8)
            }
            container.addView(card, cardParams)
        }
    }

    private fun openPlayer(uri: Uri) {
        val intent = Intent(this, PlaybackActivity::class.java).apply { data = uri }
        startActivity(intent)
    }

    private fun displayName(uri: Uri): String {
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            val nameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameColumn >= 0 && cursor.moveToFirst()) {
                cursor.getString(nameColumn)?.let { return it }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "Video selected"
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
