package com.example.recipeapp

import com.example.recipeapp.data.common.ApiException
import com.example.recipeapp.data.common.sendRequest
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class SendRequestTest {

    @Test
    fun `sendRequest returns success when action succeeds`() = runTest {
        val result = sendRequest { "hello" }

        assertTrue(result.isSuccess)
        assertEquals("hello", result.getOrNull())
    }

    @Test
    fun `sendRequest handles HttpException with backend message`() = runTest {
        val errorJson = """{"message":"Invalid API key"}"""
        val media = "application/json".toMediaType()
        val body = errorJson.toResponseBody(media)

        val response = Response.error<String>(400, body)
        val httpException = HttpException(response)

        val result = sendRequest<String> { throw httpException }

        assertTrue(result.isFailure)

        val ex = result.exceptionOrNull()
        assertNotNull(ex)
        assertTrue(ex is ApiException)

        val apiEx = ex as ApiException
        assertEquals("Invalid API key", apiEx.message)
        assertEquals(400, apiEx.code)
    }

    @Test
    fun `sendRequest handles HttpException with empty body`() = runTest {
        val emptyBody = "".toResponseBody("application/json".toMediaType())
        val response = Response.error<String>(500, emptyBody)
        val httpException = HttpException(response)

        val result = sendRequest<String> { throw httpException }

        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()!!
        assertTrue(ex is ApiException)

        val apiEx = ex as ApiException
        assertTrue(apiEx.message.isNotBlank())  // fallback message must exist
        assertEquals(500, apiEx.code)
    }

    @Test
    fun `sendRequest handles SocketTimeoutException`() = runTest {
        val result = sendRequest<String> { throw SocketTimeoutException() }

        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()
        assertNotNull(ex)
        assertTrue(ex is ApiException)

        val apiEx = ex as ApiException
        assertEquals("Request timeout", apiEx.message)
        assertEquals(408, apiEx.code)
    }

    @Test
    fun `sendRequest handles IOException as network error`() = runTest {
        val result = sendRequest<String> { throw IOException("No internet") }

        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()
        assertNotNull(ex)
        assertTrue(ex is ApiException)

        val apiEx = ex as ApiException
        assertEquals("Network error. Please check your connection", apiEx.message)
        assertEquals(499, apiEx.code)
    }

    @Test
    fun `sendRequest handles generic exception`() = runTest {
        val result = sendRequest<String> { throw RuntimeException("Boom!") }

        assertTrue(result.isFailure)
        val ex = result.exceptionOrNull()
        assertNotNull(ex)
        assertTrue(ex is ApiException)

        val apiEx = ex as ApiException
        assertEquals("Boom!", apiEx.message)
        assertEquals(500, apiEx.code)
    }
}