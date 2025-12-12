package com.example.recipeapp

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.example.recipeapp.data.common.ApiException
import com.example.recipeapp.domain.GetRecipeUsecase
import com.example.recipeapp.domain.model.Recipe
import com.example.recipeapp.ui.RecipeViewModel
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeViewModelTest {

    @get:Rule
    val instantTaskRule = InstantTaskExecutorRule()

    private lateinit var useCase: GetRecipeUsecase
    private lateinit var viewModel: RecipeViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        useCase = mockk()
        viewModel = RecipeViewModel(useCase)
    }

    @Test
    fun `getRecipes updates LiveData on success`() = runTest(testDispatcher) {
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

        coEvery { useCase.invoke() } returns Result.success(recipeList)

        // Observers (mocked to avoid crashes)
        val recipesObserver = mockk<Observer<List<Recipe>>>(relaxed = true)
        val loadingObserver = mockk<Observer<Boolean>>(relaxed = true)

        viewModel.recipes.observeForever(recipesObserver)
        viewModel.loading.observeForever(loadingObserver)

        // Act
        viewModel.getRecipes()
        advanceUntilIdle()

        // Assert loading sequence
        verify { loadingObserver.onChanged(true) }
        verify { loadingObserver.onChanged(false) }

        // Assert success result pushed to LiveData
        verify { recipesObserver.onChanged(recipeList) }
    }

    @Test
    fun `getRecipes updates error LiveData on failure`() = runTest(testDispatcher) {
        // Arrange
        val exception = ApiException("Server exploded", 500)

        coEvery { useCase.invoke() } returns Result.failure(exception)

        val errorObserver = mockk<Observer<String>>(relaxed = true)
        val loadingObserver = mockk<Observer<Boolean>>(relaxed = true)

        viewModel.error.observeForever(errorObserver)
        viewModel.loading.observeForever(loadingObserver)

        // Act
        viewModel.getRecipes()
        advanceUntilIdle()

        // Assert loading sequence
        verify { loadingObserver.onChanged(true) }
        verify { loadingObserver.onChanged(false) }

        // Assert error pushed to LiveData
        verify { errorObserver.onChanged("Server exploded") }
    }
}