package com.example.first.domain.usecase

import com.example.first.domain.model.AppDetails
import com.example.first.domain.repository.AppDetailsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAppDetailsUseCase @Inject constructor(
    private val repository: AppDetailsRepository
) {
    operator fun invoke(id: String): Flow<AppDetails> = repository.observeAppDetails(id)
}