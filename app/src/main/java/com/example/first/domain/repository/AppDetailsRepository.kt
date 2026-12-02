package com.example.first.domain.repository

import com.example.first.domain.model.AppDetails
import kotlinx.coroutines.flow.Flow

interface AppDetailsRepository {
    fun observeAppDetails(id: String): Flow<AppDetails>
    suspend fun toggleWishlist(id: String)
    suspend fun saveIfAbsent(details: AppDetails)
}