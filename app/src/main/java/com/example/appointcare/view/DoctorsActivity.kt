package com.example.appointcare.view

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appointcare.model.DoctorModel
import com.google.firebase.database.FirebaseDatabase

class DoctorsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val doctorList = mutableListOf<DoctorModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Create a container layout
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Create RecyclerView
        recyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@DoctorsActivity)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        container.addView(recyclerView)
        setContentView(container)

        // Adapter
        recyclerView.adapter = object : RecyclerView.Adapter<DoctorViewHolder>() {

            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DoctorViewHolder {
                val layout = LinearLayout(parent.context).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(40, 40, 40, 40)
                }
                return DoctorViewHolder(layout)
            }

            override fun onBindViewHolder(holder: DoctorViewHolder, position: Int) {
                val doctor = doctorList[position]
                holder.layout.removeAllViews()

                val name = TextView(holder.layout.context).apply {
                    text = doctor.name
                    textSize = 18f
                }

                val specialization = TextView(holder.layout.context).apply {
                    text = "Specialization: ${doctor.specialization}"
                }

                val experience = TextView(holder.layout.context).apply {
                    text = "Experience: ${doctor.experience}"
                }

                holder.layout.addView(name)
                holder.layout.addView(specialization)
                holder.layout.addView(experience)

                holder.layout.setOnClickListener {
                    startActivity(
                        Intent(this@DoctorsActivity, DoctorDetailsActivity::class.java).apply {
                            putExtra("doctorId", doctor.doctorId)
                            putExtra("name", doctor.name)
                            putExtra("specialization", doctor.specialization)
                            putExtra("experience", doctor.experience)
                        }
                    )
                }
            }

            override fun getItemCount(): Int = doctorList.size
        }

        loadDoctors()
    }

    private fun loadDoctors() {
        val database = FirebaseDatabase.getInstance().reference
        database.child("doctors").get()
            .addOnSuccessListener { snapshot ->
                doctorList.clear()
                for (child in snapshot.children) {
                    val doctor = child.getValue(DoctorModel::class.java)
                    if (doctor != null) {
                        doctorList.add(doctor.copy(doctorId = child.key ?: ""))
                    }
                }
                recyclerView.adapter?.notifyDataSetChanged()
            }
            .addOnFailureListener {
                // Optional: Show error
            }
    }

    class DoctorViewHolder(val layout: LinearLayout) : RecyclerView.ViewHolder(layout)
}