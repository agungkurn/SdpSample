package id.ak.sdp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import id.ak.sdp.data.room_entity.TaskEntity
import id.ak.sdp.data.room_entity.TaskStatusEntity

@Database(entities = [TaskEntity::class, TaskStatusEntity::class], version = 1)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}