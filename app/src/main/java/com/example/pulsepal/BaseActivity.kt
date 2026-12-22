package com.example.pulsepal

import android.content.Intent
import android.util.Log
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import com.example.pulsepal.firebase.FirestoreClass
import com.example.pulsepal.firebase.UserProfile
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// side menu

open class BaseActivity : AppCompatActivity() {

    private lateinit var drawer: DrawerLayout
    private lateinit var navView: NavigationView

    // Every screen calls setContentView(its own layout).
    // Here we put that layout inside the shared frame (activity_base).
    override fun setContentView(layoutResID: Int) {
        super.setContentView(R.layout.activity_base)

        drawer = findViewById(R.id.drawerLayout)
        navView = findViewById(R.id.navView)

        // the screen's own layout goes into the container
        layoutInflater.inflate(layoutResID, findViewById(R.id.contentContainer), true)

        // the menu takes 2/3 of the screen width
        val params = navView.layoutParams
        params.width = resources.displayMetrics.widthPixels * 2 / 3
        navView.layoutParams = params

        findViewById<ImageButton>(R.id.btnMenu).setOnClickListener {
            drawer.openDrawer(GravityCompat.START)
        }

        navView.setNavigationItemSelectedListener { item ->
            drawer.closeDrawer(GravityCompat.START)
            when (item.itemId) {
                R.id.nav_new_interval -> openScreen(MainActivity::class.java)
                R.id.nav_recordings -> openScreen(RecordingsActivity::class.java)
                R.id.nav_profile -> openScreen(ProfileActivity::class.java)
                R.id.nav_about -> showAbout()
                R.id.nav_sign_out -> signOut()
            }
            false
        }

        // Back button closes the menu first, if it is open
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    // Refresh name and email every time the screen appears (the name may have changed in Profile)
    override fun onResume() {
        super.onResume()
        if (::navView.isInitialized) {
            loadHeader()
        }
    }

    // Opens a screen, unless we are already on it
    private fun openScreen(screen: Class<*>) {
        if (this::class.java != screen) {
            startActivity(Intent(this, screen))
        }
    }

    private fun showAbout() {
        AlertDialog.Builder(this)
            .setTitle(R.string.nav_about)
            .setMessage(R.string.about_text)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun signOut() {
        FirebaseAuth.getInstance().signOut()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    // Fills the top of the menu: avatar with initials, name, email
    private fun loadHeader() {
        val user = FirebaseAuth.getInstance().currentUser ?: return

        val header = navView.getHeaderView(0)
        val tvAvatar = header.findViewById<TextView>(R.id.tvNavAvatar)
        val tvName = header.findViewById<TextView>(R.id.tvNavName)
        val tvEmail = header.findViewById<TextView>(R.id.tvNavEmail)

        // first show what we already know
        tvEmail.text = user.email
        tvName.setText(R.string.nav_no_name)
        tvAvatar.text = (user.email ?: "?").take(1).uppercase()

        // then load the name from Firestore
        lifecycleScope.launch {
            try {
                val data = FirestoreClass().loadUserData(user.uid)
                if (data != null) {
                    val profile = UserProfile.fromMap(data)
                    if (profile != null && profile.displayName.isNotEmpty()) {
                        tvName.text = profile.displayName
                        tvAvatar.text = initials(profile.displayName)
                    }
                }
            } catch (e: Exception) {
                Log.e("PulsePal", "Menu header load failed", e)
            }
        }
    }

    private fun initials(name: String): String {
        val words = name.split(" ").filter { it.isNotEmpty() }
        return words.take(2).map { it.first().uppercase() }.joinToString("")
    }
}
