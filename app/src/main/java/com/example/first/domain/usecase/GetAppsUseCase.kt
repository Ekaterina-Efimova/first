package com.example.first.domain.usecase

import com.example.first.domain.model.App
import com.example.first.domain.repository.AppsRepository
import javax.inject.Inject

class GetAppsUseCase @Inject constructor(
    private val repository: AppsRepository
) {
    suspend operator fun invoke(): Result<List<App>> = runCatching {
        repository.getApps()
    }
}