package com.example.first.domain.usecase

import com.example.first.domain.model.App
import com.example.first.domain.repository.AppsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GetAppsUseCaseTest {

    private lateinit var repository: AppsRepository
    private lateinit var useCase: GetAppsUseCase

    private val apps = listOf(
        App("A", "D", "C", "i"),
        App("B", "D", "C", "i")
    )

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetAppsUseCase(repository)
    }

    @Test
    fun `invoke returns success with apps`() = runTest {
        coEvery { repository.getApps() } returns apps

        val result = useCase()

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        assertEquals("A", result.getOrNull()?.first()?.name)
    }

    @Test
    fun `invoke returns failure on repository exception`() = runTest {
        coEvery { repository.getApps() } throws RuntimeException("network")

        val result = useCase()

        assertTrue(result.isFailure)
        assertEquals("network", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke calls repository once`() = runTest {
        coEvery { repository.getApps() } returns apps
        useCase()
        coVerify(exactly = 1) { repository.getApps() }
    }

    @Test
    fun `invoke returns empty list on empty repository`() = runTest {
        coEvery { repository.getApps() } returns emptyList()
        val result = useCase()
        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow().isEmpty())
    }

    @Test
    fun `invoke does not throw on exception`() = runTest {
        coEvery { repository.getApps() } throws IllegalStateException("x")
        // не должно бросить — runCatching внутри
        val result = useCase()
        assertTrue(result.isFailure)
    }
}