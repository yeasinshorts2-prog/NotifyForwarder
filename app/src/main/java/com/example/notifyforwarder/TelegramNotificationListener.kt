package com.example.notifyforwarder

import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import okhttp3.*
import java.io.IOException

class TelegramNotificationListener : NotificationListenerService() {

    // এখানে আপনার নতুন Bot Token বসান (যেমন: "123456789:ABCdefGhIJKlmNoPQRsTUVwxyZ")
    private val botToken = "9225097785:AAGX9V6CZofRUg6CzjwxfcU4djK6GQAyw-0"

    // আপনার Chat ID বসানো আছে
    private val chatId = "8839977081"

    private val client = OkHttpClient()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                requestRebind(ComponentName(this, TelegramNotificationListener::class.java))
            } catch (_: Exception) {
            }
        }
        return START_STICKY
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("NotifyForwarder", "Notification Listener Connected")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName ?: return
        if (packageName == this.packageName) return

        if (botToken.isBlank() || botToken == "9225097785:AAGX9V6CZofRUg6CzjwxfcU4djK6GQAyw-0" || chatId.isBlank()) return

        val extras = sbn.notification.extras
        val title = extras.getString("android.title") ?: "No Title"
        val bigText = extras.getCharSequence("android.bigText")?.toString()
        val normalText = extras.getCharSequence("android.text")?.toString()
        val bodyText = if (!bigText.isNullOrBlank()) bigText else (normalText ?: "")

        if (title == "No Title" && bodyText.isBlank()) return

        val message = """
            📱 App: $packageName
            📌 Title: $title
            💬 Message: $bodyText
        """.trimIndent()

        sendToTelegram(message)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                requestRebind(ComponentName(this, TelegramNotificationListener::class.java))
            } catch (_: Exception) {
            }
        }
    }

    private fun sendToTelegram(message: String) {
        val url = "https://api.telegram.org/bot$botToken/sendMessage"
        val formBody = FormBody.Builder()
            .add("chat_id", chatId)
            .add("text", message)
            .build()

        val request = Request.Builder()
            .url(url)
            .post(formBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("NotifyForwarder", "Send failed", e)
            }

            override fun onResponse(call: Call, response: Response) {
                response.close()
            }
        })
    }
}
