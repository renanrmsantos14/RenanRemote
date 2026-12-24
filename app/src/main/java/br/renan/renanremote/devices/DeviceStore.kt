package br.renan.renanremote.devices

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.Executor
import java.util.concurrent.Executors

/**
 * Os aparelhos salvos, na ordem em que aparecem no Início, gravados em [file]. A lista muda na hora;
 * a gravação vai para [io], uma de cada vez e na ordem, para o toque não esperar o disco.
 */
class DeviceStore(private val file: File, private val io: Executor = Executors.newSingleThreadExecutor()) {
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
        _devices.value = devices
        io.execute {
            try {
                write(DeviceJson.encode(devices))
            } catch (e: IOException) {
                // Disco cheio ou erro de E/S: a lista segue valendo nesta sessão e a próxima gravação tenta de novo.
                Log.w("DeviceStore", "Não gravou os aparelhos", e)
            }
        }
    }

    @Synchronized
    private fun change(edit: (List<Device>) -> List<Device>) {
        val next = edit(_devices.value)
        if (next != _devices.value) replaceAll(next)
    }

    private fun read(): List<Device> = try {
        if (file.exists()) DeviceJson.decode(file.readText()) else emptyList()
    } catch (e: IOException) {
        emptyList()
    }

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
