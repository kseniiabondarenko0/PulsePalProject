package com.example.pulsepal

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import androidx.lifecycle.lifecycleScope
import com.example.pulsepal.firebase.UserProfile
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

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

        findViewById<TextView>(R.id.tvAccount).text =
            getString(R.string.account_info, user.email, user.uid)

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

        btnClear.setOnClickListener {
            etRecordingId.text.clear()
            etStartSec.text.clear()
            etLengthSec.text.clear()
            etRecordingId.requestFocus()
        }

        findViewById<Button>(R.id.btnSignOut).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            goToLogin()
        }

        val etDisplayName = findViewById<EditText>(R.id.etDisplayName)
        val etLanguage = findViewById<EditText>(R.id.etLanguage)
        val tvProfilePreview = findViewById<TextView>(R.id.tvProfilePreview)

        findViewById<Button>(R.id.btnPreview).setOnClickListener {
            val profile = UserProfile(
                uid = user.uid,
                displayName = etDisplayName.text.toString().trim(),
                preferredLanguage = etLanguage.text.toString().trim().ifEmpty { "en" }
            )

            tvProfilePreview.text = getString(
                R.string.profile_preview,
                profile.displayName,
                profile.preferredLanguage,
                profile.uid
            )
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