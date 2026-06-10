package id.ak.sdp.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.ak.sdp.data.repository.DefaultTaskRepository
import id.ak.sdp.domain.repository.TaskRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {
    @Binds
    @Singleton
    fun provideTaskRepository(taskRepository: DefaultTaskRepository): TaskRepository
}