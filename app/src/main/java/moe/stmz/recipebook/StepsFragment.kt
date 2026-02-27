package moe.stmz.recipebook

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import moe.stmz.recipebook.databinding.FragmentStepsBinding

class StepsFragment : Fragment() {

    private lateinit var binding: FragmentStepsBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentStepsBinding.inflate(inflater, container, false)

        val recipeId = requireArguments().getInt("id")
        val db = DatabaseHelper(requireContext())
        val list = db.getSteps(recipeId)

        binding.recyclerViewSteps.layoutManager =
            LinearLayoutManager(requireContext())
        binding.recyclerViewSteps.adapter =
            StepAdapter(list)

        return binding.root
    }
}