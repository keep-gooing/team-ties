package com.oleshchuk.teamties.glue

internal inline fun <reified E : Exception, T> rethrowMapped(
    transform: (E) -> Exception,
    block: () -> T,
): T {
    try {
        return block()
    } catch (e: Exception) {
        throw if (e is E) transform(e) else e
    }
}
