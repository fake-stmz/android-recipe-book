package moe.stmz.recipebook

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import moe.stmz.recipebook.databinding.ItemIngredientBinding

class IngredientAdapter(
    private val list: List<Ingredient>
) : RecyclerView.Adapter<IngredientAdapter.VH>() {

    class VH(val binding: ItemIngredientBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemIngredientBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]
        holder.binding.tvIngredient.text =
            "• ${item.name} ${item.quantity}"
    }

    override fun getItemCount() = list.size
}