package com.example.recipeapp.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import coil3.request.placeholder
import com.example.recipeapp.R
import com.example.recipeapp.databinding.RecipeLayoutBinding
import com.example.recipeapp.domain.model.Recipe

class RecipeAdapter(): ListAdapter<Recipe, RecipeAdapter.RecipeViewHolder>(RecipeDiff) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecipeViewHolder {
        val view = RecipeLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RecipeViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: RecipeViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }

    class RecipeViewHolder(val binding: RecipeLayoutBinding): RecyclerView.ViewHolder(binding.root){
        fun bind(recipe: Recipe){
            binding.recipeImage.load(recipe.image){
                placeholder(R.drawable.bg_placeholder)
            }
            binding.recipeName.text = "Name: ${recipe.name}"
            binding.recipeHeadLine.text = "Headline: ${recipe.headline}"
            binding.recipeDescription.text = "Description: ${recipe.description}"
        }

    }
}
private object RecipeDiff: DiffUtil.ItemCallback<Recipe>(){
    override fun areItemsTheSame(
        oldItem: Recipe,
        newItem: Recipe
    ): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(
        oldItem: Recipe,
        newItem: Recipe
    ): Boolean {
        return oldItem == newItem
    }


}