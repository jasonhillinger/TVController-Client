package com.example.tvcontroller

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.example.tvcontroller.data.ControllerRepository
import com.example.tvcontroller.data.MovieRepository
import com.example.tvcontroller.data.AudioRepository
import com.example.tvcontroller.data.ScreenRepository
import com.example.tvcontroller.data.ServerSettingsRepository
import com.example.tvcontroller.data.ShutdownRepository
import com.example.tvcontroller.data.TVShowsRepository
import com.example.tvcontroller.ui.theme.TVControllerTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val SERVER_STATUS_POLL_INTERVAL_MS = 3_000L

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ServerSettingsRepository.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            TVControllerTheme {
                TVControllerApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun TVControllerApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.BROWSE) }
    var browseCategory by rememberSaveable { mutableStateOf(BrowseCategory.MOVIES) }
    var skipSeconds by rememberSaveable { mutableStateOf(10) }
    var browseServerHealthy by remember { mutableStateOf<Boolean?>(null) }
    var movieList by remember { mutableStateOf<List<String>?>(null) }
    var movieListError by remember { mutableStateOf<String?>(null) }
    var selectedMovie by remember { mutableStateOf<String?>(null) }
    var tvShowsList by remember { mutableStateOf<List<String>?>(null) }
    var tvShowsListError by remember { mutableStateOf<String?>(null) }
    var selectedTVShow by remember { mutableStateOf<String?>(null) }
    var tvShowSeasons by remember { mutableStateOf<List<String>?>(null) }
    var tvShowSeasonsError by remember { mutableStateOf<String?>(null) }
    var selectedSeason by remember { mutableStateOf<String?>(null) }
    var seasonVideos by remember { mutableStateOf<List<String>?>(null) }
    var seasonVideosError by remember { mutableStateOf<String?>(null) }
    var selectedVideo by remember { mutableStateOf<String?>(null) }
    val movieGridState = rememberLazyGridState()
    val tvShowsGridState = rememberLazyGridState()
    val seasonsGridState = rememberLazyGridState()
    val episodesGridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    fun playSelectedMovie(name: String) {
        coroutineScope.launch {
            try {
                MovieRepository.playMovie(name)
                currentDestination = AppDestinations.CONTROLLER
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TVController", "Unable to play movie", e)
                snackbarHostState.showSnackbar("Unable to play movie: ${e.localizedMessage}")
            }
        }
    }

    fun playSelectedTVShow(name: String, season: Int, episodeName: String) {
        coroutineScope.launch {
            try {
                TVShowsRepository.playTVShow(name, season, episodeName)
                currentDestination = AppDestinations.CONTROLLER
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TVController", "Unable to play TV episode", e)
                snackbarHostState.showSnackbar("Unable to play TV episode: ${e.localizedMessage}")
            }
        }
    }

    LaunchedEffect(currentDestination) {
        if (currentDestination == AppDestinations.BROWSE) {
            while (true) {
                try {
                    browseServerHealthy = ControllerRepository.isServerHealthy()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("TVController", "Unable to check server health while browsing", e)
                    browseServerHealthy = false
                }
                delay(SERVER_STATUS_POLL_INTERVAL_MS)
            }
        }
    }

    LaunchedEffect(browseCategory, browseServerHealthy) {
        if (browseServerHealthy != true) return@LaunchedEffect

        when (browseCategory) {
            BrowseCategory.MOVIES -> {
                movieList = null
                movieListError = null
                selectedMovie = null
                try {
                    movieList = MovieRepository.getMovieList()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("MovieController", "Unable to load movies", e)
                    movieListError = e.localizedMessage ?: "Unable to load movies"
                }
            }
            BrowseCategory.TV_SHOWS -> {
                tvShowsList = null
                tvShowsListError = null
                selectedTVShow = null
                try {
                    tvShowsList = TVShowsRepository.getTVShowsList()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("TVController", "Unable to load TV shows", e)
                    tvShowsListError = e.localizedMessage ?: "Unable to load TV shows"
                }
            }
        }
    }

    LaunchedEffect(browseCategory, selectedTVShow) {
        tvShowSeasons = null
        tvShowSeasonsError = null
        val showName = selectedTVShow
        if (browseCategory == BrowseCategory.TV_SHOWS && showName != null) {
            try {
                tvShowSeasons = TVShowsRepository.getSeasonsList(showName)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TVController", "Unable to load seasons for $showName", e)
                tvShowSeasonsError = e.localizedMessage ?: "Unable to load seasons"
            }
        }
    }

    LaunchedEffect(browseCategory, selectedTVShow, selectedSeason) {
        seasonVideos = null
        seasonVideosError = null
        selectedVideo = null
        val showName = selectedTVShow
        val seasonName = selectedSeason
        if (browseCategory == BrowseCategory.TV_SHOWS &&
            showName != null &&
            seasonName != null
        ) {
            val seasonNumber = seasonName.lastOrNull()?.digitToIntOrNull()
            if (seasonNumber == null) {
                seasonVideosError = "Season name does not end with a number"
            } else {
                try {
                    seasonVideos =
                        TVShowsRepository.getVideosForSeason(showName, seasonNumber)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("TVController", "Unable to load videos for $showName $seasonName", e)
                    seasonVideosError = e.localizedMessage ?: "Unable to load videos"
                }
            }
        }
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painterResource(it.icon),
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = {
                        currentDestination = it
                    }
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            when (currentDestination) {
                AppDestinations.BROWSE -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    BrowseCategoryTabs(
                        selectedCategory = browseCategory,
                        onCategorySelected = { browseCategory = it }
                    )
                    if (browseServerHealthy == false) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Server Currently Offline",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    } else when (browseCategory) {
                        BrowseCategory.MOVIES -> {
                            val movies = movieList
                            when {
                                movieListError != null -> Text(
                                    text = "Unable to load movies: $movieListError",
                                    modifier = Modifier.padding(16.dp)
                                )
                                movies == null -> Text(
                                    text = "Loading movies...",
                                    modifier = Modifier.padding(16.dp)
                                )
                                movies.isEmpty() -> Text(
                                    text = "No movies found.",
                                    modifier = Modifier.padding(16.dp)
                                )
                                else -> SelectableTitleGrid(
                                    titles = movies,
                                    selectedTitle = selectedMovie,
                                    state = movieGridState,
                                    onTitleClick = { movie ->
                                        selectedMovie = movie
                                        playSelectedMovie(movie)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                )
                            }
                        }
                        BrowseCategory.TV_SHOWS -> {
                            val tvShows = tvShowsList
                            val showName = selectedTVShow
                            if (showName == null) {
                                when {
                                    tvShowsListError != null -> Text(
                                        text = "Unable to load TV shows: $tvShowsListError",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                    tvShows == null -> Text(
                                        text = "Loading TV shows...",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                    tvShows.isEmpty() -> Text(
                                        text = "No TV shows found.",
                                        modifier = Modifier.padding(16.dp)
                                    )
                                    else -> SelectableTitleGrid(
                                        titles = tvShows,
                                        selectedTitle = selectedTVShow,
                                        state = tvShowsGridState,
                                        onTitleClick = {
                                            selectedSeason = null
                                            selectedTVShow = it
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                    )
                                }
                            } else {
                                val seasonName = selectedSeason
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    TextButton(onClick = {
                                        if (seasonName != null) {
                                            selectedSeason = null
                                        } else {
                                            selectedTVShow = null
                                            selectedSeason = null
                                        }
                                    }) {
                                        Text(
                                            if (seasonName != null) {
                                                "Back to Seasons"
                                            } else {
                                                "Back to TV Shows"
                                            }
                                        )
                                    }
                                    Text(
                                        text = listOfNotNull(showName, seasonName)
                                            .joinToString(" / "),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    if (seasonName != null) {
                                        val videos = seasonVideos
                                        when {
                                            seasonVideosError != null -> Text(
                                                text = "Unable to load videos: $seasonVideosError",
                                                modifier = Modifier.padding(16.dp)
                                            )
                                            videos == null -> Text(
                                                text = "Loading videos...",
                                                modifier = Modifier.padding(16.dp)
                                            )
                                            videos.isEmpty() -> Text(
                                                text = "No videos found.",
                                                modifier = Modifier.padding(16.dp)
                                            )
                                            else -> SelectableTitleGrid(
                                                titles = videos,
                                                selectedTitle = selectedVideo,
                                                state = episodesGridState,
                                                onTitleClick = { episodeName ->
                                                    selectedVideo = episodeName
                                                    val seasonNumber =
                                                        seasonName.lastOrNull()?.digitToIntOrNull()
                                                    if (seasonNumber != null) {
                                                        playSelectedTVShow(
                                                            showName,
                                                            seasonNumber,
                                                            episodeName
                                                        )
                                                    }
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth()
                                            )
                                        }
                                    } else {
                                        val seasons = tvShowSeasons
                                        when {
                                            tvShowSeasonsError != null -> Text(
                                                text = "Unable to load seasons: $tvShowSeasonsError",
                                                modifier = Modifier.padding(16.dp)
                                            )
                                            seasons == null -> Text(
                                                text = "Loading seasons...",
                                                modifier = Modifier.padding(16.dp)
                                            )
                                            seasons.isEmpty() -> Text(
                                                text = "No seasons found.",
                                                modifier = Modifier.padding(16.dp)
                                            )
                                            else -> SelectableTitleGrid(
                                                titles = seasons,
                                                selectedTitle = selectedSeason,
                                                state = seasonsGridState,
                                                onTitleClick = { selectedSeason = it },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                AppDestinations.CONTROLLER -> ControllerScreen(
                    skipSeconds = skipSeconds,
                    onSkipSecondsChange = { skipSeconds = it },
                    modifier = Modifier.padding(innerPadding)
                )
                AppDestinations.SETTINGS -> ServerSettingsScreen(
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun BrowseCategoryTabs(
    selectedCategory: BrowseCategory,
    onCategorySelected: (BrowseCategory) -> Unit,
) {
    PrimaryTabRow(
        selectedTabIndex = selectedCategory.ordinal,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
    ) {
        BrowseCategory.entries.forEach { category ->
            Tab(
                selected = category == selectedCategory,
                onClick = { onCategorySelected(category) },
                text = { Text(category.label) }
            )
        }
    }
}

@Composable
private fun ControllerScreen(
    skipSeconds: Int,
    onSkipSecondsChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var serverHealthy by remember { mutableStateOf<Boolean?>(null) }
    var videoStatus by remember { mutableStateOf<String?>(null) }
    var decreasingVolume by rememberSaveable { mutableStateOf(false) }
    var increasingVolume by rememberSaveable { mutableStateOf(false) }
    var changingMute by rememberSaveable { mutableStateOf(false) }
    var volumeError by rememberSaveable { mutableStateOf<String?>(null) }
    var mutedStatus by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var loadingMutedStatus by rememberSaveable { mutableStateOf(true) }
    var mutedStatusError by rememberSaveable { mutableStateOf<String?>(null) }
    var currentVolume by rememberSaveable { mutableStateOf<Int?>(null) }
    var loadingCurrentVolume by rememberSaveable { mutableStateOf(true) }
    var currentVolumeError by rememberSaveable { mutableStateOf<String?>(null) }
    var togglingPlayback by rememberSaveable { mutableStateOf(false) }
    var skippingBackward by rememberSaveable { mutableStateOf(false) }
    var skippingForward by rememberSaveable { mutableStateOf(false) }
    var playbackError by rememberSaveable { mutableStateOf<String?>(null) }
    var playbackMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var closingPlayer by rememberSaveable { mutableStateOf(false) }
    var showCloseConfirmation by rememberSaveable { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val playbackAvailable = serverHealthy == true &&
        (videoStatus == "PLAYING" || videoStatus == "PAUSED")

    LaunchedEffect(Unit) {
        while (true) {
            try {
                val healthy = ControllerRepository.isServerHealthy()
                if (!healthy || serverHealthy != true) {
                    videoStatus = null
                }
                serverHealthy = healthy
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TVController", "Unable to check server health", e)
                videoStatus = null
                serverHealthy = false
            }

            try {
                videoStatus = ControllerRepository.getVideoStatus()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TVController", "Unable to check video status", e)
                videoStatus = null
            }

            delay(SERVER_STATUS_POLL_INTERVAL_MS)
        }
    }

    suspend fun refreshCurrentVolume() {
        loadingCurrentVolume = true
        currentVolumeError = null
        try {
            currentVolume = ControllerRepository.getCurrentVolume()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("TVController", "Unable to load current volume", e)
            currentVolume = null
            currentVolumeError = e.localizedMessage ?: "Unable to load current volume."
        } finally {
            loadingCurrentVolume = false
        }
    }

    suspend fun refreshMutedStatus() {
        loadingMutedStatus = true
        mutedStatusError = null
        try {
            mutedStatus = ControllerRepository.getMutedStatus()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("TVController", "Unable to load mute status", e)
            mutedStatus = null
            mutedStatusError = e.localizedMessage ?: "Unable to load mute status."
        } finally {
            loadingMutedStatus = false
        }
    }

    fun sendVolumeCommand(
        command: suspend () -> Unit,
        failureMessage: String,
        setInProgress: (Boolean) -> Unit,
    ) {
        setInProgress(true)
        volumeError = null
        coroutineScope.launch {
            try {
                command()
                refreshCurrentVolume()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TVController", failureMessage, e)
                volumeError = e.localizedMessage ?: failureMessage
            } finally {
                setInProgress(false)
            }
        }
    }

    fun sendSkipCommand(skipForward: Boolean) {
        val seconds = skipSeconds
        if (skipForward) {
            skippingForward = true
        } else {
            skippingBackward = true
        }
        playbackError = null
        playbackMessage = null
        coroutineScope.launch {
            val direction = if (skipForward) "forward" else "backward"
            val failureMessage = "Unable to skip $direction."
            try {
                if (skipForward) {
                    ControllerRepository.skipForward(seconds)
                } else {
                    ControllerRepository.skipBackward(seconds)
                }
                playbackMessage = "Skipped $direction $seconds seconds."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TVController", failureMessage, e)
                playbackError = e.localizedMessage ?: failureMessage
            } finally {
                if (skipForward) {
                    skippingForward = false
                } else {
                    skippingBackward = false
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshCurrentVolume()
        refreshMutedStatus()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Video controller", style = MaterialTheme.typography.headlineSmall)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Playback", style = MaterialTheme.typography.titleLarge)
                    Button(
                        onClick = {
                            togglingPlayback = true
                            playbackError = null
                            playbackMessage = null
                            coroutineScope.launch {
                                try {
                                    ControllerRepository.togglePlayback()
                                    playbackMessage = "Playback toggled."
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    Log.e("TVController", "Unable to toggle playback", e)
                                    playbackError =
                                        e.localizedMessage ?: "Unable to control playback."
                                } finally {
                                    togglingPlayback = false
                                }
                            }
                        },
                        enabled = playbackAvailable && !togglingPlayback,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text("PLAY / PAUSE")
                    }
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Volume", style = MaterialTheme.typography.titleLarge)
                    currentVolume?.let { Text("$it%") }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                sendVolumeCommand(
                                    command = { ControllerRepository.decreaseVolume() },
                                    failureMessage = "Unable to decrease volume.",
                                    setInProgress = { decreasingVolume = it }
                                )
                            },
                            enabled = serverHealthy == true && !decreasingVolume,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        ) {
                            Text("-", style = MaterialTheme.typography.headlineMedium)
                        }
                        Button(
                            onClick = {
                                sendVolumeCommand(
                                    command = { ControllerRepository.increaseVolume() },
                                    failureMessage = "Unable to increase volume.",
                                    setInProgress = { increasingVolume = it }
                                )
                            },
                            enabled = serverHealthy == true && !increasingVolume,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        ) {
                            Text("+", style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                    Button(
                        onClick = {
                            sendVolumeCommand(
                                command = {
                                    ControllerRepository.muteVolume()
                                    refreshMutedStatus()
                                },
                                failureMessage = if (mutedStatus == true) {
                                    "Unable to unmute volume."
                                } else {
                                    "Unable to mute volume."
                                },
                                setInProgress = { changingMute = it }
                            )
                        },
                        enabled = serverHealthy == true &&
                            !changingMute && !loadingMutedStatus && mutedStatus != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ),
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .fillMaxWidth(0.55f)
                            .height(56.dp)
                    ) {
                        Text(
                            when {
                                mutedStatus == true -> "UNMUTE"
                                mutedStatus == false -> "MUTE"
                                loadingMutedStatus -> "CHECKING..."
                                else -> "MUTE"
                            }
                        )
                    }
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Skip duration",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "$skipSeconds sec",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Slider(
                        value = skipSeconds.toFloat(),
                        onValueChange = { onSkipSecondsChange(it.roundToInt()) },
                        valueRange = 10f..60f,
                        enabled = playbackAvailable,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FilledTonalButton(
                    onClick = { sendSkipCommand(skipForward = false) },
                    enabled = playbackAvailable && !skippingBackward,
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_fast_rewind),
                        contentDescription = "Skip backward $skipSeconds seconds",
                        modifier = Modifier.size(32.dp)
                    )
                }
                FilledTonalButton(
                    onClick = { sendSkipCommand(skipForward = true) },
                    enabled = playbackAvailable && !skippingForward,
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_fast_forward),
                        contentDescription = "Skip forward $skipSeconds seconds",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            playbackError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            playbackMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
            volumeError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            // mutedStatusError?.let {
            //     Text(it, color = MaterialTheme.colorScheme.error)
            //     TextButton(
            //         onClick = { coroutineScope.launch { refreshMutedStatus() } },
            //         enabled = !loadingMutedStatus && !settingVolume
            //     ) {
            //         Text("Retry mute status")
            //     }
            // }
            if (currentVolume == null && !loadingCurrentVolume && currentVolumeError == null) {
                Text("Current volume unavailable", color = MaterialTheme.colorScheme.error)
            }
            // currentVolumeError?.let {
            //     Text(it, color = MaterialTheme.colorScheme.error)
            //     TextButton(
            //         onClick = { coroutineScope.launch { refreshCurrentVolume() } },
            //         enabled = !loadingCurrentVolume && !settingVolume
            //     ) {
            //         Text("Retry")
            //     }
            // }
        }
        Button(
            onClick = {
                playbackError = null
                playbackMessage = null
                showCloseConfirmation = true
            },
            enabled = playbackAvailable && !closingPlayer,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(if (closingPlayer) "CLOSING..." else "CLOSE PLAYER")
        }
    }

    if (showCloseConfirmation) {
        AlertDialog(
            onDismissRequest = { showCloseConfirmation = false },
            title = { Text("Close player?") },
            text = { Text("This will close the active Media player on the server.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCloseConfirmation = false
                        closingPlayer = true
                        playbackError = null
                        playbackMessage = null
                        coroutineScope.launch {
                            try {
                                playbackMessage = if (ControllerRepository.closePlayer()) {
                                    "Player closed."
                                } else {
                                    "Player is already closed."
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Log.e("TVController", "Unable to close player", e)
                                playbackError = e.localizedMessage ?: "Unable to close player."
                            } finally {
                                closingPlayer = false
                            }
                        }
                    }
                ) {
                    Text("Close player")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCloseConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ServerSettingsScreen(modifier: Modifier = Modifier) {
    var host by rememberSaveable { mutableStateOf(ServerSettingsRepository.getHost()) }
    var port by rememberSaveable { mutableStateOf(ServerSettingsRepository.getPort().toString()) }
    var screenNumber by rememberSaveable {
        mutableStateOf(ServerSettingsRepository.getScreenNumber()?.toString().orEmpty())
    }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var savedMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var screenErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var screenSavedMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var savingScreenNumber by rememberSaveable { mutableStateOf(false) }
    var showShutdownConfirmation by rememberSaveable { mutableStateOf(false) }
    var requestingShutdown by rememberSaveable { mutableStateOf(false) }
    var shutdownErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var shutdownSentMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var switchingAudioDevice by rememberSaveable { mutableStateOf(false) }
    var audioErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var audioSwitchedMessage by rememberSaveable { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Server settings", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = host,
            onValueChange = {
                host = it
                errorMessage = null
                savedMessage = null
            },
            label = { Text("Domain or IP address") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = port,
            onValueChange = {
                port = it
                errorMessage = null
                savedMessage = null
            },
            label = { Text("Port") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                val normalizedHost = host.trim()
                val parsedPort = port.toIntOrNull()
                when {
                    normalizedHost.isBlank() ||
                        normalizedHost.any {
                            it.isWhitespace() || it in "/?#:@\\"
                        } -> {
                        errorMessage = "Enter a domain name or IP address without a scheme or path."
                        savedMessage = null
                    }
                    parsedPort == null || parsedPort !in 1..65535 -> {
                        errorMessage = "Enter a port between 1 and 65535."
                        savedMessage = null
                    }
                    else -> {
                        ServerSettingsRepository.saveServerAddress(normalizedHost, parsedPort)
                        host = normalizedHost
                        port = parsedPort.toString()
                        errorMessage = null
                        savedMessage = "Server address saved on this device."
                    }
                }
            }
        ) {
            Text("Save")
        }
        errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        savedMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        OutlinedTextField(
            value = screenNumber,
            onValueChange = {
                screenNumber = it
                screenErrorMessage = null
                screenSavedMessage = null
            },
            label = { Text("Screen number") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            enabled = !savingScreenNumber,
            onClick = {
                val parsedScreenNumber = screenNumber.toIntOrNull()
                if (parsedScreenNumber == null || parsedScreenNumber < 0) {
                    screenErrorMessage = "Enter a whole screen number 0 or greater."
                    screenSavedMessage = null
                } else {
                    screenErrorMessage = null
                    screenSavedMessage = null
                    savingScreenNumber = true
                    coroutineScope.launch {
                        try {
                            ScreenRepository.saveScreenNumber(parsedScreenNumber)
                            ServerSettingsRepository.saveScreenNumber(parsedScreenNumber)
                            screenSavedMessage = "Screen number saved."
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.e("TVController", "Unable to save screen number", e)
                            screenErrorMessage =
                                e.localizedMessage ?: "Unable to save screen number."
                        } finally {
                            savingScreenNumber = false
                        }
                    }
                }
            }
        ) {
            Text(if (savingScreenNumber) "Saving..." else "Save screen number")
        }
        screenErrorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        screenSavedMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                audioErrorMessage = null
                audioSwitchedMessage = null
                switchingAudioDevice = true
                coroutineScope.launch {
                    try {
                        AudioRepository.switchAudioDevice()
                        audioSwitchedMessage = "Switched to the next audio device."
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e("TVController", "Unable to switch audio device", e)
                        audioErrorMessage =
                            e.localizedMessage ?: "Unable to switch audio device."
                    } finally {
                        switchingAudioDevice = false
                    }
                }
            },
            enabled = !switchingAudioDevice,
            colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text(
                text = if (switchingAudioDevice) "SWITCHING..." else "SWITCH AUDIO DEVICE",
                style = MaterialTheme.typography.titleLarge
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                shutdownErrorMessage = null
                shutdownSentMessage = null
                showShutdownConfirmation = true
            },
            enabled = !requestingShutdown,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text(
                text = "SHUTDOWN",
                style = MaterialTheme.typography.titleLarge
            )
        }
        shutdownErrorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        shutdownSentMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.primary)
        }
        audioErrorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        audioSwitchedMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.primary)
        }
    }

    if (showShutdownConfirmation) {
        AlertDialog(
            onDismissRequest = { showShutdownConfirmation = false },
            title = { Text("Shutdown") },
            text = { Text("Are you sure that you want to shutdown?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showShutdownConfirmation = false
                        requestingShutdown = true
                        coroutineScope.launch {
                            try {
                                ShutdownRepository.requestShutdown()
                                shutdownSentMessage = "Shutdown request sent."
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Log.e("TVController", "Unable to request shutdown", e)
                                shutdownErrorMessage =
                                    e.localizedMessage ?: "Unable to request shutdown."
                            } finally {
                                requestingShutdown = false
                            }
                        }
                    }
                ) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showShutdownConfirmation = false }) {
                    Text("No")
                }
            }
        )
    }
}

@Composable
private fun SelectableTitleGrid(
    titles: List<String>,
    selectedTitle: String?,
    state: LazyGridState,
    onTitleClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 112.dp),
        state = state,
        modifier = modifier,
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(titles) { title ->
            val isSelected = title == selectedTitle
            Card(
                onClick = { onTitleClick(title) },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = if (isSelected) 3.dp else 1.dp
                ),
                border = if (isSelected) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                } else {
                    null
                }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    BROWSE("Browse", R.drawable.ic_search),
    CONTROLLER("Controller", R.drawable.ic_controller),
    SETTINGS("Settings", R.drawable.ic_settings),
}

private enum class BrowseCategory(val label: String) {
    MOVIES("Movies"),
    TV_SHOWS("TV Shows"),
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TVControllerTheme {
        Greeting("Android")
    }
}