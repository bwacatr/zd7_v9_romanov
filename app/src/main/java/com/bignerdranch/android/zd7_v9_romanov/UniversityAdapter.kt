package com.bignerdranch.android.zd7_v9_romanov

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bignerdranch.android.zd7_v9_romanov.data.UniversityItem
import com.squareup.picasso.Picasso

class UniversityAdapter(
    private val items: List<UniversityItem>,
    private val onClick: (UniversityItem) -> Unit
) : RecyclerView.Adapter<UniversityAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.universityImage)
        val name: TextView = view.findViewById(R.id.universityName)
        val country: TextView = view.findViewById(R.id.universityCountry)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.university_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.name.text = item.name
        holder.country.text = item.country

        if (!item.photoUrl.isNullOrEmpty()) {
            Picasso.get()
                .load(item.photoUrl)
                .centerCrop()
                .resize(150, 150)
                .placeholder(R.drawable.icon)
                .error(R.drawable.error)
                .into(holder.image)
        } else {
            holder.image.setImageResource(R.drawable.icon)
        }

        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = items.size
}