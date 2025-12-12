package com.example.recipeapp.domain

import com.example.recipeapp.domain.model.Recipe

interface RecipeRepository {
    suspend fun fetchRecipes(): Result<List<Recipe>>
}