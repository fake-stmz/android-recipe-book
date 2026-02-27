package moe.stmz.recipebook

import android.Manifest
import android.R
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import moe.stmz.recipebook.databinding.ActivityAddRecipeBinding


class AddRecipeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddRecipeBinding
    private lateinit var db: DatabaseHelper
    private var selectedImageUri: Uri? = null

    private val imagePicker =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->

            if (uri != null) {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                selectedImageUri = uri
                binding.ivPhoto.setImageURI(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)

        binding.spCategory.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Завтрак", "Обед", "Ужин", "Десерт")
        )

        binding.spDifficulty.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Низкий", "Средний", "Высокий")
        )

        binding.btnPickPhoto.setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        binding.btnSave.setOnClickListener {

            val name = binding.etName.text.toString()
            val time = binding.etTime.text.toString().toIntOrNull() ?: 0
            val cat = binding.spCategory.selectedItemPosition + 1
            val diff = binding.spDifficulty.selectedItemPosition + 1

            val recipeId = db.insertRecipe(
                Recipe(
                    0,
                    name,
                    cat,
                    time,
                    diff,
                    selectedImageUri?.toString(),
                    false
                )
            ).toInt()

            binding.etIngredients.text.toString()
                .split(",")
                .forEach {
                    if (it.isNotBlank())
                        db.insertIngredient(recipeId, it.trim(), "")
                }

            binding.etSteps.text.toString()
                .split(";")
                .forEachIndexed { index, step ->
                    if (step.isNotBlank())
                        db.insertStep(recipeId, index + 1, step.trim())
                }

            setResult(Activity.RESULT_OK)
            finish()
        }
    }
}