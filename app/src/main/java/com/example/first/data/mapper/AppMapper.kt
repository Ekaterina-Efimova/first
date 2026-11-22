package com.example.first.data.mapper

import com.example.first.data.dto.CatalogAppDto
import com.example.first.domain.model.App

fun App.toDto(id: String = ""): CatalogAppDto = CatalogAppDto(
        id = id,
        name = name,
        description = description,
        category = category,
        iconUrl = iconName
)