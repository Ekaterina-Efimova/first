package com.example.first.domain.usecase

import com.example.first.domain.repository.AppsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GetAppRatingsUseCaseTest {

    private lateinit var repository: AppsRepository
    private lateinit var useCase: GetAppRatingsUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetAppRatingsUseCase(repository)
    }

    @Test
    fun `sequentially delegates to repository`() = runTest {
        coEvery { repository.getRatingsSequentially(any()) } returns mapOf("a" to 1f)
        val result = useCase.sequentially(listOf("a"))
        assertEquals(1f, result["a"])
        coVerify(exactly = 1) { repository.getRatingsSequentially(listOf("a")) }
    }

    @Test
    fun `inParallel delegates to repository`() = runTest {
        coEvery { repository.getRatingsInParallel(any()) } returns mapOf("a" to 1f)
        val result = useCase.inParallel(listOf("a"))
        assertEquals(1f, result["a"])
        coVerify(exactly = 1) { repository.getRatingsInParallel(listOf("a")) }
    }

    @Test
    fun `sequentially returns empty map for empty input`() = runTest {
        coEvery { repository.getRatingsSequentially(emptyList()) } returns emptyMap()
        assert(useCase.sequentially(emptyList()).isEmpty())
    }

    @Test
    fun `inParallel returns empty map for empty input`() = runTest {
        coEvery { repository.getRatingsInParallel(emptyList()) } returns emptyMap()
        assert(useCase.inParallel(emptyList()).isEmpty())
    }

    @Test
    fun `sequentially propagates exception`() = runTest {
        coEvery { repository.getRatingsSequentially(any()) } throws RuntimeException("e")
        try {
            useCase.sequentially(listOf("a"))
            throw AssertionError("Expected")
        } catch (e: RuntimeException) {
            assertEquals("e", e.message)
        }
    }

    @Test
    fun `inParallel propagates exception`() = runTest {
        coEvery { repository.getRatingsInParallel(any()) } throws RuntimeException("e")
        try {
            useCase.inParallel(listOf("a"))
            throw AssertionError("Expected")
        } catch (e: RuntimeException) {
            assertEquals("e", e.message)
        }
    }
}