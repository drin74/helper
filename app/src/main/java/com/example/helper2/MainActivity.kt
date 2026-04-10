package com.example.helper2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var tvError: TextView
    private lateinit var searchView: SearchView

    private lateinit var adapter: LanguageAdapter
    private val languagesList = mutableListOf<LanguageItem>()
    private val filteredList = mutableListOf<LanguageItem>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        tvEmpty = findViewById(R.id.tvEmpty)
        tvError = findViewById(R.id.tvError)
        searchView = findViewById(R.id.searchView)


        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = LanguageAdapter(filteredList) { item ->
            deleteLanguage(item)
        }
        recyclerView.adapter = adapter


        setupSearch()


        val fabAdd: FloatingActionButton = findViewById(R.id.fabAdd)
        fabAdd.setOnClickListener {
            val intent = Intent(this, AddLanguageActivity::class.java)
            startActivity(intent)
        }


        loadData()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun setupSearch() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterList(newText ?: "")
                return true
            }
        })
    }

    private fun filterList(query: String) {
        filteredList.clear()

        if (query.isEmpty()) {
            filteredList.addAll(languagesList)
        } else {
            val filtered = languagesList.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true) ||
                        it.code.contains(query, ignoreCase = true)
            }
            filteredList.addAll(filtered)
        }

        adapter.notifyDataSetChanged()
        tvEmpty.visibility = if (filteredList.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun loadData() {
        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        tvEmpty.visibility = View.GONE
        tvError.visibility = View.GONE

        db.collection("programming_refs")
            .get()
            .addOnSuccessListener { documents ->
                languagesList.clear()

                for (document in documents) {
                    val item = LanguageItem(
                        name = document.getString("languageName") ?: "Unknown",
                        description = document.getString("description") ?: "",
                        code = document.getString("exampleCode") ?: "",
                        documentId = document.id
                    )
                    languagesList.add(item)
                }

                filteredList.clear()
                filteredList.addAll(languagesList)

                progressBar.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE

                if (languagesList.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                }

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                progressBar.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
                tvError.visibility = View.VISIBLE
                tvError.text = "Ошибка загрузки:\n${exception.message}"
                Log.w("Firestore", "Error getting documents: ", exception)
            }
    }

    private fun deleteLanguage(item: LanguageItem) {
        db.collection("programming_refs")
            .document(item.documentId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "🗑️ ${item.name} удален", Toast.LENGTH_SHORT).show()
                loadData() // Перезагружаем список
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "❌ Ошибка удаления: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}