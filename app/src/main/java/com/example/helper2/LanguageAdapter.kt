package com.example.helper2

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView

class LanguageAdapter(
    private var languages: List<LanguageItem>,
    private val onDelete: (LanguageItem) -> Unit
) : RecyclerView.Adapter<LanguageAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // ⚠️ Используем ТОЧНО такие же ID, как в твоём XML:
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvCode: TextView = itemView.findViewById(R.id.tvCode)
        val btnCopy: ImageButton = itemView.findViewById(R.id.btnCopy)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_language, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val item = languages[position]

        // Заполняем данные
        holder.tvName.text = item.name
        holder.tvDescription.text = item.description
        holder.tvCode.text = item.code

        // Копирование кода
        holder.btnCopy.setOnClickListener {
            val clipboard = holder.itemView.context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("code", item.code)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(holder.itemView.context, "✅ Код скопирован!", Toast.LENGTH_SHORT).show()
        }

        // Удаление по долгому нажатию на всю карточку
        holder.itemView.setOnLongClickListener {
            AlertDialog.Builder(holder.itemView.context)
                .setTitle("Удалить язык")
                .setMessage("Вы уверены, что хотите удалить \"${item.name}\"?")
                .setPositiveButton("Удалить") { dialog, which ->
                    onDelete(item)
                }
                .setNegativeButton("Отмена", null)
                .show()
            true
        }
    }

    override fun getItemCount(): Int = languages.size
}