package com.example.spendly.ui

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.util.Log
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.spendly.data.AppDatabase
import com.example.spendly.utils.WebViewInterceptor
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreen(
    url: String, 
    serviceName: String, 
    onLoginSuccess: (String) -> Unit 
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }
    
    val interceptor = remember { 
        WebViewInterceptor(
            onOrderParsed = { order ->
                Log.d("WebViewScreen", "Order Parsed: ${order.orderId} - ₹${order.amount}")
                scope.launch {
                    val id = db.orderDao().insertOrder(order)
                    Log.d("WebViewScreen", "Inserted Order ID: $id")
                }
                scope.launch(Dispatchers.Main) {
                     Toast.makeText(context, "Saved: ₹${order.amount}", Toast.LENGTH_SHORT).show()
                }
            },
            onDebug = { msg ->
                // Optional: Show technical debug toasts if needed
                 scope.launch(Dispatchers.Main) {
                    // Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                 }
                Log.d("WebViewScreen", "JS_DEBUG: $msg")
            }
        )
    }
    
    // Valid reference to WebView
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    
    DisposableEffect(Unit) {
        val receiver = com.example.spendly.utils.SmsReceiver(webViewRef)
        val filter = android.content.IntentFilter(android.provider.Telephony.Sms.Intents.SMS_RECEIVED_ACTION)
        context.registerReceiver(receiver, filter)
        onDispose {
            context.unregisterReceiver(receiver)
        }
    }
    
    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                webViewRef = this // Capture reference
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36" 

                addJavascriptInterface(interceptor, "AndroidInterface")
                
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        view?.let { interceptor.injectInterceptor(it) }
                        
                        val cookies = CookieManager.getInstance().getCookie(url)
                        Log.d("WebViewCookies", "Cookies for $url: $cookies")
                    }
                }
                loadUrl(url)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}
