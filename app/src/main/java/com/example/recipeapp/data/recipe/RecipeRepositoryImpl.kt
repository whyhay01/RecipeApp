package com.example.recipeapp.data.recipe

import android.util.Log
import com.example.recipeapp.data.Utils.toRecipe
import com.example.recipeapp.data.api.ApiService
import com.example.recipeapp.data.common.sendRequest
import com.example.recipeapp.domain.RecipeRepository
import com.example.recipeapp.domain.model.Recipe
import javax.inject.Inject


class RecipeRepositoryImpl @Inject constructor(
    private val apiService: ApiService
): RecipeRepository {

    override suspend fun fetchRecipes(): Result<List<Recipe>> {
        val result = sendRequest { apiService.getRecipes() }
        return result.mapCatching { it.map {
            it.toRecipe() }
        }
    }

}