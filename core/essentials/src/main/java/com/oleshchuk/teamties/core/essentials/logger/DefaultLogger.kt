package com.oleshchuk.teamties.core.essentials.logger

/**
 * A default implementation of [Logger] that just prints log messages
 * into stdout.
 */
object DefaultLogger : Logger {

    override fun d(message: String) {
        println("DEBUG: $message")
    }

    override fun e(exception: Exception, message: String) {
        println("ERROR: $message")
        exception.printStackTrace()
    }

}
