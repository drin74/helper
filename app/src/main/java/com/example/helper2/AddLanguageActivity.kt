package com.example.helper2

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore

class AddLanguageActivity : AppCompatActivity() {

    private lateinit var etName: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var etCode: TextInputEditText
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_language)


        etName = findViewById(R.id.etLanguageName)
        etDescription = findViewById(R.id.etDescription)
        etCode = findViewById(R.id.etCode)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)


        btnCancel.setOnClickListener {
            finish()
        }


        btnSave.setOnClickListener {
            saveLanguage()
        }
    }

    private fun saveLanguage() {
        val name = etName.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val code = etCode.text.toString().trim()


        if (name.isEmpty()) {
            etName.error = "Введите название языка"
            etName.requestFocus()
            return
        }

        if (description.isEmpty()) {
            etDescription.error = "Введите описание"
            etDescription.requestFocus()
            return
        }

        if (code.isEmpty()) {
            etCode.error = "Введите пример кода"
            etCode.requestFocus()
            return
        }




        val languageItem = mapOf(
            "languageName" to name,
            "description" to description,
            "exampleCode" to code
        )


        db.collection("programming_refs")
            .add(languageItem)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Язык добавлен!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "❌ Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                btnSave.isEnabled = true
                btnSave.text = "Сохранить"
            }
    }
}