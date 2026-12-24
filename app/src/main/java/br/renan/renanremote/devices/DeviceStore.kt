package br.renan.renanremote.devices

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Os aparelhos salvos, na ordem em que aparecem no Início, gravados em [file]. */
class DeviceStore(private val file: File) {
    private val _devices = MutableStateFlow(read())
    val devices: StateFlow<List<Device>> = _devices.asStateFlow()

    /** Falso até a primeira gravação: é o que diz se a migração ainda não rodou. */
    val saved: Boolean get() = file.exists()

    fun add(device: Device) = change { it + device }

    /** Troca o aparelho de mesmo id; se ele já foi excluído, não faz nada. */
    fun update(device: Device) = change { list -> list.map { if (it.id == device.id) device else it } }

    fun remove(id: String) = change { list -> list.filterNot { it.id == id } }

    fun move(id: String, toIndex: Int) = change { list ->
        val device = list.firstOrNull { it.id == id } ?: return@change list
        (list - device).toMutableList().apply { add(toIndex.coerceIn(0, size), device) }
    }

    /** Grava a lista inteira de uma vez, mesmo vazia. */
    @Synchronized
    fun replaceAll(devices: List<Device>) {
        write(DeviceJson.encode(devices))
        _devices.value = devices
    }

    @Synchronized
    private fun change(edit: (List<Device>) -> List<Device>) {
        val next = edit(_devices.value)
        if (next != _devices.value) replaceAll(next)
    }

    private fun read(): List<Device> =
        if (file.exists()) DeviceJson.decode(file.readText()) else emptyList()

    // Arquivo temporário e troca de nome: o app morrendo no meio não deixa a lista pela metade.
    private fun write(text: String) {
        val temp = File(file.path + ".tmp")
        FileOutputStream(temp).use {
            it.write(text.toByteArray())
            it.fd.sync()
        }
        Files.move(temp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    }
}
