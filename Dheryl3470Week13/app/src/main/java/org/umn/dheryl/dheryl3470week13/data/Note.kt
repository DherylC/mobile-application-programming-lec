package org.umn.dheryl.dheryl3470week13.data

data class Note(
    val id: String,
    val title: String,
    val content: String,
    val isSynced: Boolean = false
)
