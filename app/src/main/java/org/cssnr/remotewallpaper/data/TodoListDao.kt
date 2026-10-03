package org.cssnr.remotewallpaper.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RemoteWallpaperDao {
    @Query("SELECT * FROM todo_lists ORDER BY createdAt")
    fun observeAll(): Flow<List<org.cssnr.remotewallpaper.data.RemoteWallpaperEntity>>

    @Query("SELECT * FROM todo_lists WHERE id = :id")
    fun observeById(id: Long): Flow<org.cssnr.remotewallpaper.data.RemoteWallpaperEntity?>

    @Query("SELECT * FROM todo_items WHERE listId = :listId ORDER BY createdAt")
    fun observeItems(listId: Long): Flow<List<org.cssnr.remotewallpaper.data.TodoItemEntity>>

    @Query("SELECT * FROM todo_items WHERE listId = :listId AND LOWER(text) = LOWER(:text) LIMIT 1")
    suspend fun findItem(listId: Long, text: String): org.cssnr.remotewallpaper.data.TodoItemEntity?

    @Query("SELECT DISTINCT category FROM todo_items WHERE listId = :listId AND category IS NOT NULL")
    suspend fun listCategories(listId: Long): List<String>

    @Insert
    suspend fun insert(list: org.cssnr.remotewallpaper.data.RemoteWallpaperEntity): Long

    @Delete
    suspend fun delete(list: org.cssnr.remotewallpaper.data.RemoteWallpaperEntity)

    @Insert
    suspend fun insertItem(item: org.cssnr.remotewallpaper.data.TodoItemEntity)

    @Query("UPDATE todo_items SET done = :done WHERE id = :id")
    suspend fun setItemDone(id: Long, done: Boolean)

    @Query("UPDATE todo_items SET text = :text, category = :category WHERE id = :id")
    suspend fun updateItem(id: Long, text: String, category: String?)

    @Query("UPDATE todo_lists SET name = :name WHERE id = :id")
    suspend fun renameList(id: Long, name: String)

    @Query("DELETE FROM todo_items WHERE id = :id")
    suspend fun deleteItem(id: Long)

    @Query("UPDATE todo_items SET done = 0, category = COALESCE(:category, category) WHERE id = :id")
    suspend fun resurrectItem(id: Long, category: String?)

    @Query("UPDATE todo_lists SET hideCompleted = :hideCompleted WHERE id = :id")
    suspend fun setHideCompleted(id: Long, hideCompleted: Boolean)

    @Query("UPDATE todo_items SET done = :done WHERE listId = :listId")
    suspend fun setAllItemsDone(listId: Long, done: Boolean)
}