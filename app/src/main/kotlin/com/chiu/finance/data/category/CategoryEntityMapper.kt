package com.chiu.finance.data.category

import com.chiu.finance.domain.category.Category
import com.chiu.finance.domain.category.CategoryKind

fun CategoryEntity.toDomain(): Category =
  Category(
    id = id,
    name = name,
    kind = CategoryKind.valueOf(kind),
    parentId = parentId,
    icon = icon,
    color = color,
    sortOrder = sortOrder,
    archived = archived,
  )

fun Category.toEntity(): CategoryEntity =
  CategoryEntity(
    id = id,
    name = name,
    kind = kind.name,
    parentId = parentId,
    icon = icon,
    color = color,
    sortOrder = sortOrder,
    archived = archived,
  )
