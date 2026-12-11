package com.example.pulsepal

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

//памагите
class RecordingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recordings)

        val recordings = (1..30).map { Recording(it) }   // demo data

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }

        val rv = findViewById<RecyclerView>(R.id.rvRecordings)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = RecordingAdapter(recordings) { rec ->
            Toast.makeText(this, "Recording ${rec.id}", Toast.LENGTH_SHORT).show()
            // later: open EcgResultActivity with rec.id
        }
    }
}