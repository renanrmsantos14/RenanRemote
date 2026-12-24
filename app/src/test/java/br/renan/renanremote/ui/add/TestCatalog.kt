package br.renan.renanremote.ui.add

import br.renan.renanremote.catalog.CatalogReader
import br.renan.renanremote.catalog.DeviceType
import br.renan.renanremote.catalog.Profile
import java.io.File

/** O catálogo de verdade, o mesmo arquivo que vai no APK. */
internal fun realCatalog(type: DeviceType): List<Profile> =
    File("src/main/assets/catalogo", type.fileName).reader().use { CatalogReader.read(type, it) }
