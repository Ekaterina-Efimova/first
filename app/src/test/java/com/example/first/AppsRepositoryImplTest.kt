package com.example.first.data.repository

import com.example.first.data.api.AppsApi
import com.example.first.data.dto.CatalogAppDto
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
class AppsRepositoryImplTest {

    private lateinit var api: AppsApi
    private lateinit var repository: AppsRepositoryImpl

    private val sampleDtos = listOf(
        CatalogAppDto("1", "App 1", "D1", "GAME", "i1"),
        CatalogAppDto("2", "App 2", "D2", "APP", "i2"),
        CatalogAppDto("3", "App 3", null, null, null)
    )

    @Before
    fun setup() {
        api = mockk()
        repository = AppsRepositoryImpl(api)
    }

    // ---------- getApps ----------

    @Test
    fun `getApps returns mapped list`() = runTest {
        coEvery { api.getCatalog() } returns sampleDtos

        val result = repository.getApps()

        assertEquals(3, result.size)
        assertEquals("App 1", result[0].name)
        assertEquals("GAME", result[0].category)
        assertEquals("Описание отсутствует", result[2].description)
    }

    @Test
    fun `getApps returns empty list when api returns empty`() = runTest {
        coEvery { api.getCatalog() } returns emptyList()
        assertTrue(repository.getApps().isEmpty())
    }

    @Test
    fun `getApps calls api exactly once`() = runTest {
        coEvery { api.getCatalog() } returns sampleDtos
        repository.getApps()
        coVerify(exactly = 1) { api.getCatalog() }
    }

    @Test
    fun `getApps propagates exception from api`() = runTest {
        coEvery { api.getCatalog() } throws RuntimeException("network")
        try {
            repository.getApps()
            throw AssertionError("Expected exception")
        } catch (e: RuntimeException) {
            assertEquals("network", e.message)
        }
    }

    @Test
    fun `getApps preserves order of api response`() = runTest {
        coEvery { api.getCatalog() } returns sampleDtos
        val names = repository.getApps().map { it.name }
        assertEquals(listOf("App 1", "App 2", "App 3"), names)
    }

    // ---------- getRatingsSequentially ----------

    @Test
    fun `sequential returns rating for each id`() = runTest {
        coEvery { api.getRating(any()) } returns 4.5f

        val result = repository.getRatingsSequentially(listOf("a", "b", "c"))

        assertEquals(3, result.size)
        assertEquals(4.5f, result["a"])
        assertEquals(4.5f, result["b"])
        assertEquals(4.5f, result["c"])
    }

    @Test
    fun `sequential calls api once per id`() = runTest {
        coEvery { api.getRating(any()) } returns 4.0f
        repository.getRatingsSequentially(listOf("a", "b", "c"))
        coVerify(exactly = 1) { api.getRating("a") }
        coVerify(exactly = 1) { api.getRating("b") }
        coVerify(exactly = 1) { api.getRating("c") }
    }

    @Test
    fun `sequential with empty ids returns empty map`() = runTest {
        assertTrue(repository.getRatingsSequentially(emptyList()).isEmpty())
        coVerify(exactly = 0) { api.getRating(any()) }
    }

    @Test
    fun `sequential stops on first failure and propagates`() = runTest {
        coEvery { api.getRating("a") } returns 1f
        coEvery { api.getRating("b") } throws RuntimeException("boom")
        coEvery { api.getRating("c") } returns 3f

        try {
            repository.getRatingsSequentially(listOf("a", "b", "c"))
            throw AssertionError("Expected exception")
        } catch (e: RuntimeException) {
            assertEquals("boom", e.message)
        }
        // "c" не должен быть запрошен
        coVerify(exactly = 0) { api.getRating("c") }
    }

    @Test
    fun `sequential result keys match input ids`() = runTest {
        coEvery { api.getRating(any()) } returns 5f
        val ids = listOf("x", "y")
        val result = repository.getRatingsSequentially(ids)
        assertEquals(ids.toSet(), result.keys)
    }

    // ---------- getRatingsInParallel ----------

    @Test
    fun `parallel returns rating for each id`() = runTest {
        coEvery { api.getRating(any()) } returns 3.7f

        val result = repository.getRatingsInParallel(listOf("a", "b", "c"))

        assertEquals(3, result.size)
        assertEquals(3.7f, result["a"])
    }

    @Test
    fun `parallel with empty ids returns empty map`() = runTest {
        assertTrue(repository.getRatingsInParallel(emptyList()).isEmpty())
        coVerify(exactly = 0) { api.getRating(any()) }
    }

    @Test
    fun `parallel calls api once per id`() = runTest {
        coEvery { api.getRating(any()) } returns 1f
        repository.getRatingsInParallel(listOf("a", "b"))
        coVerify(exactly = 1) { api.getRating("a") }
        coVerify(exactly = 1) { api.getRating("b") }
    }

    @Test
    fun `parallel propagates exception from any coroutine`() = runTest {
        coEvery { api.getRating("a") } returns 1f
        coEvery { api.getRating("b") } throws RuntimeException("boom")

        try {
            repository.getRatingsInParallel(listOf("a", "b"))
            throw AssertionError("Expected exception")
        } catch (e: RuntimeException) {
            assertEquals("boom", e.message)
        }
    }

    @Test
    fun `parallel preserves all ids in result`() = runTest {
        coEvery { api.getRating(any()) } returns 2f
        val ids = listOf("a", "b", "c", "d", "e")
        assertEquals(ids.toSet(), repository.getRatingsInParallel(ids).keys)
    }
}