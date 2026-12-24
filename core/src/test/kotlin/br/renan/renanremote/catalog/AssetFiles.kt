package br.renan.renanremote.catalog

import java.io.File

/** O asset de verdade, o mesmo que vai dentro do app. */
internal val catalogFolder = File("../app/src/main/assets/catalogo")

internal fun readCatalog(type: DeviceType): List<Profile> =
    File(catalogFolder, type.fileName).reader().use { CatalogReader.read(type, it) }
