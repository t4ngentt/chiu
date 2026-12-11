package com.chiu.finance.data.tag

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tags", indices = [Index("archived")])
data class TagEntity(
  @PrimaryKey val id: String,
  val name: String,
  val icon: String?,
  val color: String,
  val archived: Boolean,
)
