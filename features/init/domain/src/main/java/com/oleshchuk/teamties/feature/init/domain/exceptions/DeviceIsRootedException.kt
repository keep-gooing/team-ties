package com.oleshchuk.teamties.feature.init.domain.exceptions

import com.oleshchuk.teamties.feature.init.domain.resources.InitStringProvider
import com.oleshchuk.teamties.feature.init.domain.exceptions.base.AbstractInitAppException

class DeviceIsRootedException : AbstractInitAppException("Device is rooted") {

    override fun getLocalizedErrorMessage(stringProvider: InitStringProvider): String {
        return stringProvider.deviceIsRootedErrorMessage
    }

}
