package com.oleshchuk.teamties.core.essentials.exceptions.mapper

/**
 * A mapper that can localize exception messages making them readable for
 * users of the app. The resulting strings can be displayed in UI, dialogs, toasts, etc.
 */
interface ExceptionToMessageMapper {

    /**
     * Get a localized error message for the specified [Exception].
     */
    fun getLocalizedMessage(exception: Exception): String

    /**
     * A companion object that allows to access an [ExceptionToMessageMapper]
     * instance directly:
     *
     * ```
     * val message = ExceptionToMessageMapper.getLocalizedMessage(exception)
     * showErrorDialog(message)
     * ```
     */
    companion object : ExceptionToMessageMapper {

        private var instance: ExceptionToMessageMapper = EmptyExceptionToMessageMapper()

        override fun getLocalizedMessage(exception: Exception): String {
            return instance.getLocalizedMessage(exception)
        }

        fun set(mapper: ExceptionToMessageMapper) {
            this.instance = mapper
        }

        fun reset() {
            instance = EmptyExceptionToMessageMapper()
        }
    }

}
