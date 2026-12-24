package br.renan.renanremote.catalog

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap

/**
 * O catálogo que vai dentro do app. Cada tipo é lido na primeira vez que alguém pede e fica na memória.
 * [open] abre um arquivo dos assets: `CatalogAssets(context.assets::open)`.
 */
class CatalogAssets(private val open: (String) -> InputStream) {
    private val cache = ConcurrentHashMap<DeviceType, List<Profile>>()

    suspend fun profiles(type: DeviceType): List<Profile> = cache[type] ?: withContext(Dispatchers.IO) {
        open("catalogo/${type.fileName}").reader().use { CatalogReader.read(type, it) }.also { cache[type] = it }
    }
}
