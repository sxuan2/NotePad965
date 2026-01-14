// app/src/main/java/com/example/notepad965/NoteStorage.kt
package com.example.notepad965

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object NoteStorage {
    private const val PREF_NAME = "notes_storage"
    private const val KEY_NOTES = "notes_json"
    private val gson = Gson()

    fun load(context: Context): MutableList<Note> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_NOTES, null) ?: return mutableListOf()
        return try {
            val type = object : TypeToken<MutableList<Note>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            mutableListOf()
        }
    }

    fun save(context: Context, notes: List<Note>) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_NOTES, gson.toJson(notes)).apply()
    }
}
