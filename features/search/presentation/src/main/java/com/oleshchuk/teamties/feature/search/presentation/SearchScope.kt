package com.oleshchuk.teamties.feature.search.presentation

import androidx.annotation.StringRes

enum class SearchScope(@param:StringRes val labelRes: Int) {
    ALL(R.string.search_scope_all),
    TASKS(R.string.search_group_tasks),
    MESSAGES(R.string.search_group_messages),
    HELP(R.string.search_group_help),
}
