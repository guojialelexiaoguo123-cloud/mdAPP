package com.example.data

import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {

    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()

    val starredNotes: Flow<List<Note>> = noteDao.getStarredNotes()

    val trashedNotes: Flow<List<Note>> = noteDao.getTrashedNotes()

    fun searchNotes(query: String): Flow<List<Note>> {
        return if (query.isBlank()) noteDao.getAllNotes() else noteDao.searchNotes(query)
    }

    fun searchStarredNotes(query: String): Flow<List<Note>> {
        return if (query.isBlank()) noteDao.getStarredNotes() else noteDao.searchStarredNotes(query)
    }

    suspend fun getNoteById(id: Int): Note? {
        return noteDao.getNoteById(id)
    }

    fun observeNoteById(id: Int): Flow<Note?> {
        return noteDao.observeNoteById(id)
    }

    suspend fun insert(note: Note): Long {
        return noteDao.insertNote(note)
    }

    suspend fun update(note: Note) {
        noteDao.updateNote(note)
    }

    suspend fun delete(note: Note) {
        noteDao.deleteNote(note)
    }

    suspend fun trashNote(id: Int) {
        val note = noteDao.getNoteById(id)
        if (note != null) {
            noteDao.updateNote(
                note.copy(
                    isTrashed = true,
                    trashedTime = System.currentTimeMillis(),
                    lastModified = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun restoreNote(id: Int) {
        val note = noteDao.getNoteById(id)
        if (note != null) {
            noteDao.updateNote(
                note.copy(
                    isTrashed = false,
                    trashedTime = null,
                    lastModified = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun clearTrash() {
        noteDao.clearTrash()
    }
}
