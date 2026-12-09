package com.chiu.finance.data.budget

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {

  @Query("SELECT * FROM savings_goals ORDER BY archived ASC, sortOrder ASC, name COLLATE NOCASE ASC")
  fun observeGoals(): Flow<List<SavingsGoalEntity>>

  @Query(
    "SELECT * FROM savings_goals WHERE archived = 0 " +
      "ORDER BY sortOrder ASC, name COLLATE NOCASE ASC"
  )
  fun observeActiveGoals(): Flow<List<SavingsGoalEntity>>

  @Query("SELECT * FROM goal_contributions ORDER BY dateEpochDay DESC, id DESC")
  fun observeContributions(): Flow<List<GoalContributionEntity>>

  @Upsert suspend fun upsertGoal(entity: SavingsGoalEntity)

  @Query("UPDATE savings_goals SET archived = 1 WHERE id = :id")
  suspend fun archiveGoal(id: String)

  @Upsert suspend fun upsertContribution(entity: GoalContributionEntity)
}
