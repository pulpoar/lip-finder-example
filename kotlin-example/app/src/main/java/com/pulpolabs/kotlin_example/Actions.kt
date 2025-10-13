package com.pulpolabs.kotlin_example

import android.util.Log
import android.webkit.WebView
import org.json.JSONObject

/**
 * Actions for controlling the LipFinder SDK
 * 
 * These actions send postMessage commands to the lip-finder iframe,
 * which listens for messages with source "@pulpoar/plugin-sdk".
 * 
 * Only includes actions that are actually used in the LipFinder demo.
 */
class Actions(private val webView: WebView) {

    /**
     * Changes the display language of the experience dynamically
     * @param lang: Language code as string (e.g., "en", "tr")
     */
    fun changeLanguage(lang: String) {
        val message = JSONObject().apply {
            put("name", "changeLanguage")
            put("payload", lang)
            put("source", "@pulpoar/plugin-sdk")
        }
        
        val jsCode = """
            window.postMessage(${message}, '*');
        """.trimIndent()
        
        webView.evaluateJavascript(jsCode, null)
        Log.d("PulpoAR Actions", "🌐 changeLanguage: $lang")
        
        // Log the action
        MainActivity.instance?.logEvent("ACTION: changeLanguage", "{ \"lang\": \"$lang\" }")
    }

    /**
     * Updates product properties: availability status, pricing, and VTO availability
     * Only include products that need updates
     * @param products: List of ProductUpdate objects
     */
    fun updateProducts(products: List<ProductUpdate>) {
        val productsArray = ProductUpdate.toJsonArray(products)
        
        val message = JSONObject().apply {
            put("name", "updateProducts")
            put("payload", productsArray)
            put("source", "@pulpoar/plugin-sdk")
        }
        
        val jsCode = """
            window.postMessage(${message}, '*');
        """.trimIndent()
        
        webView.evaluateJavascript(jsCode, null)
        Log.d("PulpoAR Actions", "📦 updateProducts: ${products.size} products")
        
        // Log the action (formatted like HTML/JS example)
        val logPayload = JSONObject().apply {
            put("status", "called")
            put("products", productsArray)
        }
        MainActivity.instance?.logEvent("ACTION: updateProducts", logPayload.toString())
    }
}
