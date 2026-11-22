package com.example.first.data.mapper

import com.example.first.data.dto.CatalogAppDto
import com.example.first.domain.model.App
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppMapperTest {

    // ---------- DTO → Domain ----------

    @Test
    fun `dto toDomain maps all fields`() {
        val dto = CatalogAppDto(
            id = "1",
            name = "App 1",
            description = "Desc",
            category = "GAME",
            iconUrl = "https://icon.url"
        )

        val domain = dto.toDomain()

        assertEquals("App 1", domain.name)
        assertEquals("Desc", domain.description)
        assertEquals("GAME", domain.category)
        // Маппер хардкодит иконку — фиксируем это поведение
        assertEquals("ic_launcher_foreground", domain.iconName)
    }

    @Test
    fun `dto toDomain null description becomes fallback text`() {
        val dto = CatalogAppDto(
            id = "1",
            name = "App",
            description = null,
            category = "APP",
            iconUrl = null
        )

        val domain = dto.toDomain()

        assertEquals("Описание отсутствует", domain.description)
        assertEquals("ic_launcher_foreground", domain.iconName)
    }

    @Test
    fun `dto toDomain null category becomes fallback text`() {
        val dto = CatalogAppDto("1", "App", "D", null, "icon")
        assertEquals("Без категории", dto.toDomain().category)
    }

    @Test
    fun `dto toDomain preserves name exactly`() {
        val name = "  Some App 🚀  "
        val dto = CatalogAppDto("1", name, "D", "C", "i")
        assertEquals(name, dto.toDomain().name)
    }

    @Test
    fun `dto toDomain does not lose non-latin characters`() {
        val dto = CatalogAppDto("1", "Приложение", "Описание", "Игры", "icon")
        val domain = dto.toDomain()
        assertEquals("Приложение", domain.name)
        assertEquals("Описание", domain.description)
        assertEquals("Игры", domain.category)
    }

    // ---------- Domain → DTO ----------

    @Test
    fun `domain toDto maps all fields`() {
        val app = App(
            name = "App",
            description = "Desc",
            category = "GAME",
            iconName = "icon"
        )

        val dto = app.toDto(id = "42")

        assertEquals("42", dto.id)
        assertEquals("App", dto.name)
        assertEquals("Desc", dto.description)
        assertEquals("GAME", dto.category)
        assertEquals("icon", dto.iconUrl)
    }

    @Test
    fun `domain toDto default id is empty`() {
        val app = App("A", "D", "C", "i")
        assertEquals("", app.toDto().id)
    }

    @Test
    fun `roundtrip dto to domain to dto keeps id name description category`() {
        val original = CatalogAppDto("7", "Name", "Desc", "Cat", "icon")
        val back = original.toDomain().toDto(id = original.id)

        assertEquals(original.id, back.id)
        assertEquals(original.name, back.name)
        assertEquals(original.description, back.description)
        assertEquals(original.category, back.category)
        // iconUrl теряется при dto→domain→dto, если маппер хардкодит iconName.
        // Фиксируем это как известное ограничение:
        assertEquals("ic_launcher_foreground", back.iconUrl)
    }

    @Test
    fun `roundtrip domain to dto to domain keeps name description category`() {
        val original = App("N", "D", "C", "icon")
        val back = original.toDto("9").toDomain()

        assertEquals(original.name, back.name)
        assertEquals(original.description, back.description)
        assertEquals(original.category, back.category)
        // iconName не сохраняется — маппер подставляет дефолт
        assertEquals("ic_launcher_foreground", back.iconName)
    }

    @Test
    fun `dto toDomain returns new instance each call`() {
        val dto = CatalogAppDto("1", "N", "D", "C", "i")
        val a = dto.toDomain()
        val b = dto.toDomain()
        assertTrue(a !== b)
    }
}