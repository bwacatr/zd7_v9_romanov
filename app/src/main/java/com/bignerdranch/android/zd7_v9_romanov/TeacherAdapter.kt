package com.bignerdranch.android.zd7_v9_romanov

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bignerdranch.android.zd7_v9_romanov.data.Teacher

class TeacherAdapter(
    private val items: List<Teacher>,
    private val onClick: (Teacher) -> Unit
) : RecyclerView.Adapter<TeacherAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvTeacherName)
        val info: TextView = view.findViewById(R.id.tvTeacherInfo)
        val bonus: TextView = view.findViewById(R.id.tvTeacherBonus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_teacher, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = items[position]
        holder.name.text = t.fullName

        val specs = t.specialties.joinToString(", ")
        holder.info.text = holder.itemView.context.getString(
            R.string.teacher_info_format,
            specs,
            t.workloadHours
        )

        holder.bonus.visibility = if (t.hasBonus) View.VISIBLE else View.GONE
        holder.itemView.setOnClickListener { onClick(t) }
    }

    override fun getItemCount() = items.size
}