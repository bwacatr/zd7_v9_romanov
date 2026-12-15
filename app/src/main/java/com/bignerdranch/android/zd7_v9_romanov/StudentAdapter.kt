package com.bignerdranch.android.zd7_v9_romanov

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bignerdranch.android.zd7_v9_romanov.data.Student

class StudentAdapter(
    private val items: List<Student>,
    private val onClick: (Student) -> Unit
) : RecyclerView.Adapter<StudentAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.studentName)
        val info: TextView = view.findViewById(R.id.studentInfo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_student, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = items[position]
        val specialtiesText = s.specialties.joinToString(" ")

        holder.name.text = s.fullName
        holder.info.text = holder.itemView.context.getString(
            R.string.student_info_format,
            specialtiesText,
            s.birthDate,
            s.certificateScore.toString()
        )
        holder.itemView.setOnClickListener { onClick(s) }
    }

    override fun getItemCount() = items.size
}