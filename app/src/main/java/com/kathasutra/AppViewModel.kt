package com.kathasutra

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.kathasutra.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val db = Room.databaseBuilder(app, KsDb::class.java, "kathasutra.db")
        .fallbackToDestructiveMigration()
        .build()
    val dao = db.dao()
    val speaker = Speaker(app)
    val audio = AudioPlayer(app)
    val fontScale = MutableStateFlow(1f)
    val voice = MutableStateFlow("male")          // "male" ba "female"
    val daily = MutableStateFlow<Verse?>(null)
    val ready = MutableStateFlow(false)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            Seeder.seedIfEmpty(app, dao)
            val n = dao.verseCount()
            if (n > 0) {
                val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                daily.value = dao.verseByIndex(day % n)
            }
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

    override fun onCleared() { speaker.shutdown(); audio.release() }
}
