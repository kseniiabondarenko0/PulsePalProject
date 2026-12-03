package com.example.pulsepal

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.widget.Toast

class DetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_details)

        //полученное из конверта
        val bundle = intent.extras
        if (bundle == null) {
            Toast.makeText(this, getString(R.string.error_no_data), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val recordingId = bundle.getInt("recording_id")
        val startSec = bundle.getInt("start_sec")
        val lengthSec = bundle.getInt("length_sec")
        val endSec = startSec + lengthSec

        findViewById<TextView>(R.id.tvRecordingId).text = recordingId.toString()
        findViewById<TextView>(R.id.tvStart).text = getString(R.string.seconds_value, startSec)
        findViewById<TextView>(R.id.tvLength).text = getString(R.string.seconds_value, lengthSec)
        findViewById<TextView>(R.id.tvEnd).text = getString(R.string.seconds_value, endSec)

        findViewById<Button>(R.id.btnShowEcg).setOnClickListener {
            val intent = Intent(this, EcgResultActivity::class.java)
            intent.putExtras(bundle)
            startActivity(intent)
        }

        // finish() closes this screen and we are back on the form
        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }
}
