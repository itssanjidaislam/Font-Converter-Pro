package com.fontconverterpro.core.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "documents")
data class Document(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val created: Long,
    val updated: Long,
)

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents ORDER BY updated DESC")
    fun all(): Flow<List<Document>>

    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun get(id: Long): Document?

    @Insert
    suspend fun insert(document: Document): Long

    @Query("UPDATE documents SET content = :content, updated = :now WHERE id = :id AND content != :content")
    suspend fun saveContent(id: Long, content: String, now: Long)

    @Query("UPDATE documents SET title = :title, updated = :now WHERE id = :id")
    suspend fun rename(id: Long, title: String, now: Long)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun delete(id: Long)
}

@Database(entities = [Document::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun documents(): DocumentDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): DocumentDao = (instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "documents.db")
                .build().also { instance = it }
        }).documents()
    }
}
