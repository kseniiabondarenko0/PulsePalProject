package com.example.pulsepal

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.Manifest
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.google.firebase.auth.FirebaseAuth

class RecordingsActivity : BaseActivity() {

    private val recordings = createSampleRecordings()
    private var nextId = recordings.size + 1

    private lateinit var adapter: RecordingAdapter
    private lateinit var countTextView: TextView
    private lateinit var emptyTextView: TextView

    private var permissionDenied = false

    private val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionDenied = !granted
        refreshSettings()
    }

    private fun enableNotifications() {
        if (Build.VERSION.SDK_INT >= 33 && !permissionDenied &&
            DemoNotifications.needsPermission(this)) {
            requestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openSettings()
        }
    }

    private fun openSettings() {
        val settings = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        settings.data = android.net.Uri.parse("package:$packageName")
        startActivity(settings)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseAuth.getInstance().currentUser == null) {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }
        setContentView(R.layout.activity_recordings)

        DemoNotifications.createChannels(this)

        findViewById<Button>(R.id.allowNotifications).setOnClickListener {
            enableNotifications()
        }
        findViewById<Button>(R.id.showNow).setOnClickListener {
            showReminder()
        }

        countTextView = findViewById(R.id.countTextView)
        emptyTextView = findViewById(R.id.emptyTextView)
        val recyclerView: RecyclerView = findViewById(R.id.recordingsRecyclerView)
        val addButton: Button = findViewById(R.id.addButton)

        // The adapter gets the data and a function that runs when the list size changes
        adapter = RecordingAdapter(
            recordings,
            onListChanged = { count -> updateHeader(count) },
            onItemClick = { recording ->
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("recording_id", recording.id)
                startActivity(intent)
            },
            onReviewClick = { showReminder() }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        addButton.setOnClickListener {
            val id = nextId++
            adapter.addRecording(
                Recording(
                    id = id,
                    durationMin = 5 + (id * 7) % 55,
                    imageResId = R.drawable.ic_ecg_thumb
                )
            )
            recyclerView.scrollToPosition(0)
        }

        updateHeader(recordings.size)
    }

    override fun onResume() {
        super.onResume()
        refreshSettings()
    }

    private fun showReminder() {
        val body = "Open the app to review your recording."
        val shown = DemoNotifications.show(
            this, DemoNotifications.LOCAL_ID, "Review later", body
        )
        if (!shown) {
            Toast.makeText(this, "Notifications are off", Toast.LENGTH_SHORT).show()
        }
        refreshSettings()
    }

    private fun refreshSettings() {
        val enabled = DemoNotifications.canPost(
            this, DemoNotifications.LOCAL_CHANNEL
        )
        if (enabled) permissionDenied = false
        findViewById<Button>(R.id.showNow).isEnabled = enabled
        val ask = DemoNotifications.needsPermission(this) && !permissionDenied
        findViewById<Button>(R.id.allowNotifications).text =
            if (ask) "Allow notifications" else "App settings"
    }

    // Shows how many recordings there are, and a message if there are none
    private fun updateHeader(count: Int) {
        countTextView.text = getString(R.string.recordings_count, count)
        if (count == 0) {
            emptyTextView.visibility = View.VISIBLE
        } else {
            emptyTextView.visibility = View.GONE
        }
    }
}
