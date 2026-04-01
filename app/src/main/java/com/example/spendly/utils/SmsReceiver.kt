package com.example.spendly.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import android.webkit.WebView
import java.util.regex.Pattern

class SmsReceiver(private val webView: WebView?) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (message in messages) {
                val sender = message.originatingAddress
                val body = message.messageBody
                Log.d("SmsReceiver", "SMS from $sender: $body")

                if (sender != null && (sender.contains("ZEPTO") || sender.contains("SWIGGY") || sender.contains("BLINKIT"))) {
                    extractOtp(body)?.let { otp ->
                        Log.d("SmsReceiver", "Extracted OTP: $otp")
                        webView?.evaluateJavascript(
                            "/* Fill OTP Logic */ " +
                            "var input = document.querySelector('input[autocomplete=\"one-time-code\"]') || document.querySelector('input[type=\"number\"]');" +
                            "if(input) { input.value = '$otp'; input.dispatchEvent(new Event('input', { bubbles: true })); }",
                            null
                        )
                    }
                }
            }
        }
    }

    private fun extractOtp(message: String): String? {
        val pattern = Pattern.compile("(\\d{4,6})")
        val matcher = pattern.matcher(message)
        return if (matcher.find()) matcher.group(1) else null
    }
}
