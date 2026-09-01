package com.oleshchuk.teamties.feature.init.domain.resources

import com.oleshchuk.teamties.core.essentials.resources.StringProvider

interface InitStringProvider : StringProvider {
    val deviceIsRootedErrorMessage: String
}
