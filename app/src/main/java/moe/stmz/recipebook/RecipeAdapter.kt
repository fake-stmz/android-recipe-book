package moe.stmz.recipebook

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import moe.stmz.recipebook.databinding.ItemRecipeBinding

class RecipeAdapter(
    val onClick:(Recipe)->Unit,
    val onFavorite:(Recipe)->Unit
): ListAdapter<Recipe, RecipeAdapter.VH>(Diff()){

    class VH(val b: ItemRecipeBinding): RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(p: ViewGroup, v:Int)=
        VH(ItemRecipeBinding.inflate(LayoutInflater.from(p.context),p,false))

    override fun onBindViewHolder(h: VH, pos: Int) {

        val r = getItem(pos)

        h.b.tvName.text = r.name
        h.b.tvTime.text = "Время: ${r.time} мин"

        when (r.difficultyId) {
            1 -> {
                h.b.ivDifficulty.setImageResource(R.drawable.ic_low)
                h.b.tvDifficulty.text = "Низкая"
            }
            2 -> {
                h.b.ivDifficulty.setImageResource(R.drawable.ic_medium)
                h.b.tvDifficulty.text = "Средняя"
            }
            else -> {
                h.b.ivDifficulty.setImageResource(R.drawable.ic_high)
                h.b.tvDifficulty.text = "Высокая"
            }
        }

        if (!r.photo.isNullOrEmpty())
            h.b.ivPhoto.setImageURI(Uri.parse(r.photo))
        else
            h.b.ivPhoto.setImageResource(android.R.drawable.ic_menu_report_image)

        h.b.ivFavorite.setImageResource(
            if (r.isFavorite)
                android.R.drawable.btn_star_big_on
            else
                android.R.drawable.btn_star_big_off
        )

        h.b.root.setOnClickListener { onClick(r) }
        h.b.ivFavorite.setOnClickListener { onFavorite(r) }
    }

    class Diff: DiffUtil.ItemCallback<Recipe>(){
        override fun areItemsTheSame(o:Recipe,n:Recipe)=o.id==n.id
        override fun areContentsTheSame(o:Recipe,n:Recipe)=o==n
    }
}