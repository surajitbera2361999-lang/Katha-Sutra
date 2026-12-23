package com.kathasutra

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.kathasutra.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val db = Room.databaseBuilder(app, KsDb::class.java, "kathasutra.db").build()
    val dao = db.dao()
    val speaker = Speaker(app)
    val fontScale = MutableStateFlow(1f)
    val ready = MutableStateFlow(false)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            Seeder.seedIfEmpty(app, dao)
            ready.value = true
        }
    }

    fun sections() = dao.sections(1)
    fun section(id: Long) = dao.section(id)
    fun verses(sid: Long) = dao.verses(sid)
    fun verse(id: Long) = dao.verse(id)
    fun bookmarks() = dao.bookmarked()
    fun isBookmarked(id: Long) = dao.isBookmarked(id)

    fun toggleBookmark(id: Long, current: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        if (current) dao.removeBookmark(id) else dao.addBookmark(Bookmark(id))
    }

    suspend fun neighbour(v: Verse, delta: Int): Verse? = dao.verseAt(v.sectionId, v.number + delta)

    override fun onCleared() { speaker.shutdown() }
}
