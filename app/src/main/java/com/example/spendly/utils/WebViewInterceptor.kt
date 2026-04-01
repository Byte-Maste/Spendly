package com.example.spendly.utils

import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebView
import com.example.spendly.data.Order
import org.json.JSONObject
import java.util.UUID

class WebViewInterceptor(
    private val onOrderParsed: (Order) -> Unit,
    private val onDebug: (String) -> Unit = {} 
) {

    companion object {
        private const val TAG = "WebViewInterceptor"
    }

    /**
     * Injects the JS interception code into the WebView.
     */
    fun injectInterceptor(webView: WebView) {
        val jsCode = """
            (function() {
                // Helper to logs to Android
                function logAndroid(msg) {
                    console.log("INTERCEPTOR_DEBUG: " + msg);
                    if (window.AndroidInterface && window.AndroidInterface.showToast) {
                        window.AndroidInterface.showToast(msg);
                    }
                }

                logAndroid("Interceptor Injected & Ready");

                // --- FETCH INTERCEPTION ---
                var originalFetch = window.fetch;
                window.fetch = function(url, options) {
                    return originalFetch.apply(this, arguments).then(function(response) {
                        response.clone().json().then(function(data) {
                            processData(url, data);
                        }).catch(function(error) {});
                        return response;
                    });
                };

                // --- XHR INTERCEPTION ---
                var originalOpen = XMLHttpRequest.prototype.open;
                XMLHttpRequest.prototype.open = function(method, url) {
                    this._url = url;
                    return originalOpen.apply(this, arguments);
                };

                var originalSend = XMLHttpRequest.prototype.send;
                XMLHttpRequest.prototype.send = function() {
                    var self = this;
                    var oldOnReadyStateChange = this.onreadystatechange;
                    this.onreadystatechange = function() {
                        if (this.readyState === 4 && this.status === 200) {
                            try {
                                var data = JSON.parse(this.responseText);
                                processData(self._url, data);
                            } catch(err) {}
                        }
                        if (oldOnReadyStateChange) oldOnReadyStateChange.apply(this, arguments);
                    };
                    return originalSend.apply(this, arguments);
                };

                // --- AUTO-FETCH LOGIC ---
                function tryAutoFetch() {
                    var currentUrl = window.location.href;
                    logAndroid("Checking Auto-Fetch for: " + currentUrl);
                    
                    if (currentUrl.includes('zepto')) {
                         logAndroid("Attempting Zepto Auto-Fetch...");
                         // Try multiple potential endpoints
                         fetch('https://www.zepto.com/api/v1/orders/history?page_number=1&page_size=20').then(r => r.json()).then(d => processData('zepto_api_1', d)).catch(e => logAndroid("Zepto 1 failed"));
                         fetch('https://api.zepto.co.in/api/v1/orders/history').then(r => r.json()).then(d => processData('zepto_api_2', d)).catch(e => logAndroid("Zepto 2 failed"));
                         fetch('/api/v1/orders/history').then(r => r.json()).then(d => processData('zepto_relative', d)).catch(e => logAndroid("Zepto Rel failed"));
                    }
                    
                    if (currentUrl.includes('swiggy.com')) {
                        logAndroid("Attempting Swiggy Auto-Fetch...");
                        fetch('https://www.swiggy.com/dapi/order/all?order_id=').then(r => r.json()).then(d => processData('swiggy_api', d));
                    }
                }
                
                setTimeout(tryAutoFetch, 4000);

                // --- COMMON PROCESSOR ---
                function processData(url, data) {
                    if (!url) return;
                    
                    // Loose matching to catch everything
                    var isZepto = url.includes('zepto') && (url.includes('orders') || url.includes('history'));
                    var isSwiggy = url.includes('swiggy') && url.includes('order');
                    var isBlinkit = url.includes('blinkit') && url.includes('orders');
                    var isBigBasket = url.includes('bigbasket') && url.includes('orders');

                    if (isZepto || isSwiggy || isBlinkit || isBigBasket || url.includes('order')) {
                        try {
                            logAndroid("captured: " + url.substring(0, 30) + "...");
                            window.AndroidInterface.processOrder(url, JSON.stringify(data));
                        } catch(e) {
                            logAndroid("Send Failed: " + e);
                        }
                    }
                }
            })();
        """.trimIndent()
        
        webView.evaluateJavascript(jsCode, null)
    }

    @JavascriptInterface
    fun showToast(msg: String) {
        Log.d(TAG, "JS_TOAST: $msg")
        onDebug(msg)
    }

    /**
     * Interface exposed to JavaScript to receive intercepted data.
     */
    @JavascriptInterface
    fun processOrder(url: String, jsonData: String) {
        try {
            Log.d(TAG, "Intercepted API Call: $url")
            val jsonObject = JSONObject(jsonData)
            
            when {
                url.contains("zepto") -> handleZeptoOrder(jsonObject) // flexible matching
                url.contains("swiggy") -> handleSwiggyOrder(jsonObject)
                url.contains("blinkit") -> handleBlinkitOrder(jsonObject)
                url.contains("bigbasket") -> handleBigBasketOrder(jsonObject)
                else -> Log.w(TAG, "Unknown source for URL: $url")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse intercepted order data", e)
        }
    }

    private fun handleZeptoOrder(json: JSONObject) {
        try {
            Log.d(TAG, "Raw Zepto JSON: ${json.toString().take(500)}") // Log first 500 chars
            
            // Check for 'orders' array or data.orders
            var ordersArray = json.optJSONArray("orders")
            if (ordersArray == null) {
                ordersArray = json.optJSONObject("data")?.optJSONArray("orders")
            }
            
            if (ordersArray != null) {
                Log.d(TAG, "Zepto: Found ${ordersArray.length()} orders")
                if (ordersArray.length() > 0) {
                     // Log the KEYS of the first order to debug
                     val firstOrder = ordersArray.getJSONObject(0)
                     Log.d(TAG, "Zepto Order Keys: ${firstOrder.keys().asSequence().toList()}")
                     Log.d(TAG, "Zepto First Order: $firstOrder") 
                }

                for (i in 0 until ordersArray.length()) {
                    val item = ordersArray.getJSONObject(i)
                    
                    // Zepto uses 'grandTotalAmount' in paisa (e.g. 33800 = 338.00)
                    var amount = item.optDouble("grandTotalAmount", 0.0) / 100.0
                    
                    // Fallback to other keys if 0
                    if (amount == 0.0) amount = item.optDouble("totalAmount", 0.0)
                    if (amount == 0.0) amount = item.optDouble("grandTotal", 0.0)
                    if (amount == 0.0) amount = item.optDouble("finalAmount", 0.0)
                    if (amount == 0.0) amount = item.optDouble("payableAmount", 0.0)

                    val id = item.optString("id", UUID.randomUUID().toString())
                    
                    // Date parsing
                    var date = System.currentTimeMillis()
                    val placedTime = item.optString("placedTime", null)
                    if (placedTime != null) {
                        try {
                            // Parse ISO 8601: "2025-12-22T15:44:37.689344Z"
                            // Simple approach: prefer java.time, but SimpleDateFormat is safer for minSdk
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                date = java.time.Instant.parse(placedTime).toEpochMilli()
                            } else {
                                // Fallback or just accept current time if API < 26 (unlikely for modern apps)
                                val format = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
                                date = format.parse(placedTime.substring(0, 19))?.time ?: System.currentTimeMillis()
                            }
                        } catch (e: Exception) { Log.e(TAG, "Date parse failed: $placedTime", e) }
                    }
                    
                    Log.d(TAG, "Parsed Order: ID=$id, Amount=$amount, Date=$date")

                    val order = Order(
                        orderId = id,
                        platform = "Zepto",
                        amount = amount,
                        date = date,
                        itemsStr = item.optString("items", "Zepto Order") 
                    )
                    onOrderParsed(order)
                }
            } else {
                 Log.d(TAG, "Zepto: No orders array found in keys: ${json.keys().asSequence().toList()}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing Zepto JSON", e)
        }
    }
    
    private fun handleSwiggyOrder(json: JSONObject) {
         try {
            val orders = json.optJSONObject("data")?.optJSONArray("orders")
            if (orders != null) {
                for (i in 0 until orders.length()) {
                    val obj = orders.getJSONObject(i)
                    val order = Order(
                        orderId = obj.optString("order_id", UUID.randomUUID().toString()),
                        platform = "Swiggy",
                        amount = obj.optDouble("net_total", 0.0),
                        date = System.currentTimeMillis(),
                        itemsStr = "Swiggy Order Items"
                    )
                    onOrderParsed(order)
                }
            }
        } catch (e: Exception) { 
            Log.e(TAG, "Swiggy Parse Error", e) 
        }
    }

    private fun handleBlinkitOrder(json: JSONObject) {
        try {
            Log.d(TAG, "Blinkit JSON: ${json.toString().take(200)}")
            // Blinkit often uses 'orders' or 'ongoing_orders' / 'past_orders'
            val orders = json.optJSONArray("orders") ?: json.optJSONObject("data")?.optJSONArray("orders")
            
            if (orders != null) {
                for (i in 0 until orders.length()) {
                    val obj = orders.getJSONObject(i)
                    // Common fields: order_id, total_amount, created_at
                    val id = obj.optString("order_id", obj.optString("id", UUID.randomUUID().toString()))
                    val amount = obj.optDouble("total_amount", obj.optDouble("amount", 0.0))
                    val dateStr = obj.optString("created_at", obj.optString("date", ""))
                    
                    var date = System.currentTimeMillis() // default
                    // valid parsing logic would go here if dateStr is consistent
                    
                    val order = Order(
                        orderId = id,
                        platform = "Blinkit",
                        amount = amount,
                        date = date,
                        itemsStr = "Blinkit Order" // Placeholder for item details
                    )
                    onOrderParsed(order)
                }
            } else {
                 Log.d(TAG, "Blinkit: No orders found in response")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Blinkit Parse Error", e)
        }
    }

    private fun handleBigBasketOrder(json: JSONObject) {
        try {
            Log.d(TAG, "BigBasket JSON: ${json.toString().take(200)}")
            // BigBasket: member/get-orders usually returns { orders: [...] }
            val orders = json.optJSONArray("orders") ?: json.optJSONObject("data")?.optJSONArray("orders")
            
            if (orders != null) {
                for (i in 0 until orders.length()) {
                    val obj = orders.getJSONObject(i)
                    val id = obj.optString("id", UUID.randomUUID().toString())
                    val amount = obj.optDouble("total_cost", obj.optDouble("total", 0.0))
                    
                    val order = Order(
                        orderId = id,
                        platform = "BigBasket",
                        amount = amount,
                        date = System.currentTimeMillis(),
                        itemsStr = "BigBasket Items"
                    )
                    onOrderParsed(order)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "BigBasket Parse Error", e)
        }
    }
}
