package com.example.appointcare.view

import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DoctorDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val name = intent.getStringExtra("name")
        val specialization = intent.getStringExtra("specialization")
        val experience = intent.getStringExtra("experience")

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val nameView = TextView(this).apply {
            text = "Doctor: $name"
            textSize = 22f
        }

        val specializationView = TextView(this).apply {
            text = "Specialization: $specialization"
        }

        val experienceView = TextView(this).apply {
            text = "Experience: $experience"
        }

        layout.addView(nameView)
        layout.addView(specializationView)
        layout.addView(experienceView)

        setContentView(layout)
    }
}