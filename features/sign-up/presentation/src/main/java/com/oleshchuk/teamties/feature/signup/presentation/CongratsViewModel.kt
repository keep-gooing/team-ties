package com.oleshchuk.teamties.feature.signup.presentation

import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CongratsViewModel @Inject constructor(
    private val router: SignUpRouter,
) : AbstractViewModel() {

    fun goBackToSignIn() = router.goBackToSignIn()

}
