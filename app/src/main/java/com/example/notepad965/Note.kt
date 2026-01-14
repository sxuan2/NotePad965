// app/src/main/java/com/example/notepad965/Note.kt
package com.example.notepad965

data class Note(
    val id: String,
    val title: String,
    val content: String,
    val createdAt: Long
)
