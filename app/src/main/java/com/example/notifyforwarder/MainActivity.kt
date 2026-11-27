package com.example.notifyforwarder

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import com.example.notifyforwarder.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startService(Intent(this, TelegramNotificationListener::class.java))

        binding.btnGrantPermission.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        updatePermissionStatus()
    }

    private fun updatePermissionStatus() {
        val enabled = isNotificationServiceEnabled()
        if (enabled) {
            binding.tvPermissionStatus.text = "Permission Status: Active (Running in background)"
            binding.tvPermissionStatus.setTextColor(0xFF52F2A8.toInt())
        } else {
            binding.tvPermissionStatus.text = "Permission Status: Disabled (Tap button to allow)"
            binding.tvPermissionStatus.setTextColor(0xFFFF8A80.toInt())
        }
    }

    private fun isNotificationServiceEnabled(): Boolean {
        val cn = ComponentName(this, TelegramNotificationListener::class.java)
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        return flat != null && flat.contains(cn.flattenToString())
    }
}
