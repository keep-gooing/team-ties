package com.oleshchuk.teamties.data

import com.oleshchuk.teamties.data.tasks.entities.DataNewTask
import com.oleshchuk.teamties.data.tasks.entities.DataTask
import com.oleshchuk.teamties.data.tasks.entities.DataTaskComment
import com.oleshchuk.teamties.data.tasks.entities.DataTaskDetails

interface TasksDataRepository {

    suspend fun getMyTasks(): List<DataTask>

    suspend fun getTaskDetails(taskKey: String): DataTaskDetails

    suspend fun createTask(newTask: DataNewTask): DataTask

    suspend fun addComment(taskKey: String, body: String): DataTaskComment

    suspend fun transitionTask(taskKey: String, targetStatus: String): DataTask

}
