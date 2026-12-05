package com.example.pulsepal

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.pulsepal.firebase.FirestoreClass
import kotlinx.coroutines.launch
import com.example.pulsepal.firebase.UserProfile
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser


//test1@example.com, пароль Abcdef1!,
class RegisterActivity : AppCompatActivity() {

    private lateinit var nameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var confirmInput: EditText
    private lateinit var showPasswordsCheck: CheckBox
    private lateinit var requirementsText: TextView
    private lateinit var registerButton: Button
    private lateinit var signInLink: TextView
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        nameInput = findViewById(R.id.nameInput)
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        confirmInput = findViewById(R.id.confirmInput)
        showPasswordsCheck = findViewById(R.id.showPasswordsCheck)
        requirementsText = findViewById(R.id.requirementsText)
        registerButton = findViewById(R.id.registerButton)
        signInLink = findViewById(R.id.signInLink)
        auth = FirebaseAuth.getInstance()

        signInLink.setOnClickListener {
            finish()
        }
        registerButton.setOnClickListener {
            attemptRegistration()
        }

        updateRequirements()

            //checkbox
        passwordInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateRequirements()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        showPasswordsCheck.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                passwordInput.transformationMethod = null
                confirmInput.transformationMethod = null
            } else {
                passwordInput.transformationMethod = PasswordTransformationMethod.getInstance()
                confirmInput.transformationMethod = PasswordTransformationMethod.getInstance()
            }
            passwordInput.setSelection(passwordInput.text.length)
            confirmInput.setSelection(confirmInput.text.length)
        }
    }

    //password validators
    private fun countDigits(password: String): Int {
        var digits = 0
        for (character in password) {
            if (character.isDigit()) digits++
        }
        return digits
    }

    private fun countSpecial(password: String): Int {
        var special = 0
        for (character in password) {
            if (!character.isLetterOrDigit() && !character.isWhitespace()) {
                special++
            }
        }
        return special
    }

    private fun attemptRegistration() {
        nameInput.error = null
        emailInput.error = null
        passwordInput.error = null
        confirmInput.error = null

        val name = nameInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString()
        val confirm = confirmInput.text.toString()

        if (name.isEmpty()) {
            nameInput.error = getString(R.string.error_name_empty)
            nameInput.requestFocus()
            return
        }
        if (name.length > 80) {
            nameInput.error = getString(R.string.error_name_long)
            nameInput.requestFocus()
            return
        }
        if (email.isEmpty()) {
            emailInput.error = getString(R.string.error_email_empty)
            emailInput.requestFocus()
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.error = getString(R.string.error_email_format)
            emailInput.requestFocus()
            return
        }
        if (password.length < 8) {
            passwordInput.error = getString(R.string.error_password_short)
            passwordInput.requestFocus()
            return
        }
        if (countDigits(password) < 1) {
            passwordInput.error = getString(R.string.error_password_digit)
            passwordInput.requestFocus()
            return
        }
        if (countSpecial(password) < 1) {
            passwordInput.error = getString(R.string.error_password_special)
            passwordInput.requestFocus()
            return
        }
        if (confirm != password) {
            confirmInput.error = getString(R.string.error_password_mismatch)
            confirmInput.requestFocus()
            return
        }

        registerButton.isEnabled = false

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                registerButton.isEnabled = true

                if (task.isSuccessful) {
                    val firebaseUser: FirebaseUser = task.result!!.user!!

                    val profile = UserProfile(
                        uid = firebaseUser.uid,
                        displayName = name,
                        email = email,
                        preferredLanguage = "en"
                    )

                    registerButton.isEnabled = false

                    lifecycleScope.launch {
                        try {
                            FirestoreClass().registerOrUpdateUser(profile)
                            Toast.makeText(this@RegisterActivity, R.string.profile_saved, Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Log.e("PulsePal", "Profile save failed", e)
                            Toast.makeText(this@RegisterActivity, R.string.error_profile_save, Toast.LENGTH_LONG).show()
                        }

                        auth.signOut()

                        val reply = Intent()
                        reply.putExtra("registered_email", email)
                        setResult(RESULT_OK, reply)
                        finish()
                    }
                } else if (task.exception is FirebaseAuthUserCollisionException) {
                    emailInput.error = getString(R.string.error_email_taken)
                    emailInput.requestFocus()
                } else if (task.exception is FirebaseNetworkException) {
                    Toast.makeText(this, R.string.error_offline, Toast.LENGTH_LONG).show()
                } else {
                    Log.e("PulsePal", "Registration failed", task.exception)
                    Toast.makeText(this, R.string.error_network, Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun mark(met: Boolean): String {
        return if (met) "✓" else "○"
    }

    private fun updateRequirements() {
        val password = passwordInput.text.toString()
        val digits = countDigits(password)
        val special = countSpecial(password)

        requirementsText.text = getString(
            R.string.password_requirements,
            mark(password.length >= 8), password.length,
            mark(digits >= 1), digits,
            mark(special >= 1), special
        )
    }
}