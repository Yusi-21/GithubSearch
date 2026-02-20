package com.mirea.githubsearch.data

import kotlinx.serialization.Serializable

@Serializable
data class GithubRepo(
    val id: Long,
    val full_name: String,
    val description: String?,
    val stargazers_count: Int,
    val language: String?
)