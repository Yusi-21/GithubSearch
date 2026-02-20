package com.mirea.githubsearch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.mirea.githubsearch.data.RepoRepository
import com.mirea.githubsearch.ui.presentation.screen.SearchScreen
import com.mirea.githubsearch.ui.theme.GitHubSearchTheme

class MainActivity : ComponentActivity() {
    private val repository by lazy { RepoRepository(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GitHubSearchTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SearchScreen(repository = repository)
                }
            }
        }
    }
}
