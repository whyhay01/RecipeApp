package com.example.recipeapp.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.example.recipeapp.R
import com.example.recipeapp.databinding.FragmentRecipeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RecipeFragment : Fragment() {
    private lateinit var binding: FragmentRecipeBinding
    private val viewModel: RecipeViewModel by viewModels()
    private lateinit var recipeAdapter: RecipeAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentRecipeBinding.inflate(inflater,container,false)
        viewModel.getRecipes()
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recipeAdapter = RecipeAdapter()
        binding.recycleView.adapter = recipeAdapter
        subscribe()
        tryAgain()

    }

    private fun subscribe(){
        viewModel.recipes.observe(viewLifecycleOwner){
            binding.failLayout.visibility = View.GONE
            binding.recycleView.visibility = View.VISIBLE
            recipeAdapter.submitList(it)
        }
        viewModel.error.observe(viewLifecycleOwner){
            binding.recycleView.visibility = View.GONE
            binding.failLayout.visibility = View.VISIBLE
            binding.errorMessage.text = it
            Toast.makeText(requireContext(),it,Toast.LENGTH_SHORT).show()
        }
        viewModel.loading.observe(viewLifecycleOwner){
            binding.progress.isVisible = it
        }
    }

    private fun tryAgain(){
        binding.BtnTryAgain.setOnClickListener {
            viewModel.getRecipes()
        }
    }


}