package com.example.first.data.mapper

import com.example.first.data.db.entity.AppDetailsEntity
import com.example.first.domain.model.AppDetails
import com.example.first.domain.model.Category

fun AppDetailsEntity.toDomain(): AppDetails = AppDetails(
    id = id,
    name = name,
    developer = developer,
    category = runCatching { Category.valueOf(category) }.getOrDefault(Category.APP),
    ageRating = ageRating,
    size = size,
    description = description,
    isInWishlist = isInWishlist
)

fun AppDetails.toEntity(): AppDetailsEntity = AppDetailsEntity(
    id = id,
    name = name,
    developer = developer,
    category = category.name,
    ageRating = ageRating,
    size = size,
    description = description,
    isInWishlist = isInWishlist
)