package moe.stmz.recipebook

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import moe.stmz.recipebook.databinding.FragmentIngredientsBinding

class IngredientsFragment : Fragment() {

    private lateinit var binding: FragmentIngredientsBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentIngredientsBinding.inflate(inflater, container, false)

        val recipeId = requireArguments().getInt("id")
        val db = DatabaseHelper(requireContext())
        val list = db.getIngredients(recipeId)

        binding.recyclerViewIngredients.layoutManager =
            LinearLayoutManager(requireContext())
        binding.recyclerViewIngredients.adapter =
            IngredientAdapter(list)

        return binding.root
    }
}