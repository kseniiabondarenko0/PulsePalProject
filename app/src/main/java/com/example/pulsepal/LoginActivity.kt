package com.example.pulsepal

import android.content.Intent
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException

class LoginActivity : AppCompatActivity() {

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var showPasswordCheck: CheckBox
    private lateinit var loginButton: Button
    private lateinit var createAccountLink: TextView
    private lateinit var auth: FirebaseAuth

    private val registrationLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {x
        result ->
        if (result.resultCode == RESULT_OK){
            val email = result.data?.getStringExtra("registered_email")
            if (email != null){
                emailInput.setText(email)
                passwordInput.text.clear()
                Toast.makeText(this, R.string.account_created, Toast.LENGTH_LONG).show()
            }

        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        showPasswordCheck = findViewById(R.id.showPasswordCheck)
        loginButton = findViewById(R.id.loginButton)
        createAccountLink = findViewById(R.id.createAccountLink)
        auth = FirebaseAuth.getInstance()

        createAccountLink.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            registrationLauncher.launch(intent)
        }

        loginButton.setOnClickListener {
            attemptLogin()
        }

        showPasswordCheck.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                passwordInput.transformationMethod = null
            } else {
                passwordInput.transformationMethod = PasswordTransformationMethod.getInstance()
            }
            passwordInput.setSelection(passwordInput.text.length)
        }
    }

    override fun onStart() {
        super.onStart()
        if (auth.currentUser != null) {
            openMainScreen()
        }
    }
    private fun attemptLogin() {
        emailInput.error = null
        passwordInput.error = null

        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString()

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
        if (password.isEmpty()) {
            passwordInput.error = getString(R.string.error_password_empty)
            passwordInput.requestFocus()
            return
        }

        loginButton.isEnabled = false

        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this){
            task -> loginButton.isEnabled = true

            if (task.isSuccessful) {


                openMainScreen()
            } else if(task.exception is FirebaseAuthInvalidCredentialsException || task.exception is FirebaseAuthInvalidUserException){
                passwordInput.error = getString(R.string.error_login_failed)
                passwordInput.requestFocus()
            } else if (task.exception is FirebaseNetworkException) {
                Toast.makeText(this, R.string.error_offline, Toast.LENGTH_LONG).show()
            } else {
                Log.e("PulsePal", "Login Failed", task.exception)
                Toast.makeText(this, R.string.error_network_login, Toast.LENGTH_LONG).show()
            }



        }



    }
    private fun openMainScreen(){
        val next = Intent(this, MainActivity::class.java)
        next.flags= Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(next)
        finish()
    }

}