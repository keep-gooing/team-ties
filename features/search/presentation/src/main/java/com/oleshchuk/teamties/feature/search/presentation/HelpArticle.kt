package com.oleshchuk.teamties.feature.search.presentation

import androidx.annotation.StringRes

enum class HelpAction(@param:StringRes val labelRes: Int) {
    OPEN_TASKS(R.string.search_help_action_tasks),
    CREATE_TASK(R.string.search_help_action_create_task),
    OPEN_CHATS(R.string.search_help_action_chats),
    OPEN_DIRECTORY(R.string.search_help_action_directory),
    OPEN_CALENDAR(R.string.search_help_action_calendar),
}

enum class HelpArticle(
    @param:StringRes val titleRes: Int,
    @param:StringRes val bodyRes: Int,
    val action: HelpAction?,
) {
    CREATE_TASK(R.string.search_help_create_task_title, R.string.search_help_create_task_body, HelpAction.CREATE_TASK),
    CHANGE_STATUS(R.string.search_help_change_status_title, R.string.search_help_change_status_body, HelpAction.OPEN_TASKS),
    COMMENT_TASK(R.string.search_help_comment_title, R.string.search_help_comment_body, HelpAction.OPEN_TASKS),
    MESSAGE_COLLEAGUE(R.string.search_help_message_title, R.string.search_help_message_body, HelpAction.OPEN_DIRECTORY),
    FIND_CHAT(R.string.search_help_chats_title, R.string.search_help_chats_body, HelpAction.OPEN_CHATS),
    CALENDAR(R.string.search_help_calendar_title, R.string.search_help_calendar_body, HelpAction.OPEN_CALENDAR),
    SEARCH_TIPS(R.string.search_help_tips_title, R.string.search_help_tips_body, null),
}
