package com.example.recipeapp

import com.example.recipeapp.data.api.ApiService
import com.example.recipeapp.data.common.ApiException
import com.example.recipeapp.data.model.GetRecipeResponse
import com.example.recipeapp.data.model.GetRecipeResponseItem
import com.example.recipeapp.data.recipe.RecipeRepositoryImpl
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class RecipeRepositoryImplTest {

    private lateinit var apiService: ApiService
    private lateinit var repository: RecipeRepositoryImpl

    @Before
    fun setup() {
        apiService = mockk()
        repository = RecipeRepositoryImpl(apiService)
    }

    @Test
    fun `fetchRecipes returns success when API succeeds`() = runTest {

        val response = GetRecipeResponse()
        response.add(
            GetRecipeResponseItem(
                calories = "100",
                carbos = "10g",
                country = "Nigeria",
                description = "Delicious rice",
                difficulty = 1,
                fats = "2g",
                headline = "Nice food",
                id = "1",
                image = "url",
                name = "Rice",
                proteins = "3g",
                thumb = "thumb-url",
                time = "10 mins"
            )
        )

        coEvery { apiService.getRecipes() } returns response

        val result = repository.fetchRecipes()

        assertTrue(result.isSuccess)
        val recipes = result.getOrNull()

        assertEquals(1, recipes?.size)
        assertEquals("Rice", recipes?.first()?.name)
    }

    @Test
    fun `fetchRecipes handles HttpException`() = runTest {

        val errorJson = """{"message": "Server exploded"}"""
        val media = "application/json".toMediaType()
        val errorBody = errorJson.toResponseBody(media)

        val response = Response.error<GetRecipeResponse>(500, errorBody)
        val httpException = HttpException(response)

        coEvery { apiService.getRecipes() } throws httpException

        val result = repository.fetchRecipes()

        assertTrue(result.isFailure)

        val ex = result.exceptionOrNull()
        assertNotNull(ex)
        assertTrue(ex is ApiException)

        val apiEx = ex as ApiException
        assertEquals("Server exploded", apiEx.message)
        assertEquals(500, apiEx.code)
    }

    @Test
    fun `fetchRecipes handles IOException`() = runTest {
        coEvery { apiService.getRecipes() } throws IOException("No internet")

        val result = repository.fetchRecipes()

        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()
        assertNotNull(ex)
        assertTrue(ex is ApiException)

        val apiEx = ex as ApiException
        assertEquals("Network error. Please check your connection", apiEx.message)
        assertEquals(499, apiEx.code)
    }

    @Test
    fun `fetchRecipes returns empty list when API returns empty response`() = runTest {
        val emptyResponse = GetRecipeResponse()  // empty ArrayList

        coEvery { apiService.getRecipes() } returns emptyResponse

        val result = repository.fetchRecipes()

        assertTrue(result.isSuccess)
        assertEquals(0, result.getOrNull()?.size)
    }
}