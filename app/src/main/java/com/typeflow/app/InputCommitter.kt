package com.typeflow.app

/**
 * Converts InputConnection failures into explicit outcomes so the IME can
 * stop cleanly instead of crashing when an editor disconnects.
 */
internal object InputCommitter {
    enum class Result {
        SUCCESS,
        REJECTED,
        CONNECTION_ERROR
    }

    fun commit(action: () -> Boolean): Result = try {
        if (action()) Result.SUCCESS else Result.REJECTED
    } catch (_: RuntimeException) {
        Result.CONNECTION_ERROR
    }
}
