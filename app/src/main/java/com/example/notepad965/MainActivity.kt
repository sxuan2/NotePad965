package com.example.notepad965

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.*

class MainActivity : AppCompatActivity() {

    // private lateinit var adapter: NoteAdapter //这一行其实不需要了，因为你的 render() 每次都重建 adapter
    private lateinit var recycler: RecyclerView
    private val notes = mutableListOf<Note>()

    companion object {
        private const val EDIT_NOTE_REQUEST = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recycler = findViewById(R.id.recyclerNotes)

        notes.clear()
        notes.addAll(NoteStorage.load(this))
        notes.sortByDescending { it.createdAt }

        recycler.layoutManager = LinearLayoutManager(this)

        render()

        findViewById<FloatingActionButton>(R.id.fabNewNote).setOnClickListener {
            openEditor(position = -1, content = "")
        }
    }

    private fun render() {
        // 每次渲染都把最新的 adapter 赋给 recycler
        recycler.adapter = NoteAdapter(notes) { position ->
            val note = notes[position]
            openEditor(position, note.content)
        }
    }

    private fun openEditor(position: Int, content: String) {
        val intent = Intent(this, EditNoteActivity::class.java)
        intent.putExtra("position", position)
        intent.putExtra("content", content)
        startActivityForResult(intent, EDIT_NOTE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode != EDIT_NOTE_REQUEST || resultCode != Activity.RESULT_OK || data == null) return

        val position = data.getIntExtra("position", -1)

        // === 修复点 1: 这里的 key 必须和 EditNoteActivity 里的 "delete" 一致 ===
        if (data.getBooleanExtra("delete", false)) {
            if (position in notes.indices) {
                notes.removeAt(position)
                NoteStorage.save(this, notes)

                // === 修复点 2: 直接调用 render() 刷新，防止 adapter 未初始化崩溃 ===
                render()
            }
            return
        }

        // Save Logic
        val content = data.getStringExtra("updatedContent") ?: return
        if (content.isBlank()) return

        val title = content.lineSequence().firstOrNull()?.trim().orEmpty().ifEmpty { "Untitled" }

        if (position == -1) {
            val now = System.currentTimeMillis()
            notes.add(
                0,
                Note(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    content = content,
                    createdAt = now
                )
            )
        } else if (position in notes.indices) {
            val old = notes[position]
            notes[position] = old.copy(
                title = title,
                content = content
            )
        }

        notes.sortByDescending { it.createdAt }
        NoteStorage.save(this, notes)
        render()
    }
}