package br.renan.renanremote.ir

import java.io.File

/** Leitor do formato de texto do Flipper (`.ir` e `.irtest`): blocos de `chave: valor` separados por `#`. */
internal fun flipperBlocks(file: File): List<Map<String, String>> {
    val blocks = ArrayList<Map<String, String>>()
    var block = LinkedHashMap<String, String>()
    var key: String? = null
    for (line in file.readLines() + "#") {
        if (line.startsWith("#")) {
            if (block.isNotEmpty()) blocks += block
            block = LinkedHashMap()
            key = null
        } else if (':' in line) {
            key = line.substringBefore(':').trim()
            block[key] = line.substringAfter(':').trim()
        } else if (key != null) {
            // Alguns vetores quebram a linha logo depois de "data:".
            block[key] = (block.getValue(key) + " " + line.trim()).trim()
        }
    }
    return blocks
}

internal fun numbers(text: String): IntArray =
    text.split(' ').filter { it.isNotEmpty() }.map { it.toInt() }.toIntArray()

/** `07 00 00 00` é 0x07: os bytes vêm do menos significativo ao mais. */
internal fun littleEndian(text: String): Long =
    text.split(' ').reversed().fold(0L) { acc, byte -> (acc shl 8) or byte.toLong(16) }

/** A tecla de um bloco parsed; nulo se for bruto ou de protocolo fora do catálogo. */
internal fun parsedCode(block: Map<String, String>): IrCode.Parsed? {
    val protocol = IrProtocol.fromLabel(block["protocol"] ?: return null) ?: return null
    return IrCode.Parsed(protocol, littleEndian(block.getValue("address")), littleEndian(block.getValue("command")))
}
