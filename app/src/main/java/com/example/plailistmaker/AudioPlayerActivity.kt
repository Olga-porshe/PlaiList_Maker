
package com.example.plailistmaker

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.plailistmaker.domain.models.Track
import com.example.plailistmaker.presentation.utils.formatTrackTime
import com.google.gson.Gson
import java.util.Locale

class AudioPlayerActivity : AppCompatActivity() {

    private var player: MediaPlayer? = null
    private var playerState = STATE_DEFAULT

    private lateinit var playButton: ImageButton
    private lateinit var playTimeText: TextView

    private val mainHandler = Handler(Looper.getMainLooper())

    private val timerRunnable = object : Runnable {
        override fun run() {
            if (playerState == STATE_PLAYING) {
                player?.let { playTimeText.text = formatTime(it.currentPosition) }
                mainHandler.postDelayed(this, TIMER_UPDATE_INTERVAL)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_audio_player)

        val trackJson = intent.getStringExtra(EXTRA_TRACK)
        if (trackJson == null) {
            finish()
            return
        }
        val track = Gson().fromJson(trackJson, Track::class.java)

        setupViews(track)
        preparePlayer(track)
    }

    private fun setupViews(track: Track) {
        val cover = findViewById<ImageView>(R.id.coverImageView)
        val trackName = findViewById<TextView>(R.id.trackNameText)
        val artistName = findViewById<TextView>(R.id.artistNameText)
        val duration = findViewById<TextView>(R.id.durationValue)
        val albumLabel = findViewById<View>(R.id.albumLabel)
        val albumValue = findViewById<TextView>(R.id.albumValue)
        val yearLabel = findViewById<View>(R.id.yearLabel)
        val yearValue = findViewById<TextView>(R.id.yearValue)
        val genreValue = findViewById<TextView>(R.id.genreValue)
        val countryValue = findViewById<TextView>(R.id.countryValue)

        playButton = findViewById(R.id.playButton)
        playTimeText = findViewById(R.id.playTimeText)

        val coverUrl = track.getCoverArtwork()
        if (coverUrl.isNullOrBlank()) {
            cover.setImageResource(R.drawable.placeholder)
        } else {
            Glide.with(this)
                .load(coverUrl)
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.placeholder)
                .centerCrop()
                .into(cover)
        }

        trackName.text = track.trackName
        artistName.text = track.artistName
        duration.text = formatTrackTime(track.trackTimeMillis)

        if (track.collectionName.isNullOrBlank()) {
            albumLabel.visibility = View.GONE
            albumValue.visibility = View.GONE
        } else {
            albumValue.text = track.collectionName
        }

        if (track.releaseDate.isNullOrBlank()) {
            yearLabel.visibility = View.GONE
            yearValue.visibility = View.GONE
        } else {
            yearValue.text = track.releaseDate?.take(4)
        }

        genreValue.text = track.primaryGenreName ?: ""
        countryValue.text = track.country ?: ""

        playButton.setOnClickListener { playbackControl() }

        findViewById<ImageButton>(R.id.backButton).setOnClickListener {
            finish()
        }
    }

    private fun preparePlayer(track: Track) {
        val url = track.previewUrl
        if (url.isNullOrBlank()) return

        player = MediaPlayer().apply {
            setDataSource(url)
            setOnPreparedListener {
                playerState = STATE_PREPARED
            }
            setOnCompletionListener {
                mainHandler.removeCallbacks(timerRunnable)
                playTimeText.text = START_TIME
                playButton.setImageResource(R.drawable.ic_play)
                it.seekTo(0)
                playerState = STATE_PREPARED
            }
            prepareAsync()
        }
    }

    private fun playbackControl() {
        when (playerState) {
            STATE_PLAYING -> pausePlayer()
            STATE_PREPARED, STATE_PAUSED -> startPlayer()
        }
    }

    private fun startPlayer() {
        player?.start()
        playerState = STATE_PLAYING
        playButton.setImageResource(R.drawable.ic_pause)
        mainHandler.post(timerRunnable)
    }

    private fun pausePlayer() {
        mainHandler.removeCallbacks(timerRunnable)
        player?.pause()
        playerState = STATE_PAUSED
        playButton.setImageResource(R.drawable.ic_play)
    }

    private fun formatTime(millis: Int): String {
        val totalSeconds = millis / 1000
        return String.format(Locale.getDefault(), "%02d:%02d", totalSeconds / 60, totalSeconds % 60)
    }

    override fun onStop() {
        super.onStop()
        pausePlayer()
    }

    override fun onDestroy() {
        super.onDestroy()
        mainHandler.removeCallbacksAndMessages(null)
        player?.release()
        player = null
    }

    companion object {
        const val EXTRA_TRACK = "extra_track"

        private const val START_TIME = "00:00"
        private const val TIMER_UPDATE_INTERVAL = 500L

        private const val STATE_DEFAULT = 0
        private const val STATE_PREPARED = 1
        private const val STATE_PLAYING = 2
        private const val STATE_PAUSED = 3
    }
}


