package com.example.first.domain.usecase

import com.example.first.domain.repository.AppsRepository
import javax.inject.Inject

class GetAppRatingsUseCase @Inject constructor(
    private val repository: AppsRepository
) {
    suspend fun sequentially(ids: List<String>): Map<String, Float> =
        repository.getRatingsSequentially(ids)

    suspend fun inParallel(ids: List<String>): Map<String, Float> =
        repository.getRatingsInParallel(ids)
}