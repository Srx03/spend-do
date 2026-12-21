package com.spenddo.data.mapper

import com.spenddo.data.local.entity.CategoryEntity
import com.spenddo.domain.model.Category

fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name
)
