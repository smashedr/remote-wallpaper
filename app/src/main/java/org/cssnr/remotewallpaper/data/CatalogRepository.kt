package org.cssnr.remotewallpaper.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream

private const val ITEMS_ASSET = "items.json"

class CatalogRepository(
    private val context: Context,
    private val dao: org.cssnr.remotewallpaper.data.CatalogDao,
) {

    private val json: Json = Json { ignoreUnknownKeys = true }
    private val mutateLock = Mutex()
    private var cachedFile: org.cssnr.remotewallpaper.data.ItemsFile? = null

    fun observeCategories(): Flow<List<org.cssnr.remotewallpaper.data.CategoryEntity>> = dao.observeCategories()

    fun autocomplete(prefix: String, limit: Int = 50): Flow<List<org.cssnr.remotewallpaper.data.CatalogSuggestion>> =
        dao.autocomplete(prefix, limit)

    suspend fun ensureSeeded() = mutateLock.withLock {
        withContext(Dispatchers.IO) {
            val file = cachedItemsFile()
            val current = dao.dataVersion(_root_ide_package_.org.cssnr.remotewallpaper.data.CATALOG_DATA_VERSION) ?: 0L
            if (file.version.toLong() > current) {
                val categories = file.categories.mapIndexed { index, category ->
                    _root_ide_package_.org.cssnr.remotewallpaper.data.CategoryEntity(
                        id = (index + 1).toLong(),
                        name = category.name
                    )
                }
                val items = file.categories.flatMapIndexed { index, category ->
                    category.items.map {
                        _root_ide_package_.org.cssnr.remotewallpaper.data.CatalogItemEntity(
                            name = it,
                            categoryId = (index + 1).toLong()
                        )
                    }
                }
                dao.reseed(categories, items, file.version.toLong())
            }
        }
    }

    @OptIn(ExperimentalSerializationApi::class)
    private fun readItemsFile(): org.cssnr.remotewallpaper.data.ItemsFile {
        val input = context.assets.open(_root_ide_package_.org.cssnr.remotewallpaper.data.ITEMS_ASSET)
        return input.use { json.decodeFromStream<org.cssnr.remotewallpaper.data.ItemsFile>(it) }
    }

    private fun cachedItemsFile(): org.cssnr.remotewallpaper.data.ItemsFile {
        cachedFile?.let { return it }
        return readItemsFile().also { cachedFile = it }
    }
}