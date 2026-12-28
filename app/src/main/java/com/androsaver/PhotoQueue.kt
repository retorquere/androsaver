package com.androsaver

internal class PhotoQueue<T> {
    companion object {
        private const val LOOKAHEAD = 10
    }

    private var pool = emptyList<T>()
    private var poolIndex = 0
    private val history = mutableListOf<T>()
    private var position = -1
    private val pending = ArrayDeque<T>()

    /**
     * When set, the queue is replenished from this instead of the pool: it receives the number of
     * photos wanted and the already queued ones to exclude, and returns random unviewed photos.
     */
    var replenish: ((Int, List<T>) -> List<T>)? = null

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
        replenish?.let { source ->
            while (pending.size < LOOKAHEAD) {
                // The latest history entries may not have been displayed (and flagged viewed) yet.
                val batch = source(LOOKAHEAD - pending.size, pending.toList() + history.takeLast(2))
                if (batch.isEmpty()) return
                pending.addAll(batch)
            }
            return
        }
        while (pending.size < LOOKAHEAD && pool.isNotEmpty()) {
            pending.addLast(pool[poolIndex])
            poolIndex = (poolIndex + 1) % pool.size
        }
    }
}
