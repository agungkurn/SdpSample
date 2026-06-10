package id.ak.sdp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import id.ak.sdp.data.room_entity.TaskDetailsEntity
import id.ak.sdp.data.room_entity.TaskEntity
import id.ak.sdp.data.room_entity.TaskStatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM TaskStatusEntity")
    suspend fun getAllStatus(): List<TaskStatusEntity>

    @Query(
        "SELECT t.id, t.title, t.description, t.createdAt, t.updatedAt, t.statusId, s.name AS statusName " +
                "FROM TaskEntity AS t " +
                "INNER JOIN TaskStatusEntity AS s " +
                "ON t.statusId = s.id " +
                "WHERE t.statusId IN (:statusIds)" +
                "ORDER BY t.updatedAt DESC"
    )
    fun getAllTasks(statusIds: List<Int>): Flow<List<TaskDetailsEntity>>

    @Query(
        "SELECT t.id, t.title, t.description, t.createdAt, t.updatedAt, t.statusId, s.name AS statusName " +
                "FROM TaskEntity AS t " +
                "INNER JOIN TaskStatusEntity AS s " +
                "ON t.statusId = s.id " +
                "WHERE t.id = :id"
    )
    fun getTaskByIdFlow(id: Int): Flow<TaskDetailsEntity?>

    @Query(
        "SELECT t.id, t.title, t.description, t.createdAt, t.updatedAt, t.statusId, s.name AS statusName " +
                "FROM TaskEntity AS t " +
                "INNER JOIN TaskStatusEntity AS s " +
                "ON t.statusId = s.id " +
                "WHERE t.id = :id"
    )
    suspend fun getTaskById(id: Int): TaskDetailsEntity?

    @Insert
    suspend fun createTask(task: TaskEntity)

    @Insert
    suspend fun populateStatus(vararg status: TaskStatusEntity)

    @Query(
        "UPDATE TaskEntity " +
                "SET title = :title, description = :description, statusId = :statusId, updatedAt = :updatedAt " +
                "WHERE id = :id"
    )
    suspend fun updateTask(
        id: Int,
        title: String,
        description: String?,
        statusId: Int,
        updatedAt: Long
    )

    @Query("DELETE FROM TaskEntity WHERE id = :taskId")
    suspend fun deleteTask(taskId: Int)
}