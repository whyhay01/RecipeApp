package com.example.recipeapp.data.common

import com.google.gson.Gson
import com.google.gson.JsonObject
import okio.IOException
import retrofit2.HttpException
import java.net.SocketTimeoutException

suspend fun <T> sendRequest(action: suspend () -> T): Result<T> {
    return try {
        Result.success(value = action())
    } catch (e: HttpException) {
        val errorBody = e.response()?.errorBody()?.string().orEmpty().ifEmpty { e.localizedMessage }
        val errorResponse = try{
//            JSONObject(errorBody).optString("message", e.localizedMessage ?: "An error occurred")
            val json = Gson().fromJson(errorBody, JsonObject::class.java)
            json?.get("message")?.asString ?: e.localizedMessage ?: "An error occurred"
        }catch (e:Exception){
            e.localizedMessage ?: "An error occurred"
        }
        Result.failure(ApiException(errorResponse, e.code()))
    }catch (e: SocketTimeoutException){
        Result.failure(ApiException("Request timeout", 408))
    }catch (e: IOException){
        Result.failure(ApiException("Network error. Please check your connection", 499))
    }catch (e: Exception){
        Result.failure(ApiException(e.localizedMessage?:"An error occurred", 500))
    }
}