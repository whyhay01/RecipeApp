package com.example.recipeapp.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipeapp.domain.GetRecipeUsecase
import com.example.recipeapp.domain.model.Recipe
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeViewModel @Inject constructor(
    private val recipeUseCase: GetRecipeUsecase
):ViewModel() {

    private val _recipes = MutableLiveData<List<Recipe>>()
    val recipes: LiveData<List<Recipe>> get() = _recipes

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> get() = _loading



    fun getRecipes(){
        viewModelScope.launch {
            val result = recipeUseCase.invoke()
            _loading.value = true
            result.onSuccess { recipes ->
                _loading.value = false
                _recipes.value = recipes
            }
            result.onFailure {
                _loading.value = false
                _error.value = it.message
            }
        }
    }
}