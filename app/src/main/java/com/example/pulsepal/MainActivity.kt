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
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import com.example.pulsepal.firebase.FirestoreClass
import kotlin.coroutines.cancellation.CancellationException

class MainActivity : AppCompatActivity() {

    private lateinit var etRecordingId: EditText
    private lateinit var etStartSec: EditText
    private lateinit var etLengthSec: EditText
    private lateinit var btnReview: Button
    private lateinit var btnClear: Button

    private lateinit var btnUpdate: Button

    private val firestore = FirestoreClass()
    private lateinit var etDisplayName: EditText
    private lateinit var etLanguage: EditText
    private lateinit var tvStatus: TextView
    private lateinit var progress: ProgressBar
    private lateinit var btnSave: Button
    private lateinit var btnLoad: Button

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

        btnUpdate = findViewById(R.id.btnUpdate)
        btnUpdate.setOnClickListener { updateLanguage(user.uid) }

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

        etDisplayName = findViewById(R.id.etDisplayName)
        etLanguage = findViewById(R.id.etLanguage)
        tvStatus = findViewById(R.id.tvProfilePreview)
        progress = findViewById(R.id.dataProgress)
        btnSave = findViewById(R.id.btnSave)
        btnLoad = findViewById(R.id.btnLoad)

        btnSave.setOnClickListener {
            saveProfile(user.uid, user.email ?: "")
        }

        btnLoad.setOnClickListener {
            loadProfile(user.uid)
        }
    }


    private fun saveProfile(userId: String, email: String) {
        val name = etDisplayName.text.toString().trim()
        val language = etLanguage.text.toString().trim()

        if (name.isEmpty() || name.length > 80 || language.length > 30) {
            tvStatus.setText(R.string.error_profile_input)
            return
        }

        val hasNonLatin = name.any {
            it.isLetter() && Character.UnicodeScript.of(it.code) != Character.UnicodeScript.LATIN
        }
        if (hasNonLatin) {
            etDisplayName.error = getString(R.string.error_name_latin)
            etDisplayName.requestFocus()
            return
        }

        setBusy(true)

        lifecycleScope.launch {
            try {
                firestore.registerOrUpdateUser(UserProfile(userId, name, email, language))
                tvStatus.setText(R.string.profile_saved)
            } catch (e: Exception) {
                Log.e("PulsePal", "Save failed", e)
                tvStatus.setText(R.string.error_save_failed)
            }
            setBusy(false)
        }
    }
    private fun loadProfile(userId: String) {
        setBusy(true)

        lifecycleScope.launch {
            try {
                val data = firestore.loadUserData(userId)
                if (data == null) {
                    etDisplayName.text.clear()
                    etLanguage.text.clear()
                    tvStatus.setText(R.string.profile_missing)
                } else {
                    val profile = UserProfile.fromMap(data)
                    if (profile == null) {
                        tvStatus.setText(R.string.profile_invalid)
                    } else {
                        etDisplayName.setText(profile.displayName)
                        etLanguage.setText(profile.preferredLanguage)
                        tvStatus.setText(R.string.profile_loaded)
                    }
                }
            } catch (e: Exception) {
                Log.e("PulsePal", "Load failed", e)
                tvStatus.setText(R.string.error_load_failed)
            }
            setBusy(false)
        }
    }

    private fun updateLanguage(userId: String) {
        val language = etLanguage.text.toString().trim()

        if (language.length > 30) {
            tvStatus.setText(R.string.error_profile_input)
            return
        }

        setBusy(true)

        lifecycleScope.launch {
            try {
                firestore.updateUserData(userId, mapOf("preferredLanguage" to language))
                tvStatus.setText(R.string.language_updated)
            } catch (e: Exception) {
                Log.e("PulsePal", "Update failed", e)
                tvStatus.setText(R.string.error_update_failed)
            }
            setBusy(false)
        }
    }

    private fun setBusy(busy: Boolean) {
        progress.visibility = if (busy) View.VISIBLE else View.GONE
        btnSave.isEnabled = !busy
        btnLoad.isEnabled = !busy
        btnUpdate.isEnabled = !busy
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