package com.example.recipeapp.domain

import com.example.recipeapp.domain.model.Recipe
import javax.inject.Inject

class GetRecipeUsecase @Inject constructor(private val recipeRepository: RecipeRepository) {
    suspend operator fun invoke(): Result<List<Recipe>> {
        return recipeRepository.fetchRecipes()
    }
}