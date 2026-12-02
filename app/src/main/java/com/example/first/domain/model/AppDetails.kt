package com.example.first.domain.model

enum class Category { APP, GAME }

data class AppDetails(
    val id: String = "",                 // добавьте, если ещё нет — нужен для toggle
    val name: String,
    val developer: String,
    val category: Category,
    val ageRating: Int,
    val size: Float,
    val description: String,
    val isInWishlist: Boolean = false    // ← новое
)