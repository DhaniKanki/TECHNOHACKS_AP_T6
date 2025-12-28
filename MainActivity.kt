package com.example.pushnotifications

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tokenText = findViewById<TextView>(R.id.tokenText)
        val lastPayloadText = findViewById<TextView>(R.id.lastPayloadText)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = Manifest.permission.POST_NOTIFICATIONS
            val granted = ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                ActivityCompat.requestPermissions(this, arrayOf(permission), 1001)
            }
        }

        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                tokenText.text = getString(R.string.token_unavailable)
                return@addOnCompleteListener
            }

            val token = task.result
            tokenText.text = token
        }

        val payloadFromNotificationTap = intent?.extras?.keySet()
            ?.sorted()
            ?.joinToString(separator = "\n") { key -> "$key = ${intent.extras?.get(key)}" }

        if (!payloadFromNotificationTap.isNullOrBlank()) {
            lastPayloadText.text = payloadFromNotificationTap
        }
    }
}

