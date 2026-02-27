package moe.stmz.recipebook

import android.net.Uri
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.tabs.TabLayoutMediator
import moe.stmz.recipebook.databinding.ActivityRecipeDetailBinding

class RecipeDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecipeDetailBinding
    private lateinit var db: DatabaseHelper
    private var recipeId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecipeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        recipeId = intent.getIntExtra("id", 0)

        val recipe = db.readableDatabase.rawQuery(
            "SELECT * FROM Recipe WHERE id=?",
            arrayOf(recipeId.toString())
        )

        if (recipe.moveToFirst()) {

            val name = recipe.getString(1)
            val categoryId = recipe.getInt(2)
            val time = recipe.getInt(3)
            val difficultyId = recipe.getInt(4)
            val photo = recipe.getString(5)

            binding.tvName.text = name
            binding.tvTime.text = "Время: $time мин"

            val categoryName = db.readableDatabase.rawQuery(
                "SELECT name FROM Category WHERE id=?",
                arrayOf(categoryId.toString())
            )

            if (categoryName.moveToFirst())
                binding.tvCategory.text =
                    "Категория: ${categoryName.getString(0)}"

            categoryName.close()

            when (difficultyId) {
                1 -> {
                    binding.ivDifficulty.setImageResource(R.drawable.ic_low)
                    binding.tvDifficulty.text = "Низкая"
                }
                2 -> {
                    binding.ivDifficulty.setImageResource(R.drawable.ic_medium)
                    binding.tvDifficulty.text = "Средняя"
                }
                else -> {
                    binding.ivDifficulty.setImageResource(R.drawable.ic_high)
                    binding.tvDifficulty.text = "Высокая"
                }
            }

            if (!photo.isNullOrEmpty())
                binding.ivPhoto.setImageURI(Uri.parse(photo))
        }

        recipe.close()

        binding.viewPager.adapter = object :
            FragmentStateAdapter(this) {

            override fun getItemCount() = 2

            override fun createFragment(position: Int): Fragment {
                val bundle = Bundle()
                bundle.putInt("id", recipeId)

                return if (position == 0)
                    IngredientsFragment().apply { arguments = bundle }
                else
                    StepsFragment().apply { arguments = bundle }
            }
        }

        TabLayoutMediator(binding.tabLayout, binding.viewPager)
        { tab, position ->
            tab.text =
                if (position == 0) "Ингредиенты"
                else "Инструкция"
        }.attach()
    }
}