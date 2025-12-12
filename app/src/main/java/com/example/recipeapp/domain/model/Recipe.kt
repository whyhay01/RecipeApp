package com.example.recipeapp.domain.model

data class Recipe(
    val id: String?,
    val name: String?,
    val image: String?,
    val description: String?,
    val carbos: String?,
    val proteins: String?,
    val fats: String?,
    val calories: String?,
    val headline: String?
)
