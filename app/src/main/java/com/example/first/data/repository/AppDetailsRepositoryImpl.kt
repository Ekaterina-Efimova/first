package com.example.first.data.repository

import com.example.first.data.db.dao.AppDetailsDao
import com.example.first.data.mapper.toDomain
import com.example.first.data.mapper.toEntity
import com.example.first.domain.model.AppDetails
import com.example.first.domain.repository.AppDetailsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AppDetailsRepositoryImpl @Inject constructor(
    private val appDetailsDao: AppDetailsDao
) : AppDetailsRepository {

    override fun observeAppDetails(id: String): Flow<AppDetails> =
        appDetailsDao.getAppDetails(id).map { entity ->
            entity?.toDomain() ?: AppDetails(
                id = id,
                name = "Неизвестно",
                developer = "",
                category = com.example.first.domain.model.Category.APP,
                ageRating = 0,
                size = 0f,
                description = "",
                isInWishlist = false
            )
        }

    override suspend fun toggleWishlist(id: String) {
        val current = appDetailsDao.getAppDetails(id).first()
        if (current != null) {
            appDetailsDao.updateWishlistStatus(id, !current.isInWishlist)
        }
    }

    override suspend fun saveIfAbsent(details: AppDetails) {
        if (appDetailsDao.getAppDetails(details.id).first() == null) {
            appDetailsDao.insert(details.toEntity())
        }
    }
}