package com.pulpolabs.kotlin_example

import android.util.Log
import android.webkit.JavascriptInterface
import com.pulpolabs.kotlin_example.data.Events
import java.util.stream.Collectors

/**
 * SDK Interface matching the HTML/JS example
 * Only includes events that are actually used in the LipFinder demo
 */
class SDKInterface {

    @JavascriptInterface
    fun onReady(payload: String) {
        Log.d("PulpoAR", "✅ onReady: $payload")
        MainActivity.instance?.logEvent("onReady", payload)
    }

    @JavascriptInterface
    fun onError(payload: String) {
        Log.e("PulpoAR", "❌ onError: $payload")
        MainActivity.instance?.logEvent("onError", payload)
    }

    @JavascriptInterface
    fun onPathChange(payload: String) {
        Log.d("PulpoAR", "🔄 onPathChange: $payload")
        MainActivity.instance?.logEvent("onPathChange", payload)
    }

    @JavascriptInterface
    fun onAddToCart(payload: String) {
        Log.d("PulpoAR", "🛒 onAddToCart: $payload")
        MainActivity.instance?.logEvent("onAddToCart", payload)
    }

    @JavascriptInterface
    fun onGoToProduct(payload: String) {
        Log.d("PulpoAR", "🔗 onGoToProduct: $payload")
        MainActivity.instance?.logEvent("onGoToProduct", payload)
    }

    @JavascriptInterface
    fun onTryOn(payload: String) {
        Log.d("PulpoAR", "💄 onTryOn: $payload")
        MainActivity.instance?.logEvent("onTryOn", payload)
    }

    @JavascriptInterface
    fun onGdprApprove(payload: String) {
        Log.d("PulpoAR", "✔️ onGdprApprove: $payload")
        MainActivity.instance?.logEvent("onGdprApprove", payload)
    }

    @JavascriptInterface
    fun onTakePhoto(payload: String) {
        Log.d("PulpoAR", "📸 onTakePhoto: $payload")
        MainActivity.instance?.logEvent("onTakePhoto", payload)
    }

    /**
     * Generates the initial SDK script to inject into the WebView
     * @param events: List of events to subscribe to
     * @return: JavaScript code to inject
     */
    fun getInitialSDKScript(events: List<Events>): String {
        val script = """
            const script = document.createElement('script');
            script.src = 'https://cdn.jsdelivr.net/npm/@pulpoar/plugin-sdk@latest/dist/index.iife.js';
            script.onload = function() {
              ${makeSdkEvent(events)}
            }
            document.body.appendChild(script);
        """.trimIndent()
        return script
    }

    /**
     * Helper function to create JavaScript event listeners for SDK events
     * @param events: List of events to create listeners for
     * @return: JavaScript code for event listeners
     */
    private fun makeSdkEvent(events: List<Events>): String {
        return events.stream().map { event ->
            """
             pulpoar['${event}']((payload)=>{
                AndroidInterface.${event.toString()}(JSON.stringify(payload));
             });
            """.trimIndent()
        }.collect(Collectors.joining("\n"))
    }
}
