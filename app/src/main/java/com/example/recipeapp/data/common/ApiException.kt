package com.example.recipeapp.data.common

data class ApiException(
    override val message: String,
    val code: Int?
): Exception(message)
