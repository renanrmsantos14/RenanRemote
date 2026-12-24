package br.renan.renanremote.catalog

import java.io.File

internal val catalogFolder = File("../app/src/main/assets/catalogo")

internal fun readCatalog(type: DeviceType): List<Profile> =
    File(catalogFolder, type.fileName).reader().use { CatalogReader.read(type, it) }
