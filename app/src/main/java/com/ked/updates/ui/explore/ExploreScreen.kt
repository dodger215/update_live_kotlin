package com.ked.updates.ui.explore

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ked.updates.data.local.NewsDao
import com.ked.updates.data.websocket.NewsWebSocketManager
import com.ked.updates.ui.ViewModelFactory
import com.ked.updates.ui.home.EmptyStateView
import com.ked.updates.ui.home.NewsItem
import com.ked.updates.ui.home.SectionTitle
import com.ked.updates.ui.home.TrendingCarousel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    onArticleClick: (String) -> Unit,
    webSocketManager: NewsWebSocketManager,
    newsDao: NewsDao,
    context: Context
) {

    val viewModel: ExploreViewModel = viewModel(
        factory = ViewModelFactory(
            webSocketManager = webSocketManager,
            newsDao = newsDao,
            context = context
        )
    )
    val trendingNews by viewModel.trendingNews.collectAsState()
    val forYouNews by viewModel.forYouNews.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Stories", "Topics", "Author")

    var isSearching by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredNews = if (searchQuery.isEmpty()) {
        forYouNews
    } else {
        forYouNews.filter { it.topic.contains(searchQuery, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            if (isSearching) {
                TopAppBar(
                    title = {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search news...") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            isSearching = false
                            searchQuery = ""
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Close search")
                        }
                    }
                )
            } else {
                TopAppBar(
                    title = { Text("Explore", fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = { viewModel.refresh() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                        }
                        IconButton(onClick = { isSearching = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                    }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (isLoading && trendingNews.isEmpty() && forYouNews.isEmpty()) {
                // Show full screen loading when no data yet
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        strokeWidth = 3.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Loading explore content...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    if (!isSearching) {
                        item {
                            TabRow(selectedTabIndex = selectedTab) {
                                tabs.forEachIndexed { index, title ->
                                    Tab(
                                        selected = selectedTab == index,
                                        onClick = { selectedTab = index },
                                        text = { Text(title) }
                                    )
                                }
                            }
                        }

                        item {
                            SectionTitle("Trending")
                            if (trendingNews.isNotEmpty()) {
                                TrendingCarousel(trendingNews, onArticleClick)
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No trending news available")
                                }
                            }
                        }

                        item {
                            SectionTitle("For You")
                        }
                    }

                    items(filteredNews) { headline ->
                        NewsItem(headline, onClick = { onArticleClick(headline.route) })
                    }

                    // Show empty state when no results
                    if (filteredNews.isEmpty()) {
                        item {
                            EmptyStateView(
                                isError = false,
                                message = if (searchQuery.isNotEmpty()) {
                                    "No results found for \"$searchQuery\""
                                } else if (forYouNews.isEmpty() && trendingNews.isEmpty()) {
                                    "Nothing here yet. Pull down to refresh."
                                } else {
                                    "No content found for this filter."
                                },
                                onRetry = { viewModel.refresh() }
                            )
                        }
                    }
                }

                // Show small loading indicator at top when refreshing with existing data
                if (isLoading && (trendingNews.isNotEmpty() || forYouNews.isNotEmpty())) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopCenter).padding(8.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        tonalElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Loading Explore...",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}