package com.example.notifyforwarder

import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import okhttp3.*
import java.io.IOException

class TelegramNotificationListener : NotificationListenerService() {

    private val client = OkHttpClient()

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val packageName = sbn.packageName ?: return
        if (packageName == this.packageName) return

        val prefs = getSharedPreferences("notify_prefs", Context.MODE_PRIVATE)
        val botToken = prefs.getString("bot_token", "")?.trim().orEmpty()
        val chatId = prefs.getString("chat_id", "")?.trim().orEmpty()

        if (botToken.isEmpty() || chatId.isEmpty()) return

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

        sendToTelegram(botToken, chatId, message)
    }

    private fun sendToTelegram(botToken: String, chatId: String, message: String) {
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
