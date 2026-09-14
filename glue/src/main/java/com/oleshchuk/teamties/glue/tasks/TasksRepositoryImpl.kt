package com.oleshchuk.teamties.glue.tasks

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.data.TasksDataRepository
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import com.oleshchuk.teamties.feature.tasks.domain.repositories.TasksRepository
import com.oleshchuk.teamties.glue.tasks.mappers.toDomainTask
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Binds the domain [TasksRepository] to the data layer: loads tasks from the
 * integration service via [TasksDataRepository] and maps them into domain
 * entities. Backed by a [LazyFlowSubject] so the screen gets reloadable
 * (pull-to-refresh) behaviour for free.
 */
@Singleton
internal class TasksRepositoryImpl @Inject constructor(
    private val dataRepository: TasksDataRepository,
) : TasksRepository {

    private val subject = ReloadableSource<List<Task>> {
        emit(dataRepository.getMyTasks().map { it.toDomainTask() })
    }

    override fun getMyTasks(): ListContainerFlow<Task> {
        return subject.listen()
    }

}
