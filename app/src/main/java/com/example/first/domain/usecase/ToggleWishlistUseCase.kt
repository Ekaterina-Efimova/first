package com.example.first.domain.usecase

import com.example.first.domain.repository.AppDetailsRepository
import javax.inject.Inject

class ToggleWishlistUseCase @Inject constructor(
    private val repository: AppDetailsRepository
) {
    suspend operator fun invoke(id: String) = repository.toggleWishlist(id)
}