package org.cssnr.remotewallpaper.data.remote

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RemoteDao {
    @Query("SELECT * FROM remotes ORDER BY id DESC")
    fun observeAll(): Flow<List<Remote>>

    @Query("SELECT * FROM remotes WHERE id = :id")
    fun observeById(id: Long): Flow<Remote?>

    @Query("SELECT * FROM remotes WHERE id = :id")
    suspend fun getById(id: Long): Remote?

    @Query("SELECT * FROM remotes WHERE enabled = 1")
    suspend fun getEnabled(): List<Remote>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(remote: Remote): Long

    @Update
    suspend fun update(remote: Remote)

    @Delete
    suspend fun delete(remote: Remote)

    @Query("DELETE FROM remotes WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)
}
