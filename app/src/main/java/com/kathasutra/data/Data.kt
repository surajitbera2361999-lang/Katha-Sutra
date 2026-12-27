package com.kathasutra.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// Generic structure: Text (Gita, Ramayan...) -> Section (chapter/kanda) -> Verse
@Entity
data class TextEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val language: String
)

@Entity(indices = [Index("textId")])
data class Section(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val textId: Long,
    val number: Int,
    val title: String,
    val verseCount: Int
)

@Entity(indices = [Index("sectionId")])
data class Verse(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sectionId: Long,
    val number: Int,
    val sanskrit: String,
    val banglaUccharon: String,
    val banglaArtho: String,
    val englishArtho: String = "",
    val storyText: String,
    val contextText: String = "",
    val spiritualText: String = "",
    val personalText: String = "",
    val familyText: String = "",
    val professionalText: String = "",
    val audioMale: String? = null,       // assets/audio/ er file name ba https link
    val audioFemale: String? = null
)

// Bangla artho na thakle English artho dekhabe
val Verse.meaning: String get() = banglaArtho.ifBlank { englishArtho }

@Entity
data class Bookmark(@PrimaryKey val verseId: Long)

@Dao
interface KsDao {
    @Query("SELECT COUNT(*) FROM TextEntity") suspend fun textCount(): Int
    @Insert suspend fun insertText(t: TextEntity): Long
    @Insert suspend fun insertSection(s: Section): Long
    @Insert suspend fun insertVerses(v: List<Verse>)

    @Query("SELECT COUNT(*) FROM Verse") suspend fun verseCount(): Int

    @Query("SELECT * FROM Verse ORDER BY id LIMIT 1 OFFSET :i")
    suspend fun verseByIndex(i: Int): Verse?

    @Query("SELECT * FROM Section WHERE textId = :textId ORDER BY number")
    fun sections(textId: Long): Flow<List<Section>>

    @Query("SELECT * FROM Section WHERE id = :id")
    fun section(id: Long): Flow<Section?>

    @Query("SELECT * FROM Verse WHERE sectionId = :sid ORDER BY number")
    fun verses(sid: Long): Flow<List<Verse>>

    @Query("SELECT * FROM Verse WHERE id = :id")
    fun verse(id: Long): Flow<Verse?>

    @Query("SELECT * FROM Verse WHERE sectionId = :sid AND number = :n LIMIT 1")
    suspend fun verseAt(sid: Long, n: Int): Verse?

    @Query("SELECT v.* FROM Verse v INNER JOIN Bookmark b ON b.verseId = v.id")
    fun bookmarked(): Flow<List<Verse>>

    @Query("SELECT EXISTS(SELECT 1 FROM Bookmark WHERE verseId = :id)")
    fun isBookmarked(id: Long): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addBookmark(b: Bookmark)
    @Query("DELETE FROM Bookmark WHERE verseId = :id") suspend fun removeBookmark(id: Long)
}

@Database(
    entities = [TextEntity::class, Section::class, Verse::class, Bookmark::class],
    version = 3, exportSchema = false
)
abstract class KsDb : RoomDatabase() {
    abstract fun dao(): KsDao
}
