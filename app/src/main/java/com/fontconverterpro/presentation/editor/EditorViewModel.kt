package com.fontconverterpro.presentation.editor

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fontconverterpro.core.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Saving must outlive the screen, so it does not use viewModelScope.
private val saveScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

class EditorViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app)
    private var id = 0L
    private var pending: Job? = null
    private val undoStack = ArrayDeque<String>()
    private val redoStack = ArrayDeque<String>()

    var value by mutableStateOf(TextFieldValue())
        private set
    var title by mutableStateOf("")
        private set
    var loaded by mutableStateOf(false)
        private set
    var canUndo by mutableStateOf(false)
        private set
    var canRedo by mutableStateOf(false)
        private set

    fun load(documentId: Long) {
        if (id == documentId) return
        id = documentId
        viewModelScope.launch {
            dao.get(documentId)?.let {
                title = it.title
                value = TextFieldValue(it.content, TextRange(it.content.length))
                loaded = true
            }
        }
    }

    fun edit(new: TextFieldValue) {
        if (new.text != value.text) {
            undoStack.addLast(value.text)
            if (undoStack.size > 100) undoStack.removeFirst()
            redoStack.clear()
            value = new
            changed()
        } else value = new
    }

    fun replaceText(text: String) = edit(TextFieldValue(text, TextRange(text.length)))

    fun insert(text: String) {
        val start = value.selection.min
        val result = value.text.replaceRange(start, value.selection.max, text)
        edit(TextFieldValue(result, TextRange(start + text.length)))
    }

    fun selectAll() {
        value = value.copy(selection = TextRange(0, value.text.length))
    }

    fun undo() = move(undoStack, redoStack)

    fun redo() = move(redoStack, undoStack)

    private fun move(from: ArrayDeque<String>, to: ArrayDeque<String>) {
        val text = from.removeLastOrNull() ?: return
        to.addLast(value.text)
        value = TextFieldValue(text, TextRange(text.length))
        changed()
    }

    private fun changed() {
        canUndo = undoStack.isNotEmpty()
        canRedo = redoStack.isNotEmpty()
        pending?.cancel()
        pending = saveScope.launch {
            delay(500)
            dao.saveContent(id, value.text, System.currentTimeMillis())
        }
    }

    fun saveNow() {
        if (!loaded) return
        pending?.cancel()
        val target = id
        val text = value.text
        saveScope.launch { dao.saveContent(target, text, System.currentTimeMillis()) }
    }
}
