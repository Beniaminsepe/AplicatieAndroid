package com.example.licienta

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.licienta.ui.theme.LicientaTheme
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import androidx.compose.ui.unit.dp
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberAsyncImagePainter
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.clickable
import retrofit2.http.Path
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.PaddingValues
import android.media.MediaPlayer
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.setValue
import androidx.compose.material3.Slider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import com.google.gson.annotations.SerializedName
import com.google.ai.client.generativeai.GenerativeModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults

// Data models for Movies
data class Movie(
    val id: Int,
    val title: String,
    val poster_path: String?,
    val release_date: String?,
    val overview: String? = null,
    val vote_average: Double? = null,
    val vote_count: Int? = null,
    val genres: List<Genre>? = null,
    val runtime: Int? = null
)

data class Genre(
    val id: Int,
    val name: String
)

// Credits (actori + producători)
data class CreditsResponse(
    val cast: List<CastMember>,
    val crew: List<CrewMember>
)

data class CastMember(
    val id: Int,
    val name: String,
    val character: String,
    val profile_path: String?
)

data class CrewMember(
    val id: Int,
    val name: String,
    val job: String,
    val profile_path: String?
)

// Watch Providers
data class WatchProvidersResponse(
    val results: Map<String, CountryProviders>
)

data class CountryProviders(
    val flatrate: List<Provider>?,  // streaming
    val buy: List<Provider>?,
    val rent: List<Provider>?
)

data class Provider(
    val provider_id: Int,
    val provider_name: String,
    val logo_path: String
)


// Music Data Models for Jamendo API
data class Track(
    val id: String,
    val name: String,
    val artist_name: String,
    val album_name: String?,
    val image: String?,
    val audio: String?,
    val duration: Int?
)

data class JamendoTracksResponse(
    val headers: JamendoHeaders,
    val results: List<Track>
)

data class JamendoHeaders(
    val status: String,
    val code: Int,
    val results_count: Int
)

data class Album(
    val id: String,
    val name: String,
    val artist_name: String,
    val image: String?,
    val releasedate: String?
)

data class JamendoAlbumsResponse(
    val headers: JamendoHeaders,
    val results: List<Album>
)

// Playlist data class
data class Playlist(
    val id: String,
    val name: String,
    val tracks: MutableList<Track> = mutableListOf()
)

object AppStorage {
    private const val PREFS_NAME = "app_data"
    private val gson = Gson()

    // În obiectul AppStorage, adaugă cheile:
    private const val KEY_MOVIE_RECOMMENDATIONS = "movie_recommendations"
    private const val KEY_MOVIE_REC_IDS = "movie_rec_for_ids"
    private const val KEY_MOVIE_REC_TIMESTAMP = "movie_rec_timestamp"

    private const val KEY_MUSIC_RECOMMENDATIONS = "music_recommendations"
    private const val KEY_MUSIC_REC_IDS = "music_rec_for_ids"
    private const val KEY_MUSIC_REC_TIMESTAMP = "music_rec_timestamp"

    // Chei
    private const val KEY_PLAYLISTS = "playlists"
    private const val KEY_NEXT_ID = "playlist_next_id"
    private const val KEY_WATCHED_MOVIES = "watched_movies"

    fun savePlaylists(context: Context, playlists: List<Playlist>, nextId: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit() {
            putString(KEY_PLAYLISTS, gson.toJson(playlists))
                .putInt(KEY_NEXT_ID, nextId)
        }
    }

    fun loadPlaylists(context: Context): Pair<List<Playlist>, Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_PLAYLISTS, null)
        val nextId = prefs.getInt(KEY_NEXT_ID, 1)
        val type = object : TypeToken<List<Playlist>>() {}.type
        val list = if (json != null) gson.fromJson<List<Playlist>>(json, type) else emptyList()
        return Pair(list, nextId)
    }

    fun saveWatchedMovies(context: Context, movies: List<WatchedMovie>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit() { putString(KEY_WATCHED_MOVIES, gson.toJson(movies)) }
    }

    fun loadWatchedMovies(context: Context): List<WatchedMovie> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_WATCHED_MOVIES, null) ?: return emptyList()
        val type = object : TypeToken<List<WatchedMovie>>() {}.type
        return gson.fromJson(json, type)
    }

    // --- Filme ---
    fun saveMovieRecommendations(context: Context, completedIds: Set<Int>, movies: List<Movie>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            putString(KEY_MOVIE_RECOMMENDATIONS, gson.toJson(movies))
            putString(KEY_MOVIE_REC_IDS, gson.toJson(completedIds.toList()))
            putLong(KEY_MOVIE_REC_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun loadMovieRecommendations(context: Context): Triple<List<Movie>, Set<Int>, Long> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val moviesJson = prefs.getString(KEY_MOVIE_RECOMMENDATIONS, null)
        val idsJson = prefs.getString(KEY_MOVIE_REC_IDS, null)
        val timestamp = prefs.getLong(KEY_MOVIE_REC_TIMESTAMP, 0L)
        val movies = if (moviesJson != null)
            gson.fromJson<List<Movie>>(moviesJson, object : TypeToken<List<Movie>>() {}.type)
        else emptyList()
        val ids = if (idsJson != null)
            gson.fromJson<List<Int>>(idsJson, object : TypeToken<List<Int>>() {}.type).toSet()
        else emptySet()
        return Triple(movies, ids, timestamp)
    }

    // --- Muzică ---
    fun saveMusicRecommendations(context: Context, trackIds: Set<String>, tracks: List<Track>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            putString(KEY_MUSIC_RECOMMENDATIONS, gson.toJson(tracks))
            putString(KEY_MUSIC_REC_IDS, gson.toJson(trackIds.toList()))
            putLong(KEY_MUSIC_REC_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun loadMusicRecommendations(context: Context): Triple<List<Track>, Set<String>, Long> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val tracksJson = prefs.getString(KEY_MUSIC_RECOMMENDATIONS, null)
        val idsJson = prefs.getString(KEY_MUSIC_REC_IDS, null)
        val timestamp = prefs.getLong(KEY_MUSIC_REC_TIMESTAMP, 0L)
        val tracks = if (tracksJson != null)
            gson.fromJson<List<Track>>(tracksJson, object : TypeToken<List<Track>>() {}.type)
        else emptyList()
        val ids = if (idsJson != null)
            gson.fromJson<List<String>>(idsJson, object : TypeToken<List<String>>() {}.type).toSet()
        else emptySet()
        return Triple(tracks, ids, timestamp)
    }
}


// Music Player Manager - Singleton to handle audio playback
object MusicPlayerManager {
    private var mediaPlayer: MediaPlayer? = null

    // Use private backing fields with public state
    private val _currentTrack = mutableStateOf<Track?>(null)
    val currentTrack: androidx.compose.runtime.State<Track?> = _currentTrack

    private val _isPlaying = mutableStateOf(false)
    val isPlaying: androidx.compose.runtime.State<Boolean> = _isPlaying

    private val _currentPosition = mutableStateOf(0)
    val currentPosition: androidx.compose.runtime.State<Int> = _currentPosition

    private val _duration = mutableStateOf(0)
    val duration: androidx.compose.runtime.State<Int> = _duration

    private val _currentPlaylist = mutableStateOf<List<Track>>(emptyList())
    val currentPlaylist: androidx.compose.runtime.State<List<Track>> = _currentPlaylist

    private val _currentTrackIndex = mutableStateOf(0)
    val currentTrackIndex: androidx.compose.runtime.State<Int> = _currentTrackIndex

    fun playTrack(track: Track, playlist: List<Track> = listOf(track), startIndex: Int = 0) {
        try {
            stopAndRelease()

            _currentTrack.value = track
            _currentPlaylist.value = playlist
            _currentTrackIndex.value = startIndex

            val audioUrl = track.audio
            if (audioUrl.isNullOrEmpty()) {
                Log.e("MusicPlayer", "No audio URL for track: ${track.name}")
                return
            }

            mediaPlayer = MediaPlayer().apply {
                setDataSource(audioUrl)
                prepareAsync()
                setOnPreparedListener { mp ->
                    _duration.value = mp.duration
                    mp.start()
                    _isPlaying.value = true
                    Log.d("MusicPlayer", "Playing: ${track.name}")
                }
                setOnCompletionListener {
                    playNext()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e("MusicPlayer", "Error playing track: what=$what, extra=$extra")
                    _isPlaying.value = false
                    true
                }
            }
        } catch (e: Exception) {
            Log.e("MusicPlayer", "Error playing track: ${e.message}", e)
            _isPlaying.value = false
        }
    }

    fun togglePlayPause() {
        mediaPlayer?.let { mp ->
            if (mp.isPlaying) {
                mp.pause()
                _isPlaying.value = false
            } else {
                mp.start()
                _isPlaying.value = true
            }
        }
    }

    fun pause() {
        mediaPlayer?.let { mp ->
            if (mp.isPlaying) {
                mp.pause()
                _isPlaying.value = false
            }
        }
    }

    fun resume() {
        mediaPlayer?.let { mp ->
            if (!mp.isPlaying) {
                mp.start()
                _isPlaying.value = true
            }
        }
    }

    fun stop() {
        mediaPlayer?.let { mp ->
            if (mp.isPlaying) {
                mp.stop()
            }
            _isPlaying.value = false
        }
    }

    fun seekTo(position: Int) {
        mediaPlayer?.seekTo(position)
        _currentPosition.value = position
    }

    fun getCurrentPosition(): Int {
        return try {
            mediaPlayer?.currentPosition ?: 0
        } catch (e: Exception) {
            0
        }
    }

    fun playNext() {
        val playlist = _currentPlaylist.value
        if (playlist.isNotEmpty()) {
            val nextIndex = (_currentTrackIndex.value + 1) % playlist.size
            _currentTrackIndex.value = nextIndex
            playTrack(playlist[nextIndex], playlist, nextIndex)
        }
    }

    fun playPrevious() {
        val playlist = _currentPlaylist.value
        if (playlist.isNotEmpty()) {
            val prevIndex = if (_currentTrackIndex.value > 0) {
                _currentTrackIndex.value - 1
            } else {
                playlist.size - 1
            }
            _currentTrackIndex.value = prevIndex
            playTrack(playlist[prevIndex], playlist, prevIndex)
        }
    }

    fun stopAndRelease() {
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.stop()
                }
                mp.reset()
                mp.release()
            }
        } catch (e: Exception) {
            Log.e("MusicPlayer", "Error releasing player: ${e.message}")
        }
        mediaPlayer = null
        _isPlaying.value = false
        _currentPosition.value = 0
    }

    fun clearCurrentTrack() {
        _currentTrack.value = null
    }
}

// Playlist Manager
object PlaylistManager {
    val playlists = mutableStateListOf<Playlist>()
    private var nextId = 1

    fun initialize(context: Context) {
        val (loadedPlaylists, loadedNextId) = AppStorage.loadPlaylists(context)
        playlists.clear()
        playlists.addAll(loadedPlaylists.map { p ->
            p.copy(tracks = p.tracks.toMutableList())
        })
        nextId = loadedNextId
    }

    fun createPlaylist(context: Context, name: String): Playlist {
        val playlist = Playlist(id = nextId.toString(), name = name)
        playlists.add(playlist)
        nextId++
        AppStorage.savePlaylists(context, playlists.toList(), nextId)
        return playlist
    }

    fun addTrackToPlaylist(context: Context, playlistId: String, track: Track) {
        val playlist = playlists.find { it.id == playlistId }
        playlist?.let {
            if (!it.tracks.any { t -> t.id == track.id }) {
                it.tracks.add(track)
                AppStorage.savePlaylists(context, playlists.toList(), nextId)
            }
        }
    }

    fun removeTrackFromPlaylist(context: Context, playlistId: String, track: Track) {
        val playlist = playlists.find { it.id == playlistId }
        playlist?.tracks?.removeAll { it.id == track.id }
        AppStorage.savePlaylists(context, playlists.toList(), nextId)
    }

    fun deletePlaylist(context: Context, playlistId: String) {
        playlists.removeAll { it.id == playlistId }
        AppStorage.savePlaylists(context, playlists.toList(), nextId)
    }
}
// Gemini API Models
data class GeminiRequest(
    @SerializedName("contents") val contents: List<GeminiContent>
)

data class GeminiContent(
    @SerializedName("parts") val parts: List<GeminiPart>
)

data class GeminiPart(
    @SerializedName("text") val text: String
)

data class GeminiResponse(
    @SerializedName("candidates") val candidates: List<GeminiCandidate>?
)

data class GeminiCandidate(
    @SerializedName("content") val content: GeminiContent?
)

// --- Gemini API Service ---
const val GEMINI_API_KEY = "AIzaSyCx6fFrvyfKtn07woDXfDo06DX0L8pSXJw" // Cheie nouă!

object GeminiHelper {
    private val model = GenerativeModel(
        modelName = "gemini-3.5-flash",
        apiKey = GEMINI_API_KEY
    )

    suspend fun getRecommendations(completedMovieTitles: List<String>): List<String> {
        val prompt = "I have watched and completed these movies: ${completedMovieTitles.joinToString(", ")}. " +
                "Based on these movies, recommend me exactly 15 similar movies. " +
                "Return ONLY a JSON array of movie titles, nothing else. " +
                "Example format: [\"Movie Title 1\", \"Movie Title 2\", \"Movie Title 3\"]"

        return try {
            val response = model.generateContent(prompt)
            val text = response.text ?: "[]"
            Log.d("MovieApp", "Gemini response: $text")
            parseJsonArray(text)
        } catch (e: Exception) {
            Log.e("MovieApp", "Gemini error: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun getMusicRecommendations(trackNames: List<String>, artistNames: List<String>): List<String> {
        val tracksInfo = trackNames.zip(artistNames).joinToString(", ") { "${it.first} by ${it.second}" }
        val prompt = "I have these songs in my playlists: $tracksInfo. " +
                "Based on these songs and artists, recommend me exactly 15 similar songs. " +
                "Return ONLY a JSON array of song titles (just the song name, not the artist), nothing else. " +
                "Example format: [\"Song Title 1\", \"Song Title 2\", \"Song Title 3\"]"

        return try {
            val response = model.generateContent(prompt)
            val text = response.text ?: "[]"
            Log.d("MusicApp", "Gemini music response: $text")
            parseJsonArray(text)
        } catch (e: Exception) {
            Log.e("MusicApp", "Gemini music error: ${e.message}", e)
            emptyList()
        }
    }

    private fun parseJsonArray(text: String): List<String> {
        val cleanedResponse = text.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        return try {
            val gson = com.google.gson.Gson()
            gson.fromJson(cleanedResponse, Array<String>::class.java).toList()
        } catch (e: Exception) {
            Log.e("GeminiHelper", "Error parsing response: ${e.message}", e)
            emptyList()
        }
    }
}



object RecommendationCache {
    private var allCachedMovies: List<Movie> = emptyList()  // toate filmele salvate
    private var displayedMovies: List<Movie> = emptyList()  // cele 5 afișate acum
    private var cachedForMovieIds: Set<Int> = emptySet()
    private var lastFetchTimeMs: Long = 0L
    private var isFetching: Boolean = false
    private var isLoaded: Boolean = false

    // 3 zile în ms
    private const val MIN_FETCH_INTERVAL_MS = 3 * 24 * 60 * 60 * 1000L

    fun initialize(context: Context) {
        if (isLoaded) return
        val (movies, ids, timestamp) = AppStorage.loadMovieRecommendations(context)
        allCachedMovies = movies
        cachedForMovieIds = ids
        lastFetchTimeMs = timestamp
        displayedMovies = movies.shuffled().take(5)
        isLoaded = true
    }

    // Returnează un set shuffled de recomandări (diferit la fiecare revenire)
    fun getShuffledRecommendations(): List<Movie> {
        displayedMovies = allCachedMovies.shuffled().take(5)
        return displayedMovies
    }

    fun shouldFetch(currentCompletedIds: Set<Int>): Boolean {
        if (isFetching) return false
        val now = System.currentTimeMillis()
        // Dacă au trecut 3 zile SAU lista de filme s-a schimbat
        val expired = (now - lastFetchTimeMs) >= MIN_FETCH_INTERVAL_MS
        val idsChanged = currentCompletedIds != cachedForMovieIds
        return (expired || idsChanged) && allCachedMovies.isEmpty().not().let {
            // Dacă nu avem nimic în cache, fetch oricum
            allCachedMovies.isEmpty() || expired || idsChanged
        }
    }

    fun hasCacheFor(completedIds: Set<Int>): Boolean {
        return completedIds == cachedForMovieIds && allCachedMovies.isNotEmpty()
    }

    fun saveRecommendations(context: Context, completedMovieIds: Set<Int>, movies: List<Movie>) {
        cachedForMovieIds = completedMovieIds
        allCachedMovies = movies
        lastFetchTimeMs = System.currentTimeMillis()
        displayedMovies = movies.shuffled().take(5)
        AppStorage.saveMovieRecommendations(context, completedMovieIds, movies)
    }

    fun setFetching(fetching: Boolean) { isFetching = fetching }
}

object MusicRecommendationCache {
    private var allCachedTracks: List<Track> = emptyList()
    private var cachedForTrackIds: Set<String> = emptySet()
    private var lastFetchTimeMs: Long = 0L
    private var isFetching: Boolean = false
    private var isLoaded: Boolean = false

    private const val MIN_FETCH_INTERVAL_MS = 3 * 24 * 60 * 60 * 1000L

    fun initialize(context: Context) {
        if (isLoaded) return
        val (tracks, ids, timestamp) = AppStorage.loadMusicRecommendations(context)
        allCachedTracks = tracks
        cachedForTrackIds = ids
        lastFetchTimeMs = timestamp
        isLoaded = true
    }

    fun getShuffledRecommendations(): List<Track> {
        return allCachedTracks.shuffled().take(5)
    }

    fun shouldFetch(currentTrackIds: Set<String>): Boolean {
        if (isFetching) return false
        val now = System.currentTimeMillis()
        val expired = (now - lastFetchTimeMs) >= MIN_FETCH_INTERVAL_MS
        val idsChanged = currentTrackIds != cachedForTrackIds
        return allCachedTracks.isEmpty() || expired || idsChanged
    }

    fun hasCacheFor(trackIds: Set<String>): Boolean {
        return trackIds == cachedForTrackIds && allCachedTracks.isNotEmpty()
    }

    fun saveRecommendations(context: Context, trackIds: Set<String>, tracks: List<Track>) {
        cachedForTrackIds = trackIds
        allCachedTracks = tracks
        lastFetchTimeMs = System.currentTimeMillis()
        AppStorage.saveMusicRecommendations(context, trackIds, tracks)
    }

    fun setFetching(fetching: Boolean) { isFetching = fetching }
}
// Jamendo API Service
interface JamendoService {
    @GET("tracks")
    suspend fun getPopularTracks(
        @Query("client_id") clientId: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 20,
        @Query("order") order: String = "popularity_total"
    ): JamendoTracksResponse

    @GET("tracks")
    suspend fun getTrendingTracks(
        @Query("client_id") clientId: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 20,
        @Query("order") order: String = "popularity_week"
    ): JamendoTracksResponse

    @GET("albums")
    suspend fun getNewReleases(
        @Query("client_id") clientId: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 20,
        @Query("order") order: String = "releasedate_desc"
    ): JamendoAlbumsResponse

    @GET("tracks")
    suspend fun searchTracks(
        @Query("client_id") clientId: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 20,
        @Query("search") search: String
    ): JamendoTracksResponse
}

object JamendoRetrofitInstance {
    private const val BASE_URL = "https://api.jamendo.com/v3.0/"
    val api: JamendoService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JamendoService::class.java)
    }
}


const val JAMENDO_CLIENT_ID = "your_jamendo_client_id"

// TMDb API Service
interface TMDbService {
    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int = 1
    ): MovieResponse

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int = 1
    ): MovieResponse

    @GET("trending/movie/day")
    suspend fun getTrendingMovies(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int = 1
    ): MovieResponse

    // Add this to the TMDbService interface:
    @GET("search/movie")
    suspend fun searchMovies(
        @Query("api_key") apiKey: String,
        @Query("query") query: String,
        @Query("page") page: Int = 1
    ): MovieResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String
    ): Movie

    @GET("movie/{movie_id}/credits")
    suspend fun getMovieCredits(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String
    ): CreditsResponse

    @GET("movie/{movie_id}/watch/providers")
    suspend fun getWatchProviders(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String
    ): WatchProvidersResponse
}

data class MovieResponse(
    val results: List<Movie>
)

object RetrofitInstance {
    private const val BASE_URL = "https://api.themoviedb.org/3/"
    val api: TMDbService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TMDbService::class.java)
    }
}

const val TMDB_API_KEY = "5995d7b23f019338dd5865e8252b1cf8"

// Watch status categories
enum class WatchStatus {
    WATCHING, COMPLETED, ON_HOLD, DROPPED, PLAN_TO_WATCH
}

data class WatchedMovie(
    val movie: Movie,
    val status: WatchStatus = WatchStatus.PLAN_TO_WATCH
)

object WatchedMoviesManager {
    val watchedMovies = mutableStateListOf<WatchedMovie>()

    fun initialize(context: Context) {
        val loaded = AppStorage.loadWatchedMovies(context)
        watchedMovies.clear()
        watchedMovies.addAll(loaded)
    }
    fun addToWatchedList(context: Context, movie: Movie, status: WatchStatus = WatchStatus.PLAN_TO_WATCH) {
        if (!watchedMovies.any { it.movie.id == movie.id }) {
            watchedMovies.add(WatchedMovie(movie, status))
            AppStorage.saveWatchedMovies(context, watchedMovies.toList())
            Log.d("MovieApp", "Added ${movie.title} to watched list with status: $status")
        }
    }

    fun updateMovieStatus(context: Context, movie: Movie, status: WatchStatus) {
        val index = watchedMovies.indexOfFirst { it.movie.id == movie.id }
        if (index != -1) {
            watchedMovies[index] = WatchedMovie(movie, status)
            AppStorage.saveWatchedMovies(context, watchedMovies.toList())
            Log.d("MovieApp", "Updated ${movie.title} status to: $status")
        }
    }

    fun removeFromWatchedList(context: Context, movie: WatchedMovie) {
        watchedMovies.removeAll { it.movie.id == movie.movie.id }
        AppStorage.saveWatchedMovies(context, watchedMovies.toList())
    }

    fun getMoviesByStatus(status: WatchStatus?): List<WatchedMovie> {
        return if (status == null) watchedMovies else watchedMovies.filter { it.status == status }
    }

    fun getFavoriteGenres(): List<Pair<String, Int>> {
        return watchedMovies
            .filter { it.status == WatchStatus.COMPLETED }
            .flatMap { it.movie.genres ?: emptyList() }
            .groupingBy { it.name }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
            .map { Pair(it.key, it.value) }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Încarcă datele salvate
        PlaylistManager.initialize(this)
        WatchedMoviesManager.initialize(this)
        RecommendationCache.initialize(this)
        MusicRecommendationCache.initialize(this)
        enableEdgeToEdge()
        setContent {
            LicientaTheme {
                val navController = rememberNavController()

                // Clean up media player when activity is destroyed
                DisposableEffect(Unit) {
                    onDispose {
                        MusicPlayerManager.stopAndRelease()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()
                    .statusBarsPadding()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = "main"
                    ) {
                        composable("main") {
                            MainScreen(navController = navController)
                        }
                        composable("grid") {
                            GridScreen(navController = navController)
                        }
                        composable("top_rated") {
                            TopRatedScreen(navController = navController)
                        }
                        composable("trending_grid") {
                            TrendingGridScreen(navController = navController)
                        }
                        composable("movies_2025_grid") {
                            Movies2025GridScreen(navController = navController)
                        }
                        composable("watched_movies") {
                            WatchedMoviesScreen(navController = navController)
                        }
                        composable("account") {
                            AccountScreen(navController = navController)
                        }
                        composable("search") {
                            SearchScreen(navController = navController)
                        }
                        composable("music") {
                            MusicScreen(navController = navController)
                        }
                        composable("playlists") {
                            PlaylistsScreen(navController = navController)
                        }
                        composable("playlist_detail/{playlistId}") { backStackEntry ->
                            val playlistId = backStackEntry.arguments?.getString("playlistId")
                            if (playlistId != null) {
                                PlaylistDetailScreen(navController = navController, playlistId = playlistId)
                            } else {
                                Text("Invalid playlist ID")
                            }
                        }
                        composable("now_playing") {
                            NowPlayingScreen(navController = navController)
                        }
                        composable("movie_detail/{movieId}") { backStackEntry ->
                            val movieId = backStackEntry.arguments?.getString("movieId")?.toIntOrNull()
                            if (movieId != null) {
                                MovieDetailScreen(navController = navController, movieId = movieId)
                            } else {
                                Text("Invalid movie ID")
                            }
                        }
                    }

                    // Mini Player - shows when music is playing
                    val currentTrack = MusicPlayerManager.currentTrack.value
                    if (currentTrack != null) {
                        MiniPlayer(
                            navController = navController,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 80.dp)
                        )
                    }
                }
            }
        }
    }
}

// MINI PLAYER

@Composable
fun MiniPlayer(
    navController: androidx.navigation.NavHostController,
    modifier: Modifier = Modifier
) {
    val currentTrack = MusicPlayerManager.currentTrack.value
    val isPlaying = MusicPlayerManager.isPlaying.value

    if (currentTrack != null) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .background(Color(0xFFA5D6A7))
                .height(64.dp)
                .padding(horizontal = 8.dp)
                .clickable { navController.navigate("now_playing") },
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Track image
                val imageUrl = currentTrack.image ?: ""
                Image(
                    painter = rememberAsyncImagePainter(imageUrl),
                    contentDescription = "Cover",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    contentScale = ContentScale.Crop
                )

                // Track info
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = currentTrack.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Text(
                        text = currentTrack.artist_name,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }

                // Play/Pause button
                IconButton(
                    onClick = { MusicPlayerManager.togglePlayPause() }
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Next button
                IconButton(
                    onClick = { MusicPlayerManager.playNext() }
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        modifier = Modifier.size(28.dp)
                    )
                }
                // ── Buton X — închide player-ul ──
                IconButton(onClick = { MusicPlayerManager.stopAndRelease()
                    MusicPlayerManager.clearCurrentTrack()
                     }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close player",
                        modifier = Modifier.size(22.dp),
                        tint = Color.Gray
                    )
                }
            }
        }
    }
}

// NOW PLAYING SCREEN

@Composable
fun NowPlayingScreen(navController: androidx.navigation.NavHostController) {
    val currentTrack = MusicPlayerManager.currentTrack.value
    val isPlaying = MusicPlayerManager.isPlaying.value
    val duration = MusicPlayerManager.duration.value
    var currentPosition by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    // Update position periodically
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            currentPosition = MusicPlayerManager.getCurrentPosition()
            delay(1000)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFA5D6A7))
                .padding(bottom = 80.dp)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Back button
            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text("Back")
            }

            if (currentTrack == null) {
                Text(
                    text = "No track playing",
                    modifier = Modifier.padding(32.dp),
                    style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
                )
            } else {
                Spacer(modifier = Modifier.height(32.dp))

                // Large album art
                val imageUrl = currentTrack.image ?: ""
                Image(
                    painter = rememberAsyncImagePainter(imageUrl),
                    contentDescription = "Album cover for ${currentTrack.name}",
                    modifier = Modifier
                        .size(280.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Track name
                Text(
                    text = currentTrack.name,
                    style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )

                // Artist name
                Text(
                    text = currentTrack.artist_name,
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                // Album name
                currentTrack.album_name?.let { albumName ->
                    Text(
                        text = albumName,
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Progress slider
                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = currentPosition.toFloat(),
                        onValueChange = { newValue ->
                            currentPosition = newValue.toInt()
                        },
                        onValueChangeFinished = {
                            MusicPlayerManager.seekTo(currentPosition)
                        },
                        valueRange = 0f..duration.toFloat().coerceAtLeast(1f),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Time display
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatTime(currentPosition),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = formatTime(duration),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Playback controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Previous button
                    IconButton(
                        onClick = { MusicPlayerManager.playPrevious() },
                        modifier = Modifier.size(64.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous",
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    // Play/Pause button
                    IconButton(
                        onClick = { MusicPlayerManager.togglePlayPause() },
                        modifier = Modifier
                            .size(80.dp)
                            .background(
                                androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(48.dp),
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    // Next button
                    IconButton(
                        onClick = { MusicPlayerManager.playNext() },
                        modifier = Modifier.size(64.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next",
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Stop button
                Button(
                    onClick = {
                        MusicPlayerManager.stopAndRelease()
                        MusicPlayerManager.clearCurrentTrack()
                        navController.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Stop Playback")
                }

                // Playlist info
                val playlist = MusicPlayerManager.currentPlaylist.value
                val currentIndex = MusicPlayerManager.currentTrackIndex.value
                if (playlist.size > 1) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Track ${currentIndex + 1} of ${playlist.size}",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        BottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// Helper function to format time in mm:ss
fun formatTime(milliseconds: Int): String {
    val totalSeconds = milliseconds / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "${minutes}:${seconds.toString().padStart(2, '0')}"
}

@Composable
fun MovieItem(
    movie: Movie,
    modifier: Modifier = Modifier,
    onMovieClick: (Movie) -> Unit = {}
) {
    Column(
        modifier = modifier
            .width(150.dp)
            .padding(8.dp)
            .clickable { onMovieClick(movie) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val imageUrl = "https://image.tmdb.org/t/p/w500${movie.poster_path}"
        Image(
            painter = rememberAsyncImagePainter(imageUrl),
            contentDescription = "Poster for ${movie.title}",
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f),
            contentScale = ContentScale.Crop
        )

        Text(
            text = movie.title,
            modifier = Modifier.padding(top = 8.dp),
            maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )

        movie.release_date?.let { releaseDate ->
            Text(
                text = "Release: $releaseDate",
                modifier = Modifier.padding(top = 4.dp),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MovieItemGrid(
    movie: Movie,
    modifier: Modifier = Modifier,
    onMovieClick: (Movie) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable { onMovieClick(movie) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val imageUrl = "https://image.tmdb.org/t/p/w500${movie.poster_path}"
        Image(
            painter = rememberAsyncImagePainter(imageUrl),
            contentDescription = "Poster for ${movie.title}",
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f),
            contentScale = ContentScale.Crop
        )

        Text(
            text = movie.title,
            modifier = Modifier.padding(top = 4.dp),
            maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            fontSize = 12.sp
        )
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search movies...") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {}),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFF81C784),   // mai închis când nu e selectat
                focusedContainerColor = Color(0xFF81C784),     // mai închis când e selectat
                unfocusedBorderColor = Color(0xFF4F8D52),      // bordura mai închisă
                focusedBorderColor = Color(0xFF4F8D52),
                unfocusedTextColor = Color.Black,
                focusedTextColor = Color.Black,
                unfocusedPlaceholderColor = Color.DarkGray,
                focusedPlaceholderColor = Color.DarkGray
            )
        )
    }
}

@Composable
fun BottomNavigationBar(
    navController: androidx.navigation.NavHostController,
    modifier: Modifier = Modifier
) {
    // Înălțimea barei de navigare a sistemului (butoanele Home/Back sau gesture bar)
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF4F8D52))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Button(
                onClick = { navController.navigate("main") { popUpTo("main") { inclusive = true } } },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp),
                shape = RoundedCornerShape(0.dp),
                contentPadding = PaddingValues(4.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(imageVector = Icons.Filled.Home, contentDescription = "Home", modifier = Modifier.size(24.dp))
                    Text("Home", fontSize = 10.sp)
                }
            }

            Button(
                onClick = { navController.navigate("search") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp),
                shape = RoundedCornerShape(0.dp),
                contentPadding = PaddingValues(4.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(imageVector = Icons.Filled.Search, contentDescription = "Search", modifier = Modifier.size(24.dp))
                    Text("Search", fontSize = 10.sp)
                }
            }

            Button(
                onClick = { navController.navigate("music") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp),
                shape = RoundedCornerShape(0.dp),
                contentPadding = PaddingValues(4.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(imageVector = Icons.Filled.MusicNote, contentDescription = "Music", modifier = Modifier.size(24.dp))
                    Text("Music", fontSize = 10.sp)
                }
            }

            Button(
                onClick = { navController.navigate("watched_movies") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp),
                shape = RoundedCornerShape(0.dp),
                contentPadding = PaddingValues(4.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(imageVector = Icons.Filled.List, contentDescription = "List", modifier = Modifier.size(24.dp))
                    Text("List", fontSize = 10.sp)
                }
            }

            Button(
                onClick = { navController.navigate("account") },
                modifier = Modifier.weight(1f).fillMaxHeight(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp),
                shape = RoundedCornerShape(0.dp),
                contentPadding = PaddingValues(4.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(imageVector = Icons.Filled.Person, contentDescription = "Account", modifier = Modifier.size(24.dp))
                    Text("Account", fontSize = 10.sp)
                }
            }
        }

        // Spațiu alb colorat care umple zona barei de sistem (butoane sau gesture bar)
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(navBarInset)
        )
    }
}

@Composable
fun FilterButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected)
                Color(0xFF2E6B31)   // verde închis = selectat/activ
            else
                Color(0xFFB9DFB9),  // verde foarte deschis = neselectat
            contentColor = if (isSelected)
                Color.White
            else
                Color(0xFF2E6B31)   // text verde închis pe fundal deschis
        ),
        modifier = modifier
    ) {
        Text(text, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
fun MainScreen(navController: androidx.navigation.NavHostController) {

    val popularMovies = remember { mutableStateListOf<Movie>() }
    val topRatedMovies = remember { mutableStateListOf<Movie>() }
    val trendingMovies = remember { mutableStateListOf<Movie>() }
    val movies2025 = remember { mutableStateListOf<Movie>() }
    val recommendedMovies = remember { mutableStateListOf<Movie>() }
    val isLoadingRecommendations = remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val currentYear = remember { java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) }

    // Check for completed movies
    val completedMovies = remember {
        derivedStateOf {
            WatchedMoviesManager.getMoviesByStatus(WatchStatus.COMPLETED)
        }
    }

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val popularResponse = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getPopularMovies(TMDB_API_KEY)
                }
                popularMovies.clear()
                popularMovies.addAll(popularResponse.results)

                val topRatedResponse = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getTopRatedMovies(TMDB_API_KEY)
                }
                topRatedMovies.clear()
                topRatedMovies.addAll(topRatedResponse.results)

                val trendingResponse = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getTrendingMovies(TMDB_API_KEY)
                }
                trendingMovies.clear()
                trendingMovies.addAll(trendingResponse.results)

                val allMovies =
                    popularResponse.results + topRatedResponse.results + trendingResponse.results
                movies2025.clear()
                movies2025.addAll(allMovies.filter { movie ->
                    movie.release_date?.startsWith(currentYear.toString()) == true
                })

            } catch (e: Exception) {
                Log.e("MovieApp", "Network error: ${e.message}", e)
            }
        }
    }


    // Fetch recommendations ONLY when needed
    val context = LocalContext.current

// La prima intrare pe ecran, afișează recomandări shuffled din cache
    LaunchedEffect(Unit) {
        val completed = completedMovies.value
        if (completed.isNotEmpty()) {
            val shuffled = RecommendationCache.getShuffledRecommendations()
            if (shuffled.isNotEmpty()) {
                recommendedMovies.clear()
                recommendedMovies.addAll(shuffled)
            }
        }
    }

// Fetch de la Gemini doar dacă e necesar (la 3 zile sau la schimbare)
    LaunchedEffect(completedMovies.value.size) {
        val completed = completedMovies.value
        if (completed.isEmpty()) {
            recommendedMovies.clear()
            return@LaunchedEffect
        }

        val completedIds = completed.map { it.movie.id }.toSet()

        // Dacă cache-ul e valid, shuffle și afișează — fără API call
        if (RecommendationCache.hasCacheFor(completedIds)) {
            val shuffled = RecommendationCache.getShuffledRecommendations()
            recommendedMovies.clear()
            recommendedMovies.addAll(shuffled)
            Log.d("MovieApp", "Using cached recommendations (shuffled)")
            // Verifică totuși dacă au trecut 3 zile, și dacă da, fetch în background
            if (!RecommendationCache.shouldFetch(completedIds)) return@LaunchedEffect
        }

        if (!RecommendationCache.shouldFetch(completedIds)) return@LaunchedEffect

        isLoadingRecommendations.value = true
        RecommendationCache.setFetching(true)

        scope.launch {
            try {
                val movieTitles = completed.map { it.movie.title }
                val recommendedTitles = withContext(Dispatchers.IO) {
                    GeminiHelper.getRecommendations(movieTitles)
                }
                val foundMovies = mutableListOf<Movie>()
                for (title in recommendedTitles) {
                    try {
                        val searchResponse = withContext(Dispatchers.IO) {
                            RetrofitInstance.api.searchMovies(TMDB_API_KEY, title)
                        }
                        searchResponse.results.firstOrNull()?.let { movie ->
                            if (!completed.any { it.movie.id == movie.id }) {
                                foundMovies.add(movie)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("MovieApp", "Error searching movie '$title': ${e.message}", e)
                    }
                }
                // Salvează în SharedPreferences (persistă între sesiuni)
                RecommendationCache.saveRecommendations(context, completedIds, foundMovies)
                recommendedMovies.clear()
                recommendedMovies.addAll(foundMovies.shuffled().take(5))
            } catch (e: Exception) {
                Log.e("MovieApp", "Error: ${e.message}", e)
            } finally {
                isLoadingRecommendations.value = false
                RecommendationCache.setFetching(false)
            }
        }
    }




        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .background(Color(0xFFB4D390))
                    .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
            ) {
                // --- Recommended Movies Section (only if completed movies exist) ---
                if (completedMovies.value.isNotEmpty()) {
                    Text(
                        text = "Recommended Movies",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall
                    )

                    Text(
                        text = "Based on your completed movies",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )

                    if (isLoadingRecommendations.value) {
                        Text(
                            text = "Getting personalized recommendations...",
                            modifier = Modifier.padding(16.dp)
                        )
                    } else if (recommendedMovies.isEmpty()) {
                        Text(
                            text = "No recommendations available yet",
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp)
                        ) {
                            items(recommendedMovies) { movie ->
                                MovieItem(movie = movie, onMovieClick = { selectedMovie ->
                                    navController.navigate("movie_detail/${selectedMovie.id}")
                                })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // --- Trending Movies Section ---
                Button(
                    onClick = { navController.navigate("trending_grid") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Color(0xFF4F8D52))
                ) {
                    Text("Trending Movies")
                }

                if (trendingMovies.isEmpty()) {
                    Text(text = "Loading trending movies...", modifier = Modifier.padding(16.dp))
                } else {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    ) {
                        items(trendingMovies) { movie ->
                            MovieItem(movie = movie, onMovieClick = { selectedMovie ->
                                navController.navigate("movie_detail/${selectedMovie.id}")
                            })
                        }
                    }
                }



                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { navController.navigate("grid") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Color(0xFF4F8D52))
                ) {
                    Text("Upcoming Movies")
                }

                if (popularMovies.isEmpty()) {
                    Text(text = "Loading popular movies...", modifier = Modifier.padding(16.dp))
                } else {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    ) {
                        items(popularMovies) { movie ->
                            MovieItem(movie = movie, onMovieClick = { selectedMovie ->
                                navController.navigate("movie_detail/${selectedMovie.id}")
                            })
                        }
                    }
                }



                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { navController.navigate("top_rated") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Color(0xFF4F8D52))
                ) {
                    Text("Top Rated Movies")
                }

                if (topRatedMovies.isEmpty()) {
                    Text(text = "Loading top rated movies...", modifier = Modifier.padding(16.dp))
                } else {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    ) {
                        items(topRatedMovies) { movie ->
                            MovieItem(movie = movie, onMovieClick = { selectedMovie ->
                                navController.navigate("movie_detail/${selectedMovie.id}")
                            })
                        }
                    }
                }



                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { navController.navigate("movies_2025_grid") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Color(0xFF4F8D52))
                ) {
                    Text("$currentYear Movies")
                }

                if (movies2025.isEmpty()) {
                    Text(text = "No 2025 movies found yet", modifier = Modifier.padding(16.dp))
                } else {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    ) {
                        items(movies2025) { movie ->
                            MovieItem(movie = movie, onMovieClick = { selectedMovie ->
                                navController.navigate("movie_detail/${selectedMovie.id}")
                            })
                        }
                    }
                }


            }

            BottomNavigationBar(
                navController = navController,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

}

@Composable
fun Surface(modifier: Modifier, color: Color) {
    TODO("Not yet implemented")
}

@Composable
fun WatchedMoviesScreen(navController: androidx.navigation.NavHostController) {
    val watchedMovies = remember { WatchedMoviesManager.watchedMovies }
    val showAddDialog = remember { mutableStateOf(false) }
    val selectedFilter = remember { mutableStateOf<WatchStatus?>(null) }

    val currentWatchedMovies by remember {
        derivedStateOf {
            if (selectedFilter.value == null) {
                watchedMovies.toList()
            } else {
                watchedMovies.filter { it.status == selectedFilter.value }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFA4C57E))
                .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
        ) {
            Text(
                text = "My List",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                textAlign = TextAlign.Center,
                style = androidx.compose.material3.MaterialTheme.typography.headlineLarge
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterButton(
                    text = "All",
                    isSelected = selectedFilter.value == null,
                    onClick = { selectedFilter.value = null }
                )

                WatchStatus.values().forEach { status ->
                    FilterButton(
                        text = status.name.replace("_", " ").lowercase()
                            .replaceFirstChar { it.uppercase() },
                        isSelected = selectedFilter.value == status,
                        onClick = { selectedFilter.value = status }
                    )
                }
            }

            Button(
                onClick = { showAddDialog.value = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text("Add Movie to Watched List")
            }

            if (currentWatchedMovies.isEmpty()) {

                Text(
                    text = "No movies in your watched list yet",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(currentWatchedMovies) { movie ->
                        // Stare locala pentru dropdown
                        var showStatusMenu by remember { mutableStateOf(false) }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                                    colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFD0EED0)  // verde foarte pal — diferit de fundal dar nu agresiv
                                    )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Poza filmului
                                val imageUrl = "https://image.tmdb.org/t/p/w200${movie.movie.poster_path}"
                                Image(
                                    painter = rememberAsyncImagePainter(imageUrl),
                                    contentDescription = "Poster for ${movie.movie.title}",
                                    modifier = Modifier
                                        .size(60.dp)
                                        .aspectRatio(2f / 3f),
                                    contentScale = ContentScale.Crop
                                )

                                // Titlu + data
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 16.dp)
                                ) {
                                    Text(
                                        text = movie.movie.title,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    movie.movie.release_date?.let { releaseDate ->
                                        Text(
                                            text = "Released: $releaseDate",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Buton status cu dropdown
                                    Box {
                                        OutlinedButton(
                                            onClick = { showStatusMenu = true },
                                            modifier = Modifier.height(32.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = Color(0xFF2E6B31)
                                            ),
                                            border = BorderStroke(1.dp, Color(0xFF4F8D52))
                                        ) {
                                            Text(
                                                text = movie.status.name
                                                    .replace("_", " ")
                                                    .lowercase()
                                                    .replaceFirstChar { it.uppercase() },
                                                fontSize = 11.sp
                                            )
                                            Icon(
                                                imageVector = Icons.Default.ArrowDropDown,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        DropdownMenu(
                                            expanded = showStatusMenu,
                                            onDismissRequest = { showStatusMenu = false }
                                        ) {
                                            val context = LocalContext.current
                                            WatchStatus.values().forEach { status ->
                                                DropdownMenuItem(

                                                    text = {
                                                        Text(
                                                            text = status.name
                                                                .replace("_", " ")
                                                                .lowercase()
                                                                .replaceFirstChar { it.uppercase() }
                                                        )
                                                    },
                                                    onClick = {
                                                        WatchedMoviesManager.updateMovieStatus(context, movie.movie, status)
                                                        showStatusMenu = false
                                                    },
                                                    leadingIcon = {
                                                        if (movie.status == status) {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary
                                                            )
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                                val context = LocalContext.current
                                // Buton stergere
                                Button(
                                    onClick = { WatchedMoviesManager.removeFromWatchedList(context, movie) },
                                    modifier = Modifier.height(36.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFFCDD2),  // roșu foarte pal
                                        contentColor = Color(0xFFB71C1C))
                                ) {
                                    Text("×", fontSize = 18.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        BottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showAddDialog.value) {
        AlertDialog(
            onDismissRequest = { showAddDialog.value = false },
            title = { Text("Add Watched Movie") },
            text = {
                Text("To add movies to your watched list, go to any movie's details screen and click 'Add to Watched List'.")
            },
            confirmButton = {
                Button(onClick = { showAddDialog.value = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun StatCard(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF4F8D52))
            .border(1.dp, Color(0xFF2E6B31), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}
@Composable
fun AccountScreen(navController: androidx.navigation.NavHostController) {
    val watchedMovies = WatchedMoviesManager.watchedMovies
    val playlists = PlaylistManager.playlists
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app_data", Context.MODE_PRIVATE)

    // Statistici calculate
    val totalMovies = watchedMovies.size
    val completedMovies = watchedMovies.count { it.status == WatchStatus.COMPLETED }
    val watchingMovies = watchedMovies.count { it.status == WatchStatus.WATCHING }
    val planToWatch = watchedMovies.count { it.status == WatchStatus.PLAN_TO_WATCH }
    val totalTracks = playlists.sumOf { it.tracks.size }
    val totalPlaylists = playlists.size
    val favoriteGenres = WatchedMoviesManager.getFavoriteGenres()

    // Stare pentru nume
    var profileName by remember {
        mutableStateOf(prefs.getString("profile_name", "My Profile") ?: "My Profile")
    }
    var showEditSheet by remember { mutableStateOf(false) }
    var editNameText by remember { mutableStateOf("") }

    // ── POZA DE PROFIL ──
    // Încarcă URI-ul salvat din SharedPreferences (null = nu a ales nicio poză)
    var profilePictureUri by remember {
        mutableStateOf(
            prefs.getString("profile_picture_uri", null)?.let { Uri.parse(it) }
        )
    }

    // Lansator pentru photo picker — se apelează când utilizatorul apasă pe avatar
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            // Acordă permisiune persistentă ca URI-ul să fie accesibil și după repornire
            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            profilePictureUri = uri
            prefs.edit { putString("profile_picture_uri", uri.toString()) }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF9FC277))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
        ) {
            // ── Avatar + Nume + Icon Creion ──
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    // Poza de profil sau placeholder
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF81C784))
                            .clickable {
                                photoPickerLauncher.launch(
                                    androidx.activity.result.PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (profilePictureUri != null) {
                            Image(
                                painter = rememberAsyncImagePainter(profilePictureUri),
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text("👤", fontSize = 36.sp)
                        }
                    }

                    // Iconița mică de cameră în colțul dreapta-jos al avatarului
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📷", fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Rând cu numele și iconul de creion — neschimbat
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = profileName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit name",
                        tint = Color.Gray,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 20.dp)
                            .size(20.dp)
                            .clickable {
                                editNameText = profileName
                                showEditSheet = true
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Statistici filme
            Text(
                text = "🎬 Movies",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard("Total", totalMovies.toString())
                StatCard("Completed", completedMovies.toString())
                StatCard("Watching", watchingMovies.toString())
                StatCard("Planned", planToWatch.toString())
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Statistici muzica
            Text(
                text = "🎵 Music",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard("Playlists", totalPlaylists.toString())
                StatCard("Tracks", totalTracks.toString())
            }
            // Genuri favorite


            if (favoriteGenres.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "🎭 The Most Viewed Genres",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                favoriteGenres.forEachIndexed { index, (genre, count) ->
                    val maxCount = favoriteGenres.first().second.toFloat()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Locul (1., 2., etc.)
                        Text(
                            text = "${index + 1}.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(28.dp),
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Numele genului
                        Text(
                            text = genre,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.width(100.dp)
                        )

                        // Bara de progres
                        LinearProgressIndicator(
                            progress = count / maxCount,
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer
                        )

                        // Numarul de filme
                        Text(
                            text = "$count ${if (count == 1) "film" else "filme"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            modifier = Modifier
                                .width(60.dp)
                                .padding(start = 8.dp)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "🎭 Favorite Genres",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "Mark movies as Completed to see your favorite genres.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        // Bottom Sheet pentru editare nume
        if (showEditSheet) {
            // Fundal semi-transparent care inchide sheet-ul la tap
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .clickable { showEditSheet = false }
            )

            // Sheet-ul propriu-zis
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)  // ← adaugă padding lateral
                    .align(Alignment.Center)       // ← schimbă din BottomCenter în Center
                    .clickable { /* consuma click-ul ca sa nu se inchida */ },
                shape = RoundedCornerShape(24.dp)  // ← colțuri rotunjite pe toate părțile
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    // Header cu titlu si buton X
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Edit Profile Name",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { showEditSheet = false }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancel"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Camp de editare
                    OutlinedTextField(
                        value = editNameText,
                        onValueChange = { editNameText = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            if (editNameText.isNotBlank()) {
                                profileName = editNameText.trim()
                                context.getSharedPreferences("app_data", Context.MODE_PRIVATE)
                                    .edit().putString("profile_name", profileName).apply()
                                showEditSheet = false
                            }
                        })
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Buton Salveaza
                    Button(
                        onClick = {
                            if (editNameText.isNotBlank()) {
                                profileName = editNameText.trim()
                                context.getSharedPreferences("app_data", Context.MODE_PRIVATE)
                                    .edit().putString("profile_name", profileName).apply()
                                showEditSheet = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = editNameText.isNotBlank()
                    ) {
                        Text("Save")
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        BottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

}

@Composable
fun GridScreen(navController: androidx.navigation.NavHostController) {
    val movies = remember { mutableStateListOf<Movie>() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getPopularMovies(TMDB_API_KEY)
                }
                movies.clear()
                movies.addAll(response.results)
            } catch (e: Exception) {
                Log.e("MovieApp", "Grid network error: ${e.message}", e)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF80D784))
                .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
        ) {


            if (movies.isEmpty()) {
                Text(text = "Loading movies...", modifier = Modifier.padding(16.dp))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(movies) { movie ->
                        MovieItemGrid(
                            movie = movie,
                            onMovieClick = { selectedMovie ->
                                navController.navigate("movie_detail/${selectedMovie.id}")
                            }
                        )
                    }
                }
            }
        }

        BottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun TopRatedScreen(navController: androidx.navigation.NavHostController) {
    val movies = remember { mutableStateListOf<Movie>() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getTopRatedMovies(TMDB_API_KEY)
                }
                movies.clear()
                movies.addAll(response.results)
            } catch (e: Exception) {
                Log.e("MovieApp", "Top rated network error: ${e.message}", e)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFA5D6A7))
                .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
        ) {


            if (movies.isEmpty()) {
                Text(text = "Loading top rated movies...", modifier = Modifier.padding(16.dp))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(movies) { movie ->
                        MovieItemGrid(
                            movie = movie,
                            onMovieClick = { selectedMovie ->
                                navController.navigate("movie_detail/${selectedMovie.id}")
                            }
                        )
                    }
                }
            }
        }

        BottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun TrendingGridScreen(navController: androidx.navigation.NavHostController) {
    val movies = remember { mutableStateListOf<Movie>() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getTrendingMovies(TMDB_API_KEY)
                }
                movies.clear()
                movies.addAll(response.results)
            } catch (e: Exception) {
                Log.e("MovieApp", "Trending network error: ${e.message}", e)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFA5D6A7))
                .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
        ) {


            if (movies.isEmpty()) {
                Text(text = "Loading trending movies...", modifier = Modifier.padding(16.dp))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(movies) { movie ->
                        MovieItemGrid(
                            movie = movie,
                            onMovieClick = { selectedMovie ->
                                navController.navigate("movie_detail/${selectedMovie.id}")
                            }
                        )
                    }
                }
            }
        }

        BottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun Movies2025GridScreen(navController: androidx.navigation.NavHostController) {
    val movies = remember { mutableStateListOf<Movie>() }
    val scope = rememberCoroutineScope()
    val currentYear = remember { java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) }
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val popularResponse = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getPopularMovies(TMDB_API_KEY)
                }
                val topRatedResponse = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getTopRatedMovies(TMDB_API_KEY)
                }
                val trendingResponse = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getTrendingMovies(TMDB_API_KEY)
                }

                val allMovies = popularResponse.results + topRatedResponse.results + trendingResponse.results
                val filteredMovies = allMovies.filter { movie ->
                    movie.release_date?.startsWith(currentYear.toString()) == true
                }

                movies.clear()
                movies.addAll(filteredMovies)
            } catch (e: Exception) {
                Log.e("MovieApp", "2025 movies network error: ${e.message}", e)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFA5D6A7))
                .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
        ) {


            if (movies.isEmpty()) {
                Text(text = "No $currentYear movies found yet", modifier = Modifier.padding(16.dp))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(movies) { movie ->
                        MovieItemGrid(
                            movie = movie,
                            onMovieClick = { selectedMovie ->
                                navController.navigate("movie_detail/${selectedMovie.id}")
                            }
                        )
                    }
                }
            }
        }

        BottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun SearchScreen(navController: androidx.navigation.NavHostController) {
    val allMovies = remember { mutableStateListOf<Movie>() }
    val filteredMovies = remember { mutableStateListOf<Movie>() }
    val searchQuery = remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val currentYear = remember { java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) }
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val popularResponse1 = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getPopularMovies(TMDB_API_KEY, 1)
                }
                val popularResponse2 = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getPopularMovies(TMDB_API_KEY, 2)
                }
                val topRatedResponse1 = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getTopRatedMovies(TMDB_API_KEY, 1)
                }
                val topRatedResponse2 = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getTopRatedMovies(TMDB_API_KEY, 2)
                }
                val trendingResponse1 = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getTrendingMovies(TMDB_API_KEY, 1)
                }
                val trendingResponse2 = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getTrendingMovies(TMDB_API_KEY, 2)
                }

                val combinedMovies = popularResponse1.results + popularResponse2.results +
                        topRatedResponse1.results + topRatedResponse2.results +
                        trendingResponse1.results + trendingResponse2.results

                val moviesFiltered = combinedMovies.filter { movie ->
                    movie.release_date?.let { releaseDate ->
                        if (releaseDate.length >= 4) {
                            val year = releaseDate.substring(0, 4).toIntOrNull()
                            year in 2000..currentYear
                        } else false
                    } ?: false
                }

                // Înlocuiește movies2000to2025 cu moviesFiltered
                allMovies.clear()
                allMovies.addAll(moviesFiltered)      // ← nu mai movies2000to2025
                filteredMovies.clear()
                filteredMovies.addAll(moviesFiltered) // ← nu mai movies2000to2025
            } catch (e: Exception) {
                Log.e("MovieApp", "Search screen network error: ${e.message}", e)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFA5D6A7))
                .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
        ) {
            SearchBar(
                query = searchQuery.value,
                onQueryChange = { newQuery ->
                    searchQuery.value = newQuery
                    if (newQuery.isEmpty()) {
                        filteredMovies.clear()
                        filteredMovies.addAll(allMovies)
                    } else {
                        val filtered = allMovies.filter { movie ->
                            movie.title.contains(newQuery, ignoreCase = true)
                        }
                        filteredMovies.clear()
                        filteredMovies.addAll(filtered)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )



            if (filteredMovies.isEmpty()) {
                if (searchQuery.value.isNotEmpty()) {
                    Text(
                        text = "No movies found for '${searchQuery.value}'",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(text = "Loading movies...", modifier = Modifier.padding(16.dp))
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredMovies) { movie ->
                        MovieItemGrid(
                            movie = movie,
                            onMovieClick = { selectedMovie ->
                                navController.navigate("movie_detail/${selectedMovie.id}")
                            }
                        )
                    }
                }
            }
        }

        BottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun MovieDetailScreen(navController: androidx.navigation.NavHostController, movieId: Int) {
    val movie = remember { mutableStateOf<Movie?>(null) }
    val credits = remember { mutableStateOf<CreditsResponse?>(null) }
    val providers = remember { mutableStateOf<CountryProviders?>(null) }
    val isLoading = remember { mutableStateOf(true) }
    val showStatusDialog = remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(movieId) {
        scope.launch {
            try {
                val detailedMovie = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getMovieDetails(movieId, TMDB_API_KEY)
                }
                movie.value = detailedMovie

                val creditsResponse = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getMovieCredits(movieId, TMDB_API_KEY)
                }
                credits.value = creditsResponse

                try {
                    val providersResponse = withContext(Dispatchers.IO) {
                        RetrofitInstance.api.getWatchProviders(movieId, TMDB_API_KEY)
                    }
                    // Încearcă RO, dacă nu există încearcă US
                    providers.value = providersResponse.results["RO"]
                        ?: providersResponse.results["US"]
                } catch (e: Exception) {
                    Log.e("MovieApp", "No providers found: ${e.message}")
                }

            } catch (e: Exception) {
                Log.e("MovieApp", "Error fetching movie details: ${e.message}", e)
            } finally {
                isLoading.value = false
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFA5D6A7))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
        ) {


            if (isLoading.value) {
                Text("Loading movie details...", modifier = Modifier.padding(16.dp))
            } else if (movie.value == null) {
                Text("Error loading movie details", modifier = Modifier.padding(16.dp))
            } else {
                val currentMovie = movie.value!!
                val existingWatchedMovie = WatchedMoviesManager.watchedMovies.find { it.movie.id == currentMovie.id }

                // ── Poster (neschimbat) ──
                val imageUrl = "https://image.tmdb.org/t/p/w500${currentMovie.poster_path}"
                Image(
                    painter = rememberAsyncImagePainter(imageUrl),
                    contentDescription = "Poster for ${currentMovie.title}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f / 3f),
                    contentScale = ContentScale.Crop
                )

                // ── Titlu + Buton Add (în paralel) ──
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = currentMovie.title,
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )

                    if (existingWatchedMovie != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "In list",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = existingWatchedMovie.status.name
                                    .replace("_", " ").lowercase()
                                    .replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Button(onClick = { showStatusDialog.value = true }) {
                            Text("+ Add")
                        }
                    }
                }

                // ── Rating cu simbol ⭐ ──
                currentMovie.vote_average?.let { rating ->
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rating: ",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "${String.format("%.1f", rating)}/10",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        currentMovie.vote_count?.let { voteCount ->
                            Text(
                                text = " ($voteCount votes)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "⭐", fontSize = 16.sp)
                    }
                }

                // ── Release Date cu simbol 📅 ──
                currentMovie.release_date?.let { releaseDate ->
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Release Date: $releaseDate",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "📅", fontSize = 16.sp)
                    }
                }

                // ── Runtime cu simbol 🕐 ──
                currentMovie.runtime?.let { runtime ->
                    val hours = runtime / 60
                    val minutes = runtime % 60
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Runtime: ${hours}h ${minutes}m",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "🕐", fontSize = 16.sp)
                    }
                }

                // ── Genres (neschimbat) ──
                currentMovie.genres?.takeIf { it.isNotEmpty() }?.let { genres ->
                    Text(
                        text = "Genres: ${genres.joinToString(", ") { it.name }}",
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                // ── Overview ──
                currentMovie.overview?.takeIf { it.isNotBlank() }?.let { overview ->
                    Text(
                        text = "Overview",
                        modifier = Modifier.padding(top = 20.dp, bottom = 6.dp),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = overview,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // ── Where to Watch (doar dacă există date reale din TMDB) ──
                val providerData = providers.value
                val hasProviders = providerData != null &&
                        (!providerData.flatrate.isNullOrEmpty() ||
                                !providerData.buy.isNullOrEmpty() ||
                                !providerData.rent.isNullOrEmpty())

                if (hasProviders) {
                    Text(
                        text = "Where to Watch",
                        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    providerData!!.flatrate?.takeIf { it.isNotEmpty() }?.let { list ->
                        Text(
                            text = "Streaming",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            items(list) { provider ->
                                ProviderLogo(provider)
                            }
                        }
                    }

                    providerData.rent?.takeIf { it.isNotEmpty() }?.let { list ->
                        Text(
                            text = "Rent",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            items(list) { provider ->
                                ProviderLogo(provider)
                            }
                        }
                    }

                    providerData.buy?.takeIf { it.isNotEmpty() }?.let { list ->
                        Text(
                            text = "Buy",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            items(list) { provider ->
                                ProviderLogo(provider)
                            }
                        }
                    }
                }

                // ── Cast (actori) ──
                val castList = credits.value?.cast?.take(10)
                if (!castList.isNullOrEmpty()) {
                    Text(
                        text = "Cast",
                        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(castList) { member ->
                            CastCard(member)
                        }
                    }
                }

                // ── Producători (crew cu job Director / Producer) ──
                val crewList = credits.value?.crew
                    ?.filter { it.job == "Director" || it.job == "Producer" || it.job == "Executive Producer" }
                    ?.distinctBy { it.id }
                    ?.take(8)

                if (!crewList.isNullOrEmpty()) {
                    Text(
                        text = "Crew",
                        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(crewList) { member ->
                            CrewCard(member)
                        }
                    }
                }
            }
        }

        BottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Dialog pentru adăugare în listă
    if (showStatusDialog.value && movie.value != null) {
        val context = LocalContext.current
        AlertDialog(
            onDismissRequest = { showStatusDialog.value = false },
            title = { Text("Choose Status") },
            text = {
                Column {
                    WatchStatus.values().forEach { status ->
                        Button(
                            onClick = {
                                WatchedMoviesManager.addToWatchedList(context, movie.value!!, status)
                                showStatusDialog.value = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(
                                status.name.replace("_", " ").lowercase()
                                    .replaceFirstChar { it.uppercase() }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showStatusDialog.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ── Composable helper: logo provider ──
@Composable
fun ProviderLogo(provider: Provider) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(64.dp)
    ) {
        Image(
            painter = rememberAsyncImagePainter("https://image.tmdb.org/t/p/w92${provider.logo_path}"),
            contentDescription = provider.provider_name,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Text(
            text = provider.provider_name,
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

// ── Composable helper: card actor ──
@Composable
fun CastCard(member: CastMember) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(80.dp)
    ) {
        if (member.profile_path != null) {
            Image(
                painter = rememberAsyncImagePainter("https://image.tmdb.org/t/p/w185${member.profile_path}"),
                contentDescription = member.name,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White)
            }
        }
        Text(
            text = member.name,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = member.character,
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            color = Color.Gray,
            maxLines = 2
        )
    }
}

// ── Composable helper: card crew ──
@Composable
fun CrewCard(member: CrewMember) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(80.dp)
    ) {
        if (member.profile_path != null) {
            Image(
                painter = rememberAsyncImagePainter("https://image.tmdb.org/t/p/w185${member.profile_path}"),
                contentDescription = member.name,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White)
            }
        }
        Text(
            text = member.name,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = member.job,
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            color = Color.Gray,
            maxLines = 1
        )
    }
}

// MUSIC SCREENS

@Composable
fun MusicScreen(navController: androidx.navigation.NavHostController) {
    val popularTracks = remember { mutableStateListOf<Track>() }
    val trendingTracks = remember { mutableStateListOf<Track>() }
    val newReleases = remember { mutableStateListOf<Album>() }
    val recommendedTracks = remember { mutableStateListOf<Track>() }
    val isLoading = remember { mutableStateOf(true) }
    val isLoadingRecommendations = remember { mutableStateOf(false) }
    val errorMessage = remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current  // <-- ADĂUGAT

    val showPlaylistDialog = remember { mutableStateOf(false) }
    val selectedTrack = remember { mutableStateOf<Track?>(null) }

    // Colectează toate track-urile din toate playlist-urile
    val allPlaylistTracks by remember {
        derivedStateOf {
            PlaylistManager.playlists.flatMap { it.tracks }.distinctBy { it.id }
        }
    }

    // Încarcă datele de muzică
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val popularResponse = withContext(Dispatchers.IO) {
                    JamendoRetrofitInstance.api.getPopularTracks("8bc3e774")
                }
                popularTracks.clear()
                popularTracks.addAll(popularResponse.results)

                val trendingResponse = withContext(Dispatchers.IO) {
                    JamendoRetrofitInstance.api.getTrendingTracks("8bc3e774")
                }
                trendingTracks.clear()
                trendingTracks.addAll(trendingResponse.results)

                val newReleasesResponse = withContext(Dispatchers.IO) {
                    JamendoRetrofitInstance.api.getNewReleases("8bc3e774")
                }
                newReleases.clear()
                newReleases.addAll(newReleasesResponse.results)

                isLoading.value = false
            } catch (e: Exception) {
                Log.e("MusicApp", "Error loading music: ${e.message}", e)
                errorMessage.value = "Error loading music: ${e.message}"
                isLoading.value = false
            }
        }
    }

    // La fiecare revenire pe ecran, afișează un shuffle diferit din cache
    LaunchedEffect(Unit) {
        if (allPlaylistTracks.isNotEmpty()) {
            val shuffled = MusicRecommendationCache.getShuffledRecommendations()
            if (shuffled.isNotEmpty()) {
                recommendedTracks.clear()
                recommendedTracks.addAll(shuffled)
                Log.d("MusicApp", "Displayed shuffled recommendations on screen entry")
            }
        }
    }

    // Fetch de la Gemini doar dacă e necesar (la 3 zile sau la schimbare playlist)
    LaunchedEffect(allPlaylistTracks.size) {
        val tracks = allPlaylistTracks

        if (tracks.isEmpty()) {
            recommendedTracks.clear()
            return@LaunchedEffect
        }

        val trackIds = tracks.map { it.id }.toSet()

        // Cache valid și nu a expirat — shuffle și afișează fără API call
        if (MusicRecommendationCache.hasCacheFor(trackIds) && !MusicRecommendationCache.shouldFetch(trackIds)) {
            val shuffled = MusicRecommendationCache.getShuffledRecommendations()
            recommendedTracks.clear()
            recommendedTracks.addAll(shuffled)
            Log.d("MusicApp", "Using cached music recommendations (shuffled, no fetch needed)")
            return@LaunchedEffect
        }

        // Nu trebuie fetch (nici cache expirat, nici ids schimbate)
        if (!MusicRecommendationCache.shouldFetch(trackIds)) {
            val shuffled = MusicRecommendationCache.getShuffledRecommendations()
            if (shuffled.isNotEmpty()) {
                recommendedTracks.clear()
                recommendedTracks.addAll(shuffled)
            }
            return@LaunchedEffect
        }

        // Trebuie fetch — apelează Gemini
        isLoadingRecommendations.value = true
        MusicRecommendationCache.setFetching(true)

        scope.launch {
            try {
                val trackNames = tracks.map { it.name }
                val artistNames = tracks.map { it.artist_name }

                val recommendedSongTitles = withContext(Dispatchers.IO) {
                    GeminiHelper.getMusicRecommendations(trackNames, artistNames)
                }

                Log.d("MusicApp", "Gemini recommended ${recommendedSongTitles.size} songs")

                // Caută fiecare melodie recomandată pe Jamendo
                val foundTracks = mutableListOf<Track>()
                for (title in recommendedSongTitles) {
                    try {
                        val searchResponse = withContext(Dispatchers.IO) {
                            JamendoRetrofitInstance.api.searchTracks("8bc3e774", search = title)
                        }
                        searchResponse.results.firstOrNull()?.let { track ->
                            if (!tracks.any { it.id == track.id } && !foundTracks.any { it.id == track.id }) {
                                foundTracks.add(track)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("MusicApp", "Error searching track '$title': ${e.message}", e)
                    }
                }

                // Salvează în SharedPreferences (persistă între sesiuni)
                MusicRecommendationCache.saveRecommendations(context, trackIds, foundTracks)
                recommendedTracks.clear()
                recommendedTracks.addAll(foundTracks.shuffled().take(5))
                Log.d("MusicApp", "Fetched and saved ${foundTracks.size} recommended tracks")

            } catch (e: Exception) {
                Log.e("MusicApp", "Error getting music recommendations: ${e.message}", e)
            } finally {
                isLoadingRecommendations.value = false
                MusicRecommendationCache.setFetching(false)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFA5D6A7))
                .verticalScroll(rememberScrollState())
                .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
        ) {
            Text(
                text = "Music",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                textAlign = TextAlign.Center,
                style = androidx.compose.material3.MaterialTheme.typography.headlineLarge
            )

            Button(
                onClick = { navController.navigate("playlists") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("My Playlists")
            }

            if (isLoading.value) {
                Text(
                    text = "Loading music...",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textAlign = TextAlign.Center
                )
            } else if (errorMessage.value != null) {
                Text(
                    text = errorMessage.value ?: "Unknown error",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textAlign = TextAlign.Center,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.error
                )
            } else {

                // --- Recommended Music Section (doar dacă există track-uri în playlist-uri) ---
                if (allPlaylistTracks.isNotEmpty()) {
                    Text(
                        text = "Recommended Music",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall
                    )

                    Text(
                        text = "Based on your playlists",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )

                    if (isLoadingRecommendations.value) {
                        Text(
                            text = "Getting personalized recommendations...",
                            modifier = Modifier.padding(16.dp)
                        )
                    } else if (recommendedTracks.isEmpty()) {
                        Text(
                            text = "No recommendations available yet",
                            modifier = Modifier.padding(16.dp),
                            color = Color.Gray
                        )
                    } else {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            items(recommendedTracks) { track ->
                                TrackItem(
                                    track = track,
                                    onTrackClick = {
                                        MusicPlayerManager.playTrack(
                                            track,
                                            recommendedTracks,
                                            recommendedTracks.indexOf(track)
                                        )
                                    },
                                    onAddToPlaylist = {
                                        selectedTrack.value = track
                                        showPlaylistDialog.value = true
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // --- Popular Music Section ---
                Text(
                    text = "Popular Music",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = androidx.compose.material3.MaterialTheme.typography.headlineSmall
                )

                if (popularTracks.isEmpty()) {
                    Text(text = "No popular tracks available", modifier = Modifier.padding(16.dp))
                } else {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(popularTracks) { track ->
                            TrackItem(
                                track = track,
                                onTrackClick = {
                                    MusicPlayerManager.playTrack(track, popularTracks, popularTracks.indexOf(track))
                                },
                                onAddToPlaylist = {
                                    selectedTrack.value = track
                                    showPlaylistDialog.value = true
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- Trending Music Section ---
                Text(
                    text = "Trending Music",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = androidx.compose.material3.MaterialTheme.typography.headlineSmall
                )

                if (trendingTracks.isEmpty()) {
                    Text(text = "No trending tracks available", modifier = Modifier.padding(16.dp))
                } else {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(trendingTracks) { track ->
                            TrackItem(
                                track = track,
                                onTrackClick = {
                                    MusicPlayerManager.playTrack(track, trendingTracks, trendingTracks.indexOf(track))
                                },
                                onAddToPlaylist = {
                                    selectedTrack.value = track
                                    showPlaylistDialog.value = true
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- New Releases Section ---
                Text(
                    text = "New Releases",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = androidx.compose.material3.MaterialTheme.typography.headlineSmall
                )

                if (newReleases.isEmpty()) {
                    Text(text = "No new releases available", modifier = Modifier.padding(16.dp))
                } else {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(newReleases) { album ->
                            AlbumItem(album = album)
                        }
                    }
                }
            }
        }

        BottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showPlaylistDialog.value && selectedTrack.value != null) {
        val context = LocalContext.current
        AddToPlaylistDialog(
            track = selectedTrack.value!!,
            onDismiss = {
                showPlaylistDialog.value = false
                selectedTrack.value = null
            },
            onAddToPlaylist = { playlistId ->
                PlaylistManager.addTrackToPlaylist(context, playlistId, selectedTrack.value!!)
                showPlaylistDialog.value = false
                selectedTrack.value = null
            }
        )
    }
}



@Composable
fun TrackItem(
    track: Track,
    modifier: Modifier = Modifier,
    onTrackClick: () -> Unit = {},
    onAddToPlaylist: () -> Unit = {}
) {
    Card(
        modifier = modifier.width(150.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFD0EED0)  // verde pal — diferit de fundal
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val imageUrl = track.image ?: ""
            Image(
                painter = rememberAsyncImagePainter(imageUrl),
                contentDescription = "Cover for ${track.name}",
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onTrackClick() },
                contentScale = ContentScale.Crop
            )

            Text(
                text = track.name,
                modifier = Modifier.padding(top = 4.dp),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = Color(0xFF1B3A1C)  // verde foarte închis, lizibil
            )

            Text(
                text = track.artist_name,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                fontSize = 10.sp,
                color = Color(0xFF4F8D52),
                textAlign = TextAlign.Center
            )

            track.duration?.let { duration ->
                val minutes = duration / 60
                val seconds = duration % 60
                Text(
                    text = "${minutes}:${seconds.toString().padStart(2, '0')}",
                    fontSize = 10.sp,
                    color = Color(0xFF4F8D52)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Play — verde închis, acțiune principală
                IconButton(
                    onClick = onTrackClick,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4F8D52))
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        modifier = Modifier.size(20.dp),
                        tint = Color.White
                    )
                }

                // Add to playlist — verde mediu, acțiune secundară
                Button(
                    onClick = onAddToPlaylist,
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E6B31),
                        contentColor = Color.White
                    )
                ) {
                    Text("+", fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun AlbumItem(
    album: Album,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.width(150.dp)
            .background(Color(0xFFA5D6A7))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val imageUrl = album.image ?: ""
            Image(
                painter = rememberAsyncImagePainter(imageUrl),
                contentDescription = "Cover for ${album.name}",
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Text(
                text = album.name,
                modifier = Modifier.padding(top = 8.dp),
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Text(
                text = album.artist_name,
                modifier = Modifier.padding(top = 4.dp),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            album.releasedate?.let { releaseDate ->
                Text(
                    text = releaseDate,
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun AddToPlaylistDialog(
    track: Track,
    onDismiss: () -> Unit,
    onAddToPlaylist: (String) -> Unit
) {
    val showCreatePlaylist = remember { mutableStateOf(false) }
    val newPlaylistName = remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to Playlist") },
        text = {
            Column {
                Text(
                    text = "Adding: ${track.name}",
                    modifier = Modifier.padding(bottom = 16.dp),
                    fontWeight = FontWeight.Medium
                )

                if (showCreatePlaylist.value) {
                    val context = LocalContext.current
                    OutlinedTextField(
                        value = newPlaylistName.value,
                        onValueChange = { newPlaylistName.value = it },
                        label = { Text("Playlist Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (newPlaylistName.value.isNotBlank()) {
                                    val playlist = PlaylistManager.createPlaylist(context, newPlaylistName.value)
                                    onAddToPlaylist(playlist.id)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Create & Add")
                        }
                        Button(
                            onClick = { showCreatePlaylist.value = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                    }
                } else {
                    Button(
                        onClick = { showCreatePlaylist.value = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Text("+ Create New Playlist")
                    }

                    if (PlaylistManager.playlists.isEmpty()) {
                        Text(
                            text = "No playlists yet. Create one!",
                            modifier = Modifier.padding(8.dp),
                            color = Color.Gray
                        )
                    } else {
                        PlaylistManager.playlists.forEach { playlist ->
                            Button(
                                onClick = { onAddToPlaylist(playlist.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Text("${playlist.name} (${playlist.tracks.size} tracks)")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// PLAYLISTS SCREEN

@Composable
fun PlaylistsScreen(navController: androidx.navigation.NavHostController) {
    val playlists = remember { PlaylistManager.playlists }
    val showCreateDialog = remember { mutableStateOf(false) }
    val newPlaylistName = remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFA5D6A7))
                .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
        ) {
            Text(
                text = "My Playlists",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                textAlign = TextAlign.Center,
                style = androidx.compose.material3.MaterialTheme.typography.headlineLarge
            )

            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text("Back to Music")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { showCreateDialog.value = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text("+ Create New Playlist")
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (playlists.isEmpty()) {
                Text(
                    text = "No playlists yet.\nCreate one to get started!",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    textAlign = TextAlign.Center,
                    color = Color.Gray
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(playlists.toList()) { playlist ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    navController.navigate("playlist_detail/${playlist.id}")
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = playlist.name,
                                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${playlist.tracks.size} tracks",
                                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                }

                                // Play all button
                                if (playlist.tracks.isNotEmpty()) {

                                    IconButton(
                                        onClick = {
                                            MusicPlayerManager.playTrack(
                                                playlist.tracks.first(),
                                                playlist.tracks,
                                                0
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Play All",
                                            tint = androidx.compose.material3.MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                val context = LocalContext.current
                                Button(
                                    onClick = { PlaylistManager.deletePlaylist(context, playlist.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
            }
        }

        BottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showCreateDialog.value) {
        AlertDialog(
            onDismissRequest = { showCreateDialog.value = false },
            title = { Text("Create New Playlist") },
            text = {
                OutlinedTextField(
                    value = newPlaylistName.value,
                    onValueChange = { newPlaylistName.value = it },
                    label = { Text("Playlist Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                val context = LocalContext.current
                Button(
                    onClick = {
                        if (newPlaylistName.value.isNotBlank()) {
                            PlaylistManager.createPlaylist(context, newPlaylistName.value)
                            newPlaylistName.value = ""
                            showCreateDialog.value = false
                        }
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                Button(onClick = { showCreateDialog.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// PLAYLIST DETAIL SCREEN

@Composable
fun PlaylistDetailScreen(
    navController: androidx.navigation.NavHostController,
    playlistId: String
) {
    val playlist = remember { PlaylistManager.playlists.find { it.id == playlistId } }

    Box(modifier = Modifier.fillMaxSize()) {
        if (playlist == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFA5D6A7))
                    .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
            ) {
                Text(
                    text = "Playlist not found",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text("Go Back")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFA5D6A7))
                    .padding(bottom = if (MusicPlayerManager.currentTrack.value != null) 144.dp else 80.dp)
            ) {
                Text(
                    text = playlist.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textAlign = TextAlign.Center,
                    style = androidx.compose.material3.MaterialTheme.typography.headlineLarge
                )

                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4F8D52),
                        contentColor = Color.White
                    )
                ) {
                    Text("Back to Playlists")
                }

                // Play All button
                if (playlist.tracks.isNotEmpty()) {
                    Button(
                        onClick = {
                            MusicPlayerManager.playTrack(playlist.tracks.first(), playlist.tracks, 0)
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E6B31),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play All", modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Play All")
                    }
                }

                Text(
                    text = "${playlist.tracks.size} tracks",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    textAlign = TextAlign.Center,
                    color = Color.Gray
                )

                if (playlist.tracks.isEmpty()) {
                    Text(
                        text = "This playlist is empty.\nGo to Music and add some tracks!",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        items(playlist.tracks.toList()) { track ->
                            val trackIndex = playlist.tracks.indexOf(track)
                            val isCurrentlyPlaying = MusicPlayerManager.currentTrack.value?.id == track.id

                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable {
                                    MusicPlayerManager.playTrack(track, playlist.tracks, trackIndex)
                                },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrentlyPlaying) Color(0xFF4F8D52) else Color(0xFFD0EED0)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${trackIndex + 1}",
                                        modifier = Modifier.width(30.dp),
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrentlyPlaying) Color.White else Color(0xFF4F8D52)
                                    )

                                    // Track image
                                    val imageUrl = track.image ?: ""
                                    Image(
                                        painter = rememberAsyncImagePainter(imageUrl),
                                        contentDescription = "Cover for ${track.name}",
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        contentScale = ContentScale.Crop
                                    )

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 12.dp)
                                    ) {
                                        Text(
                                            text = track.name,
                                            style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isCurrentlyPlaying) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                            color = if (isCurrentlyPlaying)
                                                androidx.compose.material3.MaterialTheme.colorScheme.primary
                                            else
                                                androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = track.artist_name,
                                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                            color = Color.Gray,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                        track.duration?.let { duration ->
                                            val minutes = duration / 60
                                            val seconds = duration % 60
                                            Text(
                                                text = "${minutes}:${seconds.toString().padStart(2, '0')}",
                                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                                color = Color.Gray
                                            )
                                        }
                                    }

                                    // Play/Pause indicator for current track
                                    if (isCurrentlyPlaying) {
                                        Icon(
                                            imageVector = if (MusicPlayerManager.isPlaying.value)
                                                Icons.Default.Pause
                                            else
                                                Icons.Default.PlayArrow,
                                            contentDescription = "Now Playing",
                                            tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    // Remove button
                                    val context = LocalContext.current
                                    IconButton(

                                        onClick = {
                                            PlaylistManager.removeTrackFromPlaylist(context, playlistId, track)
                                        }
                                    ) {
                                        Text(
                                            "×",
                                            fontSize = 20.sp,
                                            color = androidx.compose.material3.MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        BottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    LicientaTheme {
        Text("Preview")
    }
}