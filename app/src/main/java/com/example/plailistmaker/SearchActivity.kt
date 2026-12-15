package com.example.plailistmaker

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class SearchActivity : AppCompatActivity() {

    private lateinit var searchQuery: EditText
    private lateinit var clearButton: ImageButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var placeholderNoResults: View
    private lateinit var placeholderError: View
    private lateinit var refreshButton: MaterialButton
    private lateinit var historyContainer: View
    private lateinit var historyRecyclerView: RecyclerView
    private lateinit var clearHistoryButton: MaterialButton

    private lateinit var adapter: TrackAdapter
    private lateinit var historyAdapter: TrackAdapter
    private lateinit var networkClient: NetworkClient
    private lateinit var searchHistory: SearchHistory

    private var currentQuery = ""
    private var lastQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        val toolbar = findViewById<MaterialToolbar>(R.id.topToolbar)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        searchQuery = findViewById(R.id.search_query)
        clearButton = findViewById(R.id.clear_button)
        recyclerView = findViewById(R.id.recyclerView)
        placeholderNoResults = findViewById(R.id.placeholderNoResults)
        placeholderError = findViewById(R.id.placeholderError)
        refreshButton = findViewById(R.id.refreshButton)
        historyContainer = findViewById(R.id.historyContainer)
        historyRecyclerView = findViewById(R.id.historyRecyclerView)
        clearHistoryButton = findViewById(R.id.clearHistoryButton)

        networkClient = NetworkClient(this)
        searchHistory = SearchHistory(getSharedPreferences(PREFS_NAME, MODE_PRIVATE))

        adapter = TrackAdapter { track ->
            searchHistory.addTrack(track)
            openPlayer(track)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        historyAdapter = TrackAdapter { track ->
            openPlayer(track)
        }
        historyRecyclerView.layoutManager = LinearLayoutManager(this)
        historyRecyclerView.adapter = historyAdapter

        clearHistoryButton.setOnClickListener {
            searchHistory.clearHistory()
            updateHistoryVisibility()
        }

        setupSearchField()

        if (savedInstanceState != null) {
            currentQuery = savedInstanceState.getString(SAVED_QUERY_KEY, "")
            searchQuery.setText(currentQuery)
            updateClearButtonVisibility(currentQuery)
            if (currentQuery.isNotBlank()) performSearch(currentQuery)
            else updateHistoryVisibility()
        } else {
            searchQuery.requestFocus()
            updateHistoryVisibility()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SAVED_QUERY_KEY, currentQuery)
    }

    private fun openPlayer(track: Track) {
        val intent = Intent(this, AudioPlayerActivity::class.java)
        intent.putExtra(AudioPlayerActivity.EXTRA_TRACK, Gson().toJson(track))
        startActivity(intent)
    }

    private fun setupSearchField() {

        searchQuery.setOnFocusChangeListener { _, _ -> updateHistoryVisibility() }

        searchQuery.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
                updateClearButtonVisibility(s?.toString() ?: "")
                updateHistoryVisibility()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        clearButton.setOnClickListener {
            searchQuery.setText("")
            currentQuery = ""
            searchQuery.requestFocus()
            adapter.updateTracks(emptyList())
            placeholderNoResults.visibility = View.GONE
            placeholderError.visibility = View.GONE
            updateHistoryVisibility()
        }

        searchQuery.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                performSearch(searchQuery.text.toString())
                true
            } else {
                false
            }
        }

        refreshButton.setOnClickListener {
            performSearch(lastQuery)
        }
    }

    private fun updateHistoryVisibility() {
        val showHistory = searchQuery.hasFocus()
                && searchQuery.text.isEmpty()
                && searchHistory.getHistory().isNotEmpty()

        historyContainer.visibility = if (showHistory) View.VISIBLE else View.GONE

        if (showHistory) {
            historyAdapter.updateTracks(searchHistory.getHistory())
            recyclerView.visibility = View.GONE
            placeholderNoResults.visibility = View.GONE
            placeholderError.visibility = View.GONE
        } else if (searchQuery.text.isEmpty() && placeholderNoResults.visibility != View.VISIBLE
            && placeholderError.visibility != View.VISIBLE
        ) {
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun performSearch(query: String) {
        if (query.isBlank()) return

        currentQuery = query
        lastQuery = query
        updateClearButtonVisibility(query)
        historyContainer.visibility = View.GONE
        placeholderNoResults.visibility = View.GONE
        placeholderError.visibility = View.GONE
        recyclerView.visibility = View.VISIBLE

        networkClient.searchTracks(query, object : retrofit2.Callback<ItunesSearchResponse> {
            override fun onResponse(
                call: retrofit2.Call<ItunesSearchResponse>,
                response: retrofit2.Response<ItunesSearchResponse>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val tracks = response.body()!!.results.map { dto ->
                        Track(
                            trackId = dto.trackId ?: 0L,
                            trackName = dto.trackName ?: "",
                            artistName = dto.artistName ?: "",
                            trackTime = formatTrackTime(dto.trackTimeMillis),
                            artworkUrl100 = dto.artworkUrl100,
                            collectionName = dto.collectionName,
                            releaseYear = dto.releaseDate?.takeIf { it.length >= 4 }
                                ?.substring(0, 4),
                            primaryGenreName = dto.primaryGenreName,
                            country = dto.country
                        )
                    }
                    if (tracks.isEmpty()) {
                        showPlaceholderNoResults()
                    } else {
                        hideKeyboard()
                        placeholderError.visibility = View.GONE
                        placeholderNoResults.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                        adapter.updateTracks(tracks)
                    }
                } else {
                    showPlaceholderError()
                }
            }

            override fun onFailure(call: retrofit2.Call<ItunesSearchResponse>, t: Throwable) {
                showPlaceholderError()
            }
        })
    }

    private fun formatTrackTime(millis: Long?): String {
        if (millis == null || millis <= 0) return ""
        val sdf = SimpleDateFormat("mm:ss", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(millis)
    }

    private fun showPlaceholderNoResults() {
        recyclerView.visibility = View.GONE
        placeholderError.visibility = View.GONE
        placeholderNoResults.visibility = View.VISIBLE
        showKeyboard()
    }

    private fun showKeyboard() {
        searchQuery.requestFocus()
        searchQuery.postDelayed({
            val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
                ?: return@postDelayed
            val shown = imm.showSoftInput(searchQuery, 0)
            if (!shown) {
                imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0)
            }
        }, 300)
    }

    private fun showPlaceholderError() {
        recyclerView.visibility = View.GONE
        placeholderNoResults.visibility = View.GONE
        placeholderError.visibility = View.VISIBLE
    }

    private fun updateClearButtonVisibility(text: String) {
        clearButton.visibility = if (text.isBlank()) View.GONE else View.VISIBLE
    }

    private fun hideKeyboard() {
        val view = currentFocus
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
        if (view != null && imm != null) {
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }



    companion object {
        private const val SAVED_QUERY_KEY = "saved_query"
        const val PREFS_NAME = "playlist_maker_prefs"
        const val KEY_NIGHT_MODE = "night_mode"
    }
}
    class TrackAdapter(
        private val onItemClicked: (Track) -> Unit
    ) : RecyclerView.Adapter<TrackViewHolder>() {

        private val tracks = mutableListOf<Track>()

        fun updateTracks(newTracks: List<Track>) {
            tracks.clear()
            tracks.addAll(newTracks)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_track, parent, false)
            return TrackViewHolder(view)
        }

        override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
            holder.bind(tracks[position])
            holder.itemView.setOnClickListener { onItemClicked(tracks[position]) }
        }

        override fun getItemCount(): Int = tracks.size
    }

class TrackViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

    private val trackImage: ImageView = itemView.findViewById(R.id.trackImage)
    private val trackName: TextView = itemView.findViewById(R.id.trackName)
    private val artistName: TextView = itemView.findViewById(R.id.artistName)
    private val trackTime: TextView = itemView.findViewById(R.id.trackTime)

    fun bind(track: Track) {
        trackName.text = track.trackName
        artistName.text = track.artistName
        trackTime.text = track.trackTime

        if (track.artworkUrl100.isNullOrBlank()) {
            trackImage.setImageResource(R.drawable.placeholder)
        } else {
            Glide.with(itemView)
                .load(track.artworkUrl100)
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.placeholder)
                .centerCrop()
                .into(trackImage)
        }
    }
}


