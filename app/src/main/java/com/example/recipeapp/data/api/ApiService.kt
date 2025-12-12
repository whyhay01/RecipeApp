package com.example.recipeapp.data.api

import com.example.recipeapp.data.model.GetRecipeResponse
import retrofit2.http.GET

interface ApiService {

    @GET("recipes.json")
    suspend fun getRecipes():GetRecipeResponse
}