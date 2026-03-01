package com.example.appointcare.adapter

import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.appointcare.model.DoctorModel

class DoctorAdapter(
    private val doctorList: List<DoctorModel>,
    private val onClick: (DoctorModel) -> Unit
) : RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder>() {

    inner class DoctorViewHolder(val card: CardView) : RecyclerView.ViewHolder(card)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DoctorViewHolder {
        // Create CardView
        val card = CardView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(16, 16, 16, 16)
            }
            radius = 20f
            cardElevation = 8f
            useCompatPadding = true
            preventCornerOverlap = true
        }

        // LinearLayout inside CardView
        val layout = LinearLayout(parent.context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(24, 24, 24, 24)
        }

        card.addView(layout)
        return DoctorViewHolder(card)
    }

    override fun onBindViewHolder(holder: DoctorViewHolder, position: Int) {
        val doctor = doctorList[position]

        val layout = holder.card.getChildAt(0) as LinearLayout
        layout.removeAllViews()

        // Name TextView
        val nameView = TextView(layout.context).apply {
            text = doctor.name
            textSize = 18f
            setPadding(0, 0, 0, 8)
        }

        // Specialization TextView
        val specializationView = TextView(layout.context).apply {
            text = "Specialization: ${doctor.specialization}"
            setPadding(0, 0, 0, 4)
        }

        // Experience TextView
        val experienceView = TextView(layout.context).apply {
            text = "Experience: ${doctor.experience}"
        }

        layout.addView(nameView)
        layout.addView(specializationView)
        layout.addView(experienceView)

        // Click listener
        holder.card.setOnClickListener {
            onClick(doctor)
        }
    }

    override fun getItemCount(): Int = doctorList.size
}