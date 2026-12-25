
package com.example.plailistmaker

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.plailistmaker.di.Creator
import com.example.plailistmaker.domain.interactor.SearchHistoryInteractor
import com.example.plailistmaker.domain.interactor.TracksInteractor
import com.example.plailistmaker.domain.models.Track
import com.example.plailistmaker.domain.util.Consumer
import com.example.plailistmaker.presentation.adapter.TrackAdapter
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson

class SearchActivity : AppCompatActivity() {

    private lateinit var searchQuery: EditText
    private lateinit var clearButton: ImageButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var placeholderNoResults: View
    private lateinit var placeholderError: View
    private lateinit var refreshButton: MaterialButton
    private lateinit var historyContainer: View
    private lateinit var historyRecyclerView: RecyclerView
    private lateinit var clearHistoryButton: MaterialButton

    private lateinit var adapter: TrackAdapter
    private lateinit var historyAdapter: TrackAdapter
    private lateinit var tracksInteractor: TracksInteractor
    private lateinit var historyInteractor: SearchHistoryInteractor

    private var currentQuery = ""
    private var lastQuery = ""

    private val searchHandler = Handler(Looper.getMainLooper())
    private val searchRunnable = Runnable {
        performSearch(searchQuery.text.toString())
    }

    private var isClickAllowed = true
    private val clickHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        tracksInteractor = Creator.getTracksInteractor(this)
        historyInteractor = Creator.getSearchHistoryInteractor(this)



        val toolbar = findViewById<MaterialToolbar>(R.id.topToolbar)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        searchQuery = findViewById(R.id.search_query)
        clearButton = findViewById(R.id.clear_button)
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        placeholderNoResults = findViewById(R.id.placeholderNoResults)
        placeholderError = findViewById(R.id.placeholderError)
        refreshButton = findViewById(R.id.refreshButton)
        historyContainer = findViewById(R.id.historyContainer)
        historyRecyclerView = findViewById(R.id.historyRecyclerView)
        clearHistoryButton = findViewById(R.id.clearHistoryButton)



        adapter = TrackAdapter { track ->
            if (clickDebounce()) {
                historyInteractor.addTrack(track)
                updateHistoryVisibility()
                openPlayer(track)
            }
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        historyAdapter = TrackAdapter { track ->
            if (clickDebounce()) {
                openPlayer(track)
            }
        }
        historyRecyclerView.layoutManager = LinearLayoutManager(this)
        historyRecyclerView.adapter = historyAdapter

        clearHistoryButton.setOnClickListener {
            historyInteractor.clearHistory()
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

    override fun onDestroy() {
        super.onDestroy()
        searchHandler.removeCallbacks(searchRunnable)
        clickHandler.removeCallbacksAndMessages(null)
    }

    private fun clickDebounce(): Boolean {
        val current = isClickAllowed
        if (current) {
            isClickAllowed = false
            clickHandler.postDelayed({ isClickAllowed = true }, CLICK_DEBOUNCE_DELAY)
        }
        return current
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

                searchHandler.removeCallbacks(searchRunnable)
                if (!s.isNullOrBlank()) {
                    searchHandler.postDelayed(searchRunnable, SEARCH_DEBOUNCE_DELAY)
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        clearButton.setOnClickListener {
            searchHandler.removeCallbacks(searchRunnable)
            searchQuery.setText("")
            currentQuery = ""
            searchQuery.requestFocus()
            adapter.updateTracks(emptyList())
            placeholderNoResults.visibility = View.GONE
            placeholderError.visibility = View.GONE
            progressBar.visibility = View.GONE
            updateHistoryVisibility()
        }

        refreshButton.setOnClickListener {
            performSearch(lastQuery)
        }
    }

    private fun updateHistoryVisibility() {
        val query = searchQuery.text.toString()
        val hasFocus = searchQuery.hasFocus()

        val state = historyInteractor.getHistoryState(query, hasFocus)

        historyContainer.visibility = if (state.isVisible) View.VISIBLE else View.GONE
        clearHistoryButton.visibility = if (state.isVisible) View.VISIBLE else View.GONE

        if (state.isVisible) {
            historyAdapter.updateTracks(state.items)
            recyclerView.visibility = View.GONE
            placeholderNoResults.visibility = View.GONE
            placeholderError.visibility = View.GONE
        } else if (query.isEmpty() && placeholderNoResults.visibility != View.VISIBLE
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
        recyclerView.visibility = View.GONE
        progressBar.visibility = View.VISIBLE

        tracksInteractor.searchTracks(query, object : Consumer<List<Track>> {
            override fun accept(data: List<Track>) {
                progressBar.visibility = View.GONE
                if (data.isEmpty()) {
                    showPlaceholderNoResults()
                } else {
                    hideKeyboard()
                    placeholderError.visibility = View.GONE
                    placeholderNoResults.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                    adapter.updateTracks(data)
                }
            }

            override fun onError(error: Exception) {
                progressBar.visibility = View.GONE
                showPlaceholderError()
            }
        })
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
        private const val SEARCH_DEBOUNCE_DELAY = 2000L
        private const val CLICK_DEBOUNCE_DELAY = 1000L
    }
}



