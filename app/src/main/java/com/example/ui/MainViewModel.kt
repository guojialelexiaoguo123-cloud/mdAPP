package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Note
import com.example.data.NoteRepository
import com.example.data.SettingsManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: NoteRepository,
    val settingsManager: SettingsManager
) : ViewModel() {

    // Current navigation section: "所有文件", "最近使用", "收藏", "垃圾桶"
    private val _currentSection = MutableStateFlow("最近使用")
    val currentSection: StateFlow<String> = _currentSection

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // Reactive list of notes dynamically combined based on active drawer section & query
    val notes: StateFlow<List<Note>> = combine(_currentSection, _searchQuery) { section, query ->
        section to query
    }.flatMapLatest { (section, query) ->
        when (section) {
            "收藏" -> repository.searchStarredNotes(query)
            "垃圾桶" -> repository.trashedNotes // Simple listing for trash
            else -> repository.searchNotes(query) // "所有文件" or "最近使用"
        }
    }.map { list ->
        // Sort specifically for "最近使用" (Recent)
        if (_currentSection.value == "最近使用") {
            list.sortedByDescending { it.lastModified }
        } else {
            list.sortedByDescending { it.lastModified } // Default sort by modified time
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current active note in editor/preview mode
    private val _currentNoteId = MutableStateFlow<Int?>(null)
    val currentNoteId: StateFlow<Int?> = _currentNoteId

    val currentNote: StateFlow<Note?> = _currentNoteId.flatMapLatest { id ->
        if (id == null) flowOf(null) else repository.observeNoteById(id)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Temporary editor working buffer
    private val _editorTitle = MutableStateFlow("")
    val editorTitle: StateFlow<String> = _editorTitle

    private val _editorContent = MutableStateFlow("")
    val editorContent: StateFlow<String> = _editorContent

    // To track selected note history (Undo/Redo or simple snapshot stack)
    private val undoStack = mutableListOf<String>()
    private val redoStack = mutableListOf<String>()

    // Init based on settings default page
    init {
        viewModelScope.launch {
            _currentSection.value = settingsManager.defaultPage.value
        }
    }

    fun selectSection(section: String) {
        _currentSection.value = section
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openNote(noteId: Int?) {
        _currentNoteId.value = noteId
        if (noteId == null) {
            _editorTitle.value = ""
            _editorContent.value = ""
            undoStack.clear()
            redoStack.clear()
        } else {
            viewModelScope.launch {
                val note = repository.getNoteById(noteId)
                note?.let {
                    _editorTitle.value = it.title
                    _editorContent.value = it.content
                    undoStack.clear()
                    redoStack.clear()
                }
            }
        }
    }

    fun updateEditorTitle(title: String) {
        _editorTitle.value = title
        saveNoteIfNeeded()
    }

    fun updateEditorContent(content: String) {
        if (_editorContent.value != content) {
            // Save state for undo
            if (undoStack.isEmpty() || undoStack.last() != _editorContent.value) {
                undoStack.add(_editorContent.value)
                if (undoStack.size > 50) undoStack.removeAt(0)
            }
            redoStack.clear()
            _editorContent.value = content
            saveNoteIfNeeded()
        }
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            val prevState = undoStack.removeLast()
            redoStack.add(_editorContent.value)
            _editorContent.value = prevState
            saveNoteIfNeeded()
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            val nextState = redoStack.removeLast()
            undoStack.add(_editorContent.value)
            _editorContent.value = nextState
            saveNoteIfNeeded()
        }
    }

    private fun saveNoteIfNeeded() {
        // Auto-save based on preference
        if (settingsManager.autoSave.value) {
            saveCurrentChanges()
        }
    }

    fun saveCurrentChanges() {
        val noteId = _currentNoteId.value ?: return
        val currentTitle = _editorTitle.value
        val currentText = _editorContent.value
        viewModelScope.launch {
            val note = repository.getNoteById(noteId)
            if (note != null) {
                val updatedNote = note.copy(
                    title = currentTitle,
                    content = currentText,
                    lastModified = System.currentTimeMillis(),
                    size = currentText.toByteArray().size.toLong()
                )
                repository.update(updatedNote)
            }
        }
    }

    fun createNewNote(title: String = "未命名文档", content: String = ""): Int {
        var newId = 0
        val note = Note(
            title = title,
            content = content,
            lastModified = System.currentTimeMillis()
        )
        // Direct launch in scope and block slightly to get ID safely
        val job = viewModelScope.launch {
            newId = repository.insert(note).toInt()
        }
        // Let navigation wait if needed or we handle it by returning job/id
        return newId
    }

    // We can also let the UI trigger createNote with callback
    fun createAndOpenNote(onCreated: (Int) -> Unit) {
        viewModelScope.launch {
            val note = Note(
                title = "未命名文档",
                content = "",
                lastModified = System.currentTimeMillis()
            )
            val id = repository.insert(note).toInt()
            openNote(id)
            onCreated(id)
        }
    }

    fun toggleStarred(noteId: Int) {
        viewModelScope.launch {
            val note = repository.getNoteById(noteId)
            if (note != null) {
                repository.update(note.copy(isStarred = !note.isStarred))
            }
        }
    }

    fun trashNote(noteId: Int) {
        viewModelScope.launch {
            repository.trashNote(noteId)
            if (_currentNoteId.value == noteId) {
                _currentNoteId.value = null
            }
        }
    }

    fun restoreNote(noteId: Int) {
        viewModelScope.launch {
            repository.restoreNote(noteId)
        }
    }

    fun deleteNoteForever(note: Note) {
        viewModelScope.launch {
            repository.delete(note)
            if (_currentNoteId.value == note.id) {
                _currentNoteId.value = null
            }
        }
    }

    fun clearTrash() {
        viewModelScope.launch {
            repository.clearTrash()
        }
    }
}

class MainViewModelFactory(
    private val repository: NoteRepository,
    private val settingsManager: SettingsManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository, settingsManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
