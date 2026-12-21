package com.example.spenddo.data.mapper

import com.example.spenddo.data.local.entity.CategoryEntity
import com.example.spenddo.domain.model.Category

fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name
)
