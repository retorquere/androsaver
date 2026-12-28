package com.androsaver

internal class PhotoQueue<T>(
    private val isShown: (T) -> Boolean = { false },
    private val onAllShown: () -> Unit = {}
) {
    companion object {
        private const val LOOKAHEAD = 10
    }

    private var pool = emptyList<T>()
    private var poolIndex = 0
    private val history = mutableListOf<T>()
    private var position = -1
    private val pending = ArrayDeque<T>()

    internal val upcoming: List<T>
        get() = history.drop(position + 1) + pending

    fun updatePool(items: List<T>) {
        pool = items.toList()
        poolIndex = 0
        pending.clear()
        fill()
    }

    fun next(): T? {
        if (position + 1 < history.size) return history[++position]
        val item = pending.removeFirstOrNull() ?: return null
        history.add(item)
        position++
        fill()
        return item
    }

    fun previous(): T? {
        if (position <= 0) return null
        return history[--position]
    }

    private fun fill() {
        while (pending.size < LOOKAHEAD && pool.isNotEmpty()) {
            val index = nextUnshownIndex() ?: run {
                onAllShown()
                nextUnshownIndex() ?: poolIndex
            }
            pending.addLast(pool[index])
            poolIndex = (index + 1) % pool.size
        }
    }

    // Scans one lap of the pool for a photo that is neither shown yet nor already queued.
    private fun nextUnshownIndex(): Int? {
        for (offset in pool.indices) {
            val index = (poolIndex + offset) % pool.size
            val item = pool[index]
            if (!isShown(item) && item !in pending) return index
        }
        return null
    }
}
