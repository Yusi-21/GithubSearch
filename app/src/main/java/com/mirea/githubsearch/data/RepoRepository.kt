package com.mirea.githubsearch.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.IOException

class RepoRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private var allRepos: List<GithubRepo> = emptyList()

    suspend fun loadReposFromAssets(): Result<List<GithubRepo>> = withContext(Dispatchers.IO) {
        try {
            if (allRepos.isNotEmpty()) {
                return@withContext Result.success(allRepos)
            }

            val jsonString = context.assets.open("github_repos.json")
                .bufferedReader() // Читает файл эффективно, не по одному байту, а блоками.
                // Быстрее и удобнее для текстовых файлов.
                .use { it.readText() }

            val repos = json.decodeFromString<List<GithubRepo>>(jsonString)
            allRepos = repos
            Result.success(repos)

        } catch (e: IOException) {
            Result.failure(Exception("File read error: ${e.message}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error JSON parsing: ${e.message}"))
        }
    }

    fun searchRepos(query: String): List<GithubRepo> {
        if (query.isBlank()) return emptyList() // .isBlank() - проверяет "", " ", " \n "

        return allRepos.filter { repo ->
            repo.full_name.contains(query, ignoreCase = true) ||
                    (repo.description?.contains(query, ignoreCase = true) == true)
        }
    }
}