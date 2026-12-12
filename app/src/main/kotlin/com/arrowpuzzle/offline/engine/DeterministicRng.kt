package com.arrowpuzzle.offline.engine

/**
 * Deterministic, platform-independent SplitMix64 PRNG so any level number or
 * daily-challenge date always regenerates the exact same puzzle offline.
 */
class DeterministicRng(seed: Long) {
    private var state: Long = seed

    fun nextLong(): Long {
        state += -0x61c8864680b583ebL
        var z = state
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        return z xor (z ushr 31)
    }

    fun nextInt(bound: Int): Int {
        require(bound > 0) { "bound must be positive" }
        val raw = nextLong() ushr 1
        return (raw % bound.toLong()).toInt()
    }

    fun nextInt(fromInclusive: Int, untilExclusive: Int): Int {
        require(untilExclusive > fromInclusive) { "Empty range [$fromInclusive, $untilExclusive)" }
        return fromInclusive + nextInt(untilExclusive - fromInclusive)
    }

    fun nextFloat(): Float = ((nextLong() ushr 40).toInt() / 16777216f)

    fun nextBoolean(probability: Float = 0.5f): Boolean = nextFloat() < probability

    fun <T> shuffle(list: MutableList<T>) {
        for (i in list.lastIndex downTo 1) {
            val j = nextInt(i + 1)
            val tmp = list[i]
            list[i] = list[j]
            list[j] = tmp
        }
    }

    companion object {
        private const val LEVEL_SALT = 0x51A7B3C9D2E4F601L
        private const val DAILY_SALT = 0x7D3E91A4C6B82F19L

        fun seedForLevel(levelNumber: Int): Long {
            val r = DeterministicRng(levelNumber.toLong() * -0x61c8864680b583ebL xor LEVEL_SALT)
            return r.nextLong()
        }

        fun seedForDaily(epochDay: Long): Long {
            val r = DeterministicRng(epochDay * -0x40a7b892e31b1a47L xor DAILY_SALT)
            return r.nextLong()
        }
    }
}
