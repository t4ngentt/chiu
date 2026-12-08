package com.chiu.finance.data.category

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "categories", indices = [Index("parentId"), Index("archived")])
data class CategoryEntity(
  @PrimaryKey val id: String,
  val name: String,
  val kind: String,
  val parentId: String?,
  val icon: String?,
  val color: String?,
  val sortOrder: Int,
  val archived: Boolean,
)
