package com.example.pulsepal

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var etRecordingId: EditText
    private lateinit var etStartSec: EditText
    private lateinit var etLengthSec: EditText
    private lateinit var btnReview: Button
    private lateinit var btnClear: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null){
            goToLogin()
            return
        }

        setContentView(R.layout.activity_main)

        val btnProfile = findViewById<Button>(R.id.btnProfile)
        btnProfile.text = user.email?.take(1)?.uppercase() ?: "?"
        btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        etRecordingId = findViewById(R.id.etRecordingId)
        etStartSec = findViewById(R.id.etStartSec)
        etLengthSec = findViewById(R.id.etLengthSec)
        btnReview = findViewById(R.id.btnReview)
        btnClear = findViewById(R.id.btnClear)

        btnReview.setOnClickListener {
            val interval = readInterval()
            if (interval != null) {
                // отправляем конверт
                val bundle = Bundle()
                bundle.putInt("recording_id", interval.recordingId)
                bundle.putInt("start_sec", interval.startSec)
                bundle.putInt("length_sec", interval.lengthSec)

                val intent = Intent(this, DetailsActivity::class.java)
                intent.putExtras(bundle)
                startActivity(intent)
                Toast.makeText(this, "Data is correct", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnChooseRecording).setOnClickListener {
            startActivity(Intent(this, RecordingsActivity::class.java))
        }

        btnClear.setOnClickListener {
            etRecordingId.text.clear()
            etStartSec.text.clear()
            etLengthSec.text.clear()
            etRecordingId.requestFocus()
        }
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun readInterval(): EcgInterval? {
        val recordingId = etRecordingId.text.toString().trim().toIntOrNull()
        val startSec = etStartSec.text.toString().trim().toIntOrNull()
        val lengthSec = etLengthSec.text.toString().trim().toIntOrNull()

        if (recordingId == null) {
            showError(R.string.error_numbers, etRecordingId)
            return null
        }
        if (startSec == null) {
            showError(R.string.error_numbers, etStartSec)
            return null
        }
        if (lengthSec == null) {
            showError(R.string.error_numbers, etLengthSec)
            return null
        }

        if (recordingId < 1) {
            showError(R.string.error_recording_id, etRecordingId)
            return null
        }
        if (startSec < 0) {
            showError(R.string.error_start, etStartSec)
            return null
        }
        if (lengthSec < 5 || lengthSec > 60) {
            showError(R.string.error_length, etLengthSec)
            return null
        }

        return EcgInterval(recordingId, startSec, lengthSec)
    }


    private fun showError(messageId: Int, field: EditText) {
        Toast.makeText(this, getString(messageId), Toast.LENGTH_SHORT).show()
        field.requestFocus()
    }
}