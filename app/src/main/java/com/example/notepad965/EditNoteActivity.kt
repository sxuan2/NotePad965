package com.example.notepad965

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class EditNoteActivity : AppCompatActivity() {

    private var position: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_note)

        // 1. 获取传递过来的数据
        position = intent.getIntExtra("position", -1)
        val content = intent.getStringExtra("content") ?: ""

        // 2. 绑定视图组件
        val editContent = findViewById<EditText>(R.id.editContent)
        val btnCancel = findViewById<Button>(R.id.btnCancel)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnDelete = findViewById<Button>(R.id.btnDelete)

        // 3. 初始化内容
        editContent.setText(content)
        // 将光标移动到文本末尾
        if (content.isNotEmpty()) {
            editContent.setSelection(content.length)
        }

        // 4. 如果是“新建笔记”模式 (position == -1)，则隐藏删除按钮
        if (position == -1) {
            btnDelete.visibility = View.GONE
        }

        // --- 按钮点击事件 ---

        // 取消按钮
        btnCancel.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }

        // 保存按钮
        btnSave.setOnClickListener {
            val resultIntent = Intent().apply {
                putExtra("updatedContent", editContent.text.toString())
                putExtra("position", position)
            }
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }

        // 删除按钮
        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete note?")
                .setMessage("This action cannot be undone.")
                .setPositiveButton("Delete") { _, _ ->
                    val resultIntent = Intent().apply {
                        putExtra("delete", true)
                        putExtra("position", position)
                    }
                    setResult(Activity.RESULT_OK, resultIntent)
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}