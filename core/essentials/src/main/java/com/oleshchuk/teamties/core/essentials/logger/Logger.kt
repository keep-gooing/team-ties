package com.oleshchuk.teamties.core.essentials.logger

/**
 * Universal logger accessible from any location in the code.
 */
interface Logger {

    /**
     * Log a debug [message].
     */
    fun d(message: String)

    /**
     * Log an [exception] with optional [message].
     */
    fun e(exception: Exception, message: String = "Error!")

    /**
     * A companion object that allows to access a [Logger] instance directly:
     *
     * ```
     * Logger.d("test")
     * ```
     */
    companion object : Logger {

        private var instance: Logger = DefaultLogger

        override fun d(message: String) {
            instance.d(message)
        }

        override fun e(exception: Exception, message: String) {
            instance.e(exception, message)
        }

        fun set(logger: Logger) {
            this.instance = logger
        }

        fun reset() {
            instance = DefaultLogger
        }
    }
}
