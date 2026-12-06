package com.example.pulsepal

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.pulsepal.firebase.FirestoreClass
import com.example.pulsepal.firebase.UserProfile
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private val firestore = FirestoreClass()
    private lateinit var etDisplayName: EditText
    private lateinit var etLanguage: EditText
    private lateinit var tvStatus: TextView
    private lateinit var progress: ProgressBar
    private lateinit var btnSave: Button
    private lateinit var btnLoad: Button
    private lateinit var btnUpdate: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            goToLogin()
            return
        }

        setContentView(R.layout.activity_profile)

        findViewById<TextView>(R.id.tvAccount).text = user.email

        etDisplayName = findViewById(R.id.etDisplayName)
        etLanguage = findViewById(R.id.etLanguage)
        tvStatus = findViewById(R.id.tvProfilePreview)
        progress = findViewById(R.id.dataProgress)
        btnSave = findViewById(R.id.btnSave)
        btnLoad = findViewById(R.id.btnLoad)
        btnUpdate = findViewById(R.id.btnUpdate)

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }

        btnSave.setOnClickListener {
            saveProfile(user.uid, user.email ?: "")
        }

        btnLoad.setOnClickListener {
            loadProfile(user.uid)
        }

        btnUpdate.setOnClickListener { updateLanguage(user.uid) }

        findViewById<Button>(R.id.btnSignOut).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            goToLogin()
        }

        // show the saved profile as soon as the screen opens
        loadProfile(user.uid)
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
}
