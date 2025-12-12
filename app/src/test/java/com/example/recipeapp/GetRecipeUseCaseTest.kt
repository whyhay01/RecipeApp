package com.example.recipeapp

import com.example.recipeapp.data.common.ApiException
import com.example.recipeapp.domain.GetRecipeUsecase
import com.example.recipeapp.domain.RecipeRepository
import com.example.recipeapp.domain.model.Recipe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetRecipeUsecaseTest {

    private lateinit var repository: RecipeRepository
    private lateinit var usecase: GetRecipeUsecase

    @Before
    fun setup() {
        repository = mockk()
        usecase = GetRecipeUsecase(repository)
    }

    @Test
    fun `invoke returns success when repository succeeds`() = runTest {
        // Arrange
        val recipeList = listOf(
            Recipe(
                id = "1",
                name = "Rice",
                image = "url",
                description = "Nice food",
                carbos = "10g",
                proteins = "2g",
                fats = "1g",
                calories = "100",
                headline = "Yummy"
            )
        )

        coEvery { repository.fetchRecipes() } returns Result.success(recipeList)

        // Act
        val result = usecase.invoke()

        // Assert
        assertTrue(result.isSuccess)
        assertEquals("Rice", result.getOrNull()?.first()?.name)
    }

    @Test
    fun `invoke returns failure when repository returns failure`() = runTest {
        // Arrange
        val exception = ApiException("Server exploded", 500)

        coEvery { repository.fetchRecipes() } returns Result.failure(exception)

        // Act
        val result = usecase.invoke()

        // Assert
        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()
        assertTrue(ex is ApiException)
        assertEquals("Server exploded", ex?.message)
        assertEquals(500, (ex as ApiException).code)
    }
}