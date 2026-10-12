package com.learnlite.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.learnlite.app.data.local.entity.RevisionActivityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RevisionActivityDao {
    @Query("SELECT * FROM revision_activities ORDER BY timestamp DESC")
    fun getAllActivities(): Flow<List<RevisionActivityEntity>>

    @Query("SELECT * FROM revision_activities WHERE timestamp >= :sinceTimestamp ORDER BY timestamp DESC")
    fun getActivitiesSince(sinceTimestamp: Long): Flow<List<RevisionActivityEntity>>

    @Query("SELECT COUNT(*) FROM revision_activities WHERE timestamp >= :sinceTimestamp")
    fun getActivityCountSince(sinceTimestamp: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: RevisionActivityEntity)
}
