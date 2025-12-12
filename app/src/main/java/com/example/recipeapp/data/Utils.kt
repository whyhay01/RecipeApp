package com.example.recipeapp.data

import com.example.recipeapp.data.model.GetRecipeResponseItem
import com.example.recipeapp.domain.model.Recipe

object Utils {
    fun GetRecipeResponseItem.toRecipe(): Recipe{
        return Recipe(
            id = this.id,
            name = this.name,
            description = this.description,
            image = this.image,
            calories = this.calories,
            proteins = this.proteins,
            fats = this.fats,
            carbos = this.carbos,
            headline = this.headline
        )
    }
}