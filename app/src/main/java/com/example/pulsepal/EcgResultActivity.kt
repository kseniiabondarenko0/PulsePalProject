package com.example.pulsepal

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class EcgResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ecg_result)

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
}