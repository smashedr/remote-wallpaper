package org.cssnr.remotewallpaper.data.remote

import kotlinx.coroutines.flow.Flow

/**
 * Thin repository around [RemoteDao].
 *
 * Keeping data access behind this boundary makes it easy to add validation, sync, or network-backed
 * behavior later without touching UI code.
 */
class RemoteRepository(private val dao: RemoteDao) {

    val remotes: Flow<List<Remote>> = dao.observeAll()

    fun observeById(id: Long): Flow<Remote?> = dao.observeById(id)

    suspend fun getById(id: Long): Remote? = dao.getById(id)

    suspend fun add(remote: Remote): Long = dao.insert(remote)

    suspend fun update(remote: Remote) = dao.update(remote)

    suspend fun delete(remote: Remote) = dao.delete(remote)

    suspend fun deleteByIds(ids: List<Long>) = dao.deleteByIds(ids)

    suspend fun getEnabledRemotes(): List<Remote> = dao.getEnabled()
}
