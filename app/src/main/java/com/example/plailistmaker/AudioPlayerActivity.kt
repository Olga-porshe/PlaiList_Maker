package com.example.plailistmaker

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.gson.Gson

class AudioPlayerActivity : AppCompatActivity() {

    private lateinit var track: Track

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_audio_player)

        val trackJson = intent.getStringExtra(EXTRA_TRACK)
        if (trackJson == null) {
            finish()
            return
        }
        track = Gson().fromJson(trackJson, Track::class.java)

        setupViews()
    }

    private fun setupViews() {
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
        duration.text = track.trackTime

        if (track.collectionName.isNullOrBlank()) {
            albumLabel.visibility = View.GONE
            albumValue.visibility = View.GONE
        } else {
            albumValue.text = track.collectionName
        }

        if (track.releaseYear.isNullOrBlank()) {
            yearLabel.visibility = View.GONE
            yearValue.visibility = View.GONE
        } else {
            yearValue.text = track.releaseYear
        }

        genreValue.text = track.primaryGenreName ?: ""
        countryValue.text = track.country ?: ""

        findViewById<ImageButton>(R.id.backButton).setOnClickListener {
            finish()
        }
    }

    companion object {
        const val EXTRA_TRACK = "extra_track"
    }
}
