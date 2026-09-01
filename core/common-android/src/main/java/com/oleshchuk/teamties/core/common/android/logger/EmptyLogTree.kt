package com.oleshchuk.teamties.core.common.android.logger

import timber.log.Timber

internal object EmptyLogTree : Timber.Tree() {

    override fun log(
        priority: Int,
        tag: String?,
        message: String,
        t: Throwable?
    ) = Unit

}
