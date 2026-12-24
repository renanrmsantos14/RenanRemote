package br.renan.renanremote.ir

/** RC5 e RC6 (Philips): cada bit são duas metades com níveis opostos, do mais significativo ao menos. */
internal object Manchester {
    /** 14 bits de 888 µs por metade: partida, segundo bit de partida, alternância, endereço (5), comando (6). */
    fun rc5(startBit2: Boolean, toggle: Boolean, address: Int, command: Int): IntArray {
        val wave = Wave()
        // No RC5, 1 é desligado e depois ligado.
        fun bit(one: Boolean) {
            wave.add(!one, 888)
            wave.add(one, 888)
        }
        bit(true)
        bit(startBit2)
        bit(toggle)
        for (i in 4 downTo 0) bit(address shr i and 1 == 1)
        for (i in 5 downTo 0) bit(command shr i and 1 == 1)
        return wave.pattern()
    }

    /** Cabeçalho, partida, modo 000, alternância (com o dobro da duração), endereço (8) e comando (8). */
    fun rc6(toggle: Boolean, address: Int, command: Int): IntArray {
        val wave = Wave()
        wave.add(true, 2666)
        wave.add(false, 889)
        // No RC6 é o contrário do RC5: 1 é ligado e depois desligado.
        fun bit(one: Boolean, half: Int = 444) {
            wave.add(one, half)
            wave.add(!one, half)
        }
        bit(true)
        repeat(3) { bit(false) }
        bit(toggle, 888)
        for (i in 7 downTo 0) bit(address shr i and 1 == 1)
        for (i in 7 downTo 0) bit(command shr i and 1 == 1)
        return wave.pattern()
    }

    /** Junta metades seguidas de mesmo nível; o sinal começa e termina ligado. */
    private class Wave {
        private val runs = ArrayList<Int>()

        fun add(on: Boolean, duration: Int) {
            if (runs.isEmpty() && !on) return
            val lastOn = runs.size % 2 == 1
            if (runs.isNotEmpty() && on == lastOn) runs[runs.lastIndex] += duration else runs += duration
        }

        fun pattern(): IntArray = (if (runs.size % 2 == 0) runs.dropLast(1) else runs).toIntArray()
    }
}
