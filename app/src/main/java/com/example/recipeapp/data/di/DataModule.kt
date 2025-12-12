package com.example.recipeapp.data.di

import com.example.recipeapp.data.recipe.RecipeRepositoryImpl
import com.example.recipeapp.domain.RecipeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {

    @Binds
    fun provideRecipeRepository(
        impl: RecipeRepositoryImpl
    ): RecipeRepository
}