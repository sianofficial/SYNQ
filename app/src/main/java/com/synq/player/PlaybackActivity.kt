package com.synq.player

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.format.DateUtils
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.TrackSelectionDialogBuilder
import androidx.media3.ui.PlayerView
import com.google.android.material.button.MaterialButton

class PlaybackActivity : AppCompatActivity() {
    private var player: ExoPlayer? = null
    private lateinit var gestureDetector: GestureDetector
    private lateinit var gestureOverlay: TextView
    private lateinit var tracksButton: MaterialButton
    private val handler = Handler(Looper.getMainLooper())
    private val hideGestureOverlay = Runnable { gestureOverlay.visibility = TextView.GONE }
    private val audioManager by lazy { getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    private var acceptsGesturesForTouch = false
    private var gestureMode = GestureMode.NONE
    private var touchStartX = 0f
    private var touchStartY = 0f
    private var initialPosition = 0L
    private var initialBrightness = 0.5f
    private var initialVolume = 0
    private val touchSlop by lazy { ViewConfiguration.get(this).scaledTouchSlop }

    private enum class GestureMode { NONE, SEEK, BRIGHTNESS, VOLUME }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val playerView = PlayerView(this).apply {
            setBackgroundColor(Color.BLACK)
            useController = true
        }
        gestureOverlay = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(12), dp(20), dp(12))
            background = GradientDrawable().apply {
                setColor(0xCC15141D.toInt())
                cornerRadius = dp(16).toFloat()
            }
            visibility = TextView.GONE
            isClickable = false
        }
        tracksButton = MaterialButton(this).apply {
            text = "Tracks"
            isAllCaps = false
            visibility = TextView.GONE
            setOnClickListener { showTrackTypes() }
        }
        setContentView(FrameLayout(this).apply {
            addView(playerView, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
            addView(tracksButton, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.END
            ).apply {
                topMargin = dp(12)
                marginEnd = dp(12)
            })
            addView(gestureOverlay, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            ))
        })
        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(event: MotionEvent): Boolean = true

            override fun onScroll(
                first: MotionEvent,
                current: MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean {
                updateGesture(current.x, current.y, playerView.width, playerView.height)
                return true
            }

            override fun onDoubleTap(event: MotionEvent): Boolean {
                if (event.x < playerView.width / 3f) {
                    seekBy(-DOUBLE_TAP_SEEK_MS)
                } else if (event.x > playerView.width * 2f / 3f) {
                    seekBy(DOUBLE_TAP_SEEK_MS)
                }
                return true
            }
        })
        val uri = intent.data ?: run { finish(); return }
        player = ExoPlayer.Builder(this).build().also { exo ->
            playerView.player = exo
            exo.addListener(object : Player.Listener {
                override fun onTracksChanged(tracks: Tracks) {
                    tracksButton.visibility = if (hasTrackType(C.TRACK_TYPE_AUDIO) ||
                        hasTrackType(C.TRACK_TYPE_TEXT)
                    ) TextView.VISIBLE else TextView.GONE
                }
            })
            exo.setMediaItem(MediaItem.fromUri(uri))
            exo.prepare()
            exo.playWhenReady = true
        }
    }

    private fun hasTrackType(trackType: Int): Boolean =
        player?.currentTracks?.groups?.any { it.type == trackType && it.isSupported } == true

    private fun showTrackTypes() {
        val options = buildList {
            if (hasTrackType(C.TRACK_TYPE_AUDIO)) add("Audio")
            if (hasTrackType(C.TRACK_TYPE_TEXT)) add("Subtitles")
        }
        if (options.isEmpty()) return
        AlertDialog.Builder(this)
            .setTitle("Select tracks")
            .setItems(options.toTypedArray()) { _, index ->
                val type = if (options[index] == "Audio") C.TRACK_TYPE_AUDIO else C.TRACK_TYPE_TEXT
                TrackSelectionDialogBuilder(
                    this,
                    if (type == C.TRACK_TYPE_AUDIO) "Audio track" else "Subtitles",
                    player ?: return@setItems,
                    type
                )
                    .setShowDisableOption(type == C.TRACK_TYPE_TEXT)
                    .build()
                    .show()
            }
            .show()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                acceptsGesturesForTouch = event.y > dp(TRACK_BUTTON_EXCLUSION_HEIGHT_DP) &&
                    event.y < window.decorView.height * GESTURE_AREA_HEIGHT
                if (acceptsGesturesForTouch) {
                    touchStartX = event.x
                    touchStartY = event.y
                    initialPosition = player?.currentPosition ?: 0L
                    initialBrightness = currentBrightness()
                    initialVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                    gestureMode = GestureMode.NONE
                    gestureDetector.onTouchEvent(event)
                }
            }
            MotionEvent.ACTION_MOVE -> if (acceptsGesturesForTouch) gestureDetector.onTouchEvent(event)
            MotionEvent.ACTION_POINTER_DOWN -> acceptsGesturesForTouch = false
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (acceptsGesturesForTouch) gestureDetector.onTouchEvent(event)
                acceptsGesturesForTouch = false
                gestureMode = GestureMode.NONE
            }
        }
        return super.dispatchTouchEvent(event)
    }

    private fun updateGesture(x: Float, y: Float, width: Int, height: Int) {
        if (width <= 0 || height <= 0) return
        val deltaX = x - touchStartX
        val deltaY = y - touchStartY
        if (gestureMode == GestureMode.NONE) {
            if (maxOf(kotlin.math.abs(deltaX), kotlin.math.abs(deltaY)) < touchSlop) return
            gestureMode = if (kotlin.math.abs(deltaX) > kotlin.math.abs(deltaY)) {
                GestureMode.SEEK
            } else if (touchStartX < width / 2f) {
                GestureMode.BRIGHTNESS
            } else {
                GestureMode.VOLUME
            }
        }

        when (gestureMode) {
            GestureMode.SEEK -> {
                val duration = player?.duration?.takeIf { it > 0 } ?: 0L
                val seekWindow = if (duration > 0) minOf(MAX_SWIPE_SEEK_MS, maxOf(10_000L, duration / 10)) else 30_000L
                val position = initialPosition - (deltaX / width * seekWindow).toLong()
                seekTo(position)
                showGesture("Seek ${formatSignedTime(position - initialPosition)}")
            }
            GestureMode.BRIGHTNESS -> {
                val brightness = (initialBrightness - deltaY / height * 1.5f).coerceIn(0.05f, 1f)
                window.attributes = window.attributes.apply { screenBrightness = brightness }
                showGesture("Brightness ${(brightness * 100).toInt()}%")
            }
            GestureMode.VOLUME -> {
                val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                val adjustment = (-deltaY / height * maxVolume * 1.5f).toInt()
                val volume = (initialVolume + adjustment).coerceIn(0, maxVolume)
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volume, 0)
                val percent = if (maxVolume == 0) 0 else volume * 100 / maxVolume
                showGesture("Volume $percent%")
            }
            GestureMode.NONE -> Unit
        }
    }

    private fun currentBrightness(): Float {
        val windowBrightness = window.attributes.screenBrightness
        if (windowBrightness >= 0f) return windowBrightness
        return Settings.System.getInt(
            contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
            128
        ).coerceIn(0, 255) / 255f
    }

    private fun seekBy(offset: Long) {
        val current = player?.currentPosition ?: return
        seekTo(current + offset)
        showGesture("${if (offset < 0) "−" else "+"}${DateUtils.formatElapsedTime(kotlin.math.abs(offset) / 1000)}")
    }

    private fun seekTo(position: Long) {
        val exo = player ?: return
        val duration = exo.duration
        exo.seekTo(position.coerceIn(0, duration.takeIf { it > 0 } ?: Long.MAX_VALUE))
    }

    private fun showGesture(message: String) {
        gestureOverlay.text = message
        gestureOverlay.visibility = TextView.VISIBLE
        handler.removeCallbacks(hideGestureOverlay)
        handler.postDelayed(hideGestureOverlay, GESTURE_OVERLAY_DURATION_MS)
    }

    private fun formatSignedTime(milliseconds: Long): String {
        val sign = if (milliseconds < 0) "−" else "+"
        return sign + DateUtils.formatElapsedTime(kotlin.math.abs(milliseconds) / 1000)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onStop() {
        super.onStop()
        handler.removeCallbacks(hideGestureOverlay)
        player?.release()
        player = null
    }

    private companion object {
        const val DOUBLE_TAP_SEEK_MS = 10_000L
        const val MAX_SWIPE_SEEK_MS = 60_000L
        const val TRACK_BUTTON_EXCLUSION_HEIGHT_DP = 72
        const val GESTURE_AREA_HEIGHT = 0.82f
        const val GESTURE_OVERLAY_DURATION_MS = 900L
    }
}
