package moe.stmz.recipebook

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import moe.stmz.recipebook.databinding.ActivityMainBinding
import kotlin.jvm.java

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: DatabaseHelper
    private lateinit var adapter: RecipeAdapter
    private var currentCategory = 1

    companion object {
        const val ADD_RECIPE_REQUEST = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)

        adapter = RecipeAdapter(
            onClick = {
                startActivity(Intent(this,
                    RecipeDetailActivity::class.java).putExtra("id", it.id))
            },
            onFavorite = {
                db.toggleFavorite(it.id)
                loadRecipes()
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        listOf("Завтрак","Обед","Ужин","Десерт")
            .forEach { binding.tabLayout.addTab(binding.tabLayout.newTab().setText(it)) }

        binding.tabLayout.addOnTabSelectedListener(object:
            TabLayout.OnTabSelectedListener{
            override fun onTabSelected(tab: TabLayout.Tab){
                currentCategory=tab.position+1
                loadRecipes()
            }
            override fun onTabUnselected(tab: TabLayout.Tab){}
            override fun onTabReselected(tab: TabLayout.Tab){}
        })

        binding.searchView.setOnQueryTextListener(object:
            androidx.appcompat.widget.SearchView.OnQueryTextListener{
            override fun onQueryTextSubmit(q:String?)=false
            override fun onQueryTextChange(q:String?):Boolean{
                loadRecipes(q)
                return true
            }
        })

        binding.fab.setOnClickListener {
            startActivityForResult(
                Intent(this, AddRecipeActivity::class.java),
                ADD_RECIPE_REQUEST
            )
        }

        loadRecipes()
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ADD_RECIPE_REQUEST &&
            resultCode == Activity.RESULT_OK
        ) {
            loadRecipes()
        }
    }

    private fun loadRecipes(query:String?=null){
        adapter.submitList(
            db.getRecipesByCategory(currentCategory,query)
        )
    }
}