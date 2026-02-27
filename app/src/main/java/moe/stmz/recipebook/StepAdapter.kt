package moe.stmz.recipebook

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import moe.stmz.recipebook.databinding.ItemStepBinding

class StepAdapter(
    private val list: List<Step>
) : RecyclerView.Adapter<StepAdapter.VH>() {

    class VH(val binding: ItemStepBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemStepBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]
        holder.binding.tvStep.text =
            "${item.number}. ${item.description}"
    }

    override fun getItemCount() = list.size
}