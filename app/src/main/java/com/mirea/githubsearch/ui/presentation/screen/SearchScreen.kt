package com.mirea.githubsearch.ui.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mirea.githubsearch.data.GithubRepo
import com.mirea.githubsearch.data.RepoRepository
import com.mirea.githubsearch.ui.presentation.SearchViewModelFactory
import com.mirea.githubsearch.ui.presentation.viewmodel.SearchViewModel

@Composable
fun SearchScreen(
    repository: RepoRepository,
    viewModel: SearchViewModel = viewModel(factory = SearchViewModelFactory(repository))
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .padding(top = 40.dp)
    ) {
        OutlinedTextField(
            value = uiState.query,
            onValueChange = { viewModel.onQueryChange(it) },
            label = { Text("Search Github repositories...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            uiState.errorMessage != null -> {
                ErrorMessage(uiState.errorMessage)
            }

            !uiState.isLoaded && uiState.isLoading -> {
                LoadingIndicator()
            }

            else -> {
                SearchResults(
                    results = uiState.searchResults,
                    isLoading = uiState.isLoading
                )
            }
        }
    }
}

@Composable
fun SearchResults(
    results: List<GithubRepo>,
    isLoading: Boolean
) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(results) { repo ->
                RepoCard(repo)
            }
        }

        if (isLoading) {
            LoadingIndicator()
        } else if (results.isEmpty() && !isLoading) {
            Text(
                text = "Nothing found",
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}


@Composable
fun RepoCard(repo: GithubRepo) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = repo.full_name,
                style = MaterialTheme.typography.titleMedium
            )

            if (!repo.description.isNullOrBlank()) {
                Text(
                    text = repo.description!!,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (!repo.language.isNullOrBlank()) {
                    Text(
                        text = repo.language!!,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Text(
                    text = "⭐ ${repo.stargazers_count}",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
fun LoadingIndicator() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}


@Composable
fun ErrorMessage(message: String?) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Error: $message",
            color = MaterialTheme.colorScheme.error
        )
    }
}


